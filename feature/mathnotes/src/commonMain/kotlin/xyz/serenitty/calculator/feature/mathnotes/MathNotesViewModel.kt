/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.mathnotes

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.common.toFormattedString
import xyz.serenitty.calculator.core.database.MathNoteEntity
import xyz.serenitty.calculator.core.database.MathNotesDao
import xyz.serenitty.calculator.core.datastore.CalculatorPrefsRepository
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository
import xyz.serenitty.calculator.core.ui.textfield.formatExpression

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class MathNotesViewModel(private val dao: MathNotesDao) : ViewModel() {
  internal val notes = dao.observeAll().stateIn(viewModelScope, null)

  internal fun delete(id: Long) = viewModelScope.launch { dao.delete(id) }
}

/** A value shown after the "=" of [line]. */
internal data class ShownValue(val line: String, val text: String)

internal data class NoteResults(
  val values: List<ShownValue?>,
  val graphs: List<LineResult.Graph>,
  val radianMode: Boolean,
)

@OptIn(FlowPreview::class)
@AssistedInject
class MathNoteViewModel(
  @Assisted noteId: Long,
  private val dao: MathNotesDao,
  formatterPrefsRepository: FormatterPrefsRepository,
  calculatorPrefsRepository: CalculatorPrefsRepository,
) : ViewModel() {
  @AssistedFactory
  @ManualViewModelAssistedFactoryKey
  @ContributesIntoMap(AppScope::class)
  fun interface Factory : ManualViewModelAssistedFactory {
    /** [noteId] 0 opens a new note. */
    fun create(noteId: Long): MathNoteViewModel
  }

  internal val text = TextFieldState()
  private var id = noteId
  private var savedText = ""
  private val saveMutex = Mutex()
  private val loaded = MutableStateFlow(noteId == NEW_NOTE)

  /** Typing waits until the stored note is in the field, it would replace the typed text. */
  internal val editable: StateFlow<Boolean> = loaded
  private val textFlow = snapshotFlow { text.text.toString() }

  internal val results: StateFlow<NoteResults?> =
    combine(textFlow, formatterPrefsRepository.prefs, calculatorPrefsRepository.prefs) {
        body,
        formatter,
        calculator ->
        Triple(body, formatter, calculator.radianMode)
      }
      .debounce(EVALUATE_DELAY_MS)
      .mapLatest { (body, formatter, radianMode) ->
        val symbols = formatter.formatterSymbols
        val lines =
          evaluateNote(
            text = body,
            radianMode = radianMode,
            fractional = symbols.fractional.symbol.single(),
            grouping = symbols.grouping.symbol.single(),
          )
        NoteResults(
          values =
            lines.map { result ->
              (result as? LineResult.Value)?.let {
                val text =
                  it.value.toFormattedString(formatter.digitsPrecision, formatter.outputFormat)
                ShownValue(it.line, text.formatExpression(symbols))
              }
            },
          graphs = lines.filterIsInstance<LineResult.Graph>(),
          radianMode = radianMode,
        )
      }
      .flowOn(Dispatchers.Default)
      .stateIn(viewModelScope, null)

  init {
    viewModelScope.launch {
      if (noteId != NEW_NOTE) {
        dao.get(noteId)?.let {
          savedText = it.body
          text.setTextAndPlaceCursorAtEnd(it.body)
        }
        loaded.value = true
      }
    }
    viewModelScope.launch {
      combine(textFlow, loaded) { body, isLoaded -> body.takeIf { isLoaded } }
        .filter { it != null }
        .debounce(SAVE_DELAY_MS)
        .collect { save() }
    }
  }

  /** Writes changes now, also while the screen is closing. */
  @Suppress("DEPRECATION") // outside viewModelScope: must finish after the screen closes
  internal fun saveNow() {
    viewModelScope.launch(NonCancellable) { save() }
  }

  @Suppress("DEPRECATION")
  internal fun delete() {
    viewModelScope.launch(NonCancellable) {
      saveMutex.withLock {
        if (id != NEW_NOTE) dao.delete(id)
        id = NEW_NOTE
        // nothing to save after this
        savedText = text.text.toString()
        loaded.value = false
      }
    }
  }

  private suspend fun save() =
    saveMutex.withLock {
      val body = text.text.toString()
      if (!loaded.value || body == savedText) return@withLock
      // an emptied note goes away instead of staying in the list
      if (body.isBlank()) {
        if (id != NEW_NOTE) dao.delete(id)
        id = NEW_NOTE
      } else {
        val now = Clock.System.now().toEpochMilliseconds()
        if (id == NEW_NOTE) {
          id = dao.insert(MathNoteEntity(body = body, updatedAt = now))
        } else if (dao.update(id, body, now) == 0) {
          // deleted from the list while this save was on its way: it stays deleted
          id = NEW_NOTE
          loaded.value = false
        }
      }
      savedText = body
    }
}

internal const val NEW_NOTE = 0L
private const val EVALUATE_DELAY_MS = 150L
private const val SAVE_DELAY_MS = 400L

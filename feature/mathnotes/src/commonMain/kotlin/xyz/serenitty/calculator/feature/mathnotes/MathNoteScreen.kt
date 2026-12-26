/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.mathnotes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Delete
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.NavigateUpButton

@Composable
internal fun MathNoteScreen(viewModel: MathNoteViewModel, navigateUp: () -> Unit) {
  val results by viewModel.results.collectAsStateWithLifecycle()
  val editable by viewModel.editable.collectAsStateWithLifecycle()
  DisposableEffect(viewModel) { onDispose { viewModel.saveNow() } }
  // the bar stays at every height: in landscape it holds the only delete button
  Scaffold(
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    topBar = {
      TopAppBar(
        title = { Text(stringResource(Res.string.math_notes_title)) },
        navigationIcon = { NavigateUpButton(navigateUp) },
        actions = {
          IconButton(
            onClick = {
              viewModel.delete()
              navigateUp()
            }
          ) {
            Icon(Symbols.Delete, contentDescription = stringResource(Res.string.common_delete))
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
          ),
      )
    },
  ) { padding ->
    Column(
      modifier =
        Modifier.padding(padding)
          .consumeWindowInsets(padding)
          .imePadding()
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(Sizes.large),
      verticalArrangement = Arrangement.spacedBy(Sizes.large),
    ) {
      val resultColor = MaterialTheme.colorScheme.primary
      val output = remember(results, resultColor) { ResultsOutput(results?.values, resultColor) }
      // no capitals at line starts: Price and price are two names
      BasicTextField(
        state = viewModel.text,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        readOnly = !editable,
        textStyle =
          MaterialTheme.typography.headlineSmall.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        outputTransformation = output,
        decorator = { field ->
          if (viewModel.text.text.isEmpty()) {
            Text(
              text = stringResource(Res.string.math_notes_hint),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          field()
        },
      )
      results?.graphs?.forEach { graph ->
        NoteGraph(Modifier.fillMaxWidth(), graph, results?.radianMode ?: true)
      }
    }
  }
}

/**
 * Appends each value after the "=" of its line, in [color]. Lines that changed since are skipped.
 */
private class ResultsOutput(private val values: List<ShownValue?>?, private val color: Color) :
  OutputTransformation {
  override fun TextFieldBuffer.transformOutput() {
    val values = values ?: return
    var end = 0
    val inserts = mutableListOf<Pair<Int, String>>()
    toString().split('\n').forEachIndexed { index, line ->
      end += line.length
      val value = values.getOrNull(index)
      if (value != null && value.line == line) inserts += end to " " + value.text
      end += 1
    }
    // from the end, so earlier offsets stay where they are
    inserts.asReversed().forEach { (at, text) ->
      insert(at, text)
      addStyle(SpanStyle(color = color), at, at + text.length)
    }
  }
}

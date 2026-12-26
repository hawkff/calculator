/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.mathnotes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.database.MathNoteEntity
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Add
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Delete
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.DrawerButton
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ScaffoldWithTopBar

@Composable
internal fun MathNotesRoute(openDrawer: () -> Unit, openNote: (Long) -> Unit) {
  val viewModel: MathNotesViewModel = metroViewModel()
  val notes = viewModel.notes.collectAsStateWithLifecycle().value ?: return EmptyScreen()
  MathNotesScreen(
    notes = notes,
    openDrawer = openDrawer,
    openNote = openNote,
    deleteNote = viewModel::delete,
  )
}

@Composable
private fun MathNotesScreen(
  notes: List<MathNoteEntity>,
  openDrawer: () -> Unit,
  openNote: (Long) -> Unit,
  deleteNote: (Long) -> Unit,
) {
  ScaffoldWithTopBar(
    title = { Text(stringResource(Res.string.math_notes_title)) },
    navigationIcon = { DrawerButton(openDrawer) },
    floatingActionButton = {
      FloatingActionButton(onClick = { openNote(NEW_NOTE) }) {
        Icon(Symbols.Add, contentDescription = stringResource(Res.string.math_notes_new))
      }
    },
  ) { padding ->
    if (notes.isEmpty()) {
      Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
          text = stringResource(Res.string.math_notes_empty),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      return@ScaffoldWithTopBar
    }
    LazyColumn(
      modifier = Modifier.consumeWindowInsets(padding).fillMaxSize(),
      // the last note scrolls out from under the button
      contentPadding = padding + PaddingValues(bottom = 88.dp),
    ) {
      items(notes, key = { it.id }) { note ->
        // title and preview, the rest of a long note isn't read
        val lines =
          remember(note.body) {
            note.body.lineSequence().map(String::trim).filter(String::isNotEmpty).take(2).toList()
          }
        ListItem(
          modifier = Modifier.clickable { openNote(note.id) }.padding(horizontal = Sizes.small),
          supportingContent =
            lines.getOrNull(1)?.let { second ->
              { Text(second, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            },
          trailingContent = {
            IconButton(onClick = { deleteNote(note.id) }) {
              Icon(Symbols.Delete, contentDescription = stringResource(Res.string.common_delete))
            }
          },
          colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Text(lines.firstOrNull().orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }
    }
  }
}

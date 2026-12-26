/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import calculator.core.common.generated.resources.*
import kotlin.math.roundToInt
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Check
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.designsystem.theme.IosKeys
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ListArrangement
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.NavigateUpButton
import xyz.serenitty.calculator.core.ui.ScaffoldWithLargeTopBar
import xyz.serenitty.calculator.core.ui.Slider
import xyz.serenitty.calculator.core.ui.ToggleRow
import xyz.serenitty.calculator.core.ui.firstShapes
import xyz.serenitty.calculator.core.ui.lastShapes
import xyz.serenitty.calculator.core.ui.middleShapes

/** Look of the widget with [appWidgetId], every change is saved and shown on it at once. */
@Composable
internal fun WidgetAppearanceRoute(
  widget: GlanceAppWidget,
  appWidgetId: Int,
  navigateUp: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val glanceId =
    remember(appWidgetId) { GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId) }
  var appearance by remember { mutableStateOf<WidgetAppearance?>(null) }
  LaunchedEffect(glanceId) {
    appearance =
      getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId).widgetAppearance()
    // a new widget with a settings screen gets no first update from the system
    widget.update(context, glanceId)
  }

  fun save(changed: WidgetAppearance) {
    appearance = changed
    // the last change must be saved when the screen closes right after it
    scope.launch(NonCancellable) {
      updateAppWidgetState(context, glanceId) { it.setWidgetAppearance(changed) }
      widget.update(context, glanceId)
    }
  }

  val current = appearance ?: return EmptyScreen()
  WidgetAppearanceScreen(
    appearance = current,
    onChange = { appearance = it },
    // a tap on the slider changes and finishes at once, before the screen gets the new value
    onChangeFinished = { appearance?.let(::save) },
    onSave = ::save,
    navigateUp = navigateUp,
  )
}

@Composable
private fun WidgetAppearanceScreen(
  appearance: WidgetAppearance,
  onChange: (WidgetAppearance) -> Unit,
  onChangeFinished: () -> Unit,
  onSave: (WidgetAppearance) -> Unit,
  navigateUp: () -> Unit,
) {
  ScaffoldWithLargeTopBar(
    title = stringResource(Res.string.widget_appearance),
    navigationIcon = { NavigateUpButton(navigateUp) },
  ) { paddingValues ->
    Column(
      modifier =
        Modifier.verticalScroll(rememberScrollState())
          .padding(paddingValues)
          .consumeWindowInsets(paddingValues)
          .padding(start = Sizes.large, end = Sizes.large, bottom = Sizes.large),
      verticalArrangement = ListItemDefaults.ListArrangement,
    ) {
      Preview(appearance)

      ListItemExpressive(
        shapes = ListItemDefaults.firstShapes,
        headlineContent = { Text(stringResource(Res.string.widget_background)) },
        secondaryContent = {
          BackgroundRow(appearance.background) { onSave(appearance.copy(background = it)) }
        },
      )
      ListItemExpressive(
        shapes = ListItemDefaults.middleShapes,
        headlineContent = {
          Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(stringResource(Res.string.widget_opacity))
            Text("${appearance.opacity}%")
          }
        },
        secondaryContent = {
          val label = stringResource(Res.string.widget_opacity)
          Slider(
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            value = appearance.opacity.toFloat(),
            valueRange = 0f..MAX_OPACITY.toFloat(),
            onValueChange = { onChange(appearance.copy(opacity = it.roundToInt())) },
            onValueChangeFinished = onChangeFinished,
          )
        },
      )
      ListItemExpressive(
        shapes = ListItemDefaults.lastShapes,
        headlineContent = { Text(stringResource(Res.string.widget_text_size)) },
        secondaryContent = {
          ToggleRow(
            options = WidgetTextSize.entries,
            selected = appearance.textSize,
            onSelect = { onSave(appearance.copy(textSize = it)) },
          ) {
            Text(stringResource(it.label), maxLines = 1)
          }
        },
      )
    }
  }
}

@Composable
private fun BackgroundRow(selected: WidgetBackground, onSelect: (WidgetBackground) -> Unit) {
  // one line from 360 dp on, two on narrower screens
  FlowRow(
    modifier = Modifier.selectableGroup(),
    horizontalArrangement = Arrangement.spacedBy(Sizes.extraSmall),
    verticalArrangement = Arrangement.spacedBy(Sizes.extraSmall),
  ) {
    WidgetBackground.entries.forEach { background ->
      val name = stringResource(background.label)
      Box(
        modifier =
          Modifier.size(48.dp)
            .clip(CircleShape)
            .background(background.color)
            .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
            .selectable(background == selected, role = Role.RadioButton) { onSelect(background) }
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
      ) {
        if (background == selected) Icon(Symbols.Check, null, tint = Color.White)
      }
    }
  }
}

/** The widget over a light and over a dark wallpaper. */
@Composable
private fun Preview(appearance: WidgetAppearance) {
  Row(
    modifier =
      Modifier.padding(vertical = Sizes.large)
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.extraLarge)
        .clearAndSetSemantics {}
  ) {
    listOf(true, false).forEach { light ->
      Box(
        Modifier.weight(1f)
          .background(if (light) LightWallpaper else DarkWallpaper)
          .padding(Sizes.large)
      ) {
        val text = appearance.textColors(light)
        val scale = appearance.textSize.scale
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .clip(MaterialTheme.shapes.large)
              .background(appearance.backgroundColor)
              .padding(Sizes.small),
          horizontalAlignment = Alignment.End,
        ) {
          Text("7 × 8", color = text.secondary, fontSize = 14.sp * scale)
          Text("56", color = text.primary, fontSize = 28.sp * scale)
          Row(
            modifier = Modifier.padding(top = Sizes.small).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            PreviewKey("AC", IosKeys.function, scale)
            PreviewKey("7", IosKeys.digit, scale)
            PreviewKey("=", IosKeys.operator, scale)
          }
        }
      }
    }
  }
}

@Composable
private fun PreviewKey(label: String, color: Color, scale: Float) {
  Box(Modifier.size(36.dp).clip(CircleShape).background(color), Alignment.Center) {
    Text(label, color = Color.White, fontSize = 14.sp * scale)
  }
}

private val LightWallpaper = Color(0xFFE6E1D6)
private val DarkWallpaper = Color(0xFF34424F)

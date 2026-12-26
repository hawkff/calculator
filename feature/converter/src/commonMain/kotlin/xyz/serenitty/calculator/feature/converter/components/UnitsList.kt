/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import calculator.core.common.generated.resources.*
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.data.converter.UnitSearchResultItem
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.ListArrangement
import xyz.serenitty.calculator.core.ui.ListHeader
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.SearchPlaceholder
import xyz.serenitty.calculator.core.ui.animations.animateItemDefault
import xyz.serenitty.calculator.core.ui.listedShapes
import xyz.serenitty.calculator.feature.converter.UnitSearchState

@Composable
internal fun UnitsList(
  modifier: Modifier,
  searchState: UnitSearchState,
  navigateToUnitGroups: () -> Unit,
  selectedUnitId: String,
  supportLabel: @Composable (UnitSearchResultItem) -> String,
  onClick: (UnitSearchResultItem) -> Unit,
  favoriteUnit: (UnitSearchResultItem) -> Unit,
  contentPadding: PaddingValues,
) {
  val fadeAnimationSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
  Crossfade(
    modifier = modifier.fillMaxSize(),
    targetState = searchState.units.isEmpty() && !searchState.isLoading,
    label = "Units list",
    animationSpec = fadeAnimationSpec,
  ) { placeholder ->
    if (placeholder) {
      SearchPlaceholder(
        modifier = Modifier.padding(contentPadding),
        onButtonClick = navigateToUnitGroups,
        supportText = stringResource(Res.string.converter_no_results_support),
        buttonLabel = stringResource(Res.string.common_open_settings),
      )
      return@Crossfade
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = ListItemDefaults.ListArrangement,
      contentPadding = contentPadding,
    ) {
      searchState.units.forEach { (group, units) ->
        item(key = group.name, contentType = ContentType.HEADER) {
          ListHeader(
            modifier =
              Modifier.animateItemDefault(fadeIn = false)
                .padding(
                  start = Sizes.large,
                  end = Sizes.large,
                  top = Sizes.large,
                  bottom = Sizes.small,
                ),
            text = stringResource(group.res),
          )
        }

        itemsIndexed(
          items = units,
          key = { _, item -> item.basicUnit.id },
          contentType = { _, _ -> ContentType.ITEM },
        ) { index, item ->
          UnitListItem(
            modifier =
              Modifier.animateItemDefault(fadeIn = false)
                .padding(horizontal = Sizes.medium)
                .fillMaxWidth(),
            shapes = ListItemDefaults.listedShapes(index, units.size),
            name = stringResource(item.basicUnit.displayName),
            supportLabel = supportLabel(item),
            isFavorite = item.stats.isFavorite,
            isSelected = item.basicUnit.id == selectedUnitId,
            onClick = { onClick(item) },
            favoriteUnit = { favoriteUnit(item) },
          )
        }
      }
    }
  }

  var showLoader by remember { mutableStateOf(false) }
  LaunchedEffect(searchState.isLoading) {
    // delay switching to loading
    if (searchState.isLoading) delay(100.milliseconds)
    showLoader = searchState.isLoading
  }
  AnimatedVisibility(
    visible = showLoader,
    modifier = modifier.fillMaxSize().padding(contentPadding),
    enter = fadeIn(fadeAnimationSpec),
    exit = fadeOut(fadeAnimationSpec),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(MaterialTheme.colorScheme.scrim.copy(alpha = PROGRESS_INDICATOR_SCRIM_ALPHA)),
      contentAlignment = Alignment.Center,
    ) {
      CircularWavyProgressIndicator()
    }
  }
}

@Composable
private fun UnitListItem(
  modifier: Modifier,
  name: String,
  supportLabel: String,
  isFavorite: Boolean,
  isSelected: Boolean,
  shapes: ListItemShapes,
  onClick: () -> Unit,
  favoriteUnit: () -> Unit,
) {
  ListItemExpressive(
    selected = isSelected,
    modifier = modifier,
    onClick = onClick,
    shapes = shapes,
    content = {
      Text(
        modifier = Modifier.fillMaxWidth(),
        text = name,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    supportingContent = {
      Text(
        modifier = Modifier.fillMaxWidth(),
        text = supportLabel,
        style = MaterialTheme.typography.bodySmall,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    trailingContent = { FavoritesButton(state = isFavorite, onClick = favoriteUnit) },
  )
}

private enum class ContentType {
  HEADER,
  ITEM,
}

// from m3 drawer
private const val PROGRESS_INDICATOR_SCRIM_ALPHA = 0.32f

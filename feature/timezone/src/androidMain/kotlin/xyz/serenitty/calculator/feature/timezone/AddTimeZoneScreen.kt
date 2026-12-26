/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.timezone

import android.icu.util.TimeZone
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import java.time.ZonedDateTime
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.offset
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.model.timezone.SearchResultZone
import xyz.serenitty.calculator.core.ui.ListArrangement
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.SearchBar
import xyz.serenitty.calculator.core.ui.SearchPlaceholder
import xyz.serenitty.calculator.core.ui.animations.animateItemDefault
import xyz.serenitty.calculator.core.ui.datetime.LocalPlatformDateFormatSettings
import xyz.serenitty.calculator.core.ui.datetime.formatTime
import xyz.serenitty.calculator.core.ui.listedShapes

@Composable
internal fun AddTimeZoneScreen(navigateUp: () -> Unit, userTime: ZonedDateTime) {
  val viewModel: AddTimeZoneViewModel = metroViewModel()
  val searchResults = viewModel.searchResults.collectAsStateWithLifecycle().value
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    topBar = {
      SearchBar(state = viewModel.query, navigateUp = navigateUp, scrollBehavior = scrollBehavior)
    },
  ) { paddingValues ->
    Crossfade(
      modifier = Modifier.fillMaxSize(),
      targetState = searchResults?.isEmpty() == true && viewModel.query.text.isNotEmpty(),
      label = "Placeholder",
    ) { noResults ->
      if (noResults) {
        SearchPlaceholder(
          modifier = Modifier.padding(paddingValues).consumeWindowInsets(paddingValues),
          supportText = stringResource(Res.string.time_zone_no_results_support),
        )
      } else {
        SearchResults(
          searchResults = searchResults.orEmpty(),
          userTime = userTime,
          paddingValues = paddingValues,
          onClick = { timeZone ->
            viewModel.addToFavorites(timeZone)
            navigateUp()
          },
        )
      }
    }
  }
}

@Composable
private fun SearchResults(
  searchResults: List<SearchResultZone>,
  userTime: ZonedDateTime,
  paddingValues: PaddingValues,
  onClick: (TimeZone) -> Unit,
) {
  val settings = LocalPlatformDateFormatSettings.current
  LazyColumn(
    modifier = Modifier.fillMaxSize().consumeWindowInsets(paddingValues),
    contentPadding =
      paddingValues + PaddingValues(start = Sizes.large, end = Sizes.large, bottom = Sizes.large),
    verticalArrangement = ListItemDefaults.ListArrangement,
  ) {
    itemsIndexed(searchResults, { _, item -> item.timeZone.id }) { index, item ->
      ListItemExpressive(
        shapes = ListItemDefaults.listedShapes(index, searchResults.size),
        modifier = Modifier.animateItemDefault(fadeIn = false),
        onClick = { onClick(item.timeZone) },
        content = { Text(item.name) },
        supportingContent = { Text(item.region) },
        trailingContent = {
          Text(
            text =
              remember(item.timeZone, userTime, settings) {
                item.timeZone
                  .offset(userTime)
                  .formatTime(settings.locale.platformLocale, settings.is24Hour)
              },
            style = MaterialTheme.typography.headlineSmall,
          )
        },
      )
    }
  }
}

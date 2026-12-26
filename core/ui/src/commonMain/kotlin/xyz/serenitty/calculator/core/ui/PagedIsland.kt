/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes

/**
 * [HorizontalPager] with a background and a page indicator.
 *
 * @param modifier [Modifier] that will be applied to the surround [Column].
 * @param pageCount Page count for [PagerState] that will passed [HorizontalPager].
 * @param backgroundColor [Color] for background.
 * @param onClick Called on all clicks, even if the page didn't change.
 * @param pageContent Page content. Use passed `currentPage` value.
 */
@Composable
fun PagedIsland(
  modifier: Modifier = Modifier,
  pageCount: Int,
  backgroundColor: Color = MaterialTheme.colorScheme.secondaryContainer,
  pageContent: @Composable (currentPage: Int) -> Unit,
) {
  val contentColor = MaterialTheme.colorScheme.contentColorFor(backgroundColor)
  val disabledContentColor = contentColor.copy(alpha = 0.5f)
  val corScope = rememberCoroutineScope()
  // https://stackoverflow.com/a/75469260
  val pagerState = rememberPagerState { pageCount * MAX_PAGE_COUNT_FACTOR }

  ProvideColor(color = contentColor) {
    Column(
      modifier =
        modifier
          .clip(MaterialTheme.shapes.extraLarge)
          .clickable {
            val targetPage = pagerState.currentPage + 1

            corScope.launch {
              pagerState.animateScrollToPage(
                // Animate to first page if target page is out of bounds
                if (targetPage >= pagerState.pageCount) 0 else targetPage
              )
            }
          }
          .background(backgroundColor)
          .padding(Sizes.large)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Sizes.small),
        horizontalArrangement = Arrangement.spacedBy(Sizes.small, Alignment.End),
      ) {
        repeat(pageCount) {
          PageDot(
            if (it == pagerState.currentPage % pageCount) contentColor else disabledContentColor
          )
        }
      }

      HorizontalPager(
        modifier = Modifier.animateContentSize().fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        state = pagerState,
        pageContent = { page -> pageContent(page % pageCount) },
      )
    }
  }
}

// Increase real page count by this value (for fake "infinite" scroll)
private const val MAX_PAGE_COUNT_FACTOR = 1_000

@Composable
private fun PageDot(color: Color) {
  Canvas(modifier = Modifier.size(Sizes.extraSmall)) { drawCircle(color) }
}

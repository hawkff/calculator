/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.converter

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.itemsIndexed
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import calculator.core.common.generated.resources.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.navigation.ConverterStartRoute
import xyz.serenitty.calculator.core.navigation.deepLink
import xyz.serenitty.calculator.core.ui.ListArrangement
import xyz.serenitty.calculator.feature.glance.GraphProvider
import xyz.serenitty.calculator.feature.glance.R
import xyz.serenitty.calculator.feature.glance.common.AppGlanceTheme
import xyz.serenitty.calculator.feature.glance.common.FloatingActionButton
import xyz.serenitty.calculator.feature.glance.common.WidgetAppearance
import xyz.serenitty.calculator.feature.glance.common.WidgetEnvironment
import xyz.serenitty.calculator.feature.glance.common.hasLightWallpaper
import xyz.serenitty.calculator.feature.glance.common.widgetAppearance

internal class ConverterWidget : GlanceAppWidget() {
  override val sizeMode: SizeMode = SizeMode.Responsive(setOf(smallSizeMode, mediumSizeMode))

  companion object {
    internal const val LOG_TAG = "ConverterWidget"
    internal val smallSizeMode = DpSize(0.dp, 0.dp)
    internal val mediumSizeMode = DpSize(200.dp, 0.dp)
  }

  override suspend fun onDelete(context: Context, glanceId: GlanceId) {
    val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(glanceId)
    GraphProvider.widgetDependencies.converterWidgetUnitPairDao.deleteByAppWidgetId(appWidgetId)

    super.onDelete(context, glanceId)
  }

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val dao = GraphProvider.widgetDependencies.converterWidgetUnitPairDao
    val unitsRepo = GraphProvider.widgetDependencies.unitsRepository
    val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)

    val unitPairsFlow =
      dao.getByAppWidgetId(appWidgetId).map { entityListToDomainList(unitsRepo, it) }
    // a new session would show an empty list first
    val initialUnitPairs = unitPairsFlow.first()

    provideContent {
      WidgetEnvironment(context) {
        ReadyUI(
          appearance = currentState<Preferences>().widgetAppearance(),
          units = unitPairsFlow.collectAsState(initialUnitPairs).value,
        )
      }
    }
  }
}

private fun launchConverterAction(mContext: Context, deepLink: String): Action {
  val componentName = ComponentName(mContext, "xyz.serenitty.calculator.MainActivity")
  val deepLinkIntent =
    Intent.makeMainActivity(componentName).setData(deepLink.toUri()).setAction(Intent.ACTION_VIEW)

  return actionStartActivity(deepLinkIntent)
}

@Composable
private fun ReadyUI(appearance: WidgetAppearance, units: List<SelectedUnitPair>) {
  val context = LocalContext.current
  val shortNames = LocalSize.current == ConverterWidget.smallSizeMode
  val textScale = appearance.textSize.scale
  val textColors = appearance.textColors(context.hasLightWallpaper())
  Column(
    GlanceModifier.fillMaxSize().appWidgetBackground().background(appearance.backgroundColor)
  ) {
    Row(
      // the button brings 4 dp of its own on every side
      modifier =
        GlanceModifier.fillMaxWidth()
          .padding(start = Sizes.small, top = 4.dp, end = 4.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        modifier = GlanceModifier.defaultWeight(),
        maxLines = 1,
        style =
          TextStyle(
            color = ColorProvider(textColors.primary),
            fontSize = 16.sp * textScale,
            fontWeight = FontWeight.Medium,
          ),
        text = stringResource(Res.string.converter_title),
      )
      FloatingActionButton(
        iconRes = R.drawable.open_in_new,
        contentDescription = stringResource(Res.string.converter_title),
        onClick = launchConverterAction(context, deepLink(ConverterStartRoute())),
      )
    }

    LazyColumn(
      modifier = GlanceModifier.fillMaxWidth().defaultWeight().padding(horizontal = Sizes.small)
    ) {
      itemsIndexed(units, itemId = { _, unitPair -> unitPair.id.toLong() }) { index, unitPair ->
        // outer padding
        Box(GlanceModifier.padding(vertical = ListItemDefaults.ListArrangement.spacing)) {
          UnitPairItem(
            modifier =
              GlanceModifier.clickable(
                  launchConverterAction(
                    context,
                    ConverterStartRoute.generateRoute(unitPair.from.id, unitPair.to.id),
                  )
                )
                .fillMaxWidth(),
            shortNames = shortNames,
            textScale = textScale,
            unitPair = unitPair,
            indexInList = index,
            listSize = units.size,
          )
        }
      }
      item { Spacer(modifier = GlanceModifier.height(Sizes.small)) }
    }
  }
}

@Composable
private fun UnitPairItem(
  modifier: GlanceModifier,
  shortNames: Boolean,
  textScale: Float,
  unitPair: SelectedUnitPair,
  indexInList: Int,
  listSize: Int,
) {
  val unitTextStyle =
    TextStyle(
      color = AppGlanceTheme.onSecondaryContainer,
      textAlign = TextAlign.Center,
      fontSize = 14.sp * textScale,
      fontWeight = FontWeight.Normal,
    )
  Row(
    modifier =
      modifier
        // at least 48 dp high with the default font
        .padding(horizontal = Sizes.small, vertical = Sizes.large)
        .background(
          imageProvider = ImageProvider(listedShapes(indexInList, listSize)),
          colorFilter = ColorFilter.tint(AppGlanceTheme.secondaryContainer),
        ),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      modifier = GlanceModifier.defaultWeight(),
      style = unitTextStyle,
      text = stringResource(if (shortNames) unitPair.from.shortName else unitPair.from.displayName),
    )
    Spacer(
      modifier = GlanceModifier.background(AppGlanceTheme.outline).width(1.dp).height(Sizes.medium)
    )
    Text(
      modifier = GlanceModifier.defaultWeight(),
      style = unitTextStyle,
      text = stringResource(if (shortNames) unitPair.to.shortName else unitPair.to.displayName),
    )
  }
}

@DrawableRes
private fun listedShapes(indexInList: Int, listSize: Int): Int =
  when {
    listSize == 1 -> R.drawable.rounded_corners_rectangle_shape_single
    indexInList == 0 -> R.drawable.rounded_corners_rectangle_shape_first
    indexInList == listSize - 1 -> R.drawable.rounded_corners_rectangle_shape_last
    else -> R.drawable.rounded_corners_rectangle_shape_middle
  }

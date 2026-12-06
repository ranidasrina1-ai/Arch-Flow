package io.github.ranidasrina1.archflow.ui.components.layout.navigation

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarArrangement
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import io.github.ranidasrina1.archflow.R
import io.github.ranidasrina1.archflow.data.local.NavBarBackgroundStyle
import io.github.ranidasrina1.archflow.data.local.NavBarLabels
import io.github.ranidasrina1.archflow.ui.utils.LocalWindowSizeClass
import io.github.ranidasrina1.archflow.ui.utils.isMediumWidth

internal const val MAX_BAR_TABS = 5

/**
 * The bottom navigation bar. Material allows at most five destinations in a bar, so a sixth and
 * seventh enabled tab move behind a "More" item.
 */
@Composable
internal fun FlowNavigationBar(
    tabs: List<FlowTab>,
    selectedTab: FlowTab?,
    onTabSelected: (FlowTab) -> Unit,
    modifier: Modifier = Modifier,
    labels: NavBarLabels = NavBarLabels.ALWAYS,
    backgroundStyle: NavBarBackgroundStyle = NavBarBackgroundStyle.THEME,
    hazeState: HazeState? = null,
    onTabLongPress: (FlowTab) -> Unit = {},
) {
    val horizontalItems = LocalWindowSizeClass.current.isMediumWidth
    val iconPosition = if (horizontalItems) NavigationItemIconPosition.Start else NavigationItemIconPosition.Top
    val (barTabs, overflowTabs) = splitTabsForOverflow(tabs, MAX_BAR_TABS)
    val glass =
        if (backgroundStyle != NavBarBackgroundStyle.THEME && hazeState != null) {
            Modifier.flowNavGlass(hazeState, backgroundStyle, RoundedCornerShape(0.dp))
        } else {
            Modifier
        }

    ShortNavigationBar(
        modifier = modifier.then(glass),
        containerColor = if (backgroundStyle == NavBarBackgroundStyle.THEME) MaterialTheme.colorScheme.surface else Color.Transparent,
        arrangement =
            if (horizontalItems) ShortNavigationBarArrangement.Centered else ShortNavigationBarArrangement.EqualWeight,
    ) {
        barTabs.forEach { tab ->
            val selected = tab == selectedTab
            FlowTabBarItem(
                tab = tab,
                selected = selected,
                onClick = { onTabSelected(tab) },
                onLongClick = { onTabLongPress(tab) },
                showsLabel = labels.shows(selected),
                iconPosition = iconPosition,
            )
        }
        if (overflowTabs.isNotEmpty()) {
            FlowOverflowBarItem(
                tabs = overflowTabs,
                selectedTab = selectedTab,
                onTabSelected = onTabSelected,
                showsLabel = labels.shows(selectedTab in overflowTabs),
                iconPosition = iconPosition,
            )
        }
    }
}

/** One tab in a bottom bar; without its label the icon carries the tab's name for TalkBack. */
@Composable
internal fun FlowTabBarItem(
    tab: FlowTab,
    selected: Boolean,
    onClick: () -> Unit,
    showsLabel: Boolean,
    iconPosition: NavigationItemIconPosition,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    val name = stringResource(tab.labelRes)
    val haptics = LocalHapticFeedback.current
    var longPressed by remember { mutableStateOf(false) }
    val longPressModifier =
        if (onLongClick != null) {
            Modifier.pointerInput(tab) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    longPressed = false
                    val longPress = awaitLongPressOrCancellation(down.id)
                    if (longPress != null) {
                        longPressed = true
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                }
            }
        } else {
            Modifier
        }
    ShortNavigationBarItem(
        selected = selected,
        onClick = { if (!longPressed) onClick() },
        icon = { Icon(imageVector = tab.icon(selected), contentDescription = if (showsLabel) null else name) },
        label = if (showsLabel) ({ Text(text = name) }) else null,
        iconPosition = iconPosition,
        modifier = modifier.then(longPressModifier),
    )
}

/** The "More" slot of a bottom bar, opening the tabs it had no room for. */
@Composable
internal fun FlowOverflowBarItem(
    tabs: List<FlowTab>,
    selectedTab: FlowTab?,
    onTabSelected: (FlowTab) -> Unit,
    showsLabel: Boolean,
    iconPosition: NavigationItemIconPosition,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val name = stringResource(R.string.nav_more)
    // One Box per bar slot: the bar measures every direct child as an item, and the menu's
    // popup anchor would otherwise count as one.
    Box(modifier = modifier, propagateMinConstraints = true) {
        ShortNavigationBarItem(
            selected = selectedTab in tabs,
            onClick = { expanded = true },
            icon = { Icon(imageVector = Icons.Filled.MoreHoriz, contentDescription = if (showsLabel) null else name) },
            label = if (showsLabel) ({ Text(text = name) }) else null,
            iconPosition = iconPosition,
        )
        FlowTabOverflowMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            tabs = tabs,
            selectedTab = selectedTab,
            onTabSelected = onTabSelected,
        )
    }
}

internal fun NavBarLabels.shows(selected: Boolean): Boolean =
    when (this) {
        NavBarLabels.ALWAYS -> true
        NavBarLabels.SELECTED -> selected
        NavBarLabels.NEVER -> false
    }

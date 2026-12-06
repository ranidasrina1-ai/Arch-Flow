@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package io.github.ranidasrina1.archflow.ui.components.layout.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import io.github.ranidasrina1.archflow.R
import io.github.ranidasrina1.archflow.data.local.NavBarBackgroundStyle

/**
 * The glassy menu a tab shows on long-press, in the spirit of Ghost's rounded acrylic menus:
 * open, set as default, hide, and a way into the navigation settings.
 */
@Composable
fun FlowNavLongPressMenu(
    expanded: Boolean,
    tab: FlowTab?,
    hazeState: HazeState?,
    onDismissRequest: () -> Unit,
    onOpen: (FlowTab) -> Unit,
    onSetDefault: (FlowTab) -> Unit,
    onHide: (FlowTab) -> Unit,
    onOpenSettings: () -> Unit,
) {
    if (!expanded || tab == null) return

    val shape = RoundedCornerShape(24.dp)
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val menuTitle = stringResource(tab.labelRes)
    val glass =
        if (hazeState != null) {
            Modifier.flowNavGlass(hazeState, NavBarBackgroundStyle.GLASS, shape)
        } else {
            Modifier
        }
    DropdownMenuPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
    ) {
        Column(
            modifier =
                Modifier
                    .width(248.dp)
                    .shadow(10.dp, shape)
                    .clip(shape)
                    .then(glass)
                    .background(if (hazeState != null) Color.Transparent else surfaceColor)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), shape)
                    .semantics { paneTitle = menuTitle }
                    .padding(vertical = 6.dp),
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.settings_nav_menu_open)) },
                leadingIcon = { Icon(tab.icon(selected = true), contentDescription = null) },
                onClick = { onOpen(tab) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.settings_nav_menu_set_default)) },
                leadingIcon = { Icon(Icons.Outlined.Star, contentDescription = null) },
                onClick = { onSetDefault(tab) },
            )
            if (tab.canBeHidden) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.settings_nav_menu_hide)) },
                    leadingIcon = { Icon(Icons.Outlined.VisibilityOff, contentDescription = null) },
                    onClick = { onHide(tab) },
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.settings_nav_menu_settings)) },
                leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                onClick = onOpenSettings,
            )
        }
    }
}

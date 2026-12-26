package com.etubi.stitch.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.etubi.stitch.uiComponents.DropButton
import com.etubi.stitch.uiComponents.DropButtonStyles

@Composable
fun RowScope.DropNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style =
        if (selected) DropButtonStyles.BaseLow else DropButtonStyles.Base
    val contentColor =
        if (selected) DropButtonStyles.BaseLow.fontColor
        else DropButtonStyles.Base.fontColor

    DropButton(
        onClick = onClick,
        modifier = modifier
            .weight(1f) // equal width for every item
            .semantics {
                this.selected = selected
                role = Role.Tab
            },
        style = style,//.copy(cornerRadius = 6.dp),
        selected = selected,
        depth = 8.dp,
        pressedDepth = 2.dp,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            ProvideTextStyle(MaterialTheme.typography.labelMedium) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    icon()
                    Spacer(modifier = Modifier.width(4.dp))
                    label()
                }
            }
        }
    }
}
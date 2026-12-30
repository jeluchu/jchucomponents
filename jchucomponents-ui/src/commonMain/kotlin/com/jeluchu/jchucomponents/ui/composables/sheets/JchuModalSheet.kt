package com.jeluchu.jchucomponents.ui.composables.sheets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * A modal bottom sheet with its [title] on top, a scrolling body that fades at both ends and an optional [footer].
 * It is composed only while it is shown: stop calling it from [onDismiss].
 *
 * @param title heading of the sheet.
 * @param onDismiss called when the user dismisses the sheet.
 * @see JchuSheetLayout
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JchuModalSheet(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
    containerColor: Color = BottomSheetDefaults.ContainerColor,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        containerColor = containerColor
    ) {
        JchuSheetLayout(
            containerColor = containerColor,
            gradientHeight = 16.dp,
            contentPadding = PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            header = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 24.dp).semantics { heading() }
                )
            },
            footer = footer,
            content = content
        )
    }
}

/**
 * One choice of a [JchuOptionsSheet].
 *
 * @param selected marks the choice that is active now.
 * @param section a heading drawn over this option, to start a group.
 */
@Immutable
class JchuSheetOption(
    val label: String,
    val icon: ImageVector? = null,
    val selected: Boolean = false,
    val enabled: Boolean = true,
    val section: String? = null,
    val onClick: () -> Unit
)

/**
 * A modal that offers a list of choices, what a dropdown menu would hold. Choosing one calls [onDismiss] and then the
 * option's own action.
 *
 * @param optionShape shape of each row.
 * @param selectedIcon drawn at the end of the selected option.
 * @param optionModifier applied to each row before it is made clickable, for instance to draw a focus ring on TV.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JchuOptionsSheet(
    title: String,
    options: List<JchuSheetOption>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = BottomSheetDefaults.ContainerColor,
    optionShape: Shape = MaterialTheme.shapes.large,
    optionModifier: Modifier = Modifier,
    selectedIcon: ImageVector = Icons.Filled.Check
) {
    JchuModalSheet(title, onDismiss, modifier, containerColor = containerColor) {
        options.forEach { option ->
            option.section?.let { section ->
                item {
                    Text(
                        text = section,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
            item {
                SheetOptionRow(option, optionShape, optionModifier, selectedIcon) {
                    onDismiss()
                    option.onClick()
                }
            }
        }
    }
}

@Composable
private fun SheetOptionRow(
    option: JchuSheetOption,
    shape: Shape,
    modifier: Modifier,
    selectedIcon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        shape = shape,
        color = if (option.selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        modifier =
            Modifier
                .fillMaxWidth()
                .then(modifier)
                .semantics { selected = option.selected }
                .clickable(enabled = option.enabled, onClick = onClick)
    ) {
        val alpha = if (option.enabled) 1f else 0.38f
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            option.icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = option.label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                modifier = Modifier.weight(1f)
            )
            if (option.selected) Icon(selectedIcon, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SheetOptionRowPreview() {
    SheetOptionRow(JchuSheetOption("Selected option", Icons.Filled.Check, selected = true) {}, MaterialTheme.shapes.large, Modifier, Icons.Filled.Check) {}
}

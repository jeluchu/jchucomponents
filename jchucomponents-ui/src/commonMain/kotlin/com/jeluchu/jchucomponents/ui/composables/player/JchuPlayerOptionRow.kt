package com.jeluchu.jchucomponents.ui.composables.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * One choice in a player menu: at least 52 dp high, the chosen one filled with [selectedContainer] and announced as
 * selected.
 *
 * @param leading a short code before the label, such as a language.
 * @param color the label of a row that is not chosen.
 * @param outerShape the touch area; [shape] is the fill inside it, so a focus ring drawn by [modifier] stays apart.
 * @param selectedMark shown at the end of the chosen row, tinted by the caller with [selectedContent].
 */
@Composable
fun JchuPlayerOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    selectedContainer: Color,
    selectedContent: Color,
    modifier: Modifier = Modifier,
    leading: String? = null,
    supporting: String? = null,
    color: Color = Color.Unspecified,
    role: Role = Role.RadioButton,
    outerShape: Shape = MaterialTheme.shapes.medium,
    shape: Shape = MaterialTheme.shapes.small,
    selectedMark: @Composable () -> Unit = {}
) {
    val content =
        when {
            selected -> selectedContent
            color != Color.Unspecified -> color
            else -> MaterialTheme.colorScheme.onSurface
        }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(outerShape)
                .selectable(selected = selected, role = role, onClick = onClick)
                .padding(4.dp)
                .clip(shape)
                .background(if (selected) selectedContainer else Color.Transparent)
                .heightIn(min = 48.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (leading != null) {
            Text(leading, style = MaterialTheme.typography.labelLarge, color = content, modifier = Modifier.width(56.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                color = content,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodySmall, color = content)
        }
        if (selected) selectedMark()
    }
}

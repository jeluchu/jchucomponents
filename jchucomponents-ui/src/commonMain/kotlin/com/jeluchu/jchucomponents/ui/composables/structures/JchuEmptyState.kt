package com.jeluchu.jchucomponents.ui.composables.structures

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * What to show where there is nothing to list yet. Every part is optional and a blank text leaves no gap.
 *
 * @param action A button to get out of the empty state, under the texts.
 */
@Composable
fun JchuEmptyState(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    title: String? = null,
    description: String? = null,
    iconContentDescription: String? = null,
    iconSize: Dp = 48.dp,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    titleStyle: TextStyle = MaterialTheme.typography.titleLarge,
    descriptionColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    descriptionStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    contentPadding: PaddingValues = PaddingValues(24.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(10.dp),
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(contentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = verticalArrangement
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = iconContentDescription,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
        if (!title.isNullOrBlank()) {
            Text(text = title, color = titleColor, style = titleStyle, textAlign = TextAlign.Center)
        }
        if (!description.isNullOrBlank()) {
            Text(text = description, color = descriptionColor, style = descriptionStyle, textAlign = TextAlign.Center)
        }
        action?.invoke()
    }
}

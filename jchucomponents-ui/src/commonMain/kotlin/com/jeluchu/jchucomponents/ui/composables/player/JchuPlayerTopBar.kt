package com.jeluchu.jchucomponents.ui.composables.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The bar over a video: the way back, what is playing and the player's options. A narrow window (a phone in portrait)
 * has no room for the options beside the title, so below [oneLineFrom] they take their own line.
 *
 * @param subtitle left out when blank.
 * @param actions the option buttons; null hides them.
 */
@Composable
fun JchuPlayerTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    color: Color = Color.White,
    oneLineFrom: Dp = 600.dp,
    navigation: @Composable () -> Unit = {},
    actions: (@Composable () -> Unit)? = null
) {
    BoxWithConstraints(modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
        val oneLine = maxWidth >= oneLineFrom
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                navigation()
                Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        color = color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = color.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (actions != null && oneLine) Row(verticalAlignment = Alignment.CenterVertically) { actions() }
            }
            if (actions != null && !oneLine) {
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { actions() }
            }
        }
    }
}

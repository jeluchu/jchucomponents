package com.jeluchu.jchucomponents.ui.composables.features

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * How a function of a library screen is offered. Apps with a subscription use [premium]:
 * `share = JchuFeatureState.premium(isSubscribed)`.
 */
@Immutable
enum class JchuFeatureState {
    /** Shown and working. */
    Enabled,

    /** Shown with a padlock; pressing it only tells the app, which can open its subscription screen. */
    Locked,

    /** Not shown. */
    Hidden,
    ;

    companion object {
        /** [Enabled] for subscribers, [Locked] for everyone else. */
        fun premium(isSubscribed: Boolean): JchuFeatureState = if (isSubscribed) Enabled else Locked
    }
}

/**
 * Draws [content] as [state] says. While locked it cannot be used: a padlock is pinned to its corner and any
 * press calls [onLockedClick].
 *
 * @param label Describes the function to screen readers while it is locked.
 * @param lockContainerColor Background of the padlock; the theme's primary container when unspecified.
 */
@Composable
fun JchuFeature(
    state: JchuFeatureState,
    lockIcon: ImageVector,
    label: String,
    onLockedClick: () -> Unit,
    modifier: Modifier = Modifier,
    lockContainerColor: Color = Color.Unspecified,
    lockContentColor: Color = Color.Unspecified,
    content: @Composable () -> Unit,
) {
    when (state) {
        JchuFeatureState.Hidden -> Unit
        JchuFeatureState.Enabled -> Box(modifier = modifier, propagateMinConstraints = true) { content() }
        JchuFeatureState.Locked ->
            Box(modifier = modifier) {
                // Silent for accessibility services, which could otherwise run the action underneath.
                Box(modifier = Modifier.clearAndSetSemantics {}, propagateMinConstraints = true) { content() }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(role = Role.Button, onClick = onLockedClick)
                        .semantics { contentDescription = label },
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .size(20.dp)
                        .background(
                            lockContainerColor.takeOrElse { MaterialTheme.colorScheme.primaryContainer },
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = lockIcon,
                        contentDescription = null,
                        tint = lockContentColor.takeOrElse { MaterialTheme.colorScheme.onPrimaryContainer },
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
    }
}

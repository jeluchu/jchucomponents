package com.jeluchu.jchucomponents.ui.composables.about

import androidx.compose.material3.LocalTextStyle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.ui.composables.systembars.JchuSystemBarsStyle
import com.jeluchu.jchucomponents.ui.resources.Res
import com.jeluchu.jchucomponents.ui.resources.ic_deco_arrow_left
import com.jeluchu.jchucomponents.ui.resources.jchu_about_back
import com.jeluchu.jchucomponents.ui.resources.jchu_about_title
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * Colors of [JchuAboutScreen]. Those left unspecified come from the app's `MaterialTheme`.
 *
 * @param accent Header, section titles and borders, links and social buttons.
 * @param content Title of the top bar and body texts.
 */
@Immutable
data class JchuAboutColors(
    val accent: Color = Color.Unspecified,
    val container: Color = Color.Unspecified,
    val topBarContainer: Color = Color.Unspecified,
    val content: Color = Color.Unspecified
)

internal val LocalAboutColors = staticCompositionLocalOf { JchuAboutColors() }
internal val LocalAboutTypography = staticCompositionLocalOf { JchuAboutTypography() }

/**
 * Colors and fonts for the about components in a screen of the app, with its own top bar and scrolling:
 *
 * ```
 * JchuAboutTheme {
 *     JchuAboutHeader(logo = logo, version = "v1.0")
 * }
 * ```
 *
 * [JchuAboutScreen] already includes it.
 */
@Composable
fun JchuAboutTheme(
    colors: JchuAboutColors = JchuAboutColors(),
    typography: JchuAboutTypography = JchuAboutTypography(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalAboutColors provides colors.resolved(),
        LocalAboutTypography provides typography,
        content = content,
    )
}

@Composable
private fun JchuAboutColors.resolved() =
    JchuAboutColors(
        accent = accent.takeOrElse { MaterialTheme.colorScheme.primary },
        container = container.takeOrElse { MaterialTheme.colorScheme.background },
        topBarContainer = topBarContainer.takeOrElse { container }.takeOrElse { MaterialTheme.colorScheme.background },
        content = content.takeOrElse { MaterialTheme.colorScheme.onBackground },
    )

/**
 * "About the app" screen. Put a [JchuAboutHeader] first and then as many [JchuAboutSection] as the app needs;
 * any other composable fits too.
 *
 * ```
 * JchuAboutScreen(onBack = onBack) {
 *     JchuAboutHeader(logo = logo, version = "v1.0")
 *     JchuAboutSection(title = "Contact") {
 *         JchuAboutLinkRow(title = "Send an email", onClick = ::sendEmail)
 *     }
 * }
 * ```
 *
 * @param title Title of the top bar; "About the app" in the device language by default.
 * @param typography Fonts of the screen and of every component inside it.
 * @param backIcon Icon of the back button.
 * @param topBarActions Extra buttons at the end of the top bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JchuAboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.jchu_about_title),
    colors: JchuAboutColors = JchuAboutColors(),
    typography: JchuAboutTypography = JchuAboutTypography(),
    backIcon: ImageVector = vectorResource(Res.drawable.ic_deco_arrow_left),
    topBarActions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val resolved = colors.resolved()
    JchuSystemBarsStyle(darkBackground = resolved.topBarContainer.luminance() < 0.5f)

    CompositionLocalProvider(LocalAboutColors provides resolved, LocalAboutTypography provides typography) {
        Scaffold(
            modifier = modifier,
            containerColor = resolved.container,
            contentColor = resolved.content,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = { Text(title, style = LocalTextStyle.current.merge(typography.topBarTitle)) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = backIcon,
                                contentDescription = stringResource(Res.string.jchu_about_back),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    },
                    actions = topBarActions,
                    windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    colors =
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = resolved.topBarContainer,
                            navigationIconContentColor = resolved.content,
                            titleContentColor = resolved.content,
                            actionIconContentColor = resolved.content
                        )
                )
            }
        ) { padding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(padding)
                        // Keeps the cards readable in landscape and on tablets.
                        .wrapContentWidth()
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

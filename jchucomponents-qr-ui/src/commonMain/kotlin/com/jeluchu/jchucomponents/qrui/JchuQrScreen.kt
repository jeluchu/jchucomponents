@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package com.jeluchu.jchucomponents.qrui

import androidx.compose.material3.LocalTextStyle
import com.jeluchu.jchucomponents.ui.composables.systembars.JchuSystemBarsStyle
import androidx.compose.ui.graphics.luminance
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeature
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.qrui.resources.Res
import com.jeluchu.jchucomponents.qrui.resources.jchu_qr_back
import com.jeluchu.jchucomponents.qrui.resources.jchu_qr_copied
import com.jeluchu.jchucomponents.qrui.resources.jchu_qr_copy
import com.jeluchu.jchucomponents.qrui.resources.jchu_qr_error
import com.jeluchu.jchucomponents.qrui.resources.jchu_qr_share
import com.jeluchu.jchucomponents.qrui.resources.jchu_qr_title
import com.jeluchu.jchucomponents.ui.graphics.captureable
import com.jeluchu.jchucomponents.ui.graphics.rememberJchuCaptureState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/**
 * Full screen with the QR code of [content] and buttons to share it as an image and to copy the content.
 *
 * @param message Text under the code, such as what happens when it is scanned.
 * @param showContent Shows [content] under the code; turn it off for tokens the user should not read.
 * Copy is hidden too then, unless [features] says otherwise.
 * @param features Which buttons show, and which are premium.
 * @param onLockedClick A premium function was pressed; navigate to the app's subscription screen from here.
 * @param style Shape of the modules.
 * @param logo Drawn in the middle of the code.
 * @param colors Colors of the screen, the code and the buttons.
 * @param typography Fonts of the texts.
 * @param topBarActions Extra buttons at the end of the top bar.
 * @param actions Extra buttons next to share and copy.
 * @param footer Extra content below the buttons.
 */
@Composable
fun JchuQrScreen(
    content: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    showContent: Boolean = true,
    features: JchuQrFeatures =
        JchuQrFeatures(copy = if (showContent) JchuFeatureState.Enabled else JchuFeatureState.Hidden),
    onLockedClick: (JchuQrFeature) -> Unit = {},
    style: JchuQrStyle = JchuQrStyle.Rounded,
    logo: Painter? = null,
    colors: JchuQrColors = JchuQrColors(),
    typography: JchuQrTypography = JchuQrTypography(),
    icons: JchuQrIcons = JchuQrDefaults.icons(),
    topBarActions: @Composable RowScope.() -> Unit = {},
    actions: @Composable () -> Unit = {},
    footer: @Composable ColumnScope.() -> Unit = {},
) {
    val platform = rememberQrActions()
    val capture = rememberJchuCaptureState()
    val scope = rememberCoroutineScope()
    val isValid = remember(content) { qrMatrixOf(content) != null }
    var copied by remember(content) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(COPIED_MILLIS)
            copied = false
        }
    }

    val code: @Composable (Modifier) -> Unit = { codeModifier ->
        JchuQrCode(
            content = content,
            color = colors.code,
            background = colors.codeBackground,
            style = style,
            logo = logo,
            modifier = codeModifier
                .clip(RoundedCornerShape(28.dp))
                // The capture goes inside the rounded clip so the shared image stays square.
                .captureable(capture)
                .background(colors.codeBackground)
                .padding(12.dp),
        )
    }
    val details: @Composable ColumnScope.() -> Unit = {
        message?.let {
            Text(text = it, style = MaterialTheme.typography.titleMedium.merge(typography.message), textAlign = TextAlign.Center)
        }
        if (showContent) {
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium.merge(typography.content),
                color = colors.secondaryContent.takeOrElse { MaterialTheme.colorScheme.onSurfaceVariant },
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
            val shareLabel = stringResource(Res.string.jchu_qr_share)
            JchuFeature(
                state = features.share,
                lockIcon = icons.lock,
                label = shareLabel,
                onLockedClick = { onLockedClick(JchuQrFeature.Share) },
                lockContainerColor = colors.lockContainer,
                lockContentColor = colors.lockContent,
            ) {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.shareContainer,
                        contentColor = colors.shareContent,
                    ),
                    onClick = { scope.launch { capture.captureToPngBytes()?.let { platform.share(it, content) } } },
                ) {
                    Icon(icons.share, contentDescription = null, modifier = Modifier.padding(end = 8.dp).size(18.dp))
                    Text(shareLabel, style = LocalTextStyle.current.merge(typography.button))
                }
            }
            val copyLabel = stringResource(if (copied) Res.string.jchu_qr_copied else Res.string.jchu_qr_copy)
            JchuFeature(
                state = features.copy,
                lockIcon = icons.lock,
                label = copyLabel,
                onLockedClick = { onLockedClick(JchuQrFeature.Copy) },
                lockContainerColor = colors.lockContainer,
                lockContentColor = colors.lockContent,
            ) {
                FilledTonalButton(
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.copyContainer,
                        contentColor = colors.copyContent,
                    ),
                    onClick = {
                        scope.launch {
                            platform.copy(content)
                            copied = true
                        }
                    },
                ) {
                    Icon(icons.copy, contentDescription = null, modifier = Modifier.padding(end = 8.dp).size(18.dp))
                    Text(copyLabel, style = LocalTextStyle.current.merge(typography.button))
                }
            }
            actions()
        }
        footer()
    }

    JchuSystemBarsStyle(darkBackground = colors.topBarContainer.takeOrElse { colors.container }.takeOrElse { MaterialTheme.colorScheme.background }.luminance() < 0.5f)

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = colors.container.takeOrElse { MaterialTheme.colorScheme.background },
        contentColor = colors.content.takeOrElse { MaterialTheme.colorScheme.onBackground },
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(icons.back, contentDescription = stringResource(Res.string.jchu_qr_back))
                    }
                },
                title = {
                    Text(
                        text = title ?: stringResource(Res.string.jchu_qr_title),
                        style = LocalTextStyle.current.merge(typography.title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = topBarActions,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.topBarContainer.takeOrElse { colors.container },
                    navigationIconContentColor = colors.content,
                    titleContentColor = colors.content,
                    actionIconContentColor = colors.content,
                ),
            )
        },
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            if (!isValid) {
                Text(
                    text = stringResource(Res.string.jchu_qr_error),
                    style = LocalTextStyle.current.merge(typography.error),
                    textAlign = TextAlign.Center,
                )
            } else if (maxWidth > maxHeight) {
                // Landscape: the code takes the height and everything else sits beside it.
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    code(Modifier.fillMaxHeight().aspectRatio(1f))
                    Column(
                        modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        content = details,
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    code(Modifier.widthIn(max = 360.dp).fillMaxWidth())
                    details()
                }
            }
        }
    }
}

private const val COPIED_MILLIS = 2000L

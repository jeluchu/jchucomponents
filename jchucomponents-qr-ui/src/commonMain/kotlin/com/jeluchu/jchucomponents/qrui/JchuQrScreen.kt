@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.jeluchu.jchucomponents.qrui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
 * The code is always black on white so it can be read with dark themes too.
 *
 * @param message Text under the code, such as what happens when it is scanned.
 * @param showContent Shows [content] under the code; turn it off for tokens the user should not read.
 * Copy is hidden too then, unless [showCopy] says otherwise.
 */
@Composable
fun JchuQrScreen(
    content: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    showContent: Boolean = true,
    showShare: Boolean = true,
    showCopy: Boolean = showContent,
    icons: JchuQrIcons = JchuQrDefaults.icons(),
) {
    val actions = rememberQrActions()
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

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(icons.back, contentDescription = stringResource(Res.string.jchu_qr_back))
                    }
                },
                title = {
                    Text(
                        text = title ?: stringResource(Res.string.jchu_qr_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!isValid) {
                Text(text = stringResource(Res.string.jchu_qr_error), textAlign = TextAlign.Center)
                return@Column
            }
            JchuQrCode(
                content = content,
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    // The capture goes inside the rounded clip so the shared image stays square.
                    .captureable(capture)
                    .background(Color.White)
                    .padding(8.dp),
            )
            message?.let {
                Text(text = it, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            }
            if (showContent) {
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (showShare) {
                    Button(onClick = {
                        scope.launch { capture.captureToPngBytes()?.let { actions.share(it, content) } }
                    }) {
                        Icon(icons.share, contentDescription = null, modifier = Modifier.padding(end = 8.dp).size(18.dp))
                        Text(stringResource(Res.string.jchu_qr_share))
                    }
                }
                if (showCopy) {
                    FilledTonalButton(onClick = {
                        scope.launch {
                            actions.copy(content)
                            copied = true
                        }
                    }) {
                        Icon(icons.copy, contentDescription = null, modifier = Modifier.padding(end = 8.dp).size(18.dp))
                        Text(stringResource(if (copied) Res.string.jchu_qr_copied else Res.string.jchu_qr_copy))
                    }
                }
            }
        }
    }
}

private const val COPIED_MILLIS = 2000L

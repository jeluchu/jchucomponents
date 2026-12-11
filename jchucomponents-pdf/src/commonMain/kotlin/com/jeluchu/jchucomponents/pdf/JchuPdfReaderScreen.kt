package com.jeluchu.jchucomponents.pdf

import androidx.compose.material3.LocalTextStyle
import com.jeluchu.jchucomponents.ui.composables.systembars.JchuSystemBarsStyle
import androidx.compose.ui.graphics.luminance
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeature
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.navigation3.BackStackBack
import com.jeluchu.jchucomponents.navigation3.Screen
import com.jeluchu.jchucomponents.pdf.resources.Res
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_back
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_error
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_error_unknown
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_next_page
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_page_description
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_page_indicator
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_previous_page
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_retry
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_rotate_left
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_rotate_right
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_share
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_share_dismiss
import com.jeluchu.jchucomponents.pdf.resources.jchu_pdf_share_error
import com.jeluchu.jchucomponents.ui.composables.structures.JchuRemoteScreenContent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/** Opens and displays a remote PDF in the shared Compose reader. */
@Screen(graph = "PdfReaderKmp", route = "Reader")
@Composable
fun JchuPdfReaderScreen(
    url: String,
    @BackStackBack onBack: () -> Unit,
) {
    val cacheDirectory = rememberPdfCacheDirectory()
    val client = remember { createPdfHttpClient() }
    var document by remember(url) { mutableStateOf<PdfDocumentHandle?>(null) }
    var error by remember(url) { mutableStateOf<String?>(null) }
    var isLoading by remember(url) { mutableStateOf(true) }
    var retryToken by remember(url) { mutableIntStateOf(0) }
    var showShareError by remember { mutableStateOf(false) }
    val sharePdf = rememberPdfShareAction(
        chooserLabel = stringResource(Res.string.jchu_pdf_share),
        onShareError = { showShareError = true },
    )

    LaunchedEffect(url, retryToken, cacheDirectory, client) {
        document = null
        error = null
        isLoading = true
        try {
            document = downloadPdfDocument(client, url, cacheDirectory)
        } catch (cause: CancellationException) {
            throw cause
        } catch (cause: Exception) {
            error = cause.message?.takeIf(String::isNotBlank)
        } finally {
            isLoading = false
        }
    }

    DisposableEffect(document) {
        val openedDocument = document
        onDispose { openedDocument?.close() }
    }

    DisposableEffect(client) {
        onDispose { client.close() }
    }

    JchuRemoteScreenContent(
        data = document,
        isLoading = isLoading,
        error = error,
        onLoading = { JchuPdfLoadingContent() },
        onSuccess = { loadedDocument ->
            JchuPdfDocumentContent(
                document = loadedDocument,
                onBack = onBack,
                onShare = { sharePdf(loadedDocument) },
            )
        },
        onFailure = { message ->
            JchuPdfErrorContent(
                message = message ?: stringResource(Res.string.jchu_pdf_error_unknown),
                onRetry = { retryToken += 1 },
            )
        },
    )

    if (showShareError) {
        AlertDialog(
            onDismissRequest = { showShareError = false },
            title = {
                Text(
                    text = stringResource(Res.string.jchu_pdf_share_error),
                    style = LocalTextStyle.current.merge(LocalJchuPdfReaderOptions.current.typography.dialogTitle),
                )
            },
            confirmButton = {
                TextButton(onClick = { showShareError = false }) {
                    Text(
                        text = stringResource(Res.string.jchu_pdf_share_dismiss),
                        style = LocalTextStyle.current.merge(LocalJchuPdfReaderOptions.current.typography.dialogButton),
                    )
                }
            },
        )
    }
}

@Composable
private fun JchuPdfDocumentContent(
    document: PdfDocumentHandle,
    onBack: () -> Unit,
    onShare: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { document.pageCount })
    val rotations = remember(document) { mutableStateMapOf<Int, Int>() }
    val currentPage = pagerState.currentPage
    val icons = LocalJchuPdfReaderIcons.current ?: JchuPdfReaderDefaults.icons()
    val options = LocalJchuPdfReaderOptions.current
    val colors = options.colors
    val locked: @Composable (JchuFeatureState, JchuPdfFeature, String, Modifier, @Composable () -> Unit) -> Unit =
        { state, feature, label, modifier, button ->
            JchuFeature(
                state = state,
                lockIcon = icons.lock,
                label = label,
                onLockedClick = { options.onLockedClick(feature) },
                modifier = modifier,
                lockContainerColor = colors.lockContainer,
                lockContentColor = colors.lockContent,
                content = button,
            )
        }

    JchuSystemBarsStyle(darkBackground = colors.background.luminance() < 0.5f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalJchuPdfReaderOptions.current.colors.background),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 2,
        ) { pageIndex ->
            PdfPageContent(
                document = document,
                pageIndex = pageIndex,
                rotationDegrees = rotations[pageIndex] ?: 0,
                contentDescription = stringResource(
                    Res.string.jchu_pdf_page_description,
                    pageIndex + 1,
                ),
                modifier = Modifier.fillMaxSize(),
                background = colors.background,
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            PdfControlButton(
                modifier = Modifier.align(Alignment.CenterStart),
                icon = icons.back,
                contentDescription = stringResource(Res.string.jchu_pdf_back),
                onClick = onBack,
            )
            if (document.supportsInlineReading && options.showPageIndicator) {
                Text(
                    text = stringResource(
                        Res.string.jchu_pdf_page_indicator,
                        currentPage + 1,
                        document.pageCount,
                    ),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(PdfControlShape)
                        .background(colors.controlContainer)
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    color = colors.content,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).merge(options.typography.pageIndicator),
                    textAlign = TextAlign.Center,
                )
            }
            val shareLabel = stringResource(Res.string.jchu_pdf_share)
            locked(options.share, JchuPdfFeature.Share, shareLabel, Modifier.align(Alignment.CenterEnd)) {
                PdfControlButton(icon = icons.share, contentDescription = shareLabel, onClick = onShare)
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            if (currentPage > 0) {
                val label = stringResource(Res.string.jchu_pdf_previous_page)
                locked(options.pageButtons, JchuPdfFeature.PageButtons, label, Modifier.align(Alignment.CenterStart)) {
                    PdfControlButton(
                        icon = icons.previousPage,
                        contentDescription = label,
                        onClick = { scope.launch { pagerState.animateScrollToPage(currentPage - 1) } },
                    )
                }
            }
            if (document.supportsInlineReading) {
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val rotateLeftLabel = stringResource(Res.string.jchu_pdf_rotate_left)
                    locked(options.rotate, JchuPdfFeature.Rotate, rotateLeftLabel, Modifier) {
                        PdfControlButton(
                            icon = icons.rotateLeft,
                            contentDescription = rotateLeftLabel,
                            onClick = { rotations[currentPage] = (rotations[currentPage] ?: 0) - 90 },
                        )
                    }
                    val rotateRightLabel = stringResource(Res.string.jchu_pdf_rotate_right)
                    locked(options.rotate, JchuPdfFeature.Rotate, rotateRightLabel, Modifier) {
                        PdfControlButton(
                            icon = icons.rotateRight,
                            contentDescription = rotateRightLabel,
                            onClick = { rotations[currentPage] = (rotations[currentPage] ?: 0) + 90 },
                        )
                    }
                }
            }
            if (currentPage < document.pageCount - 1) {
                val label = stringResource(Res.string.jchu_pdf_next_page)
                locked(options.pageButtons, JchuPdfFeature.PageButtons, label, Modifier.align(Alignment.CenterEnd)) {
                    PdfControlButton(
                        icon = icons.nextPage,
                        contentDescription = label,
                        onClick = { scope.launch { pagerState.animateScrollToPage(currentPage + 1) } },
                    )
                }
            }
        }
    }
}

/** The Material 3 Expressive morphing loader, white over the dark viewer. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun JchuPdfLoadingIndicator(modifier: Modifier = Modifier) {
    LoadingIndicator(modifier = modifier, color = LocalJchuPdfReaderOptions.current.colors.content)
}

private val PdfControlShape = RoundedCornerShape(18.dp)

@Composable
private fun PdfControlButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(PdfControlShape)
            .background(LocalJchuPdfReaderOptions.current.colors.controlContainer)
            .clickable(role = Role.Button, onClickLabel = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = LocalJchuPdfReaderOptions.current.colors.content,
        )
    }
}

@Composable
private fun JchuPdfLoadingContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalJchuPdfReaderOptions.current.colors.background),
        contentAlignment = Alignment.Center,
    ) {
        JchuPdfLoadingIndicator()
    }
}

@Composable
private fun JchuPdfErrorContent(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.jchu_pdf_error, message),
            color = MaterialTheme.colorScheme.onBackground,
            style = LocalTextStyle.current.merge(LocalJchuPdfReaderOptions.current.typography.errorMessage),
            textAlign = TextAlign.Center,
        )
        Button(
            modifier = Modifier.padding(top = 16.dp),
            onClick = onRetry,
        ) {
            Text(
                text = stringResource(Res.string.jchu_pdf_retry),
                style = LocalTextStyle.current.merge(LocalJchuPdfReaderOptions.current.typography.retry),
            )
        }
    }
}

package com.jeluchu.jchucomponents.ui.composables.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Body for a modal sheet: an optional fixed [header], a scrolling [content] that fades out under a gradient at both
 * ends and an optional fixed [footer] (buttons, totals...) that never scrolls away.
 *
 * @param containerColor color of the sheet, the one the gradients fade into.
 * @param fillHeight whether the content takes all the height left, so the footer stays at the bottom.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JchuSheetLayout(
    modifier: Modifier = Modifier,
    containerColor: Color = BottomSheetDefaults.ContainerColor,
    gradientHeight: Dp = 24.dp,
    fillHeight: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    footerPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    header: (@Composable ColumnScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    val direction = LocalLayoutDirection.current
    Column(modifier = modifier) {
        header?.invoke(this)
        Box(Modifier.weight(1f, fill = fillHeight)) {
            LazyColumn(
                contentPadding =
                    PaddingValues(
                        start = contentPadding.calculateStartPadding(direction),
                        end = contentPadding.calculateEndPadding(direction),
                        top = contentPadding.calculateTopPadding() + gradientHeight,
                        bottom = contentPadding.calculateBottomPadding() + gradientHeight
                    ),
                verticalArrangement = verticalArrangement,
                content = content
            )
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(gradientHeight)
                    .background(Brush.verticalGradient(listOf(containerColor, Color.Transparent)))
            )
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(gradientHeight)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, containerColor)))
            )
        }
        if (footer != null) {
            Column(modifier = Modifier.fillMaxWidth().padding(footerPadding), content = footer)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun JchuSheetLayoutPreview() {
    JchuSheetLayout(
        containerColor = Color.White,
        contentPadding = PaddingValues(horizontal = 24.dp),
        header = { Text("Header", Modifier.padding(24.dp)) },
        footer = { Text("Footer") }
    ) {
        items(5) { Text("Row ${it + 1}", Modifier.padding(vertical = 12.dp)) }
    }
}

package com.jeluchu.jchucomponents.ui.composables.skeleton

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A block that stands for something that is loading. Its size comes from [modifier]. */
@Composable
fun JchuSkeletonBox(modifier: Modifier = Modifier, shape: Shape = LocalJchuSkeletonTheme.current.shape) =
    Spacer(modifier.jchuSkeleton(shape = shape))

/** A round block, for avatars and icons. */
@Composable
fun JchuSkeletonCircle(modifier: Modifier = Modifier, size: Dp = 48.dp) =
    JchuSkeletonBox(modifier = modifier.size(size), shape = CircleShape)

/**
 * The bars of a text of [lines] lines. It takes the height that a text in [style] would, so nothing moves when the
 * text arrives.
 *
 * @param lastLineFraction Width of the last line, or of the only one, out of the available.
 */
@Composable
fun JchuSkeletonText(
    modifier: Modifier = Modifier,
    lines: Int = 1,
    style: TextStyle = LocalTextStyle.current,
    lastLineFraction: Float = 0.6f,
    shape: Shape = LocalJchuSkeletonTheme.current.shape
) {
    val fontSize = style.fontSize.orSp(DEFAULT_FONT_SIZE)
    val lineHeight = style.lineHeight.orSp(fontSize * DEFAULT_LINE_HEIGHT)
    val (line, bar) = with(LocalDensity.current) { lineHeight.sp.toDp() to (fontSize * BAR_HEIGHT).sp.toDp() }
    Column(modifier.fillMaxWidth()) {
        repeat(lines) { index ->
            Box(modifier = Modifier.fillMaxWidth().height(line), contentAlignment = Alignment.CenterStart) {
                JchuSkeletonBox(
                    modifier = Modifier.fillMaxWidth(if (index == lines - 1) lastLineFraction else 1f).height(bar),
                    shape = shape
                )
            }
        }
    }
}

/** A row of a list: something at the start, such as an avatar or a cover, and some texts. */
@Composable
fun JchuSkeletonListItem(
    modifier: Modifier = Modifier,
    lines: Int = 2,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    leading: (@Composable () -> Unit)? = { JchuSkeletonCircle() }
) = Row(
    modifier = modifier.fillMaxWidth().padding(contentPadding),
    horizontalArrangement = Arrangement.spacedBy(16.dp),
    verticalAlignment = Alignment.CenterVertically
) {
    leading?.invoke()
    Column(Modifier.weight(1f)) {
        JchuSkeletonText(style = MaterialTheme.typography.bodyLarge, lastLineFraction = 0.5f)
        if (lines > 1) JchuSkeletonText(lines = lines - 1, style = MaterialTheme.typography.bodyMedium, lastLineFraction = 0.8f)
    }
}

/** A card with an image, of proportions [aspectRatio], over some texts. A poster is 2f / 3f and a video, 16f / 9f. */
@Composable
fun JchuSkeletonCard(
    modifier: Modifier = Modifier,
    aspectRatio: Float = 16f / 9f,
    lines: Int = 2,
    imageShape: Shape = MaterialTheme.shapes.medium
) = Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
    JchuSkeletonBox(modifier = Modifier.fillMaxWidth().aspectRatio(aspectRatio), shape = imageShape)
    if (lines > 0) JchuSkeletonText(lines = lines, style = MaterialTheme.typography.bodyMedium)
}

/** A titled row of cards that goes on past the edge of the screen. */
@Composable
fun JchuSkeletonRail(
    modifier: Modifier = Modifier,
    count: Int = 8,
    itemWidth: Dp = 120.dp,
    spacing: Dp = 12.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    item: @Composable () -> Unit = { JchuSkeletonCard(aspectRatio = 2f / 3f, lines = 1) }
) = Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
    JchuSkeletonText(
        modifier = Modifier.padding(contentPadding),
        style = MaterialTheme.typography.titleMedium,
        lastLineFraction = 0.4f
    )
    LazyRow(
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        userScrollEnabled = false
    ) {
        items(count) { Box(Modifier.width(itemWidth)) { item() } }
    }
}

private fun TextUnit.orSp(default: Float): Float = if (isSp) value else default

private const val DEFAULT_FONT_SIZE = 16f
private const val DEFAULT_LINE_HEIGHT = 1.4f

/** What the letters fill of the size of the font. */
private const val BAR_HEIGHT = 0.75f

@Preview(showBackground = true)
@Composable
private fun JchuSkeletonsPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        repeat(2) { JchuSkeletonListItem() }
        JchuSkeletonCard(Modifier.padding(horizontal = 16.dp))
        JchuSkeletonRail()
    }
}

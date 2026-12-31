package com.jeluchu.jchucomponents.ui.composables.images

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import coil3.Image
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.compose.AsyncImage
import coil3.memory.MemoryCache
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.toBitmap
import kotlinx.coroutines.runBlocking
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageTypeSpecifier
import javax.imageio.metadata.IIOMetadataNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AnimatedImagesTest {
    private val loader =
        ImageLoader
            .Builder(PlatformContext.INSTANCE)
            .components { addAnimatedImages() }
            .memoryCache { MemoryCache.Builder().maxSizeBytes(10_000_000).build() }
            .build()

    @Test
    fun playsEveryFrameAndStartsAgain() {
        val image = load(gif(100, Color.RED, Color.GREEN, Color.BLUE))
        val seen = mutableListOf<Int>()
        val end = System.currentTimeMillis() + 900
        while (System.currentTimeMillis() < end) {
            val color = image.toBitmap().getColor(5, 5)
            if (seen.lastOrNull() != color) seen += color
            Thread.sleep(10)
        }
        val order = listOf(Color.RED, Color.GREEN, Color.BLUE).map { it.rgb }
        assertTrue(seen.size >= 5, "$seen")
        seen.zipWithNext().forEach { (a, b) -> assertEquals((order.indexOf(a) + 1) % 3, order.indexOf(b)) }
    }

    @Test
    fun composeDrawsItAgainByItself() =
        runComposeUiTest {
            val bytes = gif(100, Color.RED, Color.BLUE)
            setContent { AsyncImage(bytes, null, loader, Modifier.testTag("gif").size(20.dp)) }
            val seen = mutableSetOf<androidx.compose.ui.graphics.Color>()
            waitUntil(timeoutMillis = 5_000) {
                seen += onNodeWithTag("gif").captureToImage().toPixelMap()[10, 10]
                seen.containsAll(listOf(androidx.compose.ui.graphics.Color.Red, androidx.compose.ui.graphics.Color.Blue))
            }
        }

    @Test
    fun leavesTheStillOnesToCoil() {
        assertEquals(Color.GREEN.rgb, load(gif(100, Color.GREEN)).toBitmap().getColor(5, 5))
        assertEquals(Color.GREEN.rgb, load(png(Color.GREEN)).toBitmap().getColor(5, 5))
    }

    @Test
    fun aHiddenImageNeverComesWholeFromTheCache() =
        runBlocking {
            val bytes = png(Color.GREEN, side = 200)
            val whole = ImageRequest.Builder(PlatformContext.INSTANCE).data(bytes).memoryCacheKey("photo")
            assertEquals(200, (loader.execute(whole.build()) as SuccessResult).image.width)
            val hidden = ImageRequest.Builder(PlatformContext.INSTANCE).data(bytes).memoryCacheKey("photo").pixelated()
            assertEquals(PIXELS, (loader.execute(hidden.build()) as SuccessResult).image.width)
        }

    private fun load(bytes: ByteArray): Image =
        runBlocking { loader.execute(ImageRequest.Builder(PlatformContext.INSTANCE).data(bytes).build()) as SuccessResult }.image

    private fun picture(color: Color, side: Int) =
        BufferedImage(side, side, BufferedImage.TYPE_INT_RGB).apply {
            createGraphics().run {
                this.color = color
                fillRect(0, 0, side, side)
                dispose()
            }
        }

    private fun png(color: Color, side: Int = 20) =
        ByteArrayOutputStream().also { ImageIO.write(picture(color, side), "png", it) }.toByteArray()

    private fun gif(frameMillis: Int, vararg colors: Color): ByteArray {
        val output = ByteArrayOutputStream()
        val writer = ImageIO.getImageWritersByFormatName("gif").next()
        ImageIO.createImageOutputStream(output).use { stream ->
            writer.output = stream
            writer.prepareWriteSequence(null)
            colors.forEach { color ->
                val picture = picture(color, 20)
                val metadata = writer.getDefaultImageMetadata(ImageTypeSpecifier(picture), null)
                val root = metadata.getAsTree(metadata.nativeMetadataFormatName) as IIOMetadataNode
                val control = root.getElementsByTagName("GraphicControlExtension").item(0) as IIOMetadataNode
                control.setAttribute("delayTime", "${frameMillis / 10}")
                val loop = IIOMetadataNode("ApplicationExtension")
                loop.setAttribute("applicationID", "NETSCAPE")
                loop.setAttribute("authenticationCode", "2.0")
                loop.userObject = byteArrayOf(1, 0, 0)
                root.appendChild(IIOMetadataNode("ApplicationExtensions").apply { appendChild(loop) })
                metadata.setFromTree(metadata.nativeMetadataFormatName, root)
                writer.writeToSequence(IIOImage(picture, null, metadata), null)
            }
            writer.endWriteSequence()
        }
        return output.toByteArray()
    }
}

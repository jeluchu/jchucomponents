package com.jeluchu.jchucomponents.ui.composables.images

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import coil3.ComponentRegistry
import coil3.Image
import coil3.ImageLoader
import coil3.decode.DecodeResult
import coil3.decode.Decoder
import coil3.fetch.SourceFetchResult
import coil3.request.Options
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okio.BufferedSource
import okio.ByteString.Companion.encodeUtf8
import org.jetbrains.skia.AnimationDisposalMode
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Codec
import org.jetbrains.skia.Data
import org.jetbrains.skia.impl.use
import kotlin.time.TimeSource
import org.jetbrains.skia.Image as SkiaImage

actual fun ComponentRegistry.Builder.addAnimatedImages(): ComponentRegistry.Builder = add(AnimatedImageDecoder.Factory())

/** Decodes the images with several frames and leaves the rest to the next decoder. */
private class AnimatedImageDecoder(
    private val result: SourceFetchResult
) : Decoder {
    override suspend fun decode(): DecodeResult? {
        // Peeks, because the next decoder needs the source untouched when there is a single frame.
        val bytes = result.source.source().peek().readByteArray()
        val codec = Codec.makeFromData(Data.makeFromBytes(bytes))
        if (codec.frameCount <= 1) {
            codec.close()
            return null
        }
        return DecodeResult(image = AnimatedImage(codec), isSampled = false)
    }

    class Factory : Decoder.Factory {
        override fun create(result: SourceFetchResult, options: Options, imageLoader: ImageLoader): Decoder? =
            if (result.source.source().canBeAnimated()) AnimatedImageDecoder(result) else null
    }
}

/** Looks at the first bytes, as servers often send a generic type. */
private fun BufferedSource.canBeAnimated(): Boolean =
    rangeEquals(0, GIF) || (rangeEquals(0, RIFF) && rangeEquals(8, WEBP))

/**
 * Coil has no clock for the animations outside Android, so this one draws the frame of the moment and asks to be drawn
 * again when the next is due. When nobody draws it, as when it leaves the screen, it stops by itself.
 */
private class AnimatedImage(
    private val codec: Codec
) : Image {
    private val frames = codec.framesInfo
    private val ends =
        frames.runningFold(0L) { end, frame -> end + if (frame.duration < MIN_FRAME_MILLIS) DEFAULT_FRAME_MILLIS else frame.duration }.drop(1)

    /** How many times it plays, or null when it never ends. */
    private val plays = codec.repetitionCount.takeIf { it >= 0 }?.plus(1)
    private val bitmap = Bitmap().apply { allocPixels(codec.imageInfo) }
    private var decoded = -1
    private val start = TimeSource.Monotonic.markNow()
    private val scope = CoroutineScope(Dispatchers.Default)
    private var nextFrame: Job? = null
    private var redraws by mutableIntStateOf(0)

    override val width: Int = codec.width
    override val height: Int = codec.height
    override val size: Long = 4L * width * height
    override val shareable: Boolean = false

    override fun draw(canvas: Canvas) {
        // Reading it here is what makes Compose draw again when it changes.
        redraws
        val elapsed = start.elapsedNow().inWholeMilliseconds
        val hasEnded = plays != null && elapsed >= ends.last() * plays
        val moment = elapsed % ends.last()
        val frame = if (hasEnded) frames.lastIndex else ends.indexOfFirst { moment < it }
        decode(frame)
        SkiaImage.makeFromBitmap(bitmap).use { canvas.drawImage(it, 0f, 0f) }
        if (!hasEnded && nextFrame?.isActive != true) {
            nextFrame =
                scope.launch {
                    delay(ends[frame] - moment)
                    nextFrame = null
                    redraws++
                }
        }
    }

    /** Most frames only hold what changes from an earlier one, so the last decoded saves starting over when it serves. */
    private fun decode(frame: Int) {
        if (frame == decoded) return
        val canContinue =
            decoded in frames[frame].requiredFrame.coerceAtLeast(0)..<frame &&
                frames[decoded].disposalMethod != AnimationDisposalMode.RESTORE_PREVIOUS
        if (canContinue) codec.readPixels(bitmap, frame, decoded) else codec.readPixels(bitmap, frame)
        bitmap.notifyPixelsChanged()
        decoded = frame
    }
}

private val GIF = "GIF8".encodeUtf8()
private val RIFF = "RIFF".encodeUtf8()
private val WEBP = "WEBP".encodeUtf8()

/** Browsers also slow down the images that ask for less. */
private const val MIN_FRAME_MILLIS = 20
private const val DEFAULT_FRAME_MILLIS = 100

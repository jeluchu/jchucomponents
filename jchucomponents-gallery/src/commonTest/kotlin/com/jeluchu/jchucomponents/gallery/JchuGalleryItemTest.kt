package com.jeluchu.jchucomponents.gallery

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JchuGalleryItemTest {
    @Test
    fun readsTheExtensionIgnoringQueryAndFragment() {
        assertEquals("jpg", mediaExtensionOf("https://host/a/photo.JPG?width=10.5#top"))
        assertNull(mediaExtensionOf("https://host.com/image"))
        assertNull(mediaExtensionOf("https://host/page.php"))
    }

    @Test
    fun guessesVideosFromTheExtension() {
        assertEquals(JchuGalleryItemType.Video, JchuGalleryItem("https://host/clip.mp4?x=1").type)
        assertEquals(JchuGalleryItemType.Image, JchuGalleryItem("https://host/animation.gif").type)
        assertEquals(JchuGalleryItemType.Image, JchuGalleryItem("https://host/image").type)
    }
}

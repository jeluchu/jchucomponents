package com.jeluchu.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutColors
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutContact
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutCopyright
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutFact
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutFooter
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutHeader
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutLegal
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutLinkRow
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutNames
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutScreen
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSection
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSocialRow
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSocials
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSource
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSources
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSponsors
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutText
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutTheme
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutTranslators
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutTypography
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeature
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState
import com.jeluchu.jchucomponents.ui.graphics.captureable
import com.jeluchu.jchucomponents.ui.graphics.rememberJchuCaptureState
import kotlinx.coroutines.launch

/** The about blocks take their colors from [JchuAboutTheme], here the palette of the catalog. */
@Composable
private fun AboutBox(content: @Composable () -> Unit) {
    val p = LocalPalette.current
    JchuAboutTheme(colors = JchuAboutColors(accent = p.accent)) {
        Column(Modifier.widthIn(max = 320.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}

private val lockIcon: ImageVector by lazy {
    ImageVector.Builder("lock", 24.dp, 24.dp, 24f, 24f)
        .path(fill = SolidColor(Color.Black)) {
            moveTo(7f, 10f)
            lineTo(7f, 8f)
            curveTo(7f, 1.5f, 17f, 1.5f, 17f, 8f)
            lineTo(17f, 10f)
            lineTo(19f, 10f)
            lineTo(19f, 21f)
            lineTo(5f, 21f)
            lineTo(5f, 10f)
            close()
            moveTo(9f, 10f)
            lineTo(15f, 10f)
            lineTo(15f, 8f)
            curveTo(15f, 4.5f, 9f, 4.5f, 9f, 8f)
            close()
        }.build()
}

val aboutDemos: List<Demo> by lazy {
    listOf(
        Demo(
            "About", "JchuAboutScreen", "Compose", "About the app screen with its top bar; add the blocks you need.",
            """JchuAboutScreen(onBack = { backStack.back() }) {
    JchuAboutHeader(logo = logo, version = "v3.0.0")
    JchuAboutCopyright("Jéluchu")
}"""
        ) {
            Box(Modifier.widthIn(max = 320.dp).fillMaxWidth().height(360.dp).clip(RoundedCornerShape(16.dp))) {
                JchuAboutScreen(onBack = {}, colors = JchuAboutColors(accent = LocalPalette.current.accent)) {
                    JchuAboutHeader(logo = ColorPainter(LocalPalette.current.mint), version = "v3.0.0", mascot = null)
                    JchuAboutCopyright("Jéluchu")
                }
            }
        },
        Demo(
            "About", "JchuAboutHeader", "Compose", "Logo, version, author, build and description of the app.",
            """JchuAboutHeader(
    logo = painterResource(Res.drawable.logo),
    version = "v3.0.0",
    build = "Production build 42",
    description = "What the app does."
)"""
        ) {
            val p = LocalPalette.current
            AboutBox {
                JchuAboutHeader(logo = ColorPainter(p.mint), version = "v3.0.0", build = "Production build 42", description = "What the app does.")
            }
        },
        Demo(
            "About", "JchuAboutContact", "Compose", "Email row and social buttons; JchuAboutSocialRow shows the buttons alone.",
            """JchuAboutContact(
    socials = listOf(JchuAboutSocials.x { }, JchuAboutSocials.whatsapp { }),
    onEmail = { }
)

JchuAboutSocialRow(listOf(JchuAboutSocials.github { }))"""
        ) {
            AboutBox {
                JchuAboutContact(socials = listOf(JchuAboutSocials.x {}, JchuAboutSocials.whatsapp {}), onEmail = {})
                JchuAboutSocialRow(listOf(JchuAboutSocials.github {}, JchuAboutSocials.discord {}))
            }
        },
        Demo(
            "About", "JchuAboutSources", "Compose", "Where the data comes from; each one is a JchuAboutFact.",
            """JchuAboutSources(sources = listOf(JchuAboutSource("Images", "Lorem Picsum")))

JchuAboutFact(label = "Video", value = "MDN samples", onClick = { })"""
        ) {
            AboutBox {
                JchuAboutSources(sources = listOf(JchuAboutSource("Images", "Lorem Picsum")))
                JchuAboutFact(label = "Video", value = "MDN samples", onClick = {})
            }
        },
        Demo(
            "About", "JchuAboutSponsors", "Compose", "Names of sponsors and translators; JchuAboutNames lists them in a section of yours.",
            """JchuAboutSponsors(names = listOf("First sponsor"))
JchuAboutTranslators(names = listOf("Alex (English)"))

JchuAboutSection(title = "Testers") { JchuAboutNames(listOf("Sam")) }"""
        ) {
            AboutBox {
                JchuAboutSponsors(names = listOf("First sponsor"))
                JchuAboutTranslators(names = listOf("Alex (English)"))
                JchuAboutSection(title = "Testers") { JchuAboutNames(listOf("Sam")) }
            }
        },
        Demo(
            "About", "JchuAboutSection", "Compose", "Card with a title, an optional text and pressable rows.",
            """JchuAboutSection(title = "Help", description = "Ask us anything.") {
    JchuAboutLinkRow(title = "Frequent questions", onClick = { })
    JchuAboutText("We answer in two days.")
}

JchuAboutLegal(onPrivacy = { }, onTerms = { })"""
        ) {
            AboutBox {
                JchuAboutSection(title = "Help", description = "Ask us anything.") {
                    JchuAboutLinkRow(title = "Frequent questions", onClick = {})
                    JchuAboutText("We answer in two days.")
                }
                JchuAboutLegal(onPrivacy = {}, onTerms = {})
            }
        },
        Demo(
            "About", "JchuAboutTheme", "Compose", "Colors and fonts of the about blocks inside a screen of your own.",
            """JchuAboutTheme(
    colors = JchuAboutColors(accent = accent),
    typography = JchuAboutTypography(footer = TextStyle(fontFamily = FontFamily.Serif))
) {
    JchuAboutFooter("Made in Madrid")
    JchuAboutCopyright("Jéluchu")
}"""
        ) {
            val p = LocalPalette.current
            JchuAboutTheme(colors = JchuAboutColors(accent = p.accent), typography = JchuAboutTypography(footer = TextStyle(fontFamily = FontFamily.Serif))) {
                Column(Modifier.widthIn(max = 320.dp).fillMaxWidth()) {
                    JchuAboutFooter("Made in Madrid")
                    JchuAboutCopyright("Jéluchu")
                }
            }
        },
        Demo(
            "Features", "JchuFeature", "Compose", "Shows a function as enabled, locked for premium users or hidden.",
            """JchuFeature(
    state = JchuFeatureState.Locked,
    lockIcon = lockIcon,
    label = "Premium",
    onLockedClick = { openPaywall() }
) { Text("Download") }"""
        ) {
            val p = LocalPalette.current
            var taps by remember { mutableStateOf(0) }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                JchuFeature(state = JchuFeatureState.Locked, lockIcon = lockIcon, label = "Premium", onLockedClick = { taps++ }) {
                    Box(Modifier.clip(RoundedCornerShape(10.dp)).background(p.accent).padding(18.dp)) { Text("Download", color = p.onAccent) }
                }
                Text("Locked taps: $taps", color = p.accent)
            }
        },
        Demo(
            "Graphics", "captureable", "Compose", "Renders a composable as an image: PNG or JPEG bytes.",
            """val capture = rememberJchuCaptureState()
val scope = rememberCoroutineScope()

Card(Modifier.captureable(capture)) { Text("Share me") }
Button(onClick = { scope.launch { share(capture.captureToPngBytes()) } }) { }"""
        ) {
            val p = LocalPalette.current
            val capture = rememberJchuCaptureState()
            val scope = rememberCoroutineScope()
            var size by remember { mutableStateOf("Press Capture to render the card") }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier.captureable(capture).clip(RoundedCornerShape(12.dp)).background(p.mint).padding(24.dp)
                ) { Text("Share me", color = p.onAccent) }
                Box(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(p.accent).padding(2.dp)
                ) {
                    androidx.compose.material3.TextButton(onClick = { scope.launch { capture.capture().let { size = "Captured ${it.width} x ${it.height}" } } }) {
                        Text("Capture", color = p.onAccent)
                    }
                }
                Text(size, color = p.accent)
            }
        }
    )
}

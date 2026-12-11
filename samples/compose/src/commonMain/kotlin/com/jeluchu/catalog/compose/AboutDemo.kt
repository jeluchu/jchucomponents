package com.jeluchu.catalog.compose

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutTypography
import com.jeluchu.jchucomponents.web.JchuInAppBrowser
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutContact
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutHeader
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutLegal
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutScreen
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSocials
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSource
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSources
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSponsors
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutTranslators

private const val REPOSITORY = "https://github.com/Jeluchu/jchucomponents"

@Composable
internal fun AboutDemo(onOpen: () -> Unit) {
    Text("About screen", style = MaterialTheme.typography.titleLarge)
    Button(onClick = onOpen) { Text("Open the about screen") }
}

@Composable
internal fun AboutDemoScreen(onBack: () -> Unit) {
    JchuInAppBrowser {
        AboutDemoContent(onBack)
    }
}

@Composable
private fun AboutDemoContent(onBack: () -> Unit) {
    val uri = LocalUriHandler.current
    val open = { uri.openUri(REPOSITORY) }
    val serif = TextStyle(fontFamily = FontFamily.Serif)
    JchuAboutScreen(onBack = onBack, typography = JchuAboutTypography(sectionTitle = serif, headline = serif)) {
        JchuAboutHeader(
            logo = DemoLogo,
            version = "v3.0.0",
            build = "Production build 42",
            description = "Every screen and component of the library in one app.",
        )
        JchuAboutContact(
            onEmail = { uri.openUri("mailto:hello@example.com") },
            socials =
                listOf(
                    JchuAboutSocials.x(onClick = open),
                    JchuAboutSocials.discord(onClick = open),
                    JchuAboutSocials.bluesky(onClick = open),
                    JchuAboutSocials.telegram(onClick = open),
                    JchuAboutSocials.whatsapp { uri.openUri("https://wa.me/") },
                ),
        )
        JchuAboutSponsors(names = listOf("First sponsor", "Second sponsor"), description = "Thank you for your support.")
        JchuAboutTranslators(names = listOf("Alex (English)", "Sam (Français)"))
        JchuAboutSources(
            sources =
                listOf(
                    JchuAboutSource("Images", "Lorem Picsum", open),
                    JchuAboutSource("Video", "MDN samples"),
                ),
        )
        JchuAboutLegal(onPrivacy = open, onTerms = open, onLicenses = open)
    }
}

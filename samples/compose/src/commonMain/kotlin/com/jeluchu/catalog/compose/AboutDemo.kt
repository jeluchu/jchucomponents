package com.jeluchu.catalog.compose

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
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
    val uri = LocalUriHandler.current
    val open = { uri.openUri(REPOSITORY) }
    JchuAboutScreen(onBack = onBack) {
        JchuAboutHeader(
            logo = DemoLogo,
            version = "v3.0.0",
            build = "Production build 42",
            description = "Every screen and component of the library in one app.",
        )
        JchuAboutContact(
            onEmail = open,
            socials =
                listOf(
                    JchuAboutSocials.x(open),
                    JchuAboutSocials.discord(open),
                    JchuAboutSocials.bluesky(open),
                    JchuAboutSocials.telegram(open),
                    JchuAboutSocials.whatsapp(open),
                    JchuAboutSocials.github(open),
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

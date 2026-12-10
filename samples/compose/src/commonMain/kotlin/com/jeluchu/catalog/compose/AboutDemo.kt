package com.jeluchu.catalog.compose

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalUriHandler
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutFact
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutHeader
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutLinkRow
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutNames
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutScreen
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSection
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSocial
import com.jeluchu.jchucomponents.ui.composables.about.JchuAboutSocialRow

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
    val email = rememberVectorPainter(Icons.Rounded.Email)
    JchuAboutScreen(onBack = onBack) {
        JchuAboutHeader(
            logo = DemoLogo,
            version = "v3.0.0",
            build = "Production build 42",
            description = "Every screen and component of the library in one app.",
        )
        JchuAboutSection(title = "Contact", description = "Write to us or follow the project.") {
            JchuAboutLinkRow(title = "Send an email", detail = "hello@example.com", icon = email, onClick = open)
            JchuAboutSocialRow(
                listOf(
                    JchuAboutSocial("Community", rememberVectorPainter(Icons.Rounded.Forum), open),
                    JchuAboutSocial("Photos", rememberVectorPainter(Icons.Rounded.PhotoCamera), open),
                    JchuAboutSocial("Website", rememberVectorPainter(Icons.Rounded.Public), open),
                ),
            )
        }
        JchuAboutSection(title = "Sources") {
            JchuAboutFact(label = "Images", value = "Lorem Picsum", onClick = open)
            JchuAboutFact(label = "Video", value = "MDN samples")
        }
        JchuAboutSection(title = "Sponsors") { JchuAboutNames(listOf("First sponsor", "Second sponsor")) }
        JchuAboutSection(title = "Legal") {
            JchuAboutLinkRow(title = "Privacy policy", onClick = open)
            JchuAboutLinkRow(title = "Terms of use", onClick = open)
        }
    }
}

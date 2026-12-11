package com.jeluchu.jchucomponents.ui.composables.about

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import com.jeluchu.jchucomponents.ui.resources.Res
import com.jeluchu.jchucomponents.ui.resources.ic_deco_mailspecial
import com.jeluchu.jchucomponents.ui.resources.ic_deco_social_bluesky
import com.jeluchu.jchucomponents.ui.resources.ic_deco_social_discord
import com.jeluchu.jchucomponents.ui.resources.ic_deco_social_facebook
import com.jeluchu.jchucomponents.ui.resources.ic_deco_social_instagram
import com.jeluchu.jchucomponents.ui.resources.ic_deco_social_github
import com.jeluchu.jchucomponents.ui.resources.ic_deco_social_telegram
import com.jeluchu.jchucomponents.ui.resources.ic_deco_social_whatsapp
import com.jeluchu.jchucomponents.ui.resources.ic_deco_social_x
import com.jeluchu.jchucomponents.ui.resources.jchu_about_contact
import com.jeluchu.jchucomponents.ui.resources.jchu_about_legal
import com.jeluchu.jchucomponents.ui.resources.jchu_about_licenses
import com.jeluchu.jchucomponents.ui.resources.jchu_about_privacy
import com.jeluchu.jchucomponents.ui.resources.jchu_about_send_email
import com.jeluchu.jchucomponents.ui.resources.jchu_about_sources
import com.jeluchu.jchucomponents.ui.resources.jchu_about_sponsors
import com.jeluchu.jchucomponents.ui.resources.jchu_about_terms
import com.jeluchu.jchucomponents.ui.resources.jchu_about_translators
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** A data source or credit of [JchuAboutSources]. */
@Immutable
data class JchuAboutSource(
    val label: String,
    val value: String,
    val onClick: (() -> Unit)? = null,
)

/**
 * Social networks with their icons included, for [JchuAboutContact]. Any other network is a [JchuAboutSocial]
 * with the icon of the app.
 */
object JchuAboutSocials {
    @Composable
    fun facebook(onClick: () -> Unit) =
        JchuAboutSocial("Facebook", painterResource(Res.drawable.ic_deco_social_facebook), onClick)

    @Composable
    fun instagram(onClick: () -> Unit) =
        JchuAboutSocial("Instagram", painterResource(Res.drawable.ic_deco_social_instagram), onClick)

    @Composable
    fun x(onClick: () -> Unit) = JchuAboutSocial("X", painterResource(Res.drawable.ic_deco_social_x), onClick)

    @Composable
    fun discord(onClick: () -> Unit) =
        JchuAboutSocial("Discord", painterResource(Res.drawable.ic_deco_social_discord), onClick)

    @Composable
    fun bluesky(onClick: () -> Unit) =
        JchuAboutSocial("Bluesky", painterResource(Res.drawable.ic_deco_social_bluesky), onClick)

    @Composable
    fun telegram(onClick: () -> Unit) =
        JchuAboutSocial("Telegram", painterResource(Res.drawable.ic_deco_social_telegram), onClick)

    @Composable
    fun whatsapp(onClick: () -> Unit) =
        JchuAboutSocial("WhatsApp", painterResource(Res.drawable.ic_deco_social_whatsapp), onClick)

    @Composable
    fun github(onClick: () -> Unit) =
        JchuAboutSocial("GitHub", painterResource(Res.drawable.ic_deco_social_github), onClick)
}

/**
 * Contact section: the email row and the social buttons.
 *
 * @param onEmail `null` hides the email row.
 */
@Composable
fun JchuAboutContact(
    socials: List<JchuAboutSocial>,
    modifier: Modifier = Modifier,
    onEmail: (() -> Unit)? = null,
    title: String = stringResource(Res.string.jchu_about_contact),
    description: String? = null,
    emailTitle: String = stringResource(Res.string.jchu_about_send_email),
) {
    JchuAboutSection(title = title, modifier = modifier, description = description) {
        onEmail?.let {
            JchuAboutLinkRow(
                title = emailTitle,
                onClick = it,
                icon = painterResource(Res.drawable.ic_deco_mailspecial),
            )
        }
        JchuAboutSocialRow(socials)
    }
}

/** People or companies that support the app; nothing is shown without names. */
@Composable
fun JchuAboutSponsors(
    names: List<String>,
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.jchu_about_sponsors),
    description: String? = null,
) {
    if (names.isEmpty()) return
    JchuAboutSection(title = title, modifier = modifier, description = description) { JchuAboutNames(names) }
}

/** People who translated the app; nothing is shown without names. */
@Composable
fun JchuAboutTranslators(
    names: List<String>,
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.jchu_about_translators),
    description: String? = null,
) {
    if (names.isEmpty()) return
    JchuAboutSection(title = title, modifier = modifier, description = description) { JchuAboutNames(names) }
}

/** Where the data of the app comes from; nothing is shown without sources. */
@Composable
fun JchuAboutSources(
    sources: List<JchuAboutSource>,
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.jchu_about_sources),
    description: String? = null,
) {
    if (sources.isEmpty()) return
    JchuAboutSection(title = title, modifier = modifier, description = description) {
        sources.forEach { JchuAboutFact(label = it.label, value = it.value, onClick = it.onClick) }
    }
}

/**
 * Legal information. Each row is shown only when its action is given.
 *
 * @param extra More rows, after the others.
 */
@Composable
fun JchuAboutLegal(
    modifier: Modifier = Modifier,
    onPrivacy: (() -> Unit)? = null,
    onTerms: (() -> Unit)? = null,
    onLicenses: (() -> Unit)? = null,
    title: String = stringResource(Res.string.jchu_about_legal),
    description: String? = null,
    extra: @Composable ColumnScope.() -> Unit = {},
) {
    JchuAboutSection(title = title, modifier = modifier, description = description) {
        onPrivacy?.let { JchuAboutLinkRow(title = stringResource(Res.string.jchu_about_privacy), onClick = it) }
        onTerms?.let { JchuAboutLinkRow(title = stringResource(Res.string.jchu_about_terms), onClick = it) }
        onLicenses?.let { JchuAboutLinkRow(title = stringResource(Res.string.jchu_about_licenses), onClick = it) }
        extra()
    }
}

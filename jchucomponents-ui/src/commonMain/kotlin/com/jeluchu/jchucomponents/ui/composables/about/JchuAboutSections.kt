package com.jeluchu.jchucomponents.ui.composables.about

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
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
 * Social networks with a default icon, for [JchuAboutContact]; each app can pass its own `icon`. Any other
 * network is a [JchuAboutSocial].
 */
object JchuAboutSocials {
    @Composable
    fun facebook(
        icon: Painter = painterResource(Res.drawable.ic_deco_social_facebook),
        onClick: () -> Unit,
    ) = JchuAboutSocial("Facebook", icon, onClick)

    @Composable
    fun instagram(
        icon: Painter = painterResource(Res.drawable.ic_deco_social_instagram),
        onClick: () -> Unit,
    ) = JchuAboutSocial("Instagram", icon, onClick)

    @Composable
    fun x(
        icon: Painter = painterResource(Res.drawable.ic_deco_social_x),
        onClick: () -> Unit,
    ) = JchuAboutSocial("X", icon, onClick)

    @Composable
    fun discord(
        icon: Painter = painterResource(Res.drawable.ic_deco_social_discord),
        onClick: () -> Unit,
    ) = JchuAboutSocial("Discord", icon, onClick)

    @Composable
    fun bluesky(
        icon: Painter = painterResource(Res.drawable.ic_deco_social_bluesky),
        onClick: () -> Unit,
    ) = JchuAboutSocial("Bluesky", icon, onClick)

    @Composable
    fun telegram(
        icon: Painter = painterResource(Res.drawable.ic_deco_social_telegram),
        onClick: () -> Unit,
    ) = JchuAboutSocial("Telegram", icon, onClick)

    @Composable
    fun whatsapp(
        icon: Painter = painterResource(Res.drawable.ic_deco_social_whatsapp),
        onClick: () -> Unit,
    ) = JchuAboutSocial("WhatsApp", icon, onClick)

    @Composable
    fun github(
        icon: Painter = painterResource(Res.drawable.ic_deco_social_github),
        onClick: () -> Unit,
    ) = JchuAboutSocial("GitHub", icon, onClick)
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
    emailIcon: Painter = painterResource(Res.drawable.ic_deco_mailspecial),
) {
    JchuAboutSection(title = title, modifier = modifier, description = description) {
        onEmail?.let {
            JchuAboutLinkRow(
                title = emailTitle,
                onClick = it,
                icon = emailIcon,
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

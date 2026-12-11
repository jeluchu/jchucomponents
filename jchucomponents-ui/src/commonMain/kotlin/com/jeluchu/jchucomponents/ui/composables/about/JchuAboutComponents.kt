package com.jeluchu.jchucomponents.ui.composables.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeluchu.jchucomponents.ui.resources.Res
import com.jeluchu.jchucomponents.ui.resources.about_mascot_jeluchu
import com.jeluchu.jchucomponents.ui.resources.ic_deco_filled_arrow_right
import org.jetbrains.compose.resources.painterResource

/** A social network of [JchuAboutSocialRow]. [name] is what screen readers say. */
@Immutable
data class JchuAboutSocial(
    val name: String,
    val icon: Painter,
    val onClick: () -> Unit
)

private val CardShape = RoundedCornerShape(24.dp)
private val LogoShape = RoundedCornerShape(17.dp)
private val RowShape = RoundedCornerShape(12.dp)
private val SocialShape = RoundedCornerShape(18.dp)
private val SocialSpacing = 10.dp
private const val SOCIALS_PER_LINE = 5

/**
 * Header of the apps: logo, version, author and build, a description and the mascot over the bottom end corner.
 * Texts are shown as given, so each app localizes and formats them; those left out are not drawn.
 *
 * @param version The big line next to the logo, such as "v1.2.0".
 * @param appName Name of the app, above the version; without it the version takes its place.
 * @param build Such as "Production build 42".
 * @param descriptionTitle Heading of the description, such as "Disclaimer".
 * @param mascot Jéluchu by default; `null` leaves the card without it.
 * @param extra Anything below the description.
 */
@Composable
fun JchuAboutHeader(
    logo: Painter,
    version: String,
    modifier: Modifier = Modifier,
    appName: String? = null,
    author: String? = "by Jéluchu",
    build: String? = null,
    descriptionTitle: String? = null,
    description: String? = null,
    mascot: Painter? = painterResource(Res.drawable.about_mascot_jeluchu),
    extra: @Composable ColumnScope.() -> Unit = {},
) {
    val colors = LocalAboutColors.current
    val headline = MaterialTheme.typography.titleLarge.copy(fontSize = 23.sp, fontWeight = FontWeight.Bold)
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val mascotWidth = (maxWidth * 0.38f).coerceIn(112.dp, 176.dp)
        // Follows the shape of the drawing, so another mascot does not leave the card half empty.
        val intrinsic = mascot?.intrinsicSize
        val ratio =
            if (intrinsic != null && intrinsic.isSpecified && intrinsic.width > 0f) {
                intrinsic.height / intrinsic.width
            } else {
                405f / 240f
            }
        val mascotHeight = mascotWidth * ratio
        val logoSize = if (maxWidth < 340.dp) 64.dp else 76.dp

        Box(Modifier.matchParentSize().clip(CardShape).background(colors.accent.copy(alpha = 0.13f)))
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (mascot != null) mascotHeight + 24.dp else 0.dp)
                    .padding(start = 20.dp, end = if (mascot != null) mascotWidth - 16.dp else 20.dp)
                    .padding(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = logo,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier =
                        Modifier
                            .size(logoSize)
                            .clip(LogoShape)
                            .border(4.dp, colors.accent.copy(alpha = 0.7f), LogoShape)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    appName?.let { Text(it, color = colors.accent, style = headline) }
                    Text(
                        text = version,
                        color = colors.accent,
                        style = if (appName == null) headline else MaterialTheme.typography.titleMedium,
                    )
                    author?.let {
                        Text(
                            text = it,
                            color = colors.accent.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    build?.let {
                        Text(it, color = colors.content.copy(alpha = 0.66f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (description != null) {
                HorizontalDivider(color = colors.accent.copy(alpha = 0.7f))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    descriptionTitle?.let {
                        Text(it, color = colors.accent, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = description,
                        color = colors.content.copy(alpha = 0.82f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            extra()
        }
        mascot?.let {
            Image(
                painter = it,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomCenter,
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = 15.dp).size(mascotWidth, mascotHeight)
            )
        }
    }
}

/** Outlined card with a centered [title], an optional [description] and the rows of the section. */
@Composable
fun JchuAboutSection(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalAboutColors.current
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .border(1.dp, colors.accent.copy(alpha = 0.4f), CardShape)
                .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, color = colors.accent, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        description?.let { JchuAboutText(it) }
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(colors.accent.copy(alpha = 0.08f))
                    .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

/**
 * A pressable row: email, website, privacy policy, FAQ…
 *
 * @param trailingIcon Arrow at the end; `null` leaves the row without it.
 */
@Composable
fun JchuAboutLinkRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
    icon: Painter? = null,
    trailingIcon: Painter? = painterResource(Res.drawable.ic_deco_filled_arrow_right),
) {
    val colors = LocalAboutColors.current
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RowShape)
                .background(colors.accent.copy(alpha = 0.1f))
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = 52.dp)
                .padding(horizontal = 15.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon?.let { Icon(it, contentDescription = null, tint = colors.accent, modifier = Modifier.size(24.dp)) }
        Column(Modifier.weight(1f)) {
            Text(title, color = colors.accent, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            detail?.let {
                Text(it, color = colors.content.copy(alpha = 0.72f), style = MaterialTheme.typography.bodySmall)
            }
        }
        trailingIcon?.let { Icon(it, contentDescription = null, tint = colors.accent, modifier = Modifier.size(24.dp)) }
    }
}

/** Square buttons with the icons of the social networks; more than five go in lines of a similar length. */
@Composable
fun JchuAboutSocialRow(
    networks: List<JchuAboutSocial>,
    modifier: Modifier = Modifier,
) {
    if (networks.isEmpty()) return
    val colors = LocalAboutColors.current
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        // Six networks make two lines of three rather than five and a lonely one.
        val lines = (networks.size + SOCIALS_PER_LINE - 1) / SOCIALS_PER_LINE
        val perLine = (networks.size + lines - 1) / lines
        val columns = networks.size.coerceAtMost(SOCIALS_PER_LINE)
        val side = ((maxWidth - SocialSpacing * (columns - 1)) / columns).coerceAtMost(76.dp)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SocialSpacing),
        ) {
            networks.chunked(perLine).forEach { line ->
                Row(horizontalArrangement = Arrangement.spacedBy(SocialSpacing)) {
                    line.forEach { network ->
                        Box(
                            modifier =
                                Modifier
                                    .size(side)
                                    .clip(SocialShape)
                                    .background(colors.accent.copy(alpha = 0.1f))
                                    .clickable(role = Role.Button, onClick = network.onClick),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(network.icon, network.name, tint = colors.accent, modifier = Modifier.size(side * 0.55f))
                        }
                    }
                }
            }
        }
    }
}

/** A label and its value, such as a data source and who provides it. Pressable when [onClick] is given. */
@Composable
fun JchuAboutFact(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val colors = LocalAboutColors.current
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RowShape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(label, color = colors.accent, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        Text(value, color = colors.content.copy(alpha = 0.84f), style = MaterialTheme.typography.bodyMedium)
    }
}

/** One chip per name, for sponsors, translators or contributors. */
@Composable
fun ColumnScope.JchuAboutNames(names: List<String>) {
    val colors = LocalAboutColors.current
    names.forEach { name ->
        Text(
            text = name,
            color = colors.content.copy(alpha = 0.72f),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RowShape)
                    .background(colors.accent.copy(alpha = 0.1f))
                    .padding(horizontal = 8.dp, vertical = 8.dp)
        )
    }
}

/** Centered explanatory text of a section. */
@Composable
fun JchuAboutText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        color = LocalAboutColors.current.content.copy(alpha = 0.72f),
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth()
    )
}

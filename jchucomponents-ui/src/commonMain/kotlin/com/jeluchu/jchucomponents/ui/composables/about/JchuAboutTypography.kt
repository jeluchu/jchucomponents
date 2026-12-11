package com.jeluchu.jchucomponents.ui.composables.about

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

/**
 * Fonts of the texts of [JchuAboutScreen] and its components. Each style is merged over the one of the app's `MaterialTheme`, so only what is
 * set changes: `TextStyle(fontFamily = myFont)` keeps size and weight. Colors are not taken from here.
 *
 * @param topBarTitle Title of the screen.
 * @param headline App name, or the version without it.
 * @param version Version under the app name.
 * @param author Author.
 * @param build Build.
 * @param descriptionTitle Heading of the description.
 * @param description Description of the app.
 * @param sectionTitle Title of each section.
 * @param sectionText Explanation under a title.
 * @param linkTitle Title of a pressable row.
 * @param linkDetail Second line of a row.
 * @param factLabel Label of a source.
 * @param factValue Value of a source.
 * @param name Names of sponsors and translators.
 * @param footer Text that closes the screen.
 */
@Immutable
data class JchuAboutTypography(
    val topBarTitle: TextStyle = TextStyle.Default,
    val headline: TextStyle = TextStyle.Default,
    val version: TextStyle = TextStyle.Default,
    val author: TextStyle = TextStyle.Default,
    val build: TextStyle = TextStyle.Default,
    val descriptionTitle: TextStyle = TextStyle.Default,
    val description: TextStyle = TextStyle.Default,
    val sectionTitle: TextStyle = TextStyle.Default,
    val sectionText: TextStyle = TextStyle.Default,
    val linkTitle: TextStyle = TextStyle.Default,
    val linkDetail: TextStyle = TextStyle.Default,
    val factLabel: TextStyle = TextStyle.Default,
    val factValue: TextStyle = TextStyle.Default,
    val name: TextStyle = TextStyle.Default,
    val footer: TextStyle = TextStyle.Default,
)

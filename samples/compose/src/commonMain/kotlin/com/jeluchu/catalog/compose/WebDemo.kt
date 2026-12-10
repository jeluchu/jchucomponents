package com.jeluchu.catalog.compose

import androidx.compose.ui.graphics.Color
import com.jeluchu.jchucomponents.web.JchuWebColors
import com.jeluchu.jchucomponents.web.JchuWebFeatures
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.jeluchu.jchucomponents.web.JchuWebScreen

@Composable
internal fun WebDemo(onOpen: () -> Unit) {
    Text("Web screen", style = MaterialTheme.typography.titleLarge)
    Button(onClick = onOpen) { Text("Open a web page") }
}

@Composable
internal fun WebDemoScreen(subscribed: Boolean, onPaywall: (Any) -> Unit, onBack: () -> Unit) =
    JchuWebScreen(
        url = "https://developer.mozilla.org",
        features = JchuWebFeatures(share = JchuFeatureState.premium(subscribed)),
        onLockedClick = onPaywall,
        colors = JchuWebColors(topBarContainer = Color(0xFF1B1B1B), content = Color.White, secondaryContent = Color.LightGray),
        onBack = onBack,
    )

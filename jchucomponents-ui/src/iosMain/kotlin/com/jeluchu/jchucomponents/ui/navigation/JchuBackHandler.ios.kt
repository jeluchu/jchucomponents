package com.jeluchu.jchucomponents.ui.navigation

import androidx.compose.runtime.Composable

@Composable
actual fun JchuBackHandler(enabled: Boolean, onBack: () -> Unit) = NavigationEventBackHandler(enabled, onBack)

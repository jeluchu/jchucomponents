package com.jeluchu.jchucomponents.ui.composables.sheets

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

/**
 * A modal that takes the whole window, edge to edge, and draws nothing of its own: no title, handle or insets. It moves
 * with the standard motion scheme, so it does not overshoot and show a gap under itself as it opens.
 * It is composed only while it is shown: stop calling it from [onDismiss].
 *
 * @param onDismiss called when the user swipes it down or goes back.
 * @param shape the outline of the sheet; give it round top corners when [modifier] keeps it below the status bar.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun JchuFullScreenSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
    containerColor: Color = BottomSheetDefaults.ContainerColor,
    shape: Shape = RectangleShape,
    content: @Composable () -> Unit
) {
    val motion = MaterialTheme.motionScheme
    MaterialTheme(motionScheme = MotionScheme.standard()) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            modifier = modifier,
            sheetState = sheetState,
            sheetMaxWidth = Dp.Unspecified,
            shape = shape,
            containerColor = containerColor,
            dragHandle = null,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
        ) {
            // What is inside keeps the motion of the app.
            MaterialTheme(motionScheme = motion, content = content)
        }
    }
}

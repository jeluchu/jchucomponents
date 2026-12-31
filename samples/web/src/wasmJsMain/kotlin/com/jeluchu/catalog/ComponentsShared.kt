@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.jeluchu.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.ui.composables.player.JchuPlayerAction
import com.jeluchu.jchucomponents.ui.composables.player.JchuPlayerButton
import com.jeluchu.jchucomponents.ui.composables.player.JchuPlayerOptionRow
import com.jeluchu.jchucomponents.ui.composables.player.JchuPlayerSlider
import com.jeluchu.jchucomponents.ui.composables.player.JchuPlayerToggleButton
import com.jeluchu.jchucomponents.ui.composables.player.JchuPlayerTopBar
import com.jeluchu.jchucomponents.ui.composables.player.JchuPlayerTransport
import com.jeluchu.jchucomponents.ui.composables.player.JchuPlayerTransportGroup
import com.jeluchu.jchucomponents.ui.composables.sheets.JchuFullScreenSheet
import com.jeluchu.jchucomponents.ui.composables.sheets.JchuModalSheet
import com.jeluchu.jchucomponents.ui.composables.sheets.JchuOptionsSheet
import com.jeluchu.jchucomponents.ui.composables.sheets.JchuSheetLayout
import com.jeluchu.jchucomponents.ui.composables.sheets.JchuSheetOption
import com.jeluchu.jchucomponents.ui.composables.structures.JchuDetailsScaffold
import com.jeluchu.jchucomponents.ui.composables.structures.JchuEmptyState
import com.jeluchu.jchucomponents.ui.composables.structures.JchuScaffoldLayout
import com.jeluchu.jchucomponents.ui.composables.structures.JchuScreenScaffold
import com.jeluchu.jchucomponents.ui.composables.toolbars.JchuBarGradient
import com.jeluchu.jchucomponents.ui.navigation.JchuBackHandler

private val VideoBackground = Color(0xFF14181C)

private fun narrow4() = Modifier.widthIn(max = 340.dp).fillMaxWidth()

@Composable
private fun Label(text: String, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Text(text, modifier, color = p.fg, fontWeight = FontWeight.Bold)
}

@Composable
private fun Bar(text: String) {
    val p = LocalPalette.current
    Box(Modifier.fillMaxWidth().background(p.accent).padding(12.dp)) { Text(text, color = p.onAccent, fontWeight = FontWeight.ExtraBold) }
}

@Composable
private fun Frame(height: Int = 220, content: @Composable () -> Unit) =
    Box(narrow4().height(height.dp).clip(RoundedCornerShape(16.dp))) { content() }

/** Dark box standing in for the video, because the player controls are white by default. */
@Composable
private fun Video(content: @Composable () -> Unit) =
    Box(
        narrow4().clip(RoundedCornerShape(16.dp)).background(VideoBackground).padding(12.dp),
        contentAlignment = Alignment.Center
    ) { content() }

private fun playPause(playing: Boolean, onChange: (Boolean) -> Unit) =
    JchuPlayerAction(
        icon = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
        description = if (playing) "Pause" else "Play",
        onClick = { onChange(!playing) }
    )

private val sheetDemos: List<Demo> by lazy {
    listOf(
        Demo(
            "Surfaces", "JchuModalSheet", "Compose", "Modal sheet with a title, a body that fades at both ends and an optional fixed footer.",
            """if (open) {
    JchuModalSheet(
        title = "Episodes",
        onDismiss = { open = false },
        footer = { Button(onClick = { open = false }) { Text("Done") } }
    ) {
        items(20) { Text("Episode ${'$'}{it + 1}") }
    }
}"""
        ) {
            val p = LocalPalette.current
            var open by remember { mutableStateOf(false) }
            Pill("Open sheet", false, { open = true }, height = 44.dp)
            if (open) {
                JchuModalSheet(
                    title = "Episodes",
                    onDismiss = { open = false },
                    containerColor = p.panel,
                    footer = { Pill("Done", true, { open = false }, height = 44.dp) }
                ) { items(20) { Label("Episode ${it + 1}", Modifier.padding(12.dp)) } }
            }
        },
        Demo(
            "Surfaces", "JchuOptionsSheet", "Compose", "List of choices with icons, groups, a selected one and disabled ones, instead of a dropdown menu.",
            """JchuOptionsSheet(
    title = "Sort by",
    options = listOf(
        JchuSheetOption("Name", selected = sort == "Name") { sort = "Name" },
        JchuSheetOption("Rating", icon = Icons.Default.Star) { sort = "Rating" },
        JchuSheetOption("Date", enabled = false) { }
    ),
    onDismiss = { open = false }
)"""
        ) {
            val p = LocalPalette.current
            var open by remember { mutableStateOf(false) }
            var sort by remember { mutableStateOf("Name") }
            Pill("Sort by: $sort", false, { open = true }, height = 44.dp)
            if (open) {
                JchuOptionsSheet(
                    title = "Sort by",
                    options =
                        listOf(
                            JchuSheetOption("Name", Icons.Filled.Settings, selected = sort == "Name", section = "Basic") { sort = "Name" },
                            JchuSheetOption("Rating", Icons.Filled.Star, selected = sort == "Rating") { sort = "Rating" },
                            JchuSheetOption("Date (not available)", enabled = false, section = "More") { }
                        ),
                    onDismiss = { open = false },
                    containerColor = p.panel
                )
            }
        },
        Demo(
            "Surfaces", "JchuFullScreenSheet", "Compose", "Sheet over the whole window that draws nothing of its own, for a player or an editor.",
            """if (open) {
    JchuFullScreenSheet(onDismiss = { open = false }) {
        PlayerScreen(onClose = { open = false })
    }
}"""
        ) {
            val p = LocalPalette.current
            var open by remember { mutableStateOf(false) }
            Pill("Open full screen", false, { open = true }, height = 44.dp)
            if (open) {
                JchuFullScreenSheet(onDismiss = { open = false }, containerColor = p.panel) {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
                    ) {
                        Label("The whole window is yours")
                        Pill("Close", true, { open = false }, height = 44.dp)
                    }
                }
            }
        },
        Demo(
            "Surfaces", "JchuSheetLayout", "Compose", "The body of the sheets on its own: fixed header and footer around a list that fades out.",
            """JchuSheetLayout(
    containerColor = panel,
    header = { Text("Header") },
    footer = { Text("Footer") }
) {
    items(20) { Text("Item ${'$'}{it + 1}") }
}"""
        ) {
            val p = LocalPalette.current
            Frame(240) {
                JchuSheetLayout(
                    modifier = Modifier.fillMaxSize().background(p.panel),
                    containerColor = p.panel,
                    fillHeight = true,
                    header = { Label("Header", Modifier.padding(12.dp)) },
                    footer = { Label("Footer") }
                ) { items(20) { Label("Item ${it + 1}", Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) } }
            }
        }
    )
}

private val screenDemos: List<Demo> by lazy {
    listOf(
        Demo(
            "Layout", "JchuScreenScaffold", "Compose", "Base for the scaffold of each app: no bar, color or text of its own. JchuScaffoldLayout sets the space.",
            """JchuScreenScaffold(
    topBar = { AppBar("Library") },
    containerColor = background,
    layout = JchuScaffoldLayout(contentHorizontalPadding = 16.dp)
) { padding ->
    LazyColumn(contentPadding = padding) { /* items */ }
}"""
        ) {
            val p = LocalPalette.current
            var padded by remember { mutableStateOf(true) }
            Column(narrow4(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill("side padding", padded, { padded = !padded })
                Frame {
                    JchuScreenScaffold(
                        topBar = { Bar("Library") },
                        containerColor = p.panel,
                        layout = JchuScaffoldLayout(contentHorizontalPadding = if (padded) 24.dp else 0.dp)
                    ) { padding ->
                        Column(Modifier.padding(padding), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(3) { Label("Item ${it + 1}", Modifier.fillMaxWidth().background(p.stage).padding(10.dp)) }
                        }
                    }
                }
            }
        },
        Demo(
            "Layout", "JchuDetailsScaffold", "Compose", "Scaffold for a screen that loads one thing, with its loading, failure and content.",
            """JchuDetailsScaffold(
    data = state.movie,
    isLoading = state.isLoading,
    error = state.error,
    onLoading = { padding -> Loader(padding) },
    onFailure = { message, padding -> Error(message, padding) }
) { movie, padding ->
    MovieDetail(movie, padding)
}"""
        ) {
            val p = LocalPalette.current
            var mode by remember { mutableStateOf("content") }
            Column(narrow4(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("loading", "content", "failure").forEach { m -> Pill(m, mode == m, { mode = m }) }
                }
                Frame {
                    JchuDetailsScaffold(
                        data = "Spirited Away".takeIf { mode == "content" },
                        isLoading = mode == "loading",
                        error = "No connection".takeIf { mode == "failure" },
                        topBar = { Bar("Movie") },
                        containerColor = p.panel,
                        onLoading = { Label("Loading…", Modifier.padding(it).padding(16.dp)) },
                        onFailure = { message, padding -> Label("Failed: $message", Modifier.padding(padding).padding(16.dp)) }
                    ) { title, padding -> Label(title, Modifier.padding(padding).padding(16.dp)) }
                }
            }
        },
        Demo(
            "States", "JchuEmptyState", "Compose", "What to show where there is nothing to list yet. Every part is optional.",
            """JchuEmptyState(
    icon = Icons.Default.Inbox,
    title = "Nothing here yet",
    description = "What you save will appear here.",
    action = { Button(onClick = { }) { Text("Explore") } }
)"""
        ) {
            val p = LocalPalette.current
            JchuEmptyState(
                modifier = narrow4(),
                icon = Icons.Filled.Inbox,
                title = "Nothing here yet",
                description = "What you save will appear here.",
                iconTint = p.accent,
                titleColor = p.fg,
                descriptionColor = p.muted,
                action = { Pill("Explore", true, { }, height = 44.dp) }
            )
        },
        Demo(
            "Navigation", "JchuBarGradient", "Compose", "Strip under a top bar that fades from its color into the content that scrolls.",
            """Column {
    AppBar(color = accent)
    JchuBarGradient(startColor = accent, height = 24.dp)
}"""
        ) {
            val p = LocalPalette.current
            Frame(130) {
                Column(Modifier.fillMaxSize().background(p.panel)) {
                    Bar("Library")
                    JchuBarGradient(startColor = p.accent, height = 32.dp)
                    Label("Content", Modifier.padding(12.dp))
                }
            }
        },
        Demo(
            "Gestures", "JchuBackHandler", "Compose", "Handles going back inside a screen: button or gesture on Android, edge swipe on iOS, Escape on desktop and web.",
            """JchuBackHandler(enabled = selecting) {
    selecting = false
}"""
        ) {
            val p = LocalPalette.current
            var selecting by remember { mutableStateOf(false) }
            JchuBackHandler(enabled = selecting) { selecting = false }
            Column(narrow4(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(if (selecting) "Selecting" else "Start selecting", selecting, { selecting = !selecting }, height = 44.dp)
                Text(if (selecting) "Press Escape to leave the selection" else "Nothing to go back from", color = p.muted)
            }
        }
    )
}

private val playerDemos: List<Demo> by lazy {
    listOf(
        Demo(
            "Player", "JchuPlayerTransport", "Compose", "Round controls over a video. The play button turns into a soft square while playing.",
            """JchuPlayerTransport(
    isPlaying = playing,
    playPause = JchuPlayerAction(icon, "Play") { playing = !playing },
    rewind = JchuPlayerAction(Icons.Default.FastRewind, "Back 10 s") { },
    forward = JchuPlayerAction(Icons.Default.FastForward, "Forward 10 s") { },
    compact = true
)"""
        ) {
            var playing by remember { mutableStateOf(false) }
            Video {
                JchuPlayerTransport(
                    isPlaying = playing,
                    playPause = playPause(playing) { playing = it },
                    rewind = JchuPlayerAction(Icons.Filled.FastRewind, "Back 10 seconds") { },
                    forward = JchuPlayerAction(Icons.Filled.FastForward, "Forward 10 seconds") { },
                    compact = true,
                    container = Color.White.copy(alpha = 0.14f)
                )
            }
        },
        Demo(
            "Player", "JchuPlayerTransportGroup", "Compose", "Transport of an audio player as one group of buttons across the width.",
            """JchuPlayerTransportGroup(
    isPlaying = playing,
    previous = previous,
    rewind = rewind,
    playPause = playPause,
    forward = forward,
    next = next,
    playContainer = accent,
    playContent = onAccent,
    isBusy = buffering
)"""
        ) {
            val p = LocalPalette.current
            var playing by remember { mutableStateOf(false) }
            var busy by remember { mutableStateOf(false) }
            Column(narrow4(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill("isBusy", busy, { busy = !busy })
                Video {
                    JchuPlayerTransportGroup(
                        isPlaying = playing,
                        previous = JchuPlayerAction(Icons.Filled.SkipPrevious, "Previous", enabled = false) { },
                        rewind = JchuPlayerAction(Icons.Filled.FastRewind, "Back 10 seconds") { },
                        playPause = playPause(playing) { playing = it },
                        forward = JchuPlayerAction(Icons.Filled.FastForward, "Forward 10 seconds") { },
                        next = JchuPlayerAction(Icons.Filled.SkipNext, "Next") { },
                        playContainer = p.accent,
                        playContent = p.onAccent,
                        isBusy = busy,
                        narrow = true
                    )
                }
            }
        },
        Demo(
            "Player", "JchuPlayerSlider", "Compose", "Thick seek bar with a slim handle, chapter marks and an optional wave.",
            """JchuPlayerSlider(
    value = position,
    onValueChange = { position = it },
    marks = listOf(0.25f, 0.6f),
    wavy = wavy,
    playing = true
)"""
        ) {
            val p = LocalPalette.current
            var position by remember { mutableFloatStateOf(0.4f) }
            var wavy by remember { mutableStateOf(false) }
            Column(narrow4(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill("wavy", wavy, { wavy = !wavy })
                Video {
                    JchuPlayerSlider(
                        value = position, onValueChange = { position = it }, color = p.accent,
                        marks = listOf(0.25f, 0.6f), wavy = wavy, playing = true
                    )
                }
            }
        },
        Demo(
            "Player", "JchuPlayerTopBar", "Compose", "Bar over a video: back, title and options, which take their own line in a narrow window.",
            """JchuPlayerTopBar(
    title = "Spirited Away",
    subtitle = "Chapter 3",
    navigation = { BackButton() },
    actions = { SettingsButton() }
)"""
        ) {
            Video {
                JchuPlayerTopBar(
                    title = "Spirited Away",
                    subtitle = "Chapter 3",
                    oneLineFrom = 200.dp,
                    navigation = { Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White) },
                    actions = { Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = Color.White) }
                )
            }
        },
        Demo(
            "Player", "JchuPlayerButton", "Compose", "The round button the transports are made of, and JchuPlayerToggleButton for what is on or off.",
            """JchuPlayerButton(onClick = { }, size = 56.dp, squared = playing) {
    Icon(Icons.Default.PlayArrow, contentDescription = "Play")
}

JchuPlayerToggleButton(
    on = liked,
    onClick = { liked = !liked },
    activeContainer = accent,
    activeContent = onAccent
) { Icon(Icons.Default.Favorite, contentDescription = "Like") }"""
        ) {
            val p = LocalPalette.current
            var playing by remember { mutableStateOf(false) }
            var liked by remember { mutableStateOf(true) }
            Video {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    JchuPlayerButton(onClick = { playing = !playing }, size = 56.dp, squared = playing, container = Color.White.copy(alpha = 0.14f)) {
                        Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = if (playing) "Pause" else "Play")
                    }
                    JchuPlayerToggleButton(on = liked, onClick = { liked = !liked }, activeContainer = p.accent, activeContent = p.onAccent) {
                        Icon(Icons.Filled.Favorite, contentDescription = "Like")
                    }
                }
            }
        },
        Demo(
            "Player", "JchuPlayerOptionRow", "Compose", "One choice in a player menu, such as a language or a quality.",
            """JchuPlayerOptionRow(
    label = "Spanish",
    leading = "ES",
    selected = language == "ES",
    onClick = { language = "ES" },
    selectedContainer = accent,
    selectedContent = onAccent
)"""
        ) {
            val p = LocalPalette.current
            var language by remember { mutableStateOf("ES") }
            Column(narrow4()) {
                listOf("ES" to "Spanish", "EN" to "English", "JA" to "Japanese").forEach { (code, name) ->
                    JchuPlayerOptionRow(
                        label = name,
                        leading = code,
                        selected = language == code,
                        onClick = { language = code },
                        color = p.fg,
                        selectedContainer = p.accent,
                        selectedContent = p.onAccent,
                        selectedMark = { Icon(Icons.Filled.Check, contentDescription = null, tint = p.onAccent) }
                    )
                }
            }
        }
    )
}

val sharedDemos: List<Demo> by lazy { sheetDemos + screenDemos + playerDemos }

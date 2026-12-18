package com.talipblnd.habittracker.ui.rescue

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.domain.GameTier
import com.talipblnd.habittracker.domain.MiniGameChallenge
import com.talipblnd.habittracker.domain.SwipeDirection
import com.talipblnd.habittracker.ui.components.HabitTopBar
import kotlinx.coroutines.delay
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RescueScreen(
    onBack: () -> Unit,
    onDone: () -> Unit,
    viewModel: RescueViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.path) {
        if (state.path == RescuePath.DONE) onDone()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HabitTopBar(
                title = stringResource(R.string.rescue_title),
                onBack = {
                    if (state.path == RescuePath.GAMES) viewModel.cancelSession()
                    else onBack()
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state.path) {
                RescuePath.CHOOSING -> ChoosingPanel(
                    state = state,
                    onGames = viewModel::startGames,
                    onTokens = viewModel::spendTokens
                )
                RescuePath.GAMES -> {
                    Text(
                        stringResource(
                            R.string.rescue_game_progress,
                            state.gamesWon + 1,
                            state.gamesRequired
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        stringResource(tierLabel(state.tier)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    when (val challenge = state.challenge) {
                        is MiniGameChallenge.Rhythm -> RhythmGame(
                            challenge = challenge,
                            onSubmit = viewModel::onRhythmInput
                        )
                        is MiniGameChallenge.Memory -> MemoryGame(
                            challenge = challenge,
                            onSubmit = viewModel::onMemoryInput
                        )
                        is MiniGameChallenge.Swipe -> SwipeGame(
                            challenge = challenge,
                            onSubmit = viewModel::onSwipeInput
                        )
                        null -> Text(stringResource(R.string.error_generic))
                    }
                }
                RescuePath.DONE -> Text(stringResource(R.string.rescue_success))
                RescuePath.FAILED -> Text(stringResource(R.string.rescue_unavailable))
            }
        }
    }
}

@Composable
private fun ChoosingPanel(
    state: RescueUiState,
    onGames: () -> Unit,
    onTokens: () -> Unit
) {
    val offer = state.offer
    if (offer == null) {
        Text(stringResource(R.string.rescue_unavailable))
        return
    }
    Text(
        stringResource(R.string.rescue_gap_body, offer.cost),
        style = MaterialTheme.typography.bodyLarge
    )
    Text(
        stringResource(R.string.rescue_tokens_balance, state.tokenBalance),
        style = MaterialTheme.typography.bodyMedium
    )
    if (state.message == "failed") {
        Text(
            stringResource(R.string.rescue_game_failed),
            color = MaterialTheme.colorScheme.error
        )
    }
    if (state.message == "insufficient") {
        Text(
            stringResource(R.string.rescue_tokens_insufficient),
            color = MaterialTheme.colorScheme.error
        )
    }
    Spacer(Modifier.height(8.dp))
    Button(
        onClick = onGames,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(stringResource(R.string.rescue_play_games, offer.cost))
    }
    OutlinedButton(
        onClick = onTokens,
        enabled = state.tokenBalance >= offer.cost,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(stringResource(R.string.rescue_spend_tokens, offer.cost))
    }
}

@Composable
private fun RhythmGame(
    challenge: MiniGameChallenge.Rhythm,
    onSubmit: (List<Int>) -> Unit
) {
    var showPattern by remember(challenge) { mutableStateOf(true) }
    val taps = remember(challenge) { mutableStateListOf<Int>() }
    LaunchedEffect(challenge) {
        showPattern = true
        delay(challenge.timeLimitMs / 3)
        showPattern = false
    }
    Text(stringResource(R.string.rescue_game_rhythm))
    if (showPattern) {
        Text(
            challenge.pattern.joinToString(" · ") { (it + 1).toString() },
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    } else {
        Text(stringResource(R.string.rescue_game_repeat))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable {
                            taps += index
                            if (taps.size >= challenge.pattern.size) {
                                onSubmit(taps.toList())
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("${index + 1}")
                }
            }
        }
    }
}

@Composable
private fun MemoryGame(
    challenge: MiniGameChallenge.Memory,
    onSubmit: (List<Int>) -> Unit
) {
    var highlight by remember(challenge) { mutableStateOf<Int?>(null) }
    var accepting by remember(challenge) { mutableStateOf(false) }
    val taps = remember(challenge) { mutableStateListOf<Int>() }
    LaunchedEffect(challenge) {
        accepting = false
        for (cell in challenge.sequence) {
            highlight = cell
            delay(550)
            highlight = null
            delay(200)
        }
        accepting = true
    }
    Text(stringResource(R.string.rescue_game_memory))
    val grid = challenge.gridSize
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(grid) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(grid) { col ->
                    val index = row * grid + col
                    val lit = highlight == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(MaterialTheme.shapes.medium)
                            .background(
                                if (lit) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable(enabled = accepting) {
                                taps += index
                                if (taps.size >= challenge.sequence.size) {
                                    onSubmit(taps.toList())
                                }
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun SwipeGame(
    challenge: MiniGameChallenge.Swipe,
    onSubmit: (List<SwipeDirection>) -> Unit
) {
    val inputs = remember(challenge) { mutableStateListOf<SwipeDirection>() }
    var flash by remember(challenge) { mutableStateOf(challenge.directions.firstOrNull()) }
    var accepting by remember(challenge) { mutableStateOf(false) }
    var dragAcc by remember { mutableStateOf(0f to 0f) }
    LaunchedEffect(challenge) {
        accepting = false
        for (dir in challenge.directions) {
            flash = dir
            delay(700)
        }
        flash = null
        accepting = true
    }
    Text(stringResource(R.string.rescue_game_swipe))
    Text(
        flash?.let { stringResource(swipeLabel(it)) } ?: stringResource(R.string.rescue_game_swipe_now),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .pointerInput(challenge, accepting, inputs.size) {
                if (!accepting) return@pointerInput
                detectDragGestures(
                    onDragStart = { dragAcc = 0f to 0f },
                    onDragEnd = {
                        val (dx, dy) = dragAcc
                        if (abs(dx) < 40f && abs(dy) < 40f) return@detectDragGestures
                        val dir = when {
                            abs(dx) > abs(dy) && dx > 0 -> SwipeDirection.RIGHT
                            abs(dx) > abs(dy) -> SwipeDirection.LEFT
                            dy > 0 -> SwipeDirection.DOWN
                            else -> SwipeDirection.UP
                        }
                        if (inputs.size < challenge.directions.size) {
                            inputs += dir
                            if (inputs.size >= challenge.directions.size) {
                                onSubmit(inputs.toList())
                            }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragAcc = dragAcc.first + dragAmount.x to dragAcc.second + dragAmount.y
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            stringResource(
                R.string.rescue_game_swipe_progress,
                inputs.size,
                challenge.directions.size
            )
        )
    }
}

private fun tierLabel(tier: GameTier): Int = when (tier) {
    GameTier.EASY -> R.string.rescue_tier_easy
    GameTier.MEDIUM -> R.string.rescue_tier_medium
    GameTier.HARD -> R.string.rescue_tier_hard
}

private fun swipeLabel(dir: SwipeDirection): Int = when (dir) {
    SwipeDirection.UP -> R.string.rescue_swipe_up
    SwipeDirection.DOWN -> R.string.rescue_swipe_down
    SwipeDirection.LEFT -> R.string.rescue_swipe_left
    SwipeDirection.RIGHT -> R.string.rescue_swipe_right
}

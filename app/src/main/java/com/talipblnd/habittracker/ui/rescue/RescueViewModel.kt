package com.talipblnd.habittracker.ui.rescue

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talipblnd.habittracker.ads.AdImpressionController
import com.talipblnd.habittracker.data.repository.HabitRepository
import com.talipblnd.habittracker.domain.AdPlacement
import com.talipblnd.habittracker.domain.GameTier
import com.talipblnd.habittracker.domain.MiniGameChallenge
import com.talipblnd.habittracker.domain.MiniGameFactory
import com.talipblnd.habittracker.domain.MiniGameRules
import com.talipblnd.habittracker.domain.RescueOffer
import com.talipblnd.habittracker.domain.SwipeDirection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

enum class RescuePath {
    CHOOSING,
    GAMES,
    DONE,
    FAILED
}

data class RescueUiState(
    val offer: RescueOffer? = null,
    val tokenBalance: Int = 0,
    val tier: GameTier = GameTier.EASY,
    val path: RescuePath = RescuePath.CHOOSING,
    val gamesRequired: Int = 0,
    val gamesWon: Int = 0,
    val challenge: MiniGameChallenge? = null,
    val message: String? = null,
    val finishedSuccess: Boolean = false
)

@HiltViewModel
class RescueViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: HabitRepository,
    private val adImpressions: AdImpressionController
) : ViewModel() {

    private val habitId: Long = checkNotNull(savedStateHandle["habitId"])
    private val _uiState = MutableStateFlow(RescueUiState())
    val uiState: StateFlow<RescueUiState> = _uiState.asStateFlow()
    private val startingGames = AtomicBoolean(false)

    init {
        viewModelScope.launch {
            val offer = repository.rescueOffer(habitId, LocalDate.now())
            val tier = repository.observeGameTier(YearMonth.now()).first()
            _uiState.update {
                it.copy(
                    offer = offer,
                    gamesRequired = offer?.cost ?: 0,
                    tier = tier,
                    path = if (offer == null) RescuePath.FAILED else RescuePath.CHOOSING
                )
            }
        }
        viewModelScope.launch {
            repository.observeTokenBalance().collect { balance ->
                _uiState.update { it.copy(tokenBalance = balance) }
            }
        }
        viewModelScope.launch {
            repository.observeGameTier(YearMonth.now()).collect { tier ->
                _uiState.update { it.copy(tier = tier) }
            }
        }
    }

    fun startGames() {
        val offer = _uiState.value.offer ?: return
        if (!startingGames.compareAndSet(false, true)) return
        viewModelScope.launch {
            try {
                // Fail-open: quota miss or no fill still enters games.
                adImpressions.showIfAllowed(AdPlacement.RESCUE_INTERSTITIAL)
                enterGames(offer)
            } finally {
                startingGames.set(false)
            }
        }
    }

    fun spendTokens() {
        viewModelScope.launch {
            val ok = repository.rescueWithTokens(habitId, LocalDate.now())
            _uiState.update {
                it.copy(
                    path = if (ok) RescuePath.DONE else RescuePath.CHOOSING,
                    finishedSuccess = ok,
                    message = if (ok) null else "insufficient"
                )
            }
        }
    }

    fun onRhythmInput(input: List<Int>) {
        val challenge = _uiState.value.challenge as? MiniGameChallenge.Rhythm ?: return
        resolveGame(MiniGameRules.matchesRhythm(challenge, input))
    }

    fun onMemoryInput(input: List<Int>) {
        val challenge = _uiState.value.challenge as? MiniGameChallenge.Memory ?: return
        resolveGame(MiniGameRules.matchesMemory(challenge, input))
    }

    fun onSwipeInput(input: List<SwipeDirection>) {
        val challenge = _uiState.value.challenge as? MiniGameChallenge.Swipe ?: return
        resolveGame(MiniGameRules.matchesSwipe(challenge, input))
    }

    fun cancelSession() {
        _uiState.update {
            it.copy(
                path = RescuePath.CHOOSING,
                gamesWon = 0,
                challenge = null,
                message = null
            )
        }
    }

    private fun enterGames(offer: RescueOffer) {
        _uiState.update {
            it.copy(
                path = RescuePath.GAMES,
                gamesWon = 0,
                gamesRequired = offer.cost,
                challenge = MiniGameFactory.createRandom(it.tier),
                message = null
            )
        }
    }

    private fun resolveGame(success: Boolean) {
        if (!success) {
            _uiState.update {
                it.copy(
                    path = RescuePath.CHOOSING,
                    gamesWon = 0,
                    challenge = null,
                    message = "failed"
                )
            }
            return
        }
        val won = _uiState.value.gamesWon + 1
        val required = _uiState.value.gamesRequired
        if (won >= required) {
            viewModelScope.launch {
                val ok = repository.rescueWithGames(habitId, LocalDate.now())
                _uiState.update {
                    it.copy(
                        gamesWon = won,
                        path = if (ok) RescuePath.DONE else RescuePath.FAILED,
                        finishedSuccess = ok,
                        challenge = null
                    )
                }
            }
        } else {
            _uiState.update {
                it.copy(
                    gamesWon = won,
                    challenge = MiniGameFactory.createRandom(it.tier)
                )
            }
        }
    }
}

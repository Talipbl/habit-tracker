package com.talipblnd.habittracker.ui.feedback

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.talipblnd.habittracker.ui.locale.findComponentActivity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * UI-only message banner coordination for the app scaffold — not a domain event bus.
 */
data class FeedbackMessage(
    @StringRes val res: Int? = null,
    val text: String? = null
)

@HiltViewModel
class UserFeedbackViewModel @Inject constructor() : ViewModel() {

    private val _message = MutableStateFlow<FeedbackMessage?>(null)
    val message: StateFlow<FeedbackMessage?> = _message.asStateFlow()

    fun show(@StringRes messageRes: Int) {
        _message.value = FeedbackMessage(res = messageRes)
    }

    fun showText(text: String) {
        _message.value = FeedbackMessage(text = text)
    }

    fun consume() {
        _message.value = null
    }
}

@Composable
fun rememberUserFeedback(): UserFeedbackViewModel {
    val activity = LocalContext.current.findComponentActivity()
    return hiltViewModel(viewModelStoreOwner = activity)
}

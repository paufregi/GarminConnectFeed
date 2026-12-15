package paufregi.connectfeed.presentation.app.renpho

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import paufregi.connectfeed.core.usecases.RenphoSignIn
import paufregi.connectfeed.presentation.ui.models.Status
import javax.inject.Inject

@HiltViewModel
class RenphoViewModel @Inject constructor(
    private val signIn: RenphoSignIn,
) : ViewModel() {

    private val _state = MutableStateFlow(RenphoState())

    val state = _state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(1000L), _state.value)

    internal fun injectState(state: RenphoState) {
        _state.value = state
    }

    fun onAction(action: RenphoAction) {
        when (action) {
            is RenphoAction.SetUsername -> _state.update { it.copy(username = action.username) }
            is RenphoAction.SetPassword -> _state.update { it.copy(password = action.password) }
            is RenphoAction.ShowPassword -> _state.update { it.copy(showPassword = action.showPassword) }
            is RenphoAction.Reset -> _state.update { RenphoState() }
            is RenphoAction.SignIn -> signInAction()
        }
    }

    private fun signInAction() = viewModelScope.launch {
        _state.update { it.copy(status = Status.Loading) }
        signIn(state.value.username, state.value.password)
            .onSuccess { _state.update { it.copy(status = Status.Success()) } }
            .onFailure { r -> _state.update { it.copy(status = Status.Failure(r.message ?: "Something went wrong: unknown error")) } }
    }
}
package com.example.ceylonessence.viewmodels

import retrofit2.HttpException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.IOException
import org.json.JSONObject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ceylonessence.data.User
import com.example.ceylonessence.data.remote.AuthDataRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val ready: Boolean = false
)

class AuthViewModel(private val repo: AuthDataRepository) : ViewModel() {
    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state

    init {
        viewModelScope.launch {
            runCatching { repo.initFromStore() }
            _state.value = _state.value.copy(ready = true)
            repo.currentToken()?.let { me() }
        }
    }

    fun login(email: String, password: String) = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true, error = null)
        runCatching { repo.login(email, password) }
            .onSuccess { _state.value = _state.value.copy(isLoading = false, user = it) }
            .onFailure { _state.value = _state.value.copy(isLoading = false, error = it.message ?: "Login failed") }
    }


    private suspend fun extractErrorMessage(t: Throwable): String =
        when (t) {
            is HttpException -> withContext(Dispatchers.IO) {
                val body = t.response()?.errorBody()?.string()
                body?.let {
                    try {
                        val obj = JSONObject(it)
                        // Laravel returns { "message": "...", "errors": { "email": ["..."], ... } }
                        val msg = obj.optString("message")
                        val errors = obj.optJSONObject("errors")
                        val firstField = errors?.keys()?.asSequence()?.firstOrNull()
                        val firstMsg = firstField?.let { key -> errors.getJSONArray(key).getString(0) }
                        firstMsg ?: msg.ifBlank { "Validation failed (422)" }
                    } catch (_: Exception) { "Validation failed (422)" }
                } ?: "Validation failed (422)"
            }
            is IOException -> "Network error — check connection"
            else -> t.message ?: "Unknown error"
        }

    // then use it in login/register:
    fun register(name: String, email: String, password: String) = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true, error = null)
        runCatching { repo.register(name, email, password) }
            .onSuccess { _state.value = _state.value.copy(isLoading = false, user = it) }
            .onFailure { t ->
                val msg = extractErrorMessage(t)
                _state.value = _state.value.copy(isLoading = false, error = msg)
            }
    }

    fun me() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true, error = null)
        runCatching { repo.me() }
            .onSuccess { _state.value = _state.value.copy(isLoading = false, user = it) }
            .onFailure { _state.value = _state.value.copy(isLoading = false, error = it.message ?: "Session invalid") }
    }

    fun logout() = viewModelScope.launch {
        runCatching { repo.logout() }
        _state.value = AuthState(ready = true)
    }
}

class AuthVMFactory(private val repo: AuthDataRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(repo) as T
    }
}

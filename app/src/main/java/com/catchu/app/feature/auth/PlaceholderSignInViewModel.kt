package com.catchu.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catchu.app.core.network.CatchUApi
import com.catchu.app.core.network.NetworkResult
import com.catchu.app.core.network.model.AuthSession
import com.catchu.app.core.network.model.FacebookSignInRequest
import com.catchu.app.core.network.model.GoogleSignInRequest
import com.catchu.app.core.network.model.OtpRequest
import com.catchu.app.core.network.model.VerifyOtpRequest
import com.catchu.app.core.session.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val FAKE_OTP = "123456"
private const val FAKE_TOKEN = "placeholder"

/**
 * Stand-in for the real sign-in: phone on Day 5, Google on Day 6, Facebook on Day 7. It sends made-up
 * credentials, which only the fake backend of the `mock` flavor accepts.
 *
 * There is nothing to do on success: the app leaves the sign-in screens when the session is saved.
 */
@HiltViewModel
class PlaceholderSignInViewModel @Inject constructor(
    private val api: CatchUApi,
    private val sessionRepository: SessionRepository
) : ViewModel() {
    private val _failed = MutableStateFlow(false)
    val failed: StateFlow<Boolean> = _failed.asStateFlow()

    private var signIn: Job? = null

    fun signInWithPhone(phoneNumber: String) = signIn {
        api.requestOtp(OtpRequest(phoneNumber))
        api.verifyOtp(VerifyOtpRequest(phoneNumber, FAKE_OTP))
    }

    fun signInWithGoogle() = signIn { api.signInWithGoogle(GoogleSignInRequest(FAKE_TOKEN)) }

    fun signInWithFacebook() = signIn { api.signInWithFacebook(FacebookSignInRequest(FAKE_TOKEN)) }

    private fun signIn(request: suspend () -> NetworkResult<AuthSession>) {
        if (signIn?.isActive == true) return
        _failed.value = false
        signIn = viewModelScope.launch {
            _failed.value = try {
                val result = request()
                if (result is NetworkResult.Success) sessionRepository.signIn(result.data)
                result is NetworkResult.Failure
            } catch (_: IOException) {
                true
            }
        }
    }
}

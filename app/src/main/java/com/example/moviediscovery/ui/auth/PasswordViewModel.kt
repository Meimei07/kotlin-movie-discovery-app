package com.example.moviediscovery.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.apiService.authApi
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import kotlin.time.Duration.Companion.milliseconds

data class ForgetPasswordRequest(val email: String)

sealed interface ForgetPasswordUiState {
    object Idle : ForgetPasswordUiState
    object Loading : ForgetPasswordUiState
    object Success : ForgetPasswordUiState
    data class Error(val message: String?) : ForgetPasswordUiState
}

data class VerifyOtpRequest(val email: String, val otp: String)

sealed interface VerifyOtpUiState {
    object Idle : VerifyOtpUiState
    object Loading : VerifyOtpUiState
    object Success : VerifyOtpUiState
    data class Error(val message: String?) : VerifyOtpUiState
}

data class ResetPasswordRequest(
    val email: String,
    val otp: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirm: String
)

sealed interface ResetPasswordUiState {
    object Idle : ResetPasswordUiState
    object Loading : ResetPasswordUiState
    object Success : ResetPasswordUiState
    data class Error(val message: String?) : ResetPasswordUiState
}

class PasswordViewModel: ViewModel() {
    // Forget password
    private val _forgetPasswordUiState = MutableStateFlow<ForgetPasswordUiState>(
        ForgetPasswordUiState.Idle)
    val forgetPasswordUiState: StateFlow<ForgetPasswordUiState> = _forgetPasswordUiState.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()

    // Verify otp
    private val _verifyOtpUiState = MutableStateFlow<VerifyOtpUiState>(
        VerifyOtpUiState.Idle)
    val verifyOtpUiState: StateFlow<VerifyOtpUiState> = _verifyOtpUiState.asStateFlow()

    private val _otp = MutableStateFlow("")
    val otp: StateFlow<String> = _otp.asStateFlow()

    private val _otpError = MutableStateFlow<String?>(null)
    val otpError: StateFlow<String?> = _otpError.asStateFlow()

    // Reset password
    private val _resetPasswordUiState = MutableStateFlow<ResetPasswordUiState>(
        ResetPasswordUiState.Idle)
    val resetPasswordUiState: StateFlow<ResetPasswordUiState> = _resetPasswordUiState.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _passwordConfirm = MutableStateFlow("")
    val passwordConfirm: StateFlow<String> = _passwordConfirm.asStateFlow()

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError.asStateFlow()

    private val _passwordConfirmError = MutableStateFlow<String?>(null)
    val passwordConfirmError: StateFlow<String?> = _passwordConfirmError.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _email.value = newEmail
    }

    fun onOtpChange(newOtp: String) {
        _otp.value = newOtp
    }

    fun onPasswordChange(newPassword: String) {
        _password.value = newPassword
    }

    fun onPasswordConfirmChange(newPasswordConfirm: String) {
        _passwordConfirm.value = newPasswordConfirm
    }

    fun forgetPassword() {
        if(_email.value.isEmpty()) {
            _emailError.value = "Email is required."

            viewModelScope.launch {
                delay(5000.milliseconds)
                _emailError.value = null
            }
            return
        }

        _forgetPasswordUiState.value = ForgetPasswordUiState.Loading
        resetErrorFields()

        viewModelScope.launch {
            try {
                val res = authApi.forgetPassword(ForgetPasswordRequest(_email.value))

                if(res.success) {
                    _forgetPasswordUiState.value = ForgetPasswordUiState.Success
                } else {
                    _forgetPasswordUiState.value = ForgetPasswordUiState.Error(res.message?.ifEmpty { "Forget password failed" })
                }
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string()

                _emailError.value = JSONObject(body).optJSONObject("errors")?.optJSONArray("email")?.optString(0)

                val msg = JSONObject(body).optString("message", "Request failed")
                _forgetPasswordUiState.value = ForgetPasswordUiState.Error(msg ?: "Something went wrong")

                delay(5000.milliseconds)
                resetErrorFields()
                _forgetPasswordUiState.value = ForgetPasswordUiState.Idle
            } catch (e: Exception) {
                _forgetPasswordUiState.value = ForgetPasswordUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun verifyOtp() {
        if(_otp.value.isEmpty()) {
            _otpError.value = "OTP is required."

            viewModelScope.launch {
                delay(5000.milliseconds)
                _otpError.value = null
            }
            return
        }

        _verifyOtpUiState.value = VerifyOtpUiState.Loading
        resetErrorFields()

        viewModelScope.launch {
            try {
                val res = authApi.verifyOtp(VerifyOtpRequest(_email.value, _otp.value))

                if(res.success) {
                    _verifyOtpUiState.value = VerifyOtpUiState.Success
                } else {
                    _verifyOtpUiState.value = VerifyOtpUiState.Error(res.message?.ifEmpty { "Verify OTP failed" })
                }
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string()

                _otpError.value = JSONObject(body).optJSONObject("errors")?.optJSONArray("otp")?.optString(0)

                val msg = JSONObject(body).optString("message", "Request failed")
                _verifyOtpUiState.value = VerifyOtpUiState.Error(msg ?: "Something went wrong")

                delay(5000.milliseconds)
                resetErrorFields()
                _verifyOtpUiState.value = VerifyOtpUiState.Idle
            } catch (e: Exception) {
                _verifyOtpUiState.value = VerifyOtpUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun resetPassword() {
        if(_password.value.isEmpty()) {
            _passwordError.value = "New password is required."

            viewModelScope.launch {
                delay(5000.milliseconds)
                _passwordError.value = null
            }
        }
        if(_passwordConfirm.value.isEmpty()) {
            _passwordConfirmError.value = "Confirm password is required."

            viewModelScope.launch {
                delay(5000.milliseconds)
                _passwordConfirmError.value = null
            }
            return
        }

        _resetPasswordUiState.value = ResetPasswordUiState.Loading
        resetErrorFields()

        viewModelScope.launch {
            try {
                val payload = ResetPasswordRequest(
                    _email.value,
                    _otp.value,
                    _password.value,
                    _passwordConfirm.value,
                )
                val res = authApi.resetPassword(payload)

                if(res.success) {
                    _resetPasswordUiState.value = ResetPasswordUiState.Success
                } else {
                    _resetPasswordUiState.value = ResetPasswordUiState.Error(res.message?.ifEmpty { "Reset password failed" })
                }
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string()

                _passwordError.value = JSONObject(body).optJSONObject("errors")?.optJSONArray("password")?.optString(0)
                _passwordConfirmError.value = JSONObject(body).optJSONObject("errors")?.optJSONArray("password_confirmation")?.optString(0)

                val msg = JSONObject(body).optString("message", "Request failed")
                _resetPasswordUiState.value = ResetPasswordUiState.Error(msg ?: "Something went wrong")

                delay(5000.milliseconds)
                resetErrorFields()
                _resetPasswordUiState.value = ResetPasswordUiState.Idle
            } catch (e: Exception) {
                _resetPasswordUiState.value = ResetPasswordUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun resetErrorFields() {
        _emailError.value           = null
        _otpError.value             = null
        _passwordError.value        = null
        _passwordConfirmError.value = null
    }

    fun resetUiStates() {
        _forgetPasswordUiState.value = ForgetPasswordUiState.Idle
        _verifyOtpUiState.value      = VerifyOtpUiState.Idle
        _resetPasswordUiState.value  = ResetPasswordUiState.Idle
    }

    fun resetOtpFields() {
        _otp.value      = ""
        _otpError.value = null
    }

    fun resetPasswordFields() {
        _password.value        = ""
        _passwordConfirm.value = ""
        _passwordError.value        = null
        _passwordConfirmError.value = null
    }

    fun resetAll() {
        _email.value           = ""
        _otp.value             = ""
        _password.value        = ""
        _passwordConfirm.value = ""

        resetErrorFields()
        resetUiStates()
    }
}
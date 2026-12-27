package com.ziademad.in_time.ui.signing.utils

import android.annotation.SuppressLint
import android.os.CountDownTimer
import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import java.util.concurrent.TimeUnit

object AuthValidator {

    fun validateUsername(username: String): String {

        if (username.isBlank()) {
            return USERNAME_IS_EMPTY
        }

        if (username.length < 3) {
            return USERNAME_MUST_BE_CHARACTERS_OR_MORE
        }

        return VALIDATED
    }

    fun validateEmail(email: String): String {

        if (email.isBlank()) {
            return EMAIL_IS_EMPTY
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return PLEASE_ENTER_VALIDATE_EMAIL
        }

        return VALIDATED
    }

    fun validatePhone(phone: String): String {

        if (phone.isBlank()) {
            return PHONE_IS_EMPTY
        }

        if (!Patterns.PHONE.matcher(phone).matches() || phone.length < 11) {
            return PLEASE_ENTER_VALIDATE_PHONE_MUST_BE_11_CHARACTERS
        }

        return VALIDATED
    }

    fun validatePassword(password: String): String {

        if (password.isBlank()) {
            return PASSWORD_IS_EMPTY
        }

        if (password.length < 8) {
            return PASSWORD_MUST_BE_8_CHARACTERS_AT_LEAST
        }

        if (!password.any { it.isDigit() }) {
            return PASSWORD_MUST_CONTAIN_A_NUMBER_AT_LEAST
        }

        if (!password.any { it.isUpperCase() }) {
            return PASSWORD_MUST_CONTAIN_AN_UPPERCASE_LETTER_AT_LEAST
        }

        if (!password.any { it.isLowerCase() }) {
            return PASSWORD_MUST_CONTAIN_A_LOWERCASE_LETTER_AT_LEAST
        }

        if (!password.any { it in "!@#$%^&*()" }) {
            return PASSWORD_MUST_CONTAIN_A_SPACIAL_CHARACTER_AT_LEAST
        }

        return VALIDATED
    }

    fun passwordsMatch(password: String, confirmPassword: String): String {

        if (password != confirmPassword) {
            return PASSWORD_MUST_BE_MATCH
        }

        return VALIDATED
    }

    fun validateOTPCode(otpCode: String): String {

        if (otpCode.isBlank()) {
            return OTP_CODE_IS_EMPTY
        }

        if (otpCode.length != 4) {
            return OTP_CODE_MUST_BE__DIGITS
        }

        return VALIDATED
    }

    const val MILLIS_IN_FUTURE = 5 * 60 * 1000 // 5 minutes in milliseconds
    const val COUNT_DOWN_INTERVAL = 1000 // 1 second in milliseconds

    val timer: LiveData<String>
        field = MutableLiveData("05:00")

    private val countDownTimer =
        object : CountDownTimer(MILLIS_IN_FUTURE.toLong(), COUNT_DOWN_INTERVAL.toLong()) {
            @SuppressLint("DefaultLocale")
            override fun onTick(millisUntilFinished: Long) {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)
                val seconds =
                    TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) - TimeUnit.MINUTES.toSeconds(
                        minutes
                    )
                timer.postValue(String.format("in %02d:%02d", minutes, seconds))
            }

            override fun onFinish() {
                timer.postValue("Now")
            }
        }

    fun startTimer() {
        countDownTimer.start()
    }

    private const val USERNAME_IS_EMPTY = "Username is empty"
    private const val USERNAME_MUST_BE_CHARACTERS_OR_MORE = "Username must be 3 characters or more"
    private const val EMAIL_IS_EMPTY = "Email is empty"
    private const val PLEASE_ENTER_VALIDATE_EMAIL = "Please enter a validate email"
    private const val PHONE_IS_EMPTY = "Phone is empty"
    private const val PLEASE_ENTER_VALIDATE_PHONE_MUST_BE_11_CHARACTERS =
        "Please enter a validate phone must be 11 characters"
    private const val PASSWORD_IS_EMPTY = "Password is empty"
    private const val PASSWORD_MUST_BE_8_CHARACTERS_AT_LEAST =
        "Password must be 8 characters at least"
    private const val PASSWORD_MUST_CONTAIN_AN_UPPERCASE_LETTER_AT_LEAST =
        "Password must contain an uppercase letter at least"
    private const val PASSWORD_MUST_CONTAIN_A_LOWERCASE_LETTER_AT_LEAST =
        "Password must contain a lowercase letter at least"
    private const val PASSWORD_MUST_CONTAIN_A_NUMBER_AT_LEAST =
        "Password must contain a number at least"
    private const val PASSWORD_MUST_CONTAIN_A_SPACIAL_CHARACTER_AT_LEAST =
        "Password must contain a special character at least { !@#$%^&*() }"
    private const val PASSWORD_MUST_BE_MATCH = "Password must be match"
    private const val OTP_CODE_IS_EMPTY = "OTP code is empty"
    private const val OTP_CODE_MUST_BE__DIGITS = "OTP must be 4 digits"
    const val VALIDATED = "validated"
}
package com.filmiduniya.rewards

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.View
import android.widget.*
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var layout: LinearLayout
    private lateinit var phoneInput: EditText
    private lateinit var otpInput: EditText
    private lateinit var message: TextView

    private var verificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        if (auth.currentUser != null) {
            showHome()
        } else {
            showLogin()
        }
    }

    private fun setupLayout(title: String) {
        layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(35, 45, 35, 35)
        layout.setBackgroundColor(Color.rgb(18, 19, 31))

        val heading = TextView(this)
        heading.text = title
        heading.textSize = 27f
        heading.setTextColor(Color.rgb(255, 190, 60))
        heading.setPadding(0, 20, 0, 30)
        layout.addView(heading)

        setContentView(layout)
    }

    private fun showLogin() {
        setupLayout("FILMI DUNIYA REWARDS")

        val subtitle = TextView(this)
        subtitle.text = "Login with your mobile number"
        subtitle.textSize = 18f
        subtitle.setTextColor(Color.WHITE)
        layout.addView(subtitle)

        phoneInput = EditText(this)
        phoneInput.hint = "Mobile number with country code"
        phoneInput.setTextColor(Color.WHITE)
        phoneInput.setHintTextColor(Color.LTGRAY)
        phoneInput.inputType = 3
        phoneInput.setSingleLine(true)
        phoneInput.setPadding(15, 20, 15, 20)
        layout.addView(phoneInput)

        val sendButton = Button(this)
        sendButton.text = "SEND OTP"
        layout.addView(sendButton)

        otpInput = EditText(this)
        otpInput.hint = "Enter 6 digit OTP"
        otpInput.setTextColor(Color.WHITE)
        otpInput.setHintTextColor(Color.LTGRAY)
        otpInput.inputType = 2
        otpInput.setSingleLine(true)
        otpInput.setPadding(15, 20, 15, 20)
        layout.addView(otpInput)

        val verifyButton = Button(this)
        verifyButton.text = "VERIFY OTP"
        layout.addView(verifyButton)

        message = TextView(this)
        message.setTextColor(Color.YELLOW)
        message.textSize = 15f
        layout.addView(message)

        sendButton.setOnClickListener {
            val phone = phoneInput.text.toString().trim()

            if (!phone.matches(Regex("^\\+[1-9][0-9]{7,14}$"))) {
                message.text = "Enter number with country code, e.g. +919876543210"
            } else {
                sendOtp(phone)
            }
        }

        verifyButton.setOnClickListener {
            val code = otpInput.text.toString().trim()
            val id = verificationId

            if (id == null || code.length != 6) {
                message.text = "Enter the 6 digit OTP received on your phone"
            } else {
                val credential =
                    PhoneAuthProvider.getCredential(id, code)
                signIn(credential)
            }
        }
    }

    private fun sendOtp(phone: String) {
        message.text = "Sending OTP..."

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(
                credential: PhoneAuthCredential
            ) {
                signIn(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                message.text = "OTP error: ${e.localizedMessage}"
            }

            override fun onCodeSent(
                id: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                verificationId = id
                resendToken = token
                message.text = "OTP sent. Please check your phone."
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun signIn(credential: PhoneAuthCredential) {
        message.text = "Verifying..."

        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    showHome()
                } else {
                    message.text =
                        "Login failed: ${task.exception?.localizedMessage}"
                }
            }
    }

    private fun showHome() {
        setupLayout("WELCOME TO FILMI DUNIYA")

        val user = TextView(this)
        user.text = "Mobile login successful!"
        user.textSize = 20f
        user.setTextColor(Color.WHITE)
        layout.addView(user)

        val categories = listOf(
            "🎬 Bollywood Quiz",
            "🌎 Hollywood Quiz",
            "⭐ South Indian Quiz"
        )

        categories.forEach { category ->
            val button = Button(this)
            button.text = category
            layout.addView(button)
        }

        val logout = Button(this)
        logout.text = "LOGOUT"
        layout.addView(logout)

        logout.setOnClickListener {
            auth.signOut()
            showLogin()
        }
    }
}

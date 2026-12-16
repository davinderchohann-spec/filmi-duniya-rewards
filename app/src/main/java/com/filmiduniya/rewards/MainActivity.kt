
package com.filmiduniya.rewards

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {

    private var auth: FirebaseAuth? = null
    private lateinit var layout: LinearLayout
    private lateinit var phoneInput: EditText
    private lateinit var otpInput: EditText
    private lateinit var message: TextView
    private lateinit var sendButton: Button
    private var verificationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            FirebaseApp.initializeApp(this)
            auth = FirebaseAuth.getInstance()

            if (auth?.currentUser != null) {
                showHome()
            } else {
                showLogin()
            }
        } catch (e: Exception) {
            showError("Firebase initialization failed: ${e.message}")
        }
    }

    private fun setupLayout(title: String) {
        layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(35, 45, 35, 35)
            setBackgroundColor(Color.rgb(18, 19, 31))
        }

        val heading = TextView(this).apply {
            text = title
            textSize = 27f
            setTextColor(Color.rgb(255, 190, 60))
            setPadding(0, 20, 0, 30)
        }

        layout.addView(heading)
        setContentView(layout)
    }

    private fun showError(error: String) {
        setupLayout("FILMI DUNIYA REWARDS")
        val text = TextView(this).apply {
            this.text = error
            textSize = 16f
            setTextColor(Color.YELLOW)
        }
        layout.addView(text)
    }

    private fun showLogin() {
        setupLayout("FILMI DUNIYA REWARDS")

        val subtitle = TextView(this).apply {
            text = "Login with your mobile number"
            textSize = 18f
            setTextColor(Color.WHITE)
        }
        layout.addView(subtitle)

        phoneInput = EditText(this).apply {
            hint = "Enter 10 digit mobile number"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            inputType = 3
            setSingleLine(true)
            setPadding(15, 20, 15, 20)
            maxLength = 10
        }
        layout.addView(phoneInput)

        sendButton = Button(this).apply {
            text = "SEND OTP"
        }
        layout.addView(sendButton)

        otpInput = EditText(this).apply {
            hint = "Enter 6 digit OTP"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            inputType = 2
            setSingleLine(true)
            setPadding(15, 20, 15, 20)
            maxLength = 6
        }
        layout.addView(otpInput)

        val verifyButton = Button(this).apply {
            text = "VERIFY OTP"
        }
        layout.addView(verifyButton)

        message = TextView(this).apply {
            setTextColor(Color.YELLOW)
            textSize = 15f
            setPadding(0, 15, 0, 0)
        }
        layout.addView(message)

        sendButton.setOnClickListener {
            val digits = phoneInput.text.toString().trim()

            if (!digits.matches(Regex("^[0-9]{10}$"))) {
                message.text = "Please enter a valid 10 digit mobile number."
            } else {
                sendOtp("+91$digits")
            }
        }

        verifyButton.setOnClickListener {
            val code = otpInput.text.toString().trim()
            val id = verificationId

            if (id == null || !code.matches(Regex("^[0-9]{6}$"))) {
                message.text = "Enter the 6 digit OTP first."
            } else {
                try {
                    val credential =
                        PhoneAuthProvider.getCredential(id, code)
                    signIn(credential)
                } catch (e: Exception) {
                    message.text = "Verification error: ${e.message}"
                }
            }
        }
    }

    private fun sendOtp(phone: String) {
        val firebaseAuth = auth

        if (firebaseAuth == null) {
            message.text = "Firebase is not initialized."
            return
        }

        sendButton.isEnabled = false
        message.text = "Sending OTP..."

        try {
            val callbacks =
                object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                    override fun onVerificationCompleted(
                        credential: PhoneAuthCredential
                    ) {
                        signIn(credential)
                    }

                    override fun onVerificationFailed(
                        e: FirebaseException
                    ) {
                        runOnUiThread {
                            sendButton.isEnabled = true
                            message.text =
                                "OTP Error: ${e.localizedMessage}"
                        }
                    }

                    override fun onCodeSent(
                        id: String,
                        token: PhoneAuthProvider.ForceResendingToken
                    ) {
                        runOnUiThread {
                            verificationId = id
                            sendButton.isEnabled = true
                            message.text =
                                "OTP sent successfully. Check your SMS."
                        }
                    }
                }

            val options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(callbacks)
                .build()

            PhoneAuthProvider.verifyPhoneNumber(options)

        } catch (e: Exception) {
            sendButton.isEnabled = true
            message.text = "Could not send OTP: ${e.localizedMessage}"
        }
    }

    private fun signIn(credential: PhoneAuthCredential) {
        try {
            val firebaseAuth = auth ?: return

            message.text = "Verifying OTP..."

            firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        showHome()
                    } else {
                        message.text =
                            "Login failed: ${task.exception?.localizedMessage}"
                    }
                }
        } catch (e: Exception) {
            message.text = "Login error: ${e.localizedMessage}"
        }
    }

    private fun showHome() {
        setupLayout("WELCOME TO FILMI DUNIYA")

        val user = TextView(this).apply {
            text = "Mobile login successful!"
            textSize = 20f
            setTextColor(Color.WHITE)
        }
        layout.addView(user)

        listOf(
            "Bollywood Quiz",
            "Hollywood Quiz",
            "South Indian Quiz"
        ).forEach {
            val button = Button(this)
            button.text = it
            layout.addView(button)
        }

        val logout = Button(this).apply {
            text = "LOGOUT"
        }
        layout.addView(logout)

        logout.setOnClickListener {
            auth?.signOut()
            verificationId = null
            showLogin()
        }
    }
}

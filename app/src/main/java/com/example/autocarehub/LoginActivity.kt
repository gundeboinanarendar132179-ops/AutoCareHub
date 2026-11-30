
package com.example.autocarehub

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var phoneInput: EditText
    private lateinit var otpInput: EditText
    private lateinit var status: TextView

    private var verificationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        phoneInput = findViewById(R.id.etPhoneNumber)
        otpInput = findViewById(R.id.etOtp)
        status = findViewById(R.id.tvStatus)

        findViewById<Button>(R.id.btnSendOtp).setOnClickListener {
            sendOtp()
        }

        findViewById<Button>(R.id.btnVerifyOtp).setOnClickListener {
            verifyOtp()
        }
    }

    private fun sendOtp() {
        val phone = phoneInput.text.toString().trim()

        if (!phone.matches(Regex("^\\+[1-9]\\d{7,14}$"))) {
            phoneInput.error = "Enter number with country code, e.g. +919876543210"
            return
        }

        status.text = "Sending OTP..."

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(object :
                PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                override fun onVerificationCompleted(
                    credential: com.google.firebase.auth.PhoneAuthCredential
                ) {
                    signIn(credential)
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    status.text = "Failed: ${e.localizedMessage}"
                }

                override fun onCodeSent(
                    id: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    verificationId = id
                    status.text = "OTP sent. Check your messages."
                }
            })
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun verifyOtp() {
        val id = verificationId

        if (id == null) {
            status.text = "Please send OTP first."
            return
        }

        val code = otpInput.text.toString().trim()

        if (!code.matches(Regex("^\\d{6}$"))) {
            otpInput.error = "Enter the 6-digit OTP"
            return
        }

        val credential =
            PhoneAuthProvider.getCredential(id, code)

        signIn(credential)
    }

    private fun signIn(
        credential: com.google.firebase.auth.PhoneAuthCredential
    ) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(
                        this,
                        "Login successful!",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(
                        Intent(this, MainActivity::class.java)
                    )
                    finish()
                } else {
                    status.text =
                        "Login failed: ${task.exception?.localizedMessage}"
                }
            }
    }
}

package com.example.upispeaker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var helpText: TextView
    private lateinit var senderInput: EditText
    private lateinit var btnSaveSender: Button
    private lateinit var btnRequestPerms: Button
    private lateinit var btnTestSpeak: Button

    // ask for RECEIVE_SMS and READ_SMS at runtime
    private val requestPermsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val grantedAll = result.values.all { it == true }
        if (grantedAll) {
            Toast.makeText(this, "SMS permissions granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "SMS permissions NOT granted", Toast.LENGTH_SHORT).show()
        }
        refreshStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        helpText = findViewById(R.id.helpText)
        senderInput = findViewById(R.id.senderInput)
        btnSaveSender = findViewById(R.id.btnSaveSender)
        btnRequestPerms = findViewById(R.id.btnRequestPerms)
        btnTestSpeak = findViewById(R.id.btnTestSpeak)

        // Load saved sender ID into the input field
        senderInput.setText(Prefs.getSenderId(this))

        btnSaveSender.setOnClickListener {
            val entered = senderInput.text.toString().trim()
            if (entered.isEmpty()) {
                Toast.makeText(this, "Enter sender ID first", Toast.LENGTH_SHORT).show()
            } else {
                Prefs.saveSenderId(this, entered)
                Toast.makeText(this, "Saved sender: $entered", Toast.LENGTH_SHORT).show()
                refreshStatus()
            }
        }

        btnRequestPerms.setOnClickListener {
            requestSmsPermissions()
        }

        btnTestSpeak.setOnClickListener {
            TtsSingleton.speak(
                applicationContext,
                "Test. Payment received. One hundred rupees."
            )
        }

        refreshStatus()
    }

    private fun refreshStatus() {
        val sender = Prefs.getSenderId(this)
        val hasPerms = hasSmsPermissions()
        statusText.text = "Watching sender: $sender\nSMS permission: $hasPerms"
    }

    private fun hasSmsPermissions(): Boolean {
        val receiveOk = ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.RECEIVE_SMS
        ) == PackageManager.PERMISSION_GRANTED

        val readOk = ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED

        return receiveOk && readOk
    }

    private fun requestSmsPermissions() {
        val permsToAsk = mutableListOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS
        )

        // On Android 13+ you *might* also want POST_NOTIFICATIONS if you later show notifications,
        // but we don't need that for pure TTS.

        requestPermsLauncher.launch(permsToAsk.toTypedArray())
    }
}

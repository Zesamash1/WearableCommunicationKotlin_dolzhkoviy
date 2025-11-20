package com.example.wearablecommunication

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity // Для Wear OS краще використовувати ComponentActivity
import androidx.core.content.ContextCompat // Для правильної реєстрації ресивера

class MainActivity : ComponentActivity() {

    private lateinit var infoTextView: TextView

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val type = intent?.getStringExtra("type")
            val content = intent?.getStringExtra("content")

            infoTextView.text = "Отримано ($type):\n$content"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        infoTextView = findViewById(R.id.wear_info_text_view)
    }

    override fun onResume() {
        super.onResume()
        // Реєстрація з урахуванням версії Android (безпека)
        val filter = IntentFilter("WEAR_UPDATE_EVENT")
        ContextCompat.registerReceiver(
            this,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(receiver)
    }
}
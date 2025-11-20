package com.example.wearablecommunication

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date
class MainActivity : AppCompatActivity() {

    private lateinit var statusTextView: TextView
    private val messagePath = "/my_message_path"
    private val dataPath = "/my_data_path"
    private val dataKey = "my_data_key"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusTextView = findViewById(R.id.phone_status_text_view)

        findViewById<Button>(R.id.send_message_button).setOnClickListener {
            sendMessageToWear()
        }

        findViewById<Button>(R.id.sync_data_button).setOnClickListener {
            sendDataToWear()
        }
    }

    // MessageClient (для коротких команд)
    private fun sendMessageToWear() {
        lifecycleScope.launch {
            try {
                val nodes = Wearable.getNodeClient(this@MainActivity).connectedNodes.await()
                if (nodes.isEmpty()) {
                    statusTextView.text = "Статус: Немає підключених годинників"
                    return@launch
                }

                nodes.forEach { node ->
                    Wearable.getMessageClient(this@MainActivity).sendMessage(
                        node.id,
                        messagePath,
                        "Привіт з телефону!".toByteArray()
                    ).await()
                }
                statusTextView.text = "Статус: Повідомлення надіслано!"
            } catch (e: Exception) {
                statusTextView.text = "Помилка: ${e.message}"
            }
        }
    }

    // DataClient (для синхронізації даних)
    private fun sendDataToWear() {
        lifecycleScope.launch {
            try {
                // Додаємо timestamp, щоб дані завжди змінювались і тригер спрацьовував
                val timestamp = Date().time.toString()

                val putDataReq = PutDataMapRequest.create(dataPath).run {
                    dataMap.putString(dataKey, "Дані оновлено: $timestamp")
                    asPutDataRequest().setUrgent()
                }

                Wearable.getDataClient(this@MainActivity).putDataItem(putDataReq).await()
                statusTextView.text = "Статус: Дані синхронізовано ($timestamp)!"
            } catch (e: Exception) {
                statusTextView.text = "Помилка даних: ${e.message}"
            }
        }
    }
}
package com.example.wearablecommunication

import android.content.Intent
import android.util.Log
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WearableMessageListenerService : WearableListenerService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    // Обробка повідомлень (MessageClient)
    override fun onMessageReceived(messageEvent: MessageEvent) {
        super.onMessageReceived(messageEvent)
        // Перевіряємо шлях повідомлення
        if (messageEvent.path == "/my_message_path") {
            val message = String(messageEvent.data)
            Log.d("WearService", "Message received: $message")
            // Відправляємо дані в Activity, щоб показати на екрані
            broadcastToActivity("MESSAGE", message)
        }
    }
    //  Обробка даних (DataClient)
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        super.onDataChanged(dataEvents)
        for (event in dataEvents) {
            // Перевіряємо, чи це зміна даних і чи правильний шлях
            if (event.type == DataEvent.TYPE_CHANGED && event.dataItem.uri.path == "/my_data_path") {
                val dataMapItem = DataMapItem.fromDataItem(event.dataItem)
                val data = dataMapItem.dataMap.getString("my_data_key")
                Log.d("WearService", "Data changed: $data")
                broadcastToActivity("DATA", data ?: "No data")
            }
        }
    }
    // Допоміжна функція для відправки даних в Activity
    private fun broadcastToActivity(type: String, content: String) {
        val intent = Intent("WEAR_UPDATE_EVENT").apply {
            putExtra("type", type)
            putExtra("content", content)
            setPackage(packageName) // Це важливо для безпеки
        }
        sendBroadcast(intent)
    }
}
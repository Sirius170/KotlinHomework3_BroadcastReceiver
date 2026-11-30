
package com.example.lab13

import android.app.Service
import android.content.Intent
import android.os.IBinder

class MyService : Service() {

    private var channel = ""
    private lateinit var thread: Thread

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        // 取得傳入的頻道
        channel = intent?.getStringExtra("channel") ?: ""

        // 儲存本次頻道，避免 Thread 讀取到改變後的值
        val currentChannel = channel

        // 立即傳送歡迎訊息
        sendBroadcast(
            currentChannel,
            when (currentChannel) {
                "music" -> "歡迎來到音樂頻道"
                "new" -> "歡迎來到新聞頻道"
                "sport" -> "歡迎來到體育頻道"
                else -> "頻道錯誤"
            }
        )

        // 中斷上一個仍在執行的 Thread
        if (::thread.isInitialized && thread.isAlive) {
            thread.interrupt()
        }

        // 建立新的 Thread
        thread = Thread {

            try {
                // 延遲三秒
                Thread.sleep(3000)

                // 傳送延遲訊息
                sendBroadcast(
                    currentChannel,
                    when (currentChannel) {
                        "music" -> "即將播放本月TOP10音樂"
                        "new" -> "即將為您提供獨家新聞"
                        "sport" -> "即將播報本週NBA賽事"
                        else -> "頻道錯誤"
                    }
                )

            } catch (e: InterruptedException) {
                // Thread 被中斷時，不再傳送延遲訊息
            }
        }

        // 啟動 Thread
        thread.start()

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // 傳送指定頻道的廣播
    private fun sendBroadcast(channel: String, msg: String) {

        val broadcastIntent = Intent(channel)
        broadcastIntent.putExtra("msg", msg)

        sendBroadcast(broadcastIntent)
    }
}

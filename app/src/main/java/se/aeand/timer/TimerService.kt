package se.aeand.timer

import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat

class TimerService : Service() {
    private val id = 333

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            Actions.START.toString() -> start(intent?.getIntExtra("time", 0) ?: -1)
            Actions.STOP.toString() -> stopSelf()
            Actions.UPDATE.toString() -> update(intent?.getIntExtra("time", 0) ?: -1)
        }

        return super.onStartCommand(intent, flags, startId)
    }

    override fun onDestroy() {
        stopSelf()
        super.onDestroy()
    }

    enum class Actions {
        START, STOP, UPDATE
    }

    private fun start(time: Int) {
        val notification = NotificationCompat.Builder(this, "TIMER_CHANNEL")
            .setSmallIcon(R.drawable.ic_launcher_background)
            .setContentTitle("Timer")
            .setContentText("time left: $time") //TODO format time
            .setSubText("time: $time")
            .setOngoing(true)
            .build()
        startForeground(id, notification)
    }

    private fun update(time: Int) {
        val notification = NotificationCompat.Builder(this, "TIMER_CHANNEL")
            .setSmallIcon(R.drawable.ic_launcher_background)
            .setContentTitle("Timer")
            .setContentText("time left: $time") //TODO format time
            .setSubText("time: $time")
            .setOngoing(true)
            .build()

        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(13, notification)
    }
}
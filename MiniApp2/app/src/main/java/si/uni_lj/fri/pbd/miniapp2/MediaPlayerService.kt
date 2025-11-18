package si.uni_lj.fri.pbd.miniapp2

import android.annotation.SuppressLint
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.Binder
import android.os.IBinder
import java.io.IOException
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.graphics.Color
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import android.content.Context
import android.content.res.Resources
import android.os.Environment
import si.uni_lj.fri.pbd.miniapp2.MainActivity
import si.uni_lj.fri.pbd.miniapp2.R
import java.io.File
import kotlin.random.Random

class MediaPlayerService : Service() {

    private lateinit var mediaPlayer: MediaPlayer

    inner class MediaPlayerBinder : Binder() {
        val service: MediaPlayerService
            get() = this@MediaPlayerService
    }

    companion object {
        private val TAG: String? = MediaPlayerService::class.simpleName
        const val ACTION_PLAY_PAUSE = "play_pause_service"
        const val ACTION_EXIT = "exit_service"
        const val ACTION_STOP = "stop_service"
        const val ACTION_START = "start_service"
        private const val channelID = "background_timer"
        const val NOTIFICATION_ID = 1;
    }

    var isSongDownloaded = false

    private var serviceBinder:MediaPlayerBinder = MediaPlayerBinder()
    var isSongPlaying = false
        private set

    private var startTime: Long = 0
    private var endTime: Long = 0
    private var currentTime: Long = 0
    private var isMediaPlayerPrepared = false
    var isTimerRunning = false
    var currentPesna = "/"
    var downloadedSong = 0

    private var progress = 0

    var stopNotificationClick = false
    var exitNotificationClick = false

    override fun onBind(intent: Intent): IBinder {
        return serviceBinder
    }

    var songResourceIds =arrayOf(R.raw.swalla, R.raw.winter, R.raw.moscowmoscow)
    fun getRandomSongResourceId(): Int {
        if(isSongDownloaded == false) {
            return songResourceIds.random()
        } else  return downloadedSong
    }

    fun getSongTitle(context: Context, resourceId: Int): String {
        return try {
            context.resources.getResourceEntryName(resourceId)
        } catch (e: Resources.NotFoundException) {
            "Unknown Title"
        }
    }

    override fun onCreate() {
        createNotificationChannel()
        val pesna = getRandomSongResourceId()
        if(isSongDownloaded == true) {
            val downloadsDirectory =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val filePath = File(downloadsDirectory, "hit.mp3").path
            mediaPlayer = MediaPlayer().apply {
                setDataSource(filePath)
                prepare()
            }
            currentPesna = "hit"
        } else {
            currentPesna = getSongTitle(this, pesna)
            mediaPlayer = MediaPlayer.create(this, pesna)
        }

    }

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        Log.d(TAG, "Starting service")

        // TODO: check the intent action and if equal to ACTION_STOP, stop the foreground service
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> {
                if (mediaPlayer.isPlaying) {
                    pauseMediaPlayer()
                    pauseTimer()
                } else {
                    startMediaPlayer()
                    startTimer()
                }
            }
            ACTION_STOP ->  {
                stopMediaPlayer()
                stopTimer()
                stopNotificationClick = true
            }
            ACTION_EXIT -> {
                exitNotificationClick = true
                exitMediaPlayer(applicationContext)
            }
        }

        if(intent.action == ACTION_EXIT) {
            stopForeground(true);
            stopSelf();
        }
        return START_STICKY
    }

    fun background() {
        stopForeground(true)
    }

    @SuppressLint("ForegroundServiceType")
    fun foreground() {
        startForeground(NOTIFICATION_ID, createNotification())
    }

    private fun createNotificationChannel() {
        if(Build.VERSION.SDK_INT > Build.VERSION_CODES.O) {
            val name = "Notification Title"
            val descriptionText = "Notification Description"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelID, name, importance).apply {
                description= descriptionText
            }
            val notificationManager: NotificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }


    private fun createNotification(): Notification {

        val actionIntent = Intent(this, MediaPlayerService::class.java)
        val playPausePendingIntent = PendingIntent.getService(this, 0, actionIntent.setAction(ACTION_PLAY_PAUSE), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stopPendingIntent = PendingIntent.getService(this, 1, actionIntent.setAction(ACTION_STOP), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val exitPendingIntent = PendingIntent.getService(this, 2, actionIntent.setAction(ACTION_EXIT), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val builder = NotificationCompat.Builder(this, channelID)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(R.string.notif_text))
            .setProgress(mediaPlayer.duration, mediaPlayer.currentPosition, false)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setChannelId(channelID)
            .addAction(android.R.drawable.ic_media_play,
                "Play/Pause", playPausePendingIntent)
            .addAction(android.R.drawable.ic_media_pause,
                "Stop", stopPendingIntent)
            .addAction(android.R.drawable.ic_lock_power_off,
                "Exit", exitPendingIntent)

        return builder.build()
    }

    fun startMediaPlayer() {
        if (!mediaPlayer.isPlaying) {

            if(isSongDownloaded == true) {
                val downloadsDirectory =
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val filePath = File(downloadsDirectory, "hit.mp3").path
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(filePath)
                    prepare()
                }
                currentPesna = "hit"
                mediaPlayer.start()
                isSongPlaying = true
            } else {
                mediaPlayer.start()
                isSongPlaying = true
            }
        }
        mediaPlayer?.setOnPreparedListener {
            isMediaPlayerPrepared = true
            startTime = System.currentTimeMillis()
        }
        progress = 0
    }

    fun pauseMediaPlayer() {
        if (mediaPlayer.isPlaying) {
            mediaPlayer.pause()
        }
    }

    fun stopMediaPlayer() {
            mediaPlayer.stop()
            mediaPlayer.reset()
            val pesna = getRandomSongResourceId()
            if(isSongDownloaded == true) {
                val downloadsDirectory =
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val filePath = File(downloadsDirectory, "hit.mp3").path
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(filePath)
                    prepare()
                }
                currentPesna = "hit"
            } else {
                currentPesna = getSongTitle(this, pesna)
                mediaPlayer = MediaPlayer.create(this, pesna)
            }
            isSongPlaying = false
            isMediaPlayerPrepared = false
            progress = 0
    }

    fun exitMediaPlayer(context: Context) {
        stopMediaPlayer()
        stopSelf()
        if (context is Activity) {
            context.finishAffinity()
        }
    }

    override fun onDestroy() {
        mediaPlayer.stop()
        mediaPlayer.release()
        super.onDestroy()
    }

    fun startTimer() {
        if (!isSongPlaying) {
            if(currentTime == 0L) {
                startTime = System.currentTimeMillis()

            } else {
                val pausedTime = System.currentTimeMillis() - currentTime
                startTime += pausedTime
            }
            isSongPlaying = true
            isTimerRunning = true
        } else {
            Log.e(MediaPlayerService.TAG, "startTimer request for an already running timer")
        }
    }

    fun pauseTimer() {
        if (isSongPlaying) {
            currentTime = System.currentTimeMillis()
            isSongPlaying = false
            isTimerRunning = false
        } else {
            Log.e(MediaPlayerService.TAG, "stopTimer request for a timer that isn't running")
        }
    }

    fun stopTimer() {
            endTime = System.currentTimeMillis()
            isSongPlaying = false
            isTimerRunning = false
            currentTime = 0L
    }

    fun getSongDuration(): Int {
        return mediaPlayer?.duration ?: 0
    }

    fun elapsedTime(): Long {
        return if (endTime > startTime) (endTime - startTime) / 1000 else (System.currentTimeMillis() - startTime) / 1000
    }

    fun getProgress(): Int {
        if (mediaPlayer.isPlaying) {
            val duration = mediaPlayer.duration
            val currentPosition = mediaPlayer.currentPosition
            progress = (currentPosition.toFloat() / duration.toFloat() * 100).toInt()
        }
        return progress
    }

}
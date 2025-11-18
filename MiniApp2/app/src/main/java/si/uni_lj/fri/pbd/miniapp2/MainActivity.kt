package si.uni_lj.fri.pbd.miniapp2

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.WorkManager
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import si.uni_lj.fri.pbd.miniapp2.MediaPlayerService.Companion.ACTION_START
import si.uni_lj.fri.pbd.miniapp2.databinding.ActivityMainBinding
import java.io.File


class MainActivity : AppCompatActivity() {
    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    private val CHANNEL_ID = "channel_id"
    private val notificationId = 12345

    private val STORAGE_PERMISSION_REQUEST_CODE = 1001


    companion object {
        private val TAG = MainActivity::class.simpleName
        // TODO: Uncomment to get periodic UI updates
        // Message type for the handler
        private const val MSG_UPDATE_TIME = 1
        private const val UPDATE_RATE_MS = 1000L
    }

    private val updateTimeHandler = object : Handler(Looper.getMainLooper()){
        override fun handleMessage(message: Message) {
            if(mediaPlayerService?.stopNotificationClick == true) {
                binding.songTitle.text = getString(R.string.default_song_title)
                binding.songDuration.text = getString(R.string.default_song_duration)
                mediaPlayerService?.stopNotificationClick = false
                funkcija()
            } else
            if (MSG_UPDATE_TIME == message.what) {
                Log.d(TAG, "updating time")
                updateUITimer()
                sendEmptyMessageDelayed(MSG_UPDATE_TIME, UPDATE_RATE_MS)
            }
        }
    }

    private fun funkcija() {
        updateTimeHandler.removeMessages(MSG_UPDATE_TIME)
    }

    private var mediaPlayerService: MediaPlayerService? = null
    private var serviceBound: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        if(File(
                Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_DOWNLOADS
        ), "hit.mp3").exists()) {
            mediaPlayerService?.isSongDownloaded = true
//            binding.buttonMoreHits.isVisible = false
        }

        createNotificationChannel()
        binding.progressBar.getProgressDrawable().setColorFilter(
            Color.WHITE, android.graphics.PorterDuff.Mode.SRC_IN);

        binding.songTitle.text = getString(R.string.default_song_title)
        binding.songDuration.text = getString(R.string.default_song_duration)
        binding.progressBar.progress = 0

        if (!isNotificationPermissionGranted()) {
            requestNotificationPermission()
        }

        if (!isStoragePermissionGranted()) {
            requestStoragePermission()
        }


            val buttonDownload = binding.buttonMoreHits
            buttonDownload.setBackgroundColor(resources.getColor(R.color.moreHitsColor))
            buttonDownload.isEnabled = true

            buttonDownload.setOnClickListener() {
                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.UNMETERED) // WiFi
                    .build()

                val downloadWorkRequest = OneTimeWorkRequestBuilder<DownloadWorker>()
                    .setConstraints(constraints)
                    .build()

                sendNotificationStart()

                WorkManager.getInstance(applicationContext).enqueue(downloadWorkRequest)

                WorkManager.getInstance(this).getWorkInfoByIdLiveData(downloadWorkRequest.id)
                    .observe(this, Observer { workInfo ->
                        if (workInfo != null && workInfo.state == WorkInfo.State.SUCCEEDED) {
                            binding.buttonMoreHits.isVisible = false
                            mediaPlayerService?.isSongDownloaded = true
                        }
                    })
                sendNotificationFinish()
            }

            val buttonPlay = binding.buttonPlay
            val buttonPause = binding.buttonPause
            val buttonStop = binding.buttonStop
            val buttonExit = binding.buttonExit

            buttonPlay.setOnClickListener() {
                playButtonCLick()
            }

            buttonPause.setOnClickListener {
                pauseButtonClick()
            }

            buttonStop.setOnClickListener {
                stopButtonClick()
            }

            buttonExit.setOnClickListener {
                exitButtonClick()
            }

    }


    override fun onDestroy() {
        super.onDestroy()
        stopService(Intent(this, MediaPlayerService::class.java))
    }

    fun playButtonCLick() {
        if(serviceBound) {
            if(mediaPlayerService?.isTimerRunning == false) {
                mediaPlayerService?.startTimer()
            }
                mediaPlayerService?.startMediaPlayer()
                updateUIStartRun()
            binding.songTitle.text = mediaPlayerService?.currentPesna
            mediaPlayerService?.foreground()
        }
        startProgressBarUpdates()
    }

    fun pauseButtonClick() {
        if(serviceBound) {
            if(mediaPlayerService?.isSongPlaying == true) {
                mediaPlayerService?.pauseTimer()
                mediaPlayerService?.pauseMediaPlayer()
                updateTimeHandler.removeMessages(MSG_UPDATE_TIME) ///////////  brisi
//                updateUIStopRun()
            }
        }
    }

    fun stopButtonClick() {
        if(serviceBound) {
            mediaPlayerService?.stopTimer()
//            mediaPlayerService?.pauseMediaPlayer()
            mediaPlayerService?.stopMediaPlayer()

            updateTimeHandler.removeMessages(MSG_UPDATE_TIME)

            binding.songTitle.text = getString(R.string.default_song_title)
            binding.songDuration.text = getString(R.string.default_song_duration)
            binding.progressBar.progress = 0
        }
    }

    fun exitButtonClick() {
        if(serviceBound) {
            mediaPlayerService?.stopTimer()
            updateTimeHandler.removeMessages(MSG_UPDATE_TIME)
            mediaPlayerService?.exitMediaPlayer(this)
        }
    }

    private val connection: ServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(componentName: ComponentName, iBinder: IBinder) {
            val binder = iBinder as MediaPlayerService.MediaPlayerBinder
            mediaPlayerService = binder.service
            mediaPlayerService?.background()
            serviceBound = true
            if (mediaPlayerService?.isSongPlaying == true) {
                updateUIStartRun()
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            serviceBound = false
        }
    }

    override fun onStart() {
        super.onStart()
        val i = Intent(this, MediaPlayerService::class.java)
        i.action = ACTION_START
        startService(i)
        bindService(i, connection, 0);
    }


    private fun updateUIStartRun() {
        // TODO: Uncomment to start periodic UI updates
        updateTimeHandler.sendEmptyMessage(MSG_UPDATE_TIME)
    }

    /**
     * Updates the UI when a run stops
     */
    private fun updateUIStopRun() {
        // TODO: Uncomment to stop periodic UI updates
        updateTimeHandler.removeMessages(MSG_UPDATE_TIME)
//        timer_button.text = getString(R.string.timer_start_button)
    }

fun formatElapsedTime(elapsedTimeInSeconds: Int): String {
    val hours = elapsedTimeInSeconds / 3600
    val minutes = (elapsedTimeInSeconds % 3600) / 60
    val seconds = elapsedTimeInSeconds % 60
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}

    private fun updateUITimer() {
        val elapsedTimeInSeconds = mediaPlayerService?.elapsedTime()?.toInt() ?: 0
        val formattedElapsedTime = formatElapsedTime(elapsedTimeInSeconds)
        val songDuration = mediaPlayerService?.getSongDuration()?.toInt() ?: 0
        val formattedSongDuration = formatElapsedTime(songDuration / 1000) // Convert milliseconds to seconds
        val formattedDurationText = "$formattedElapsedTime / $formattedSongDuration"

        binding.songDuration.text = formattedDurationText

        val progress = if (songDuration != 0) {
            (elapsedTimeInSeconds.toFloat() / songDuration * 100).toInt()
        } else {
            0
        }
        binding.progressBar.progress = progress
    }

    private fun createNotificationChannel() {
        if(Build.VERSION.SDK_INT > Build.VERSION_CODES.O) {
            val name = "Notification Title"
            val descriptionText = "Notification Description"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description= descriptionText
            }
            val notificationManager: NotificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun sendNotificationStart() {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.musicplayer1)
            .setContentTitle("MINI APP 2")
            .setContentText("Download started.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            return
        }
        with(NotificationManagerCompat.from(this)) {
            notify(notificationId, builder.build())
        }

    }
    private fun sendNotificationFinish() {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.musicplayer1)
            .setContentTitle("MINI APP 2")
            .setContentText("Download Finished. The new song is stored in 'downloads'.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            return
        }
        with(NotificationManagerCompat.from(this)) {
            notify(notificationId, builder.build())
        }

    }

    private fun isStoragePermissionGranted(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            android.Manifest.permission.READ_MEDIA_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestStoragePermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(android.Manifest.permission.READ_MEDIA_AUDIO),
            STORAGE_PERMISSION_REQUEST_CODE
        )
    }

    private fun isNotificationPermissionGranted(): Boolean {
        val notificationManager = NotificationManagerCompat.from(this)
        return notificationManager.areNotificationsEnabled()
    }

    private fun requestNotificationPermission() {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        intent.putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        startActivity(intent)
    }

    private fun startProgressBarUpdates() {
        GlobalScope.launch {
            while (serviceBound) {
                if (intent?.action == MediaPlayerService.ACTION_EXIT) {
//                    exitApplication()
                    exitButtonClick()
                }
                val progress = mediaPlayerService?.getProgress() ?: 0

                withContext(Dispatchers.Main) {
                    binding.progressBar.progress = progress
                }
                delay(1000) // Update every second
            }
        }

    }

}
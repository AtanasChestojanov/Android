package si.uni_lj.fri.pbd.miniapp2

import android.Manifest
import android.app.NotificationChannel
import android.content.Context
import android.app.NotificationManager
import android.content.ContentValues
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import android.util.Log
import android.widget.ProgressBar
import androidx.core.app.ServiceCompat.stopForeground
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getSystemService
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream

class DownloadWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    private val context: Context = appContext

    override suspend fun doWork(): Result {
        return try {
            // Check if connected to WiFi
            val isConnectedToWiFi = isWifiConnected()

            if (isConnectedToWiFi) {
                downloadFile()
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading file: ${e.message}")
            Result.failure()
        }
    }

    private suspend fun isWifiConnected(): Boolean {
        return withContext(Dispatchers.Main) {
            val connectivityManager =
                applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            capabilities != null &&
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        }
    }

    private suspend fun downloadFile() {
        val url = "https://lrss.fri.uni-lj.si/Veljko/downloads/hit.mp3"
        val fileName = "hit.mp3"

        withContext(Dispatchers.IO) {
            try {
                val urlConnection = URL(url).openConnection()
                urlConnection.connect()
                val inputStream = BufferedInputStream(
                    urlConnection.getInputStream()
                )
                val downloadsDir = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS
                )
                val file = File(downloadsDir, fileName)
                val outputStream: OutputStream = FileOutputStream(file)
                val buffer = ByteArray(1024)
                var bytesRead: Int
                var totalBytesRead: Long = 0
                val fileSize: Long = urlConnection.contentLength.toLong()
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                    totalBytesRead += bytesRead
                    val progress = ((totalBytesRead.toFloat() /
                            fileSize.toFloat()) * 100).toInt()
                }
                outputStream.flush()
                outputStream.close()
                inputStream.close()

                val contentResolver = applicationContext.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "audio/mp3")
                    put(MediaStore.MediaColumns.SIZE, fileSize)
                }
                val uri =
                    contentResolver.insert(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, contentValues)
            } catch (e: IOException) {
                e.printStackTrace()
            } finally {
            }
        }

    }


    companion object {
        private const val TAG = "DownloadWorker"
    }
}

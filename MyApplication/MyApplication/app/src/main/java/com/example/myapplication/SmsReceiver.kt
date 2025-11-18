package com.example.myapplication

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class SmsReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "SmsReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION ||
            intent.action == "android.provider.Telephony.SMS_DELIVER"
        ) {
            try {
                val smsMessages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
                smsMessages?.forEach { smsMessage ->
                    val messageBody = smsMessage.messageBody
                    val sender = smsMessage.originatingAddress
                    Log.d(TAG, "Processing SMS from $sender: $messageBody")
                    classifyAndNotify(context, sender ?: "Unknown", messageBody)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error processing SMS", e)
            }
        }
    }

    private fun classifyAndNotify(context: Context, sender: String, message: String) {
        // Get the singleton classifier instance. This is fast.
        val classifier = ClassifierManager.getClassifier(context)

        if (classifier == null) {
            Log.e(TAG, "Classifier not initialized, cannot process message.")
            return
        }

        try {
            val results = classifier.classify(message)
            Log.d(TAG, "Classification successful. Results: ${results.joinToString { it.label + ": " + it.score }}")

            val hateCategory = results.find { it.label.equals("hate", ignoreCase = true) }
            val noHateCategory = results.find { it.label.equals("no_hate", ignoreCase = true) }

            if (hateCategory != null && noHateCategory != null) {
                val hateScore = hateCategory.score
                val noHateScore = noHateCategory.score

                if (Math.abs(hateScore - noHateScore) < 0.2) {
                    showClassificationPromptNotification(context, sender, message)
                } else if (hateScore > 0.5) {
                    showHateSpeechNotification(context, sender, message)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during classification", e)
        }
        // DO NOT call classifier.close() here. The manager handles it.
    }

    private fun showClassificationPromptNotification(context: Context, sender: String, message: String) {
        val channelId = "user_feedback_channel"
        createNotificationChannel(context, channelId, "User Feedback", NotificationManager.IMPORTANCE_DEFAULT)

        val intent = Intent(context, ClassificationActivity::class.java).apply {
            putExtra("sms_message", message)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0, // Using a fixed request code for simplicity
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Help Improve Detection")
            .setContentText("Uncertain about this message. Please classify it.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), notification)
            Log.d(TAG, "User feedback notification sent.")
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to send user feedback notification", e)
        }
    }

    private fun showHateSpeechNotification(context: Context, sender: String, message: String) {
        val channelId = "hate_speech_channel"
        createNotificationChannel(context, channelId, "Hate Speech Detection", NotificationManager.IMPORTANCE_HIGH)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("⚠️ Hate Speech Detected")
            .setContentText("Message from $sender contains potential hate speech")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), notification)
            Log.d(TAG, "Notification sent for hate speech detection")
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to send notification", e)
        }
    }

    private fun createNotificationChannel(context: Context, channelId: String, name: String, importance: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, name, importance)
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}












//package com.example.myapplication
//
//import android.content.BroadcastReceiver
//import android.content.Context
//import android.content.Intent
//import android.provider.Telephony
//import android.app.NotificationChannel
//import android.app.NotificationManager
//import android.os.Build
//import androidx.core.app.NotificationCompat
//import androidx.core.app.NotificationManagerCompat
//import android.util.Log
//import org.tensorflow.lite.task.text.nlclassifier.BertNLClassifier
//
//class SmsReceiver : BroadcastReceiver() {
//    companion object {
//        private const val TAG = "SmsReceiver"
//    }
//
//    override fun onReceive(context: Context, intent: Intent) {
//        if (intent.action == Intent.ACTION_AIRPLANE_MODE_CHANGED) {
//            Log.d(TAG, "Airplane mode changed - receiver is working!")
//            // Show a test notification
//        }
//        Log.d(TAG, "Broadcast received: ${intent.action}")
//
////        // Check for both SMS_RECEIVED and SMS_DELIVER actions
////        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION ||
////            intent.action == "android.provider.Telephony.SMS_DELIVER") {
////
////            try {
////                val smsMessages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
////                Log.d(TAG, "SMS messages count: ${smsMessages?.size}")
////
////                smsMessages?.forEach { smsMessage ->
////                    val messageBody = smsMessage.messageBody
////                    val sender = smsMessage.originatingAddress
////
////                    Log.d(TAG, "Processing SMS from $sender: $messageBody")
////
////                    // Initialize and use classifier
////                    classifyAndNotify(context, sender ?: "Unknown", messageBody)
////                }
////            } catch (e: Exception) {
////                Log.e(TAG, "Error processing SMS", e)
////            }
////        }
//
//        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION ||
//            intent.action == "android.provider.Telephony.SMS_DELIVER") {
//
//            val extras = intent.extras
//            var subId = -1
//            if (extras != null) {
//                // "subscription" is the standard key for dual-SIM support
//                subId = extras.getInt("subscription", -1)
//                Log.d(TAG, "Message received on subscription ID: $subId")
//            }
//
//            // Proceed only if you have a valid subscription ID or want to handle all messages
//            if (subId > -1) {
//                try {
//                    val smsMessages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
//                    smsMessages?.forEach { smsMessage ->
//                        val messageBody = smsMessage.messageBody
//                        val sender = smsMessage.originatingAddress
//                        Log.d(TAG, "Processing SMS from $sender on SIM $subId: $messageBody")
//                        // Pass context, sender, and message to your classification function
//                        classifyAndNotify(context, sender ?: "Unknown", messageBody)
//                    }
//                } catch (e: Exception) {
//                    Log.e(TAG, "Error processing SMS", e)
//                }
//            } else {
//                Log.d(TAG, "Could not determine SIM for incoming message.")
//            }
//        }
//    }
//
//    private fun classifyAndNotify(context: Context, sender: String, message: String) {
//        try {
//            val classifier = BertNLClassifier.createFromFile(context, "model.tflite")
//            val results = classifier.classify(message)
//
//            results?.forEach { category ->
//                Log.d(TAG, "Classification: ${category.label} - ${category.score}")
//                if (category.label == "hate" && category.score > 0.5) {
//                    showHateSpeechNotification(context, sender, message)
//                }
//            }
//            classifier.close()
//        } catch (e: Exception) {
//            Log.e(TAG, "Error in classification", e)
//        }
//    }
//
//    private fun showHateSpeechNotification(context: Context, sender: String, message: String) {
//        val channelId = "hate_speech_channel"
//        val notificationId = System.currentTimeMillis().toInt()
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            val channel = NotificationChannel(
//                channelId,
//                "Hate Speech Detection",
//                NotificationManager.IMPORTANCE_HIGH
//            )
//            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//            notificationManager.createNotificationChannel(channel)
//        }
//
//        val notification = NotificationCompat.Builder(context, channelId)
//            .setSmallIcon(android.R.drawable.ic_dialog_alert)
//            .setContentTitle("⚠️ Hate Speech Detected")
//            .setContentText("Message from $sender contains potential hate speech")
//            .setPriority(NotificationCompat.PRIORITY_HIGH)
//            .setAutoCancel(true)
//            .build()
//
//        try {
//            NotificationManagerCompat.from(context).notify(notificationId, notification)
//            Log.d(TAG, "Notification sent for hate speech detection")
//        } catch (e: SecurityException) {
//            Log.e(TAG, "Failed to send notification", e)
//        }
//    }
//}
//

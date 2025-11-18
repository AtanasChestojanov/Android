package com.example.myapplication

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileOutputStream

object FeedbackStorage {
    private const val FILE_NAME = "user_feedback.csv"
    private const val TAG = "FeedbackStorage"

    fun saveFeedback(context: Context, message: String, classification: String) {
        try {
            // Sanitize message to be CSV-safe (e.g., escape quotes)
            val sanitizedMessage = "\"" + message.replace("\"", "\"\"") + "\""
            val line = "$sanitizedMessage,$classification\n"

            val file = File(context.filesDir, FILE_NAME)
            FileOutputStream(file, true).bufferedWriter().use { writer ->
                writer.write(line)
            }
            Log.d(TAG, "Feedback saved: $line")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving feedback", e)
        }
    }
}

package com.example.myapplication

import android.content.Context
import android.util.Log
import org.tensorflow.lite.task.text.nlclassifier.BertNLClassifier

object ClassifierManager {
    @Volatile
    private var classifier: BertNLClassifier? = null
    private const val TAG = "ClassifierManager"

    // Get the classifier, initializing it if it's null.
    // This is thread-safe.
    fun getClassifier(context: Context): BertNLClassifier? {
        return classifier ?: synchronized(this) {
            classifier ?: try {
                Log.d(TAG, "Classifier is null. Initializing...")
                val newClassifier = BertNLClassifier.createFromFile(context, "model.tflite")
                classifier = newClassifier
                Log.d(TAG, "Classifier initialized successfully.")
                newClassifier
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing classifier", e)
                null
            }
        }
    }

    // Close the classifier when the app is destroyed.
    fun close() {
        synchronized(this) {
            classifier?.close()
            classifier = null
            Log.d(TAG, "Classifier closed.")
        }
    }
}

package com.example.myapplication

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Telephony
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private var hasPermissions by mutableStateOf(false)
    private var smsReceiver: SmsReceiver? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val smsPermissionsGranted = permissions[Manifest.permission.RECEIVE_SMS] == true &&
                permissions[Manifest.permission.READ_SMS] == true
        val notificationPermissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions[Manifest.permission.POST_NOTIFICATIONS] == true
        } else {
            true
        }

        hasPermissions = smsPermissionsGranted && notificationPermissionGranted
        if (hasPermissions) {
            initializeComponents()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hasPermissions = checkSmsPermissions() && checkNotificationPermission()

        if (hasPermissions) {
            initializeComponents()
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (hasPermissions) {
                        // Pass a function to get the classifier
                        TextClassifierScreen { ClassifierManager.getClassifier(this) }
                    } else {
                        PermissionRequestScreen {
                            requestAllPermissions()
                        }
                    }
                }
            }
        }
    }

    private fun initializeComponents() {
        // Initialize the classifier via the manager
        ClassifierManager.getClassifier(this)
        registerSmsReceiver()
    }

    private fun registerSmsReceiver() {
        if (smsReceiver == null) {
            smsReceiver = SmsReceiver()
            val intentFilter = IntentFilter().apply {
                addAction(Telephony.Sms.Intents.SMS_RECEIVED_ACTION)
                addAction("android.provider.Telephony.SMS_DELIVER")
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(smsReceiver, intentFilter, Context.RECEIVER_EXPORTED)
            } else {
                registerReceiver(smsReceiver, intentFilter)
            }
            Log.d("MainActivity", "SMS receiver registered")
        }
    }

    private fun checkSmsPermissions(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
    }

    private fun checkNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun requestAllPermissions() {
        val permissionsToRequest = mutableListOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
    }

    override fun onDestroy() {
        super.onDestroy()
        smsReceiver?.let { unregisterReceiver(it) }
        // Close the classifier only when the app is completely destroyed
        if (isFinishing) {
            ClassifierManager.close()
        }
    }
}

// --- Composable functions remain mostly the same, just adjust TextClassifierScreen ---

@Composable
fun PermissionRequestScreen(onRequestPermission: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Permissions Required",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = "This app needs SMS and Notification permissions to monitor incoming messages and alert you.",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        Button(
            onClick = onRequestPermission,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Grant Permissions")
        }
    }
}

@Composable
fun TextClassifierScreen(getClassifier: () -> org.tensorflow.lite.task.text.nlclassifier.BertNLClassifier?) {
    var inputText by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("") }
    val classifier = getClassifier()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "📱 SMS Hate Speech Monitor",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Your app is now monitoring incoming SMS messages for hate speech. You'll receive notifications when potential hate speech is detected.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Test Classification UI
        Text(
            text = "Test Classification:",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            label = { Text("Enter text to classify") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (inputText.isNotEmpty() && classifier != null) {
                    try {
                        val results = classifier.classify(inputText)
                        val resultBuilder = StringBuilder()
                        for (category in results) {
                            val sentiment = category.label
                            val score = category.score
                            val emoji = if (sentiment == "hate") "⚠️" else "✅"
                            resultBuilder.append("$emoji $sentiment: ${String.format("%.2f", score * 100)}%\n")
                        }
                        resultText = resultBuilder.toString()
                    } catch (e: Exception) {
                        resultText = "Error: ${e.message}"
                        e.printStackTrace()
                    }
                } else {
                    resultText = if (inputText.isEmpty()) "Please enter text" else "Classifier not initialized"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Classify Text")
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (resultText.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = resultText,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
















//package com.example.myapplication
//
//import android.Manifest
//import android.content.Context
//import android.content.Intent
//import android.content.IntentFilter
//import android.content.pm.PackageManager
//import android.os.Build
//import android.os.Bundle
//import android.provider.Telephony
//import android.util.Log
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import androidx.core.content.ContextCompat
//import org.tensorflow.lite.task.text.nlclassifier.BertNLClassifier
//
//class MainActivity : ComponentActivity() {
//    private var classifier: BertNLClassifier? = null
//    private var hasPermissions by mutableStateOf(false)
//    private var smsReceiver: SmsReceiver? = null
//
//    private val requestPermissionLauncher = registerForActivityResult(
//        ActivityResultContracts.RequestMultiplePermissions()
//    ) { permissions ->
//        val smsPermissionsGranted = permissions[Manifest.permission.RECEIVE_SMS] == true &&
//                permissions[Manifest.permission.READ_SMS] == true
//
//        val notificationPermissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            permissions[Manifest.permission.POST_NOTIFICATIONS] == true
//        } else {
//            true
//        }
//
//        hasPermissions = smsPermissionsGranted && notificationPermissionGranted
//
//        if (hasPermissions) {
//            initializeClassifier()
//            registerSmsReceiver() // Register here too when permissions are granted
//        }
//    }
//
////    private val requestPermissionLauncher = registerForActivityResult(
////        ActivityResultContracts.RequestMultiplePermissions()
////    ) { permissions ->
////        hasPermissions = permissions[Manifest.permission.RECEIVE_SMS] == true &&
////                permissions[Manifest.permission.READ_SMS] == true
////
////        if (hasPermissions) {
////            initializeClassifier()
////        }
////    }
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        // Check if permissions are already granted
//        hasPermissions = checkSmsPermissions()
//
//        if (hasPermissions) {
//            initializeClassifier()
//            registerSmsReceiver()
//        }
//
//        setContent {
//            MaterialTheme {
//                Surface(
//                    modifier = Modifier.fillMaxSize(),
//                    color = MaterialTheme.colorScheme.background
//                ) {
//                    if (hasPermissions) {
//                        TextClassifierScreen(classifier)
//                    } else {
//                        PermissionRequestScreen {
//                            requestSmsPermissions()
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//    private fun registerSmsReceiver() {
//        smsReceiver = SmsReceiver()
//        val intentFilter = IntentFilter().apply {
//            addAction(Telephony.Sms.Intents.SMS_RECEIVED_ACTION)
//            addAction("android.provider.Telephony.SMS_DELIVER")
//            // Test with airplane mode (this will work with context registration)
//            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
//        }
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            registerReceiver(smsReceiver, intentFilter, Context.RECEIVER_EXPORTED)
//        } else {
//            registerReceiver(smsReceiver, intentFilter)
//        }
//
//        Log.d("MainActivity", "SMS receiver registered")
//    }
//
//    private fun checkSmsPermissions(): Boolean {
//        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED &&
//                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
//    }
//
//    private fun requestSmsPermissions() {
//        requestPermissionLauncher.launch(
//            arrayOf(
//                Manifest.permission.RECEIVE_SMS,
//                Manifest.permission.READ_SMS
//            )
//        )
//    }
//
//    private fun initializeClassifier() {
//        try {
//            println("Loading MobileBERT model...")
//            classifier = BertNLClassifier.createFromFile(this, "model.tflite")
//            println("MobileBERT model loaded successfully")
//        } catch (e: Exception) {
//            println("Error loading model: ${e.message}")
//            e.printStackTrace()
//        }
//    }
//
//    override fun onDestroy() {
//        smsReceiver?.let {
//            unregisterReceiver(it)
//        }
//        classifier?.close()
//        super.onDestroy()
//    }
//}
//
//@Composable
//fun PermissionRequestScreen(onRequestPermission: () -> Unit) {
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp),
//        verticalArrangement = Arrangement.Center
//    ) {
//        Text(
//            text = "SMS Permissions Required",
//            style = MaterialTheme.typography.headlineMedium,
//            modifier = Modifier.padding(bottom = 16.dp)
//        )
//
//        Text(
//            text = "This app needs SMS permissions to monitor incoming messages for hate speech detection.",
//            style = MaterialTheme.typography.bodyLarge,
//            modifier = Modifier.padding(bottom = 24.dp)
//        )
//
//        Button(
//            onClick = onRequestPermission,
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Text("Grant SMS Permissions")
//        }
//    }
//}
//
//@Composable
//fun TextClassifierScreen(classifier: BertNLClassifier?) {
//    var inputText by remember { mutableStateOf("") }
//    var resultText by remember { mutableStateOf("") }
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp)
//    ) {
//        Card(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(bottom = 16.dp)
//        ) {
//            Column(
//                modifier = Modifier.padding(16.dp)
//            ) {
//                Text(
//                    text = "📱 SMS Hate Speech Monitor",
//                    style = MaterialTheme.typography.headlineSmall,
//                    modifier = Modifier.padding(bottom = 8.dp)
//                )
//                Text(
//                    text = "Your app is now monitoring incoming SMS messages for hate speech. You'll receive notifications when potential hate speech is detected.",
//                    style = MaterialTheme.typography.bodyMedium
//                )
//            }
//        }
//
//        Text(
//            text = "Test Classification:",
//            style = MaterialTheme.typography.titleMedium,
//            modifier = Modifier.padding(bottom = 8.dp)
//        )
//
//        OutlinedTextField(
//            value = inputText,
//            onValueChange = { inputText = it },
//            label = { Text("Enter text to classify") },
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(150.dp)
//        )
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        Button(
//            onClick = {
//                if (inputText.isNotEmpty() && classifier != null) {
//                    try {
//                        val results = classifier.classify(inputText)
//                        val resultBuilder = StringBuilder()
//
//                        for (category in results) {
//                            val sentiment = category.label
//                            val score = category.score
//                            val emoji = if (sentiment == "hate") "⚠️" else "✅"
//                            resultBuilder.append("$emoji $sentiment: ${String.format("%.2f", score * 100)}%\n")
//                        }
//
//                        resultText = resultBuilder.toString()
//                        println("Classification results: $resultText")
//                    } catch (e: Exception) {
//                        resultText = "Error: ${e.message}"
//                        e.printStackTrace()
//                    }
//                } else {
//                    resultText = if (inputText.isEmpty()) "Please enter text" else "Classifier not initialized"
//                }
//            },
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Text("Classify Text")
//        }
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        if (resultText.isNotEmpty()) {
//            Card(
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Text(
//                    text = resultText,
//                    style = MaterialTheme.typography.bodyLarge,
//                    modifier = Modifier.padding(16.dp)
//                )
//            }
//        }
//    }
//}

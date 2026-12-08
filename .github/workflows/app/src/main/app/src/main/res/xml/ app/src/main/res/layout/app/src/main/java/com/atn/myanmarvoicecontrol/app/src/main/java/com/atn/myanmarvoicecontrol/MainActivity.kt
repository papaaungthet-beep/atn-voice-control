package com.atn.myanmarvoicecontrol

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var speechRecognizer: SpeechRecognizer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        val btnAccessibility: Button = findViewById(R.id.btnAccessibility)
        val btnSpeak: Button = findViewById(R.id.btnSpeak)

        checkAudioPermission()

        btnAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull().orEmpty()
                tvStatus.text = "ကြားရသည့်စကား: $spoken"

                val service = MyVoiceAccessibilityService.instance
                if (service == null) {
                    Toast.makeText(this@MainActivity, "Accessibility Service ကို ဖွင့်ပေးပါ", Toast.LENGTH_SHORT).show()
                    return
                }
                val handled = service.executeMyanmarCommand(spoken)
                if (!handled) {
                    Toast.makeText(this@MainActivity, "အမိန့်ကို ကိုက်ညီမှု မတွေ့ပါ: $spoken", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onError(error: Int) {
                tvStatus.text = "အသံဖမ်းရာတွင် အမှားဖြစ်သည် (Code: $error)"
            }

            override fun onReadyForSpeech(params: Bundle?) {
                tvStatus.text = "မြန်မာလို စကားပြောပါ..."
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        btnSpeak.setOnClickListener {
            startMyanmarListening()
        }
    }

    private fun startMyanmarListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "my-MM")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "my-MM")
        }
        speechRecognizer.startListening(intent)
    }

    private fun checkAudioPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer.destroy()
    }
}

package com.example.helpblind

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.helpblind.databinding.ActivityMainBinding
import java.util.*

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var tts: TextToSpeech
    private var userType: String = "blind" // blind or volunteer
    
    companion object {
        private const val REQUEST_CODE_SPEECH = 100
        private const val PERMISSION_REQUEST_CODE = 101
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        checkPermissions()
        initTextToSpeech()
        
        setupClickListeners()
        
        // Голосовое приветствие
        tts.speak("Добро пожаловать в приложение Помощь рядом. Выберите режим: слепой пользователь или волонтер", 
            TextToSpeech.QUEUE_FLUSH, null, null)
    }
    
    private fun initTextToSpeech() {
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts.language = Locale("ru")
            }
        }
    }
    
    private fun checkPermissions() {
        val permissions = mutableListOf<String>()
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.RECORD_AUDIO)
        }
        
        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permissions.toTypedArray(), PERMISSION_REQUEST_CODE)
        }
    }
    
    private fun setupClickListeners() {
        binding.btnBlind.setOnClickListener {
            userType = "blind"
            tts.speak("Режим незрячего пользователя. Открываю главный экран", 
                TextToSpeech.QUEUE_FLUSH, null, null)
            startActivity(Intent(this, BlindActivity::class.java))
        }
        
        binding.btnVolunteer.setOnClickListener {
            userType = "volunteer"
            tts.speak("Режим волонтера. Открываю главный экран", 
                TextToSpeech.QUEUE_FLUSH, null, null)
            startActivity(Intent(this, VolunteerActivity::class.java))
        }
        
        binding.btnVoiceCommand.setOnClickListener {
            startVoiceRecognition()
        }
    }
    
    private fun startVoiceRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Скажите команду")
        
        try {
            startActivityForResult(intent, REQUEST_CODE_SPEECH)
        } catch (e: Exception) {
            Toast.makeText(this, "Голосовое распознавание не поддерживается", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == REQUEST_CODE_SPEECH && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val command = result?.get(0)?.lowercase()
            
            when {
                command?.contains("слепой") == true || command?.contains("незрячий") == true -> {
                    btnBlind.performClick()
                }
                command?.contains("волонтер") == true -> {
                    btnVolunteer.performClick()
                }
                else -> {
                    tts.speak("Команда не распознана. Скажите слепой или волонтер", 
                        TextToSpeech.QUEUE_FLUSH, null, null)
                }
            }
        }
    }
    
    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}
package com.example.helpblind

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.helpblind.databinding.ActivityBlindBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.util.*

class BlindActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityBlindBinding
    private lateinit var tts: TextToSpeech
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var currentLocation: Location? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBlindBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        initTTS()
        initLocation()
        setupClickListeners()
        
        tts.speak("Добро пожаловать. Нажмите на экран дважды для вызова голосового помощника", 
            TextToSpeech.QUEUE_FLUSH, null, null)
    }
    
    private fun initTTS() {
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts.language = Locale("ru")
            }
        }
    }
    
    private fun initLocation() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                currentLocation = location
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.btnSos.setOnClickListener {
            sendSOS()
        }
        
        binding.btnCallVolunteer.setOnClickListener {
            callVolunteer()
        }
        
        binding.btnVoiceHelp.setOnClickListener {
            startVoiceHelp()
        }
        
        binding.mainLayout.setOnTouchListener { _, _ ->
            startVoiceHelp()
            true
        }
    }
    
    private fun sendSOS() {
        tts.speak("Отправка сигнала SOS волонтерам", TextToSpeech.QUEUE_FLUSH, null, null)
        
        val locationText = if (currentLocation != null) {
            "Мое местоположение: широта ${currentLocation?.latitude}, долгота ${currentLocation?.longitude}"
        } else {
            "Местоположение не определено"
        }
        
        Toast.makeText(this, "SOS отправлен! $locationText", Toast.LENGTH_LONG).show()
        
        AlertDialog.Builder(this)
            .setTitle("SOS отправлен")
            .setMessage("Волонтеры получили ваш сигнал. Ожидайте помощи.\n\n$locationText")
            .setPositiveButton("OK") { _, _ -> }
            .show()
    }
    
    private fun callVolunteer() {
        tts.speak("Звонок волонтеру", TextToSpeech.QUEUE_FLUSH, null, null)
        
        val phoneNumber = "+79991234567" // Замени на реальный номер
        
        val intent = Intent(Intent.ACTION_CALL)
        intent.data = Uri.parse("tel:$phoneNumber")
        
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            == PackageManager.PERMISSION_GRANTED) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "Нет разрешения на звонки", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun startVoiceHelp() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Что вам нужно?")
        
        try {
            startActivityForResult(intent, 200)
        } catch (e: Exception) {
            tts.speak("Голосовое управление недоступно", TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == 200 && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val command = result?.get(0)?.lowercase()
            
            when {
                command?.contains("sos") == true || command?.contains("помогите") == true -> {
                    sendSOS()
                }
                command?.contains("позвонить") == true -> {
                    callVolunteer()
                }
                command?.contains("где я") == true -> {
                    if (currentLocation != null) {
                        tts.speak("Вы находитесь по координатам: ${currentLocation?.latitude}, ${currentLocation?.longitude}", 
                            TextToSpeech.QUEUE_FLUSH, null, null)
                    } else {
                        tts.speak("Не удалось определить местоположение", TextToSpeech.QUEUE_FLUSH, null, null)
                    }
                }
                else -> {
                    tts.speak("Команда не распознана. Скажите: SOS, позвонить или где я", 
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
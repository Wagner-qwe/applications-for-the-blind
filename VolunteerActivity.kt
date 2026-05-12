package com.example.helpblind

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.helpblind.databinding.ActivityVolunteerBinding
import java.util.*

class VolunteerActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityVolunteerBinding
    private lateinit var tts: TextToSpeech
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVolunteerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        initTTS()
        setupListeners()
        loadRequests()
        
        tts.speak("Режим волонтера. Здесь отображаются запросы о помощи", 
            TextToSpeech.QUEUE_FLUSH, null, null)
    }
    
    private fun initTTS() {
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts.language = Locale("ru")
            }
        }
    }
    
    private fun setupListeners() {
        binding.btnRefresh.setOnClickListener {
            loadRequests()
        }
        
        binding.btnAccept1.setOnClickListener {
            acceptRequest("Анна Иванова", "ул. Ленина 10")
        }
        
        binding.btnAccept2.setOnClickListener {
            acceptRequest("Михаил Петров", "пр. Мира 25")
        }
    }
    
    private fun loadRequests() {
        // Демо-данные запросов
        Toast.makeText(this, "Запросы загружены: 2 активных вызова", Toast.LENGTH_SHORT).show()
        tts.speak("Загружено 2 активных запроса о помощи", TextToSpeech.QUEUE_FLUSH, null, null)
    }
    
    private fun acceptRequest(name: String, address: String) {
        tts.speak("Вы приняли запрос от $name по адресу $address", 
            TextToSpeech.QUEUE_FLUSH, null, null)
        
        AlertDialog.Builder(this)
            .setTitle("Запрос принят")
            .setMessage("Запрос от $name\nАдрес: $address\n\nВолонтер уже уведомлен о вашем прибытии")
            .setPositiveButton("Открыть навигацию") { _, _ ->
                tts.speak("Открываю навигацию", TextToSpeech.QUEUE_FLUSH, null, null)
                Toast.makeText(this, "Открытие навигации к $address", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена") { _, _ -> }
            .show()
    }
}
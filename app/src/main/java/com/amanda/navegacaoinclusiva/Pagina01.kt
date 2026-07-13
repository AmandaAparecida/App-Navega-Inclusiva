package com.amanda.navegacaoinclusiva

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class Pagina01 : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech

    private val speechRecognizerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data
                val matches = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                if (matches != null) {
                    val spokenText = matches.firstOrNull()?.lowercase() ?: ""
                    Log.d("SPEECH", "Texto falado: $spokenText")
                    
                    if (spokenText.contains("navegação") || spokenText.contains("navegacao") || 
                        spokenText.contains("modo") || spokenText.contains("ambos")) {
                        
                        // Seleciona o radio button de Navegação Inteligente
                        findViewById<RadioButton>(R.id.rbNavegacao).isChecked = true
                        findViewById<Button>(R.id.btnOpcao).isEnabled = true
                        
                        // Falar feedback por voz e direcionar após a fala terminar
                        tts.speak(
                            "Navegação inteligente ativada.",
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "ir_pagina02"
                        )
                    } else if (spokenText.contains("alerta") || spokenText.contains("somente") || 
                               spokenText.contains("risco")) {
                        
                        // Seleciona o radio button de Alertas de Risco
                        findViewById<RadioButton>(R.id.rbAlertas).isChecked = true
                        findViewById<Button>(R.id.btnOpcao).isEnabled = true
                        
                        // Falar feedback por voz
                        tts.speak(
                            "Alertas de risco ativos.",
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "alertas_ativos"
                        )
                    } else {
                        // Não entendeu a opção falada
                        tts.speak(
                            "Não entendi. Por favor, diga navegação ou somente alertas.",
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            null
                        )
                    }
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pagina01)

        tts = TextToSpeech(this, this)

        val btnOpcao = findViewById<Button>(R.id.btnOpcao)
        val rbNavegacao = findViewById<RadioButton>(R.id.rbNavegacao)
        val rbAlertas = findViewById<RadioButton>(R.id.rbAlertas)
        val radioGroup = findViewById<RadioGroup>(R.id.radioGroup)

        // Controla habilitação do botão baseado na seleção
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbNavegacao || checkedId == R.id.rbAlertas) {
                btnOpcao.isEnabled = true
            }
        }

        btnOpcao.setOnClickListener {
            val selectedId = radioGroup.checkedRadioButtonId
            if (selectedId == -1) {
                // Habilita o áudio para o usuário falar
                iniciarReconhecimentoVoz()
            } else if (selectedId == R.id.rbNavegacao) {
                // Se já estiver selecionado Navegação, vai para a página 2
                val intent = Intent(this, Pagina02::class.java)
                startActivity(intent)
            } else if (selectedId == R.id.rbAlertas) {
                // Se já estiver selecionado Alertas, apenas confirma por voz
                tts.speak(
                    "Alertas de risco ativos.",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    null
                )
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("pt", "BR")

            // Configura o listener de falas finalizadas
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}

                override fun onDone(utteranceId: String?) {
                    if (utteranceId == "ir_pagina02") {
                        runOnUiThread {
                            val intent = Intent(this@Pagina01, Pagina02::class.java)
                            startActivity(intent)
                        }
                    }
                }

                override fun onError(utteranceId: String?) {}
            })

            // Fala de recepção ao chegar na página 1
            tts.speak(
                "Você deseja ativar a navegação e alertas ou somente alertas.",
                TextToSpeech.QUEUE_FLUSH,
                null,
                "fala_inicial"
            )
        }
    }

    private fun iniciarReconhecimentoVoz() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Diga 'navegação' ou 'somente alertas'")
        }
        try {
            speechRecognizerLauncher.launch(intent)
        } catch (e: Exception) {
            Log.e("SPEECH", "Reconhecimento de voz não suportado neste aparelho: ${e.message}")
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
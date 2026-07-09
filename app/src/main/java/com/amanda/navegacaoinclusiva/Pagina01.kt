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
                    val spokenText = matches.firstOrNull()?.lowercase()
                    if (spokenText == "sim" || spokenText?.contains("sim") == true) {
                        // Seleciona o radio button de Navegação Inteligente
                        findViewById<RadioButton>(R.id.rbNavegacao).isChecked = true
                        findViewById<Button>(R.id.btnOpcao).isEnabled = true
                        // Direciona para a página 02
                        val intent = Intent(this, Pagina02::class.java)
                        startActivity(intent)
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

        // Habilita/Desabilita o botão btnOpcao de acordo com a regra
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbNavegacao) {
                btnOpcao.isEnabled = true
            } else if (checkedId == R.id.rbAlertas) {
                btnOpcao.isEnabled = true
            }
        }

        btnOpcao.setOnClickListener {
            val selectedId = radioGroup.checkedRadioButtonId
            if (selectedId == -1) {
                // Fala pelo celular e aguarda o "sim" do usuário
                tts.speak(
                    "Você precisa escolher habilitar a navegação inteligente. Deseja habilitar agora?",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "pedir_habilitacao"
                )
            } else if (selectedId == R.id.rbNavegacao) {
                val intent = Intent(this, Pagina02::class.java)
                startActivity(intent)
            } else if (selectedId == R.id.rbAlertas) {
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

            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}

                override fun onDone(utteranceId: String?) {
                    if (utteranceId == "pedir_habilitacao") {
                        runOnUiThread {
                            iniciarReconhecimentoVoz()
                        }
                    }
                }

                override fun onError(utteranceId: String?) {}
            })
        }
    }

    private fun iniciarReconhecimentoVoz() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Diga 'sim' para habilitar")
        }
        try {
            speechRecognizerLauncher.launch(intent)
        } catch (e: Exception) {
            Log.e("SPEECH", "Reconhecimento de voz não disponível: ${e.message}")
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
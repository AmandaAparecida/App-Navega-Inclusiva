package com.amanda.navegacaoinclusiva

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

class Pagina02 : AppCompatActivity() {

    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_pagina02)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {

                tts.language = Locale("pt", "BR")

                tts.speak(
                    "Onde deseja ir? Escolha Banheiros, Biblioteca, Secretaria ou Cantina.",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "falaInicial"
                )
            }
        }

        findViewById<Button>(R.id.btnBanheiros).setOnClickListener {
            selecionarDestino("Banheiros")
        }

        findViewById<Button>(R.id.btnBiblioteca).setOnClickListener {
            selecionarDestino("Biblioteca")
        }

        findViewById<Button>(R.id.btnSecretaria).setOnClickListener {
            selecionarDestino("Secretaria")
        }

        findViewById<Button>(R.id.btnLaboratorios).setOnClickListener {
            selecionarDestino("Cantina")
        }

        findViewById<Button>(R.id.btnVoz).setOnClickListener {
            tts.speak(
                "Diga o destino desejado.",
                TextToSpeech.QUEUE_FLUSH,
                null,
                "comandoVoz"
            )


        }
    }

    private fun selecionarDestino(destino: String) {

        tts.speak(
            "Destino selecionado: $destino",
            TextToSpeech.QUEUE_FLUSH,
            null,
            "destino"
        )

        val intent = Intent(this, Pagina03::class.java)
        intent.putExtra(Pagina03.EXTRA_DESTINO, destino)
        startActivity(intent)
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
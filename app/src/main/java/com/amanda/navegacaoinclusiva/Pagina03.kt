package com.amanda.navegacaoinclusiva

import android.os.Bundle
import android.preference.PreferenceManager
import android.speech.tts.TextToSpeech
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.util.Locale

class Pagina03 : AppCompatActivity() {

    private lateinit var mapView: MapView
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().load(
            applicationContext,
            PreferenceManager.getDefaultSharedPreferences(applicationContext)
        )

        enableEdgeToEdge()
        setContentView(R.layout.activity_pagina03)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val destinoNome = intent.getStringExtra(EXTRA_DESTINO)
        val destinoSelecionado = destinoNome?.let { DestinoMapa.fromNome(it) }

        val txtDestino = findViewById<TextView>(R.id.txtDestino)
        txtDestino.text = getString(
            R.string.destino_selecionado,
            destinoSelecionado?.nome ?: destinoNome ?: getString(R.string.destino_desconhecido)
        )

        mapView = findViewById(R.id.mapView)
        mapView.setMultiTouchControls(true)

        val (centroLat, centroLon) = DestinoMapa.centroCampus()
        mapView.controller.setZoom(18.0)
        mapView.controller.setCenter(GeoPoint(centroLat, centroLon))

        var marcadorSelecionado: Marker? = null

        DestinoMapa.entries.forEach { destino ->
            val marker = Marker(mapView).apply {
                position = GeoPoint(destino.latitude, destino.longitude)
                title = destino.nome
                snippet = getString(R.string.marcador_snippet, destino.nome)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            mapView.overlays.add(marker)

            if (destino == destinoSelecionado) {
                marcadorSelecionado = marker
            }
        }

        destinoSelecionado?.let { destino ->
            mapView.controller.animateTo(GeoPoint(destino.latitude, destino.longitude))
            marcadorSelecionado?.showInfoWindow()

            tts = TextToSpeech(this) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale("pt", "BR")
                    tts?.speak(
                        getString(R.string.navegando_para, destino.nome),
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "navegacaoDestino"
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_DESTINO = "destino"
    }
}

package com.amanda.navegacaoinclusiva

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.amanda.navegacaoinclusiva.beacon.BeaconListener
import com.amanda.navegacaoinclusiva.beacon.BeaconScanner
import java.util.Locale

class MainActivity :
    AppCompatActivity(),
    TextToSpeech.OnInitListener,
    BeaconListener {

    companion object {
        var podeNotificarBeacons = false
    }

    private lateinit var tts: TextToSpeech
    private lateinit var beaconScanner: BeaconScanner

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineLocation =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

            val bluetoothScan = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                permissions[Manifest.permission.BLUETOOTH_SCAN] == true ||
                        ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.BLUETOOTH_SCAN
                        ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }

            val bluetoothConnect = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                permissions[Manifest.permission.BLUETOOTH_CONNECT] == true ||
                        ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.BLUETOOTH_CONNECT
                        ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }

            Log.d("BEACON", "ACCESS_FINE_LOCATION = $fineLocation")
            Log.d("BEACON", "BLUETOOTH_SCAN = $bluetoothScan")
            Log.d("BEACON", "BLUETOOTH_CONNECT = $bluetoothConnect")

            if (fineLocation && bluetoothScan && bluetoothConnect) {
                Log.d("BEACON", "Permissões concedidas.")
                iniciarScanner()
            } else {
                Log.e("BEACON", "Permissões Bluetooth ou Localização negadas.")
            }
        }

    private fun solicitarPermissoesBluetooth() {

        val permissoes = mutableListOf<String>()

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_SCAN
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissoes.add(Manifest.permission.BLUETOOTH_SCAN)
            }

            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissoes.add(Manifest.permission.BLUETOOTH_CONNECT)
            }
        }

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissoes.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (permissoes.isNotEmpty()) {

            requestPermissionLauncher.launch(
                permissoes.toTypedArray()
            )

        } else {

            iniciarScanner()

        }
    }

    private fun iniciarScanner() {

        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()

        if (bluetoothAdapter == null) {

            Log.e("BEACON", "Bluetooth não suportado.")
            return

        }

        if (!bluetoothAdapter.isEnabled) {

            Log.e("BEACON", "Bluetooth está desligado.")
            return

        }

        Log.d("BEACON", "Scanner iniciado.")

        beaconScanner.iniciarLeitura()

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        tts = TextToSpeech(this, this)

        beaconScanner = BeaconScanner(
            this,
            this
        )

        solicitarPermissoesBluetooth()

        val btnIniciar = findViewById<Button>(R.id.btnIniciar)

        btnIniciar.setOnClickListener {

            tts.stop()
            podeNotificarBeacons = true

            val intent = Intent(
                this,
                Pagina01::class.java
            )

            startActivity(intent)
        }
    }

    override fun onInit(status: Int) {

        if (status == TextToSpeech.SUCCESS) {

            tts.language = Locale("pt", "BR")

            tts.speak(
                "Seja bem-vindo ao aplicativo Navegação Inclusiva. " +
                        "Este aplicativo irá guiá-lo pelo Instituto Federal e ajudá-lo em regiões de risco. " +
                        "Para iniciar sua navegação, clique no botão inferior Iniciar Navegação.",
                TextToSpeech.QUEUE_FLUSH,
                null,
                null
            )
        }
    }

    override fun onBeaconEncontrado(
        mac: String,
        rssi: Int
    ) {
        if (!podeNotificarBeacons) return

        Log.d(
            "BEACON",
            "Detectado -> MAC: $mac RSSI: $rssi"
        )

        when (mac.uppercase()) {

            "00:CD:FF:0E:51:A3" -> {

                Log.d("BEACON", "Biblioteca encontrada.")

                tts.speak(
                    "Biblioteca detectada.",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "biblioteca"
                )

            }

            "00:CD:FF:0E:51:CC" -> {

                Log.d("BEACON", "Banheiro encontrado.")

                tts.speak(
                    "Banheiro detectado.",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "banheiro"
                )

            }

            else -> {

                Log.d(
                    "BEACON",
                    "Beacon desconhecido: $mac"
                )

            }

        }

    }

    override fun onResume() {
        super.onResume()
        podeNotificarBeacons = false
    }

    override fun onDestroy() {

        if (::beaconScanner.isInitialized) {
            beaconScanner.pararLeitura()
        }

        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }

        super.onDestroy()
    }
}
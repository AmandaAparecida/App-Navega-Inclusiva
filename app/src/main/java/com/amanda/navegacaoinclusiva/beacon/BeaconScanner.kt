package com.amanda.navegacaoinclusiva.beacon

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.SystemClock
import android.util.Log

class BeaconScanner(
    context: Context,
    private val listener: BeaconListener
) {

    private class BeaconState(
        var ultimoAviso: Long = 0L,
        var ultimoContatoForte: Long = 0L,
        var ultimoRssi: Int = -100
    )

    companion object {

        private const val TAG = "BEACON"

        // MAC dos seus beacons
        private const val MAC_BIBLIOTECA = "00:CD:FF:0E:51:A3"
        private const val MAC_BANHEIRO = "00:CD:FF:0E:51:CC"

        // Intensidade mínima do sinal
        private const val RSSI_MINIMO = -85

        // Evita repetir mensagens (1 minuto)
        private const val INTERVALO_NOTIFICACAO = 60000L
    }

    // Forma recomendada de obter o adapter (BluetoothAdapter.getDefaultAdapter()
    // é depreciado desde a API 18). Usar o BluetoothManager também é mais seguro
    // em cenários multi-usuário.
    private val bluetoothAdapter: BluetoothAdapter? =
        (context.applicationContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)
            ?.adapter

    // Não guarda mais o scanner como valor fixo resolvido no construtor:
    // se o Bluetooth estivesse desligado nesse momento, scanner ficaria
    // nulo para sempre. Agora ele é obtido de novo a cada iniciarLeitura().
    private var scannerAtual: BluetoothLeScanner? = null

    // Modo agressivo: reduz o intervalo entre buscas, útil para navegação
    // em tempo real. Consome mais bateria, mas é o esperado para este caso
    // de uso (curtas sessões de navegação guiada).
    private val scanSettings = ScanSettings.Builder()
        .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
        .build()

    private val estadosBeacons = mutableMapOf<String, BeaconState>()

    @SuppressLint("MissingPermission")
    fun iniciarLeitura() {

        if (bluetoothAdapter == null) {
            Log.e(TAG, "Este dispositivo não possui suporte a Bluetooth.")
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            Log.e(TAG, "Bluetooth está desligado. Ligue o Bluetooth e tente novamente.")
            return
        }

        val scanner = bluetoothAdapter.bluetoothLeScanner

        if (scanner == null) {
            Log.e(TAG, "BluetoothLeScanner indisponível (adapter não pronto).")
            return
        }

        scannerAtual = scanner

        scanner.startScan(null, scanSettings, scanCallback)

        Log.d(TAG, "Scanner BLE iniciado")
    }

    @SuppressLint("MissingPermission")
    fun pararLeitura() {

        scannerAtual?.stopScan(scanCallback)
        scannerAtual = null

        Log.d(TAG, "Scanner BLE parado")
    }


    @SuppressLint("MissingPermission")
    private fun processarResultado(result: ScanResult) {

        val device = result.device
        val mac = device.address.uppercase()
        val rssi = result.rssi

        Log.d(
            TAG,
            "LOG_TEST: Nome=${device.name} | MAC=$mac | RSSI=$rssi"
        )

        // Apenas os beacons cadastrados
        if (
            mac != MAC_BIBLIOTECA &&
            mac != MAC_BANHEIRO
        ) {
            return
        }

        Log.d(TAG, "LOG_TEST: MAC cadastrado detectado: $mac. RSSI=$rssi, RSSI_MINIMO=$RSSI_MINIMO")

        val agora = SystemClock.elapsedRealtime()
        val estado = estadosBeacons.getOrPut(mac) { BeaconState() }

        if (rssi >= RSSI_MINIMO) {
            // Atualiza o RSSI atual deste beacon
            estado.ultimoRssi = rssi

            // 1. Evita que um beacon mais fraco se sobreponha a um mais forte detectado recentemente (últimos 3 segundos)
            val outroMaisForte = estadosBeacons.filter { (key, value) ->
                key != mac &&
                        agora - value.ultimoContatoForte < 3000L &&
                        value.ultimoRssi > rssi
            }

            if (outroMaisForte.isNotEmpty()) {
                Log.d(TAG, "LOG_TEST: Ignorando $mac pois há outro beacon mais forte ativo por perto.")
                return
            }

            Log.d(TAG, "LOG_TEST: RSSI ok. ultimoContatoForte=${estado.ultimoContatoForte}, ultimoAviso=${estado.ultimoAviso}")

            // 2. Se for o primeiro contato ou se o usuário ficou sem sinal forte por mais de 10 segundos,
            // resetamos o aviso para notificar imediatamente.
            val tempoSemContatoForte = agora - estado.ultimoContatoForte
            if (estado.ultimoContatoForte == 0L || tempoSemContatoForte > 10000L) {
                Log.d(TAG, "LOG_TEST: Condicao de reset satisfeita. Resetando ultimoAviso para 0. Tempo sem contato=$tempoSemContatoForte")
                estado.ultimoAviso = 0L
            }

            estado.ultimoContatoForte = agora

            // 3. Verifica se precisa emitir ou repetir o aviso (imediato se for a primeira vez ou a cada 1 minuto)
            Log.d(TAG, "LOG_TEST: Verificando aviso. ultimoAviso=${estado.ultimoAviso}, diferenca=${agora - estado.ultimoAviso}")
            if (estado.ultimoAviso == 0L || agora - estado.ultimoAviso >= INTERVALO_NOTIFICACAO) {
                estado.ultimoAviso = agora
                Log.d(TAG, "LOG_TEST: Beacon reconhecido -> $mac")
                listener.onBeaconEncontrado(mac, rssi)
            }
        } else {
            // Se o sinal está fraco, atualizamos apenas o RSSI
            estado.ultimoRssi = rssi
            Log.d(TAG, "LOG_TEST: RSSI abaixo do minimo ($rssi < $RSSI_MINIMO)")
        }
    }

    @SuppressLint("MissingPermission")
    private val scanCallback = object : ScanCallback() {

        override fun onScanResult(
            callbackType: Int,
            result: ScanResult
        ) {

            super.onScanResult(callbackType, result)

            processarResultado(result)
        }

        override fun onBatchScanResults(
            results: MutableList<ScanResult>
        ) {

            super.onBatchScanResults(results)

            for (resultado in results) {

                processarResultado(resultado)

            }
        }

        override fun onScanFailed(
            errorCode: Int
        ) {

            super.onScanFailed(errorCode)

            val motivo = when (errorCode) {
                SCAN_FAILED_ALREADY_STARTED -> "Scan já estava em andamento"
                SCAN_FAILED_APPLICATION_REGISTRATION_FAILED -> "Falha ao registrar o app no scanner (comum após várias reinicializações seguidas do scan; reinicie o Bluetooth do aparelho)"
                SCAN_FAILED_INTERNAL_ERROR -> "Erro interno do Bluetooth"
                SCAN_FAILED_FEATURE_UNSUPPORTED -> "Recurso de scan não suportado neste aparelho"
                else -> "Código desconhecido"
            }

            Log.e(
                TAG,
                "Falha no scanner BLE. Código: $errorCode ($motivo)"
            )
        }
    }
}
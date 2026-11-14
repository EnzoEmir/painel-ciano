package com.enzoemir.painel

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import java.lang.reflect.Method

/**
 * Descobre qual celular está conectado por Bluetooth e avisa sempre que isso muda.
 *
 * Duas fontes de informação:
 * 1. CONSULTA: ao abrir a tela inicial, pergunta ao sistema, para cada aparelho pareado,
 *    "você está conectado?" (BluetoothDevice.isConnected()).
 * 2. EVENTOS: enquanto a tela está visível, escuta os avisos do sistema
 *    ACL_CONNECTED / ACL_DISCONNECTED (conexão de baixo nível do Bluetooth),
 *    pra atualizar na hora.
 *
 * Só escuta enquanto a tela inicial está visível (start/stop), então não gasta nada em segundo plano.
 */
class BluetoothStatusMonitor(
    private val context: Context,
    private val onConnectedDeviceChanged: (connectedDeviceName: String?) -> Unit,
) {
    private val bluetoothAdapter: BluetoothAdapter? =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    /**
     * Estado visto pelos EVENTOS desde que a tela abriu (endereço → conectado?).
     * O evento é mais recente que a consulta, então ele tem prioridade.
     */
    private val connectionStateFromEvents = mutableMapOf<String, Boolean>()

    /** Aparelhos que apareceram nos eventos (caso ainda não estejam na lista de pareados). */
    private val devicesFromEvents = mutableMapOf<String, BluetoothDevice>()

    private var isListening = false

    private val bluetoothEventReceiver = object : BroadcastReceiver() {
        override fun onReceive(receiverContext: Context, intent: Intent) {
            when (intent.action) {
                BluetoothDevice.ACTION_ACL_CONNECTED -> rememberConnectionEvent(intent, isConnected = true)
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> rememberConnectionEvent(intent, isConnected = false)
                // Bluetooth ligado/desligado: descarta os eventos e volta a confiar na consulta.
                BluetoothAdapter.ACTION_STATE_CHANGED -> forgetConnectionEvents()
                // ACTION_NAME_CHANGED: o nome do aparelho pode chegar depois da conexão.
            }
            refresh()
        }
    }

    /** Começa a escutar e já atualiza o cartão (chamado no onStart da tela inicial). */
    fun start() {
        if (isListening) return
        forgetConnectionEvents()
        val bluetoothEvents = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(BluetoothDevice.ACTION_NAME_CHANGED)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
        }
        context.registerReceiver(bluetoothEventReceiver, bluetoothEvents)
        isListening = true
        refresh()
    }

    /** Para de escutar (chamado no onStop da tela inicial). */
    fun stop() {
        if (!isListening) return
        context.unregisterReceiver(bluetoothEventReceiver)
        isListening = false
        forgetConnectionEvents()
    }

    private fun refresh() {
        onConnectedDeviceChanged(findConnectedDeviceName())
    }

    private fun rememberConnectionEvent(intent: Intent, isConnected: Boolean) {
        @Suppress("DEPRECATION") // A versão "tipada" de getParcelableExtra só existe na API 33+.
        val device = intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE) ?: return
        connectionStateFromEvents[device.address] = isConnected
        devicesFromEvents[device.address] = device
    }

    private fun forgetConnectionEvents() {
        connectionStateFromEvents.clear()
        devicesFromEvents.clear()
    }

    /** Nome do aparelho conectado, ou null se nenhum (ou se o Bluetooth estiver desligado). */
    private fun findConnectedDeviceName(): String? {
        val adapter = bluetoothAdapter ?: return null // Aparelho sem Bluetooth.
        return try {
            if (!adapter.isEnabled) return null

            // Pareados + os vistos nos eventos, sem repetir (a chave é o endereço MAC).
            val candidateDevices = LinkedHashMap<String, BluetoothDevice>()
            adapter.bondedDevices.orEmpty().forEach { device -> candidateDevices[device.address] = device }
            devicesFromEvents.forEach { (address, device) -> candidateDevices.putIfAbsent(address, device) }

            candidateDevices.values
                .filter { device -> isDeviceConnected(device) }
                .map { device -> device.name?.takeIf { it.isNotBlank() } ?: device.address }
                .minOrNull() // Se houver mais de um, mostra o primeiro em ordem alfabética.
        } catch (missingPermission: SecurityException) {
            null
        }
    }

    private fun isDeviceConnected(device: BluetoothDevice): Boolean =
        connectionStateFromEvents[device.address] ?: askSystemIfConnected(device) ?: false

    /**
     * BluetoothDevice.isConnected() existe no Android 8.1, mas é "oculto" (não aparece no SDK).
     * Por isso é chamado por reflexão. No 8.1 não há bloqueio a APIs ocultas.
     * Se não funcionar, devolve null e ficamos só com os eventos.
     */
    private fun askSystemIfConnected(device: BluetoothDevice): Boolean? = try {
        isConnectedMethod?.invoke(device) as? Boolean
    } catch (reflectionFailure: ReflectiveOperationException) {
        null
    } catch (missingPermission: SecurityException) {
        null
    }

    private companion object {
        /** Procurado uma vez só e reaproveitado. */
        val isConnectedMethod: Method? by lazy {
            try {
                BluetoothDevice::class.java.getMethod("isConnected")
            } catch (methodMissing: ReflectiveOperationException) {
                null
            }
        }
    }
}

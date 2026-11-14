package com.enzoemir.painel

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import java.time.LocalDateTime

/**
 * Tela inicial (launcher): relógio, data, cartão do Bluetooth e os atalhos.
 *
 * Ciclo de vida usado:
 *   onCreate → monta a tela e liga os toques (uma vez só)
 *   onStart  → tela ficou visível: atualiza relógio e Bluetooth e começa a escutar mudanças
 *   onStop   → tela saiu de vista (abriu outro app): para de escutar (não gasta nada)
 */
class MainActivity : MockupScaledActivity() {

    private lateinit var clockText: TextView
    private lateinit var dateText: TextView
    private lateinit var bluetoothIconCircle: View
    private lateinit var bluetoothIcon: ImageView
    private lateinit var bluetoothTitle: TextView
    private lateinit var bluetoothSubtitle: TextView
    private lateinit var bluetoothStatusMonitor: BluetoothStatusMonitor

    /**
     * O próprio Android avisa a cada minuto (ACTION_TIME_TICK, sempre na virada do minuto),
     * e também quando a hora ou o fuso mudam. Assim não precisamos de timer nem de thread.
     */
    private val timeChangedReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            updateClock()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        clockText = findViewById(R.id.clock_text)
        dateText = findViewById(R.id.date_text)
        bluetoothIconCircle = findViewById(R.id.bluetooth_icon_circle)
        bluetoothIcon = findViewById(R.id.bluetooth_icon)
        bluetoothTitle = findViewById(R.id.bluetooth_title)
        bluetoothSubtitle = findViewById(R.id.bluetooth_subtitle)

        bluetoothStatusMonitor = BluetoothStatusMonitor(this, ::showBluetoothStatus)

        bindShortcut(R.id.carlink_block, FytShortcut.CARLINK)
        bindShortcut(R.id.radio_block, FytShortcut.RADIO)
        bindShortcut(R.id.bluetooth_block, FytShortcut.BLUETOOTH)
        bindShortcut(R.id.bluetooth_card, FytShortcut.BLUETOOTH) // Cartão da esquerda também abre o BT.
        bindShortcut(R.id.equalizer_block, FytShortcut.EQUALIZER)
        bindShortcut(R.id.settings_block, FytShortcut.FYT_SETTINGS)
        findViewById<View>(R.id.apps_block).setOnClickListener { openAppDrawer() }
    }

    override fun onStart() {
        super.onStart()
        val timeEvents = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        registerReceiver(timeChangedReceiver, timeEvents)
        updateClock()
        // "Atualizar também ao voltar pra tela inicial": o start() já faz uma consulta na hora.
        bluetoothStatusMonitor.start()
    }

    override fun onStop() {
        unregisterReceiver(timeChangedReceiver)
        bluetoothStatusMonitor.stop()
        super.onStop()
    }

    /** Botão Voltar na tela inicial: não faz nada, de propósito. */
    @Suppress("OVERRIDE_DEPRECATION") // Na API 27 este é o jeito certo de tratar o Voltar.
    override fun onBackPressed() {
        // Intencionalmente vazio.
    }

    private fun bindShortcut(viewId: Int, shortcut: FytShortcut) {
        findViewById<View>(viewId).setOnClickListener {
            AppLauncher.open(this, shortcut.component, getString(shortcut.displayNameResId))
        }
    }

    private fun openAppDrawer() {
        startActivityWithoutAnimation(Intent(this, AppDrawerActivity::class.java))
    }

    private fun updateClock() {
        val now = LocalDateTime.now()
        clockText.text = ClockFormatter.formatTime(now)
        dateText.text = ClockFormatter.formatDate(now)
    }

    /** Desenha o cartão do Bluetooth nos dois estados do rascunho. */
    private fun showBluetoothStatus(connectedDeviceName: String?) {
        if (connectedDeviceName != null) {
            bluetoothIconCircle.setBackgroundResource(R.drawable.bg_circle_accent)
            bluetoothIcon.imageTintList = ColorStateList.valueOf(getColor(R.color.background))
            bluetoothTitle.text = connectedDeviceName
            bluetoothTitle.setTextColor(getColor(R.color.text_primary))
            bluetoothSubtitle.setText(R.string.bluetooth_connected)
            bluetoothSubtitle.setTextColor(getColor(R.color.accent))
        } else {
            bluetoothIconCircle.setBackgroundResource(R.drawable.bg_circle_disconnected)
            bluetoothIcon.imageTintList = ColorStateList.valueOf(getColor(R.color.text_secondary))
            bluetoothTitle.setText(R.string.bluetooth_no_device_title)
            bluetoothTitle.setTextColor(getColor(R.color.text_disconnected_title))
            bluetoothSubtitle.setText(R.string.bluetooth_no_device_subtitle)
            bluetoothSubtitle.setTextColor(getColor(R.color.text_secondary))
        }
    }
}

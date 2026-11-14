package com.enzoemir.painel

import android.os.Bundle
import android.view.View
import android.widget.GridView
import android.widget.TextView
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Gaveta de apps: grade com todos os apps que têm ícone, em ordem alfabética.
 * - Voltar (botão físico ou o da tela) → volta pra tela inicial.
 * - Tocar num app → abre o app e fecha a gaveta (o próximo Home cai na tela inicial).
 */
class AppDrawerActivity : MockupScaledActivity() {

    private lateinit var appsGrid: GridView
    private lateinit var emptyMessage: TextView

    /** Uma thread só, para carregar a lista sem travar a tela. */
    private val appLoadingExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_app_drawer)

        appsGrid = findViewById(R.id.apps_grid)
        emptyMessage = findViewById(R.id.apps_empty_message)

        findViewById<View>(R.id.drawer_back_button).setOnClickListener { finishWithoutAnimation() }

        appsGrid.setOnItemClickListener { _, _, position, _ ->
            val tappedApp = appsGrid.adapter.getItem(position) as LaunchableApp
            val opened = AppLauncher.open(this, tappedApp.component, tappedApp.label)
            if (opened) finishWithoutAnimation()
        }

        loadAppsInBackground()
    }

    /** Voltar na gaveta: volta pra tela inicial (sem animação). */
    @Suppress("OVERRIDE_DEPRECATION") // Na API 27 este é o jeito certo de tratar o Voltar.
    override fun onBackPressed() {
        finishWithoutAnimation()
    }

    override fun onDestroy() {
        appLoadingExecutor.shutdownNow()
        super.onDestroy()
    }

    private fun loadAppsInBackground() {
        val packageManagerForLoading = packageManager
        val ownPackageName = packageName
        appLoadingExecutor.execute {
            val launchableApps = InstalledAppsLoader.loadLaunchableApps(packageManagerForLoading, ownPackageName)
            // Mexer na tela só pode na thread principal.
            runOnUiThread {
                if (!isFinishing && !isDestroyed) showApps(launchableApps)
            }
        }
    }

    private fun showApps(launchableApps: List<LaunchableApp>) {
        if (launchableApps.isEmpty()) {
            appsGrid.visibility = View.GONE
            emptyMessage.visibility = View.VISIBLE
            return
        }
        appsGrid.adapter = AppGridAdapter(layoutInflater, launchableApps)
    }
}

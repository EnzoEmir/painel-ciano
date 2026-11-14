package com.enzoemir.painel

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast

/**
 * Abre outros apps com segurança: se o app não existir, estiver desativado
 * ou se recusar a abrir, mostra um aviso curto (Toast) em vez de travar.
 */
object AppLauncher {

    /** Guardamos o último aviso pra substituí-lo se o usuário tocar várias vezes seguidas. */
    private var lastWarningToast: Toast? = null

    /**
     * Tenta abrir [targetComponent]. [appDisplayName] aparece no aviso, se der errado.
     * @return true se o app foi aberto.
     */
    fun open(activity: Activity, targetComponent: ComponentName, appDisplayName: CharSequence): Boolean {
        val unavailableWarningResId = findUnavailableWarning(activity.packageManager, targetComponent)
        if (unavailableWarningResId != null) {
            showShortWarning(activity, activity.getString(unavailableWarningResId, appDisplayName))
            return false
        }

        // makeMainActivity = mesma intent que um launcher usa (MAIN + LAUNCHER).
        // Se o app já estiver aberto em segundo plano, ele volta pra frente em vez de abrir outra cópia.
        val launchIntent = Intent.makeMainActivity(targetComponent).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED or
                Intent.FLAG_ACTIVITY_NO_ANIMATION,
        )

        return try {
            activity.startActivity(launchIntent)
            MockupScaledActivity.disablePendingTransition(activity)
            true
        } catch (activityNotFound: ActivityNotFoundException) {
            showShortWarning(activity, activity.getString(R.string.warning_app_failed_to_open, appDisplayName))
            false
        } catch (notAllowed: SecurityException) {
            // Acontece se a tela do outro app não permitir ser aberta de fora (exported=false).
            showShortWarning(activity, activity.getString(R.string.warning_app_failed_to_open, appDisplayName))
            false
        }
    }

    /**
     * Verifica se a tela existe e está ativa.
     * @return o id do texto de aviso, ou null se estiver tudo certo.
     */
    private fun findUnavailableWarning(packageManager: PackageManager, targetComponent: ComponentName): Int? {
        // Com flags = 0, o Android só encontra componentes INSTALADOS e ATIVOS.
        val enabledActivityInfo = try {
            packageManager.getActivityInfo(targetComponent, 0)
        } catch (notFound: PackageManager.NameNotFoundException) {
            null
        }
        if (enabledActivityInfo != null) {
            // isEnabled confere a tela e o app inteiro.
            return if (enabledActivityInfo.isEnabled) null else R.string.warning_app_disabled
        }

        // Não achou entre os ativos. Procura incluindo os desativados, só pra escolher a mensagem certa.
        return try {
            packageManager.getActivityInfo(targetComponent, PackageManager.MATCH_DISABLED_COMPONENTS)
            R.string.warning_app_disabled
        } catch (notFound: PackageManager.NameNotFoundException) {
            R.string.warning_app_not_installed
        }
    }

    private fun showShortWarning(activity: Activity, message: String) {
        lastWarningToast?.cancel()
        // applicationContext: o Toast não segura referência à tela (evita vazamento de memória).
        lastWarningToast = Toast.makeText(activity.applicationContext, message, Toast.LENGTH_SHORT).also { it.show() }
    }
}

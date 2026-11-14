package com.enzoemir.painel

import android.app.Activity
import android.content.Context
import android.content.Intent

/**
 * Base das duas telas do app (tela inicial e gaveta).
 * - Aplica a escala do rascunho (MockupScale) antes de qualquer layout ser criado.
 * - Oferece abrir/fechar telas SEM animação.
 *
 * Usa android.app.Activity puro (sem AndroidX/AppCompat): menos código carregado.
 */
abstract class MockupScaledActivity : Activity() {

    /** Chamado pelo Android antes do onCreate: é aqui que trocamos a densidade. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(MockupScale.wrap(newBase))
    }

    /** Abre outra tela do próprio app sem animação de transição. */
    protected fun startActivityWithoutAnimation(intent: Intent) {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION))
        disablePendingTransition(this)
    }

    /** Fecha esta tela sem animação de transição. */
    protected fun finishWithoutAnimation() {
        finish()
        disablePendingTransition(this)
    }

    companion object {
        /**
         * overridePendingTransition(0, 0) = "a próxima troca de tela não tem animação".
         * Assim o app não depende do "Animator duration scale" (o que trava o launcher24).
         */
        @Suppress("DEPRECATION") // Substituto só existe a partir da API 34; a central é API 27.
        fun disablePendingTransition(activity: Activity) {
            activity.overridePendingTransition(0, 0)
        }
    }
}

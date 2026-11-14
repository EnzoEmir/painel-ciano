package com.enzoemir.painel

import android.content.Context
import android.content.res.Configuration
import android.util.DisplayMetrics
import android.view.WindowManager
import kotlin.math.roundToInt

/**
 * Faz o layout usar exatamente as medidas do rascunho, qualquer que seja a densidade da central.
 *
 * Como funciona: no Android, 1dp vale (densityDpi / 160) pixels. Aqui escolhemos um
 * densityDpi tal que a largura da tela em paisagem dê exatamente 1280dp.
 *   Ex.: tela de 1280px de largura → densityDpi 160 → 1dp = 1px (igual ao HTML).
 *
 * Isso vale só DENTRO deste app: nenhuma configuração do sistema (wm size/density) é alterada.
 * Custo: uma conta quando a tela abre. Nenhum custo durante o uso.
 */
object MockupScale {

    /** Largura do rascunho-launcher.html, em px. */
    private const val MOCKUP_WIDTH_UNITS = 1280f

    /** Devolve um Context com a densidade ajustada (ou o original, se algo der errado). */
    fun wrap(baseContext: Context): Context {
        val screenLongSidePx = readScreenLongSidePx(baseContext) ?: return baseContext

        val originalConfiguration = baseContext.resources.configuration
        val targetDensityDpi =
            (screenLongSidePx * DisplayMetrics.DENSITY_DEFAULT / MOCKUP_WIDTH_UNITS).roundToInt()
        if (targetDensityDpi <= 0 || originalConfiguration.densityDpi <= 0) return baseContext

        // Converte as medidas em dp da configuração original para a nova densidade,
        // só pra manter tudo coerente (o layout em si não depende delas).
        val dpConversionFactor = originalConfiguration.densityDpi.toFloat() / targetDensityDpi

        val scaledConfiguration = Configuration(originalConfiguration).apply {
            densityDpi = targetDensityDpi
            // Ignora o "tamanho da fonte" do sistema: os textos ficam com o tamanho do rascunho.
            fontScale = 1f
            screenWidthDp = (screenWidthDp * dpConversionFactor).roundToInt()
            screenHeightDp = (screenHeightDp * dpConversionFactor).roundToInt()
            smallestScreenWidthDp = (smallestScreenWidthDp * dpConversionFactor).roundToInt()
        }
        return baseContext.createConfigurationContext(scaledConfiguration)
    }

    /** Lado maior da tela física em pixels (1280 numa tela 1280x720). */
    @Suppress("DEPRECATION") // getRealMetrics é a forma correta na API 27.
    private fun readScreenLongSidePx(context: Context): Int? {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            ?: return null
        val realDisplayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getRealMetrics(realDisplayMetrics)
        val longSidePx = maxOf(realDisplayMetrics.widthPixels, realDisplayMetrics.heightPixels)
        return longSidePx.takeIf { it > 0 }
    }
}

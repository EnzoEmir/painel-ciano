package com.enzoemir.painel

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import java.text.Collator
import java.util.Locale

/** Um app que aparece na gaveta. */
data class LaunchableApp(
    val label: String,
    val component: ComponentName,
    val icon: Drawable,
)

/** Lista os apps que têm ícone (categoria LAUNCHER), em ordem alfabética. */
object InstalledAppsLoader {

    /**
     * Pode demorar um pouco num aparelho fraco (carregar dezenas de ícones),
     * por isso é chamado FORA da thread principal (ver AppDrawerActivity).
     */
    fun loadLaunchableApps(packageManager: PackageManager, ownPackageName: String): List<LaunchableApp> {
        // Mesma pergunta que todo launcher faz: "quem tem ícone pra aparecer na lista de apps?"
        val appsWithIconIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        // Collator pt-BR: ordena como um dicionário ("Árvore" fica junto do "A", não depois do "Z").
        val alphabeticalOrder = Collator.getInstance(Locale.forLanguageTag("pt-BR"))

        return packageManager.queryIntentActivities(appsWithIconIntent, 0)
            .asSequence()
            .filter { resolveInfo -> resolveInfo.activityInfo.packageName != ownPackageName }
            .map { resolveInfo ->
                val activityInfo = resolveInfo.activityInfo
                LaunchableApp(
                    label = resolveInfo.loadLabel(packageManager).toString().trim(),
                    component = ComponentName(activityInfo.packageName, activityInfo.name),
                    icon = resolveInfo.loadIcon(packageManager),
                )
            }
            .sortedWith(compareBy<LaunchableApp, String>(alphabeticalOrder) { app -> app.label })
            .toList()
    }
}

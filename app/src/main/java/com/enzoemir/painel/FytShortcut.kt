package com.enzoemir.painel

import android.content.ComponentName

/**
 * Os apps da FYT que a tela inicial abre, cada um por componente explícito
 * (pacote + classe da tela), exatamente como especificado.
 *
 * Um enum deixa tudo num lugar só: se a FYT mudar algum nome, é só editar aqui.
 * Obs.: "com.syu.radio/.Launch" é abreviação de "com.syu.radio/com.syu.radio.Launch".
 */
enum class FytShortcut(
    val packageName: String,
    val activityClassName: String,
    val displayNameResId: Int,
) {
    CARLINK("com.syu.carlink", "com.syu.carlink.MainActivity", R.string.shortcut_carlink),
    RADIO("com.syu.radio", "com.syu.radio.Launch", R.string.shortcut_radio),
    BLUETOOTH("com.syu.bt", "com.syu.bt.BtAct", R.string.shortcut_bluetooth),
    EQUALIZER("com.syu.eq", "com.syu.eq.Launch", R.string.shortcut_equalizer),
    FYT_SETTINGS("com.syu.settings", "com.syu.settings.MainActivity", R.string.shortcut_settings);

    val component: ComponentName
        get() = ComponentName(packageName, activityClassName)
}

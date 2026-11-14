// build.gradle.kts (raiz): só declara as versões dos plugins.
// "apply false" = baixa o plugin, mas quem o usa de fato é o módulo app/.
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.1.0" apply false
}

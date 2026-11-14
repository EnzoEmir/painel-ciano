import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.enzoemir.painel"

    // compileSdk: versão da API usada para COMPILAR (só afeta o build, não o aparelho).
    compileSdk = 35

    defaultConfig {
        applicationId = "com.enzoemir.painel"
        // A central é Android 8.1 de verdade = API 27.
        minSdk = 27
        // targetSdk = "testei até esta versão". Como o app só roda nesta central,
        // 27 é o valor honesto. Bônus: no 8.1 basta a permissão BLUETOOTH
        // (sem as permissões novas do Android 12+).
        targetSdk = 27
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        getByName("debug") {
            // No GitHub Actions, a chave fixa vem dos Secrets (veja .github/workflows/build.yml).
            // Sem essas variáveis (ex.: build local), o Android usa a chave de debug padrão.
            val keystorePath = System.getenv("PAINEL_KEYSTORE_PATH")
            val keystorePassword = System.getenv("PAINEL_KEYSTORE_PASSWORD")
            if (!keystorePath.isNullOrBlank() && !keystorePassword.isNullOrBlank()) {
                storeFile = file(keystorePath)
                storeType = "pkcs12"
                storePassword = keystorePassword
                keyAlias = "painel"
                keyPassword = keystorePassword
            }
        }
    }

    buildTypes {
        debug {
            // R8 "enxuga" o APK: remove do Kotlin tudo que o app não usa.
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// Sem "dependencies {}": nenhuma biblioteca extra. Só o Android + a biblioteca
// padrão do Kotlin (que o plugin do Kotlin adiciona sozinho).

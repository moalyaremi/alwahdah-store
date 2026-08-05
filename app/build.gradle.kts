import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

/* ═══════════════════════════════════════════════
   إعدادات المتجر — عدّل هذه القيم فقط
═══════════════════════════════════════════════ */
val storeDomain    = "alwahdah-tr.com"        // الدومين الأساسي (بلا https وبلا www)
val storeDomainWww = "www.alwahdah-tr.com"    // نسخة www
val storeAppId     = "com.alwahdah.store"     // معرّف التطبيق — لا يتغيّر بعد النشر
val storeAppName   = "متجر الوحدة"             // الاسم تحت الأيقونة
val storeVersion   = "1.0.0"
val storeVerCode   = 1

/* قراءة keystore.properties للبناء المحلي (اختياري) */
val localProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) FileInputStream(f).use { load(it) }
}

fun secret(env: String, prop: String): String? =
    System.getenv(env) ?: localProps.getProperty(prop)

android {
    namespace  = storeAppId
    compileSdk = 35

    defaultConfig {
        applicationId = storeAppId
        minSdk        = 21
        targetSdk     = 35
        versionCode   = storeVerCode
        versionName   = storeVersion

        manifestPlaceholders["hostName"]     = storeDomain
        manifestPlaceholders["hostNameWww"]  = storeDomainWww
        manifestPlaceholders["defaultUrl"]   = "https://$storeDomain/"
        manifestPlaceholders["launcherName"] = storeAppName
    }

    signingConfigs {
        create("release") {
            val ksPath = secret("KEYSTORE_PATH", "storeFile")
            if (!ksPath.isNullOrBlank() && file(ksPath).exists()) {
                storeFile     = file(ksPath)
                storePassword = secret("KEYSTORE_PASSWORD", "storePassword")
                keyAlias      = secret("KEY_ALIAS", "keyAlias")
                keyPassword   = secret("KEY_PASSWORD", "keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled   = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // وقّع فقط إن توفّر المفتاح
            val rc = signingConfigs.getByName("release")
            signingConfig = if (rc.storeFile != null) rc else null
        }
        debug {
            applicationIdSuffix = ".debug"
            isMinifyEnabled     = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    bundle {
        language { enableSplit = false }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation("com.google.androidbrowserhelper:androidbrowserhelper:2.5.0")
    implementation("androidx.browser:browser:1.8.0")
    implementation("androidx.core:core-ktx:1.13.1")
}

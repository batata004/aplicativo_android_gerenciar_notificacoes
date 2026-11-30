
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.gerenciar_notificacoes"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.gerenciar_notificacoes"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
	
    signingConfigs {
        create("fixa") {
            storeFile = file("chave.keystore")
            storePassword = "senha123"
            keyAlias = "senha"
            keyPassword = "senha123"
        }
    }	
	
    buildFeatures { buildConfig = true }
	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_17
		targetCompatibility = JavaVersion.VERSION_17
	}

	kotlinOptions {
		jvmTarget = "17"
	}
}
dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-ktx:1.9.1")
}

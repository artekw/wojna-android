plugins { id("com.android.application") version "9.5.3" }

android {
    namespace = "pl.wojna.gra"
    compileSdk = 36
    defaultConfig {
        applicationId = "pl.wojna.gra"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    // Aplikacja jest tylko po polsku, teksty stoją wprost w layoutach i kodzie.
    lint { disable += setOf("HardcodedText", "SetTextI18n") }
}

dependencies { testImplementation("junit:junit:4.13.2") }

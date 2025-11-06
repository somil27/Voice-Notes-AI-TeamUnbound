// Root-level build.gradle.kts

plugins {
    // These two from version catalog are okay
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false

    // ✅ Add Google Services plugin here with version (required)
    id("com.google.gms.google-services") version "4.4.2" apply false
}

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization") version "2.3.0"   // match your Kotlin version
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.0"  // if using Compose plugin
}

android {
    namespace = "com.example.scoutingapp"
    compileSdk = 36
    buildFeatures {
        buildConfig = true // enable buildConfig generation
    }

    defaultConfig {
        applicationId = "com.example.scouting_app"
        minSdk = 26
        targetSdk = 36

        buildConfigField(
            "String",
            "SUPABASE_URL",
            "\"${project.findProperty("SUPABASE_URL")}\""
        )
        buildConfigField(
            "String",
            "SUPABASE_ANON_KEY",
            "\"${project.findProperty("SUPABASE_ANON_KEY")}\""
        )

        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_21
            targetCompatibility = JavaVersion.VERSION_21
        }

        kotlin {
            jvmToolchain(21)
            compilerOptions {
                jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
            }
        }
    }
}

dependencies {
    implementation(platform(libs.supabase.bom))
    implementation("io.github.jan-tennert.supabase:postgrest-kt")

    implementation(libs.ktor.android)
    implementation(libs.serialization.json)
    implementation(libs.androidx.activity.compose)

    // Import the BOM using the catalog reference
    implementation(platform(libs.androidx.compose.bom))

    // When using the BOM, you do NOT specify versions for individual compose libraries
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3) // This gets its version from the BOM
    implementation("androidx.navigation:navigation-compose:2.7.7")



}

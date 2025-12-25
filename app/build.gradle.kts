plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.google.gms.google.services)
//    id("kotlin-kapt")

}

android {
    namespace = "com.uilover.appointment"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.uilover.appointment"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
        buildFeatures {
            viewBinding = true
        }
    buildFeatures {
        viewBinding = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }

}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(platform("com.google.firebase:firebase-bom:32.8.1"))
    implementation (libs.glide)
    implementation(libs.firebase.database)
    implementation(libs.androidx.activity)
    implementation("com.google.firebase:firebase-analytics")
    implementation ("com.google.firebase:firebase-auth")
    implementation ("com.google.firebase:firebase-database")


    implementation("androidx.drawerlayout:drawerlayout:1.1.1")
    implementation("com.google.android.material:material:1.9.0")

    // ViewModel et LiveData
    implementation ("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation ("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")


    // Material Design
    implementation ("com.google.android.material:material:1.11.0")

    // Existing dependencies
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
// Navigation Drawer
    implementation("androidx.drawerlayout:drawerlayout:1.2.0")
// CardView for suggestions
    implementation("androidx.cardview:cardview:1.0.0")
// RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")
}
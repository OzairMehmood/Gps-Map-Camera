plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.google.firebase.firebase.perf)
    alias(libs.plugins.google.gms.google.services)
    id("com.google.firebase.crashlytics")
    id("com.google.devtools.ksp")
    id("kotlin-parcelize")
    // id("io.github.farimarwat.lokalenow") version "1.3"
}

android {
    namespace = "com.smbapps.cameragpsphotomaker"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.smbapps.cameragpsphotomaker"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = file("G:/Software/Window/PApps/QuadSquadBackup/keystore/quadsquad2.jks")
            storePassword = "123456"
            keyAlias = "quad squad v2"
            keyPassword = "123456"
        }
    }

    buildTypes {
        getByName("release") {
            resValue("string", "app_id", "ca-app-pub-4486006838073203~2358115462")
            resValue("string", "BannerMain", "ca-app-pub-3940256099942544/9214589741")
            resValue("string", "BannerListing", "ca-app-pub-3940256099942544/9214589741")
            resValue("string", "BannerSetting", "ca-app-pub-3940256099942544/9214589741")
            resValue("string", "splash_native", "ca-app-pub-3940256099942544/2247696110")
            resValue("string", "NativeExit", "ca-app-pub-3940256099942544/2247696110")
            resValue("string", "open_app_overall", "ca-app-pub-3940256099942544/9257395921")
            resValue("string", "App_open_splash", "ca-app-pub-3940256099942544/9257395921")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        getByName("debug") {
            resValue("string", "app_id", "ca-app-pub-4486006838073203~2358115462")
            resValue("string", "BannerMain", "ca-app-pub-3940256099942544/9214589741")
            resValue("string", "BannerListing", "ca-app-pub-3940256099942544/9214589741")
            resValue("string", "BannerSetting", "ca-app-pub-3940256099942544/9214589741")
            resValue("string", "splash_native", "ca-app-pub-3940256099942544/2247696110")
            resValue("string", "NativeExit", "ca-app-pub-3940256099942544/2247696110")
            resValue("string", "InertialSplash", "ca-app-pub-3940256099942544/1033173712")
            resValue("string", "Inertialmain", "ca-app-pub-3940256099942544/1033173712")
            resValue("string", "open_app_overall", "ca-app-pub-3940256099942544/9257395921")
            resValue("string", "app_open_splash", "ca-app-pub-3940256099942544/9257395921")
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
    bundle {
        language {
            enableSplit = false
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    //Firebase
    implementation(platform("com.google.firebase:firebase-bom:33.1.2"))
    implementation("com.google.firebase:firebase-analytics-ktx")
    implementation("com.google.firebase:firebase-config-ktx")
    implementation("com.google.firebase:firebase-perf-ktx")
    implementation("com.google.firebase:firebase-crashlytics-ktx")
    implementation("com.google.firebase:firebase-messaging-ktx")

    //Glide ImageLoading
    implementation(libs.glide)
    annotationProcessor(libs.compiler)

    //Navigation
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    //ScaleAble Size
    implementation(libs.sdp.android)
    implementation(libs.ssp.android)

    //Koin DI
    implementation(libs.koin.android)

    //RoomDB
    implementation(libs.androidx.room.runtime)
    annotationProcessor(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    //RatingBar
    implementation(libs.simpleratingbar)

    //Dexter Permission
    implementation(libs.dexter)

    //Preference DataStore
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.play.services.ads)

    //Guava
    implementation(libs.guava)

    //ShimmerLayout
    implementation(libs.shimmer)

    //Consent Form
    implementation(libs.user.messaging.platform)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.process)
    ksp(libs.androidx.lifecycle.compiler)

    //Gson
    implementation("com.google.code.gson:gson:2.10.1")

    //Indicator
    implementation("com.tbuonomo:dotsindicator:5.0")


    //WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    //DropDown
    implementation("com.github.skydoves:powermenu:2.2.4")

    //Billing 7
    val billing_version = "7.0.0"

    implementation("com.android.billingclient:billing-ktx:$billing_version")

    //Lottie
    implementation("com.airbnb.android:lottie:6.4.0")


    ///for maps
    implementation("com.google.android.gms:play-services-maps:19.0.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("com.google.android.gms:play-services-vision-common:19.1.3")
    implementation("androidx.camera:camera-core:1.4.0-rc02")
    implementation("androidx.camera:camera-camera2:1.4.0-rc02")
    implementation("androidx.camera:camera-lifecycle:1.4.0-rc02")
    implementation("androidx.camera:camera-view:1.4.0-rc02")
    implementation("com.intuit.ssp:ssp-android:1.1.1")
    implementation("com.airbnb.android:lottie:6.4.0")
    implementation("org.jsoup:jsoup:1.13.1")
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.mapbox.maps:android:11.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation ("com.squareup.okhttp3:okhttp:4.11.0")
    //adsSdk
    implementation(project(":adsSDK"))

}
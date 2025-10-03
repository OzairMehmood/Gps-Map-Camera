package com.oziapps.gpsmapcameraapplication

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.ump.ConsentDebugSettings
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.gson.Gson
import com.oziapps.gpsmapcameraapplication.adsConfigs.clickListener
import com.oziapps.gpsmapcameraapplication.adsConfigs.firebaseAnalytics
import com.oziapps.gpsmapcameraapplication.adsConfigs.registerAppOpen
import com.quadsquad.ads_sdk.appOpen.SplashAppOpenAd
import com.quadsquad.ads_sdk.banners.BannerAdsUtils
import com.quadsquad.ads_sdk.interstitials.InterstitialAdAdsUtils
import com.quadsquad.ads_sdk.natives.NativeAdsUtils
import com.quadsquad.ads_sdk.utills.AdsConstant.TAG
import com.quadsquad.ads_sdk.utills.AdsConstant.isNetworkAvailable
import com.quadsquad.ads_sdk.utills.GoogleMobileAdsConsentManager
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.AdsConfig
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.val_App_open_splash
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.val_BannerListing
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.val_BannerMain
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.val_BannerSetting
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.val_InertialMain
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.val_InertialSplash
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.val_NativeExit
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.val_overall_app_open
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.val_splash_native


import com.smbapps.cameragpsphotomaker.R
import com.smbapps.cameragpsphotomaker.databinding.ActivitySplashBinding
import com.smbapps.cameragpsphotomaker.databinding.CustomNativeMediaAdBinding
import kotlinx.coroutines.*
import java.util.concurrent.atomic.AtomicBoolean

class SplashActivity : AppCompatActivity() {
    private val binding:ActivitySplashBinding by lazy {
        ActivitySplashBinding.inflate(layoutInflater)
    }

    private val isMobileAdsInitializeCalled = AtomicBoolean(false)
    private lateinit var googleMobileAdsConsentManager: GoogleMobileAdsConsentManager
    private var navigateJob: Job? = null
    private var nativeAdsUtils: NativeAdsUtils? = null
    private var bannerAdsUtils: BannerAdsUtils? = null
    private var interstitialAdAdsUtils: InterstitialAdAdsUtils? = null
    private lateinit var splashAppOpenAd: SplashAppOpenAd
    private lateinit var remoteConfig: FirebaseRemoteConfig
    private var isObserverAttached = false
    var appOpenId: String = ""

    @SuppressLint("SuspiciousIndentation")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        googleMobileAdsConsentManager = GoogleMobileAdsConsentManager.getInstance(applicationContext)
        googleMobileAdsConsentManager.gatherConsent(this) { consentError ->
            if (consentError != null) {
                // Consent not obtained in current session.
                Log.w(TAG, "${consentError.errorCode}. ${consentError.message}")
            }
            if (googleMobileAdsConsentManager.canRequestAds) {
                initializeMobileAdsSdk()
            }
        }

        // This sample attempts to load ads using consent obtained in the previous session.
        if (googleMobileAdsConsentManager.canRequestAds) {
            initializeMobileAdsSdk()
        }

        this?.firebaseAnalytics("splashScreen", "onViewCreated")
        splashAppOpenAd =
            SplashAppOpenAd(this ?: return, object : SplashAppOpenAd.OnShowAdCompleteListener {
                override fun onShowAdComplete() {
                    lifecycle.removeObserver(splashAppOpenAd)
                    this@SplashActivity?.firebaseAnalytics("splash_OpenApp_Complete", "splash_onShowAdComplete")
                }
            })

        binding.letsgo.clickListener {
            navigateToMainActivity()
            showInterstitial()
        }

        nativeAdsUtils = NativeAdsUtils(this ?: return)
        bannerAdsUtils = BannerAdsUtils(this@SplashActivity ?: return)
        interstitialAdAdsUtils = InterstitialAdAdsUtils(this@SplashActivity ?: return)
        if (isNetworkAvailable(this ?: return)) {
            this?.firebaseAnalytics("splash_internet_check", "internet is available")
            CoroutineScope(Dispatchers.IO).launch {
                defaultRemoteConfig()
            }
        } else {
            this?.firebaseAnalytics("splash_internet_check", "internet not available")
            CoroutineScope(Dispatchers.IO).launch {
                delay(3000)
                withContext(Dispatchers.Main) {
                    binding.letsgo.visibility = View.VISIBLE
                    binding.progressBar.visibility = View.GONE
                }
            }
        }


    }


    override fun onDestroy() {
        super.onDestroy()
        navigateJob?.cancel()
        nativeAdsUtils?.destroyNative()
        bannerAdsUtils?.bannerOnDestroy()
        lifecycle.removeObserver(splashAppOpenAd)
    }







    private fun isFirstLaunch(): Boolean {
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val isFirstLaunch = sharedPref.getBoolean("isFirstLaunch", true)
        if (isFirstLaunch) {
            sharedPref.edit().putBoolean("isFirstLaunch", false).apply()
        }
        return isFirstLaunch
    }

    private fun navigateToViewPagerFragment() {


       // startActivity(Intent(this, OnboardingActivity::class.java))
    }

    private fun navigateToMainActivity() {
        lifecycleScope.launch {
            delay(3000)
            val intent = Intent(this@SplashActivity, MainActivitysmb::class.java)
            startActivity(intent)
        }
    }

    private suspend fun defaultRemoteConfig() {
        this@SplashActivity?.firebaseAnalytics("splash_fetch_remote_config", "fetch_remote_config")
        withContext(Dispatchers.IO) {
            remoteConfig = FirebaseRemoteConfig.getInstance()
            val configSettings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600) // 1 hour
                .build()
            remoteConfig.setConfigSettingsAsync(configSettings)
            remoteConfig.setDefaultsAsync(R.xml.ads_remote_config)
            fetchAndActivateConfig()
        }
    }

    private fun fetchAndActivateConfig() {
        remoteConfig.fetchAndActivate()
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val updated = task.result
                    Log.d("splash", "Config params updated: $updated")
                    processConfig(remoteConfig)
                } else {
                    Log.w("splash", "Config params update failed")
                    binding.letsgo.visibility = View.VISIBLE
                    binding.progressBar.visibility = View.GONE
                }
            }

        remoteConfig.addOnConfigUpdateListener(object : ConfigUpdateListener {
            override fun onUpdate(configUpdate: ConfigUpdate) {
                Log.d("splash", "Updated keys: " + configUpdate.updatedKeys)

                // Check if the updated keys contain the relevant JSON key
                if (configUpdate.updatedKeys.contains("ads_jason1")) {
                    remoteConfig.activate().addOnCompleteListener(this@SplashActivity) {
                        processConfig(remoteConfig)
                    }
                }
            }

            override fun onError(error: FirebaseRemoteConfigException) {
                Log.w("splash", "Config update error with code: ${error.code}", error)
            }
        })
    }


    private fun processConfig(remoteConfig: FirebaseRemoteConfig) {
        val jsonConfig = remoteConfig.getString("ads_jason1")

        appOpenId = (this?.getString(R.string.app_open_splash) ?: return)
        Log.i("splash", "fetchAndActivateConfig: $jsonConfig")
        try {
            val adsConfig = Gson().fromJson(jsonConfig, AdsConfig::class.java)
                ?: throw Exception("AdsConfig is null")
            with(adsConfig) {
                val_BannerMain = BannerMain ?: false
                val_BannerListing = BannerListing ?: false
                val_BannerSetting = BannerSetting ?: false
                val_InertialSplash = InertialSplash ?: false
                val_InertialMain = InertialMain ?: false
                val_NativeExit = NativeExit ?: false
                val_App_open_splash = App_open_splash ?: false
                val_overall_app_open = overall_app_open ?: false
                val_splash_native=splash_native?:false

                CoroutineScope(Dispatchers.Main).launch {
                    if (!isObserverAttached) {
                        isObserverAttached = true
                        lifecycle.addObserver(splashAppOpenAd)
                        /*     this@SplashActivity.splashAppOpenAd.appOpenInit(
                                  val_App_open_splash,
               //  getString(R.string.app_open_id)
                                 "ca-app-pub-3940256099942544/9257395921"
                             )*/
                        this@SplashActivity?.application?.registerAppOpen()
                        loadInterstitial()
                        loadNativeAD()
                    }
                }
            }
        } catch (e: Exception) {
            this?.firebaseAnalytics("splash_process_config", "Failed to parse JSON")
            Log.e("splash", "Failed to parse JSON: ${e.message}")
            binding.letsgo.visibility = View.VISIBLE
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun loadNativeAD() {
        val adBinding = CustomNativeMediaAdBinding.inflate(layoutInflater)
        nativeAdsUtils?.loadNativeAd(
            adContainer = binding.nativeContainer,
            adView = adBinding.root,
            remoteValue = val_splash_native,
            adID = this?.getString(R.string.splash_native) ?: return,
            className = javaClass.simpleName,
            adHeadLine = adBinding.adHeadline,
            adBody = adBinding.adBody,
            adIcon = adBinding.adIcon,
            adMedia = adBinding.mediaView,
            adCallToAction = adBinding.adCallToAction,
            advertiser = adBinding.adAdvertiser,
            onAdRequest = {
                this?.firebaseAnalytics(
                    "splash_native_load_request",
                    "request for load native splash screen"
                )
                binding.nativeGroup.visibility = View.VISIBLE
            },
            onAdLoaded = {
                this?.firebaseAnalytics("splash_native_load", "load native splash screen")
                binding.nativeShimmer.root.visibility = View.GONE
                delayShowView()
            },
            onAdOpen = {
                this?.firebaseAnalytics("splash_native_open", "open native splash screen")
            },
            onAdClicked = {
                this?.firebaseAnalytics("splash_native_click", "click native splash screen")
            },
            onAdClosed = {
                this?.firebaseAnalytics("splash_native_close", "close native splash screen")
            },
            onAdImpression = {
                this?.firebaseAnalytics(
                    "splash_native_impression",
                    "impression native splash screen"
                )
            },
            onAdSwipeGestureClicked = {
                this?.firebaseAnalytics("splash_native_swipe", "swipe native splash screen")
            },
            onAdFailed = {
                this?.firebaseAnalytics(
                    "splash_native_load_error",
                    "error load native splash screen"
                )
                binding.nativeGroup.visibility = View.GONE
                delayShowView()
            }
        )
    }
    private fun delayShowView() {
        Handler(Looper.getMainLooper()).postDelayed({
            binding.letsgo.visibility = View.VISIBLE
            binding.progressBar.visibility = View.GONE
        }, 6000)
    }

    private fun loadInterstitial() {
        interstitialAdAdsUtils?.loadInterstitialAd(
            remoteValue = val_InertialSplash,
            adID = this?.getString(R.string.InertialSplash) ?: return,
            className = javaClass.simpleName,
            onAdFailed = {
                Log.e("splash", "loadInterstitial: onAdFailed ${it?.message}")
                this?.firebaseAnalytics(
                    "splash_interstitial_load_error",
                    "error load interstitial splash screen"
                )
            },
            onAdLoaded = {
                this?.firebaseAnalytics(
                    "splash_interstitial_loaded",
                    "loaded interstitial splash screen"
                )
            }
        )
    }

    private fun showInterstitial() {
        interstitialAdAdsUtils?.showInterstitial(
            onAdFailed = {
                Log.e("splash", "showInterstitial: onAdFailed ${it?.message}")
                this?.firebaseAnalytics(
                    "splash_interstitial_failedShow",
                    "failed show interstitial splash screen"
                )
            },
            onAdDismissed = {
                this?.firebaseAnalytics(
                    "splash_interstitial_dismiss",
                    "dismiss interstitial splash screen"
                )
            },
            onAdShowed = {
                this?.firebaseAnalytics(
                    "splash_interstitial_showed",
                    "showed interstitial splash screen"
                )
            },
            adNotAvailable = {
                Log.e("splash", "showInterstitial: adNotAvailable")
                this?.firebaseAnalytics(
                    "splash_interstitial_notAvailable",
                    "not available interstitial splash screen"
                )
            }
        )
    }

    private fun initializeMobileAdsSdk() {
        if (isMobileAdsInitializeCalled.getAndSet(true)) {
            return
        }
        // Set your test devices.
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder().setTestDeviceIds(listOf("098FF587759B164300276AD9A963C693","4BE51400F4CC9D6358E0115CBFBD0F77")).build()
        )
        ConsentDebugSettings.Builder(this).addTestDeviceHashedId("4BE51400F4CC9D6358E0115CBFBD0F77")
        CoroutineScope(Dispatchers.IO).launch {
            // Initialize the Google Mobile Ads SDK on a background thread.
            MobileAds.initialize(this@SplashActivity) {}
        }
    }

}

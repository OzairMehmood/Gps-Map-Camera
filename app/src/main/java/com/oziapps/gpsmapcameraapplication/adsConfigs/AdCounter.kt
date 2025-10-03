package com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs

import android.app.Activity
import android.os.CountDownTimer
import android.util.Log
import com.quadsquad.ads_sdk.interstitials.InterstitialAdAdsUtils
import com.smbapps.cameragpsphotomaker.R

class AdCounter(
    private val className: String,
    val activity: Activity?) {
    private val countdownTime: Long = 40000
    private val interval: Long = 1000
    private var countDownTimer: CountDownTimer? = null
    private var timeRemaining: Long = countdownTime
    private var isRunning: Boolean = false
    private var interstitialAdAdsUtils: InterstitialAdAdsUtils? = null

    init {
        interstitialAdAdsUtils = InterstitialAdAdsUtils(activity!!)
    }

    private fun loadInterstitial() {
        interstitialAdAdsUtils?.loadInterstitialAd(
            remoteValue = val_InertialSplash,
            adID = activity?.getString(R.string.InertialSplash) ?: return,
            className = className,
            onAdFailed = {},
            onAdLoaded = {}
        )
    }

    fun showInterstitial() {
        interstitialAdAdsUtils?.showInterstitial(
            onAdFailed = {},
            onAdDismissed = {},
            onAdShowed = {},
            adNotAvailable = {}
        )
    }

    fun startCountDown(onTick: (secondsLeft: Long) -> Unit, onFinish: () -> Unit) {
        if (isRunning) return

        countDownTimer = object : CountDownTimer(timeRemaining, interval) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsLeft = millisUntilFinished / 1000
                timeRemaining = millisUntilFinished
                Log.w(className, "onTick: $secondsLeft")
                onTick(secondsLeft)
            }

            override fun onFinish() {
                isRunning = false
                timeRemaining = countdownTime
                loadInterstitial()
                onFinish()
            }
        }.start()

        isRunning = true
    }

    fun cancelCountDown() {
        countDownTimer?.cancel()
        isRunning = false
    }
}
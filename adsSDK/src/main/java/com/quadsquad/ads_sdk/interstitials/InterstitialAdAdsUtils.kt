package com.quadsquad.ads_sdk.interstitials

import android.app.Activity
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.quadsquad.ads_sdk.BuildConfig
import com.quadsquad.ads_sdk.R
import com.quadsquad.ads_sdk.utills.AdsConstant
import com.quadsquad.ads_sdk.utills.AdsConstant.TAG

class InterstitialAdAdsUtils(val activity: Activity) {

    private var adIsLoading: Boolean = false

    fun loadInterstitialAd(
        adID: String,
        remoteValue: Boolean,
        className: String,
        onAdLoaded: () -> Unit,
        onAdFailed: (LoadAdError?) -> Unit
    ) {
        if (!BuildConfig.DEBUG && adID.contains(activity.getString(R.string.test_Interstitial_id))) {
            onAdFailed(null)
            Log.e(TAG, "$className loadInterstitial: test AD_ID found($adID)")
            return
        }
        if (!remoteValue) {
            onAdFailed(null)
            Log.e(TAG, "$className loadInterstitial: remote false AD_ID($adID)")
            return
        }
        if (!AdsConstant.isNetworkAvailable(activity)) {
            onAdFailed(null)
            Log.e(TAG, "$className loadInterstitial: no internet connection")
            return
        }
        if (adIsLoading || AdsConstant.mInterstitialAd != null) {
            return
        }
        adIsLoading = true
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            activity,
            adID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.d(TAG, adError.message)
                    AdsConstant.mInterstitialAd = null
                    adIsLoading = false
                    onAdFailed(adError)
                }

                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Ad was loaded. $className")
                    AdsConstant.mInterstitialAd = ad
                    adIsLoading = false
                    onAdLoaded()
                }
            },
        )
    }

    fun showInterstitial(
        onAdFailed: (AdError?) -> Unit,
        onAdDismissed: () -> Unit,
        onAdShowed: () -> Unit,
        adNotAvailable: () -> Unit
    ) {
        if (AdsConstant.mInterstitialAd != null) {
            AdsConstant.mInterstitialAd?.fullScreenContentCallback =
                object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        Log.d(TAG, "Ad was dismissed.")
                        // Don't forget to set the ad reference to null so you
                        // don't show the ad a second time.
                        AdsConstant.mInterstitialAd = null
                        AdsConstant.mainAppOpenAd = null
                        AdsConstant.isInterstitialAdShowing = false
                        onAdDismissed()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        Log.d(TAG, "Ad failed to show.")
                        // Don't forget to set the ad reference to null so you
                        // don't show the ad a second time.
                        AdsConstant.mInterstitialAd = null
                        AdsConstant.isInterstitialAdShowing = false
                        onAdFailed(adError)
                    }

                    override fun onAdShowedFullScreenContent() {
                        Log.d(TAG, "Ad showed fullscreen content.")
                        // Called when ad is dismissed.
                        AdsConstant.isInterstitialAdShowing = true
                        onAdShowed()
                    }
                }
            if (!AdsConstant.isMainOpenShowingAd) {
                AdsConstant.mInterstitialAd?.show(activity)
            }
        } else {
            adNotAvailable()
        }
    }
}
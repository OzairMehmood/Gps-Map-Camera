package com.quadsquad.ads_sdk.banners

import android.app.Activity
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import android.widget.FrameLayout
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.quadsquad.ads_sdk.utills.AdsConstant
import com.quadsquad.ads_sdk.BuildConfig
import com.quadsquad.ads_sdk.R
import com.quadsquad.ads_sdk.banners.enums.BannerType

class BannerAdsUtils(val activity: Activity) {

    private var adView: AdView? = null

    fun loadBanner(
        adContainer: FrameLayout,
        remoteValue: Boolean,
        adID: String,
        className: String,
        bannerType: BannerType = BannerType.ADAPTIVE_BANNER,
        showMediumRectangle: Boolean? = null,
        onAdClicked: () -> Unit,
        onAdClosed: () -> Unit,
        onAdFailed: (LoadAdError?) -> Unit,
        onAdImpression: () -> Unit,
        onAdLoaded: () -> Unit,
        onAdOpened: () -> Unit,
        onAdRequest: () -> Unit
    ) {
        if (!BuildConfig.DEBUG && adID.contains(activity.getString(R.string.test_banner_id))) {
            onAdFailed(null)
            Log.e(AdsConstant.TAG, "$className loadBanner: test AD_ID found($adID)")
            return
        }
        if (!remoteValue) {
            onAdFailed(null)
            Log.e(AdsConstant.TAG, "$className loadBanner: remote false AD_ID($adID)")
            return
        }
        if (!AdsConstant.isNetworkAvailable(activity)) {
            onAdFailed(null)
            Log.e(AdsConstant.TAG, "$className loadBanner: no internet connection")
            return
        }
        adView = AdView(activity)
        adView?.adUnitId = adID
        if (showMediumRectangle == true) {
            adView?.setAdSize(AdSize.MEDIUM_RECTANGLE)
        } else {
            try {
                adView?.setAdSize(getAdSize(activity, adContainer))
            } catch (ex: Exception) {
                adView?.setAdSize(AdSize.BANNER)
            }
        }

        val adRequest: AdRequest = when (bannerType) {
            BannerType.ADAPTIVE_BANNER -> {
                AdRequest
                    .Builder()
                    .build()
            }

            BannerType.COLLAPSIBLE_BOTTOM -> {
                AdRequest
                    .Builder()
                    .addNetworkExtrasBundle(AdMobAdapter::class.java, Bundle().apply {
                        putString("collapsible", "bottom")
                    })
                    .build()
            }

            BannerType.COLLAPSIBLE_TOP -> {
                AdRequest
                    .Builder()
                    .addNetworkExtrasBundle(AdMobAdapter::class.java, Bundle().apply {
                        putString("collapsible", "top")
                    })
                    .build()
            }
        }
        onAdRequest()
        adContainer.removeAllViews()
        adView?.loadAd(adRequest)
        adView?.adListener = object : AdListener() {
            override fun onAdClicked() {
                Log.w(AdsConstant.TAG, "$className loadBanner: onAdClicked")
                onAdClicked()
            }

            override fun onAdClosed() {
                Log.w(AdsConstant.TAG, "$className loadBanner: onAdClosed")
                onAdClosed()
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                Log.e(AdsConstant.TAG, "$className loadBanner: onAdFailedToLoad(${adError.message})")
                onAdFailed(adError)
            }

            override fun onAdImpression() {
                Log.w(AdsConstant.TAG, "$className loadBanner: onAdImpression")
                onAdImpression()
            }

            override fun onAdLoaded() {
                Log.w(AdsConstant.TAG, "$className loadBanner: onAdLoaded")
                displayBannerAd(adContainer)
                onAdLoaded()
            }

            override fun onAdOpened() {
                Log.w(AdsConstant.TAG, "$className loadBanner: onAdOpened")
                onAdOpened()
            }
        }
    }

    private fun displayBannerAd(adsPlaceHolder: FrameLayout) {
        try {
            adsPlaceHolder.removeAllViews()
            adsPlaceHolder.addView(adView)
        } catch (ex: Exception) {
            Log.e(AdsConstant.TAG, "inflateBannerAd: ${ex.message}")
        }
    }

    fun bannerOnPause() {
        try {
            adView?.pause()
        } catch (ex: Exception) {
            Log.e(AdsConstant.TAG, "bannerOnPause: ${ex.message}")
        }
    }

    fun bannerOnResume() {
        try {
            adView?.resume()
        } catch (ex: Exception) {
            Log.e(AdsConstant.TAG, "bannerOnPause: ${ex.message}")
        }
    }

    fun bannerOnDestroy() {
        try {
            adView?.destroy()
            adView = null
        } catch (ex: Exception) {
            Log.e(AdsConstant.TAG, "bannerOnPause: ${ex.message}")
        }
    }

    @Suppress("DEPRECATION")
    @Throws(Exception::class)
    private fun getAdSize(mActivity: Activity, adContainer: FrameLayout): AdSize {
        val display = mActivity.windowManager.defaultDisplay
        val outMetrics = DisplayMetrics()
        display.getMetrics(outMetrics)

        val density = outMetrics.density

        var adWidthPixels = adContainer.width.toFloat()
        if (adWidthPixels == 0f) {
            adWidthPixels = outMetrics.widthPixels.toFloat()
        }

        val adWidth = (adWidthPixels / density).toInt()
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(mActivity, adWidth)
    }
}
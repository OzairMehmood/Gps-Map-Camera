package com.quadsquad.ads_sdk.natives

import android.content.Context
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import androidx.appcompat.widget.AppCompatImageView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView
import com.quadsquad.ads_sdk.utills.AdsConstant
import com.quadsquad.ads_sdk.utills.AdsConstant.TAG
import com.quadsquad.ads_sdk.BuildConfig
import com.quadsquad.ads_sdk.R

class NativeAdsUtils(val context: Context) {
    private var nativeAd: NativeAd? = null

    fun loadNativeAd(
        adContainer: FrameLayout,
        remoteValue: Boolean,
        adID: String,
        className:String,
        adHeadLine: MaterialTextView? = null,
        adBody: MaterialTextView? = null,
        adIcon: AppCompatImageView? = null,
        adMedia: MediaView? = null,
        adCallToAction: MaterialButton? = null,
        advertiser: MaterialTextView? = null,
        adView: NativeAdView,
        onAdLoaded: () -> Unit,
        onAdOpen: () -> Unit,
        onAdClicked: () -> Unit,
        onAdClosed: () -> Unit,
        onAdImpression: () -> Unit,
        onAdSwipeGestureClicked: () -> Unit,
        onAdFailed: (LoadAdError?) -> Unit,
        onAdRequest: () -> Unit
    ) {
        if (!BuildConfig.DEBUG && adID.contains(context.getString(R.string.test_native_id))) {
            onAdFailed(null)
            Log.e(TAG, "$className loadNativeAd: test AD_ID found($adID)")
            return
        }
        if (!remoteValue) {
            onAdFailed(null)
            Log.e(TAG, "$className loadNativeAd: remote false AD_ID($adID)")
            return
        }
        if (!AdsConstant.isNetworkAvailable(context)) {
            onAdFailed(null)
            Log.e(TAG, "$className loadNativeAd: no internet connection")
            return
        }
        val adLoader = AdLoader.Builder(context, adID)
            .forNativeAd { ad: NativeAd ->
                this.nativeAd = ad
                populateNativeAdView(ad,
                    adHeadLine =adHeadLine,
                    adBody =adBody,
                    adIcon =adIcon,
                    adMedia =adMedia,
                    adCallToAction =adCallToAction,
                    advertiser =advertiser,
                    adView =adView)
                adContainer.addView(adView)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.e(TAG, "onAdFailedToLoad:$className: ${adError.message}", )
                    onAdFailed(adError)
                }

                override fun onAdClicked() {
                    super.onAdClicked()
                    onAdClicked()
                }

                override fun onAdClosed() {
                    super.onAdClosed()
                    onAdClosed()
                }

                override fun onAdImpression() {
                    super.onAdImpression()
                    onAdImpression()
                }

                override fun onAdLoaded() {
                    super.onAdLoaded()
                    onAdLoaded()
                }

                override fun onAdOpened() {
                    super.onAdOpened()
                    onAdOpen()
                }

                override fun onAdSwipeGestureClicked() {
                    super.onAdSwipeGestureClicked()
                    onAdSwipeGestureClicked()
                }
            }).build()
        adContainer.removeAllViews()
        onAdRequest()
        adLoader.loadAd(AdRequest.Builder().build())
    }

    fun destroyNative() {
        nativeAd?.destroy()
    }

    /**
     * Populates a [NativeAdView] object with data from a given [NativeAd].
     *
     * @param nativeAd the object containing the ad's assets
     * @param binding the binding object of the layout that has NativeAdView as the root view
     */
    private fun populateNativeAdView(
        nativeAd: NativeAd,
        adHeadLine: MaterialTextView?,
        adBody: MaterialTextView?,
        adIcon: AppCompatImageView?,
        adMedia: MediaView?,
        adCallToAction: MaterialButton?,
        advertiser: MaterialTextView?,
        adView: NativeAdView
    ) {
        // Set the media view.
        adView.mediaView = adMedia

        // Set other ad assets.
        adView.headlineView = adHeadLine
        adView.bodyView = adBody
        adView.callToActionView = adCallToAction
        adView.iconView = adIcon
        adView.advertiserView = advertiser

        // The headline and media content are guaranteed to be in every NativeAd.
        adHeadLine?.text = nativeAd.headline
        nativeAd.mediaContent?.let { adMedia?.mediaContent = it }

        // These assets aren't guaranteed to be in every NativeAd, so it's important to
        // check before trying to display them.
        if (nativeAd.body == null) {
            adBody?.visibility = View.INVISIBLE
        } else {
            adBody?.visibility = View.VISIBLE
            adBody?.text = nativeAd.body
        }

        if (nativeAd.callToAction == null) {
            adCallToAction?.visibility = View.INVISIBLE
        } else {
            adCallToAction?.visibility = View.VISIBLE
            adCallToAction?.text = nativeAd.callToAction
        }

        if (nativeAd.icon == null) {
            adIcon?.visibility = View.GONE
        } else {
            adIcon?.setImageDrawable(nativeAd.icon?.drawable)
            adIcon?.visibility = View.VISIBLE
        }

//        if (nativeAd.advertiser == null) {
//            advertiser?.visibility = View.INVISIBLE
//        } else {
//            advertiser?.text = nativeAd.advertiser
//            advertiser?.visibility = View.VISIBLE
//        }
        // This method tells the Google Mobile Ads SDK that you have finished populating your
        // native ad view with this native ad.
        adView.setNativeAd(nativeAd)
    }
}
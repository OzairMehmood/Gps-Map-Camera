package com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs

import androidx.annotation.Keep

@Keep
data class AdsConfig(
    val BannerMain: Boolean? = null,
    val BannerListing: Boolean? = null,
    val BannerSetting: Boolean? = null,
    val InertialMain: Boolean? = null,
    val InertialSplash: Boolean? = null,
    val NativeExit: Boolean? = null,
    val App_open_splash: Boolean? = null,
    val overall_app_open: Boolean? = null,
    val splash_native: Boolean? = null,

)

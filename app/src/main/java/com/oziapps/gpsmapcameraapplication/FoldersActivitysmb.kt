package com.oziapps.gpsmapcameraapplication

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.LoadAdError
import com.quadsquad.ads_sdk.banners.BannerAdsUtils
import com.quadsquad.ads_sdk.banners.enums.BannerType
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.val_BannerMain

import com.smbapps.cameragpsphotomaker.R
import com.smbapps.cameragpsphotomaker.databinding.ActivityFoldersBinding


class FoldersActivitysmb : AppCompatActivity() {
    private lateinit var adUtils: BannerAdsUtils
    private lateinit var backIcon: ImageView
    private lateinit var folderCardDefault: View
    private var folderClickListener: FolderClickListener? = null
    private lateinit var sharedPreferences: SharedPreferences
    private var isDefaultFolderSelected = true
    private lateinit var siteOneCard : View
    private var isSiteOneFolderSelected = true
    private lateinit var siteTwoCard : View
    private var isSiteTwoFolderSelected = true
    private val binding : ActivityFoldersBinding by lazy {
        ActivityFoldersBinding.inflate(layoutInflater)}
    @SuppressLint("InflateParams", "SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        adUtils= BannerAdsUtils(this?:return)
        setupBannerAds()

        sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)

        siteOneCard = findViewById(R.id.folders_card_2)
        siteTwoCard = findViewById(R.id.folders_card_3)

       siteOneCard.setOnClickListener {
            isSiteOneFolderSelected = !isSiteOneFolderSelected
            updateSiteOneFolderCard()
            isDefaultFolderSelected = false
           isSiteTwoFolderSelected = false
           updateFolderCard()
           updateSiteTwoCardFolder()
        }

        siteTwoCard.setOnClickListener {
            isSiteTwoFolderSelected = !isSiteTwoFolderSelected
           updateSiteTwoCardFolder()
            isDefaultFolderSelected = false
            isSiteOneFolderSelected = false
           updateSiteOneFolderCard()
            updateFolderCard()
        }

        folderCardDefault = findViewById(






            R.id.folders_card_1)
        isDefaultFolderSelected = sharedPreferences.getBoolean("isDefaultFolderSelected", false)
        updateFolderCard()

        isSiteOneFolderSelected = sharedPreferences.getBoolean("isSiteOneFolderSelected", false)
       updateSiteOneFolderCard()

        isSiteTwoFolderSelected = sharedPreferences.getBoolean("isSiteTwoFolderSelected", false)
        updateSiteTwoCardFolder()

        folderCardDefault.setOnClickListener {
            isDefaultFolderSelected = !isDefaultFolderSelected
            updateFolderCard()
            isSiteOneFolderSelected = false
            updateSiteOneFolderCard()
            isSiteTwoFolderSelected = false
            updateSiteTwoCardFolder()
        }

        backIcon = findViewById(R.id.back_icon_1)
        backIcon.setOnClickListener {
            val intent = Intent(this, MainActivitysmb::class.java)
            startActivity(intent)
            finish()
        }
    }

    @SuppressLint("ResourceAsColor")
    private fun updateFolderCard() {
        if (isDefaultFolderSelected) {
            folderCardDefault.setBackgroundResource(R.drawable.rounded_border2)
        } else {
           // folderCardDefault.setImageResource(R.drawable.folders_card)
        }

        // Store the updated state in SharedPreferences
        sharedPreferences.edit().putBoolean("isDefaultFolderSelected", isDefaultFolderSelected).apply()
    }

    @SuppressLint("ResourceAsColor")
    private fun updateSiteOneFolderCard() {
        if (isSiteOneFolderSelected) {
            siteOneCard.setBackgroundResource(R.drawable.rounded_border2)
        } else {
           // siteOneCard.setImageResource(R.drawable.folders_card)
        }

        // Store the updated state in SharedPreferences
        sharedPreferences.edit().putBoolean("isSiteOneFolderSelected", isSiteOneFolderSelected).apply()
   }

    @SuppressLint("ResourceAsColor")
    private fun updateSiteTwoCardFolder() {
    if (isSiteTwoFolderSelected) {
        siteTwoCard.setBackgroundResource(R.drawable.rounded_border2)
    }   else{
       // siteTwoCard.setImageResource(R.drawable.folders_card)
    }
        sharedPreferences.edit().putBoolean("isSiteTwoFolderSelected", isSiteTwoFolderSelected).apply()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, MainActivitysmb::class.java)
        startActivity(intent)
        finish()
    }

    interface FolderClickListener {
        fun onFolderClicked()
    }

    fun setFolderClickListener(listener: FolderClickListener) {
        folderClickListener = listener
    }

    private fun setupBannerAds() {
        adUtils.loadBanner(
            adContainer = binding?.bannerContainer!!,
            remoteValue = val_BannerMain,
            adID = getString(R.string.BannerMain),
            className = FoldersActivitysmb::class.java.simpleName,
            bannerType = BannerType.COLLAPSIBLE_BOTTOM,
            onAdClicked = { },
            onAdClosed = { },
            onAdFailed = { error: LoadAdError? ->
                binding?.shimmerViewContainer?.root?.visibility = View.GONE
                binding?.bannerContainer?.visibility = View.GONE
            },
            onAdImpression = { },
            onAdLoaded = {
                binding?.shimmerViewContainer?.root?.visibility = View.GONE

            },
            onAdOpened = { },
            onAdRequest = { }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        adUtils.bannerOnDestroy()
    }
    override fun onResume() {
        super.onResume()
        siteOneCard.setBackgroundResource(R.drawable.rounded_border)
        siteTwoCard.setBackgroundResource(R.drawable.rounded_border)
        folderCardDefault.setBackgroundResource(R.drawable.rounded_border)
        adUtils.bannerOnResume()
        // AdsConstant.isSplashFragmentActive=true


    }

    override fun onPause() {
        super.onPause()
        adUtils.bannerOnPause()
        // AdsConstant.isSplashFragmentActive=true
    }
}
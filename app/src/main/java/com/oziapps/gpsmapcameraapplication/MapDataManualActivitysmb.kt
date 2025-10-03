package com.oziapps.gpsmapcameraapplication

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import com.airbnb.lottie.LottieAnimationView
import com.google.android.gms.ads.LoadAdError
import com.quadsquad.ads_sdk.banners.BannerAdsUtils
import com.quadsquad.ads_sdk.banners.enums.BannerType
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.val_BannerMain

import com.smbapps.cameragpsphotomaker.R
import com.smbapps.cameragpsphotomaker.databinding.ActivityMapDataManualBinding

class MapDataManualActivitysmb : AppCompatActivity() {
    private lateinit var adUtils: BannerAdsUtils
    private lateinit var locationAnimationView: LottieAnimationView
    private lateinit var backIcon : ImageView
    private lateinit var dropDownIcon : ImageView
    private var isDropDownIconDown = true
    private lateinit var addMoreIcon : ImageView
    private val binding : ActivityMapDataManualBinding by lazy {
        ActivityMapDataManualBinding.inflate(layoutInflater)}
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        addMoreIcon = findViewById(R.id.add_more_icon_1)

        adUtils= BannerAdsUtils(this?:return)
        setupBannerAds()
        binding.apply {

        }
        locationAnimationView = findViewById(R.id.locationanimation)
        locationAnimationView.visibility = View.VISIBLE
        locationAnimationView.playAnimation()

        backIcon = findViewById(R.id.back_icon_3)
        backIcon.setOnClickListener {
            Toast.makeText(this, "You may add any one manual location", Toast.LENGTH_LONG).show()
        }

        dropDownIcon = findViewById(R.id.down_icon_1)
        dropDownIcon.setOnClickListener {
            if (isDropDownIconDown) {
                dropDownIcon.setImageResource(R.drawable.up_icon)
                val popupMenu = PopupMenu(this, dropDownIcon)
                popupMenu.inflate(R.menu.drop_down_menu)
                popupMenu.setOnMenuItemClickListener { menuItem ->
                    when (menuItem.itemId) {
                        R.id.menu_item_1 -> {
                            val intent = Intent(this, MapDataAutomaticActivitysmb::class.java)
                            startActivity(intent)
                            finish()
                            Toast.makeText(this, "Automatic Selected", Toast.LENGTH_SHORT).show()
                            true
                        }

                        R.id.menu_item_2 -> {
                            dropDownIcon.setImageResource(R.drawable.down_icon)
                            Toast.makeText(this, "Manual Selected", Toast.LENGTH_SHORT).show()
                            true
                        }

                        else -> false
                    }
                }
                popupMenu.show()
            } else {
                dropDownIcon.setImageResource(R.drawable.down_icon)
            }
            isDropDownIconDown = !isDropDownIconDown


        }

        addMoreIcon.setOnClickListener {
            val intent = Intent(this, MapDataManualEntryActivitysmb::class.java)
            startActivity(intent)
            finish()
        }


    }

    @Deprecated("Deprecated in Java", ReplaceWith(
        "Toast.makeText(this, \"You may add any one manual location\", Toast.LENGTH_LONG).show()",
        "android.widget.Toast",
        "android.widget.Toast"
    )
    )
    @SuppressLint("MissingSuperCall")
    override fun onBackPressed() {
        Toast.makeText(this, "You may add any one manual location", Toast.LENGTH_LONG).show()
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
        adUtils.bannerOnResume()
        // AdsConstant.isSplashFragmentActive=true


    }

    override fun onPause() {
        super.onPause()
        adUtils.bannerOnPause()
        // AdsConstant.isSplashFragmentActive=true
    }
}
package com.oziapps.gpsmapcameraapplication.adsConfigs

import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.content.ActivityNotFoundException
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.provider.OpenableColumns
import android.view.View
import android.webkit.MimeTypeMap
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.Group
import androidx.core.content.FileProvider
import androidx.core.net.toFile
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.documentfile.provider.DocumentFile
import androidx.fragment.app.Fragment
import com.google.firebase.analytics.FirebaseAnalytics
import com.quadsquad.ads_sdk.appOpen.AppOpenAd
import com.quadsquad.savestatus.videodownloader.storysaver.statuskeeper.adsConfigs.val_overall_app_open
import com.smbapps.cameragpsphotomaker.BuildConfig
import com.smbapps.cameragpsphotomaker.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

fun Activity.changeStatusBarColor(color: Int) {
    window.statusBarColor = color
}

fun View.clickListener(throttleTime: Long = 600L, action: () -> Unit) {
    this.setOnClickListener(object : View.OnClickListener {
        private var lastClickTime: Long = 0

        override fun onClick(v: View) {
            if (SystemClock.elapsedRealtime() - lastClickTime < throttleTime) return
            else action()
            lastClickTime = SystemClock.elapsedRealtime()
        }
    })
}

fun Group.setGroupClickListener(onClick: () -> Unit) {
    val rootView = parent as ConstraintLayout
    val referencedIds = referencedIds
    for (id in referencedIds) {
        rootView.findViewById<View>(id).clickListener { onClick() }
    }
}

fun Context.firebaseAnalytics(id: String, name: String) {
    val firebaseAnalytics = FirebaseAnalytics.getInstance(this)
    val bundle = Bundle().apply {
        putString(FirebaseAnalytics.Param.ITEM_ID, id)
        putString(FirebaseAnalytics.Param.ITEM_NAME, name)
        putString(FirebaseAnalytics.Param.CONTENT_TYPE, "text")
    }
    firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle)
}

fun Context.shareApp() {
    val appPackageName = packageName
    val shareIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(
            Intent.EXTRA_TEXT,
            "Check out this cool app: https://play.google.com/store/apps/details?id=$appPackageName"
        )
        type = "text/plain"
    }
    try {
        startActivity(Intent.createChooser(shareIntent, "Share via"))
    } catch (e: Exception) {
        e.printStackTrace()
        startActivity(shareIntent)
    }
}

fun Context.openPlayStoreForRating() {
    val packageName = packageName
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
        )
        startActivity(intent)
    }
}

fun Context.privacyPolicy() {
    val intent = Intent(Intent.ACTION_VIEW)
    intent.data =
        Uri.parse("https://professorappsprivacypolicy.blogspot.com/2024/10/privacy-policy-professor-apps.html")
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent)
    }
}

fun Context.isImageUri(uri: Uri): Boolean {
    return when (uri.scheme) {
        ContentResolver.SCHEME_CONTENT -> {
            val mimeType = contentResolver.getType(uri)
            mimeType?.startsWith("image/") == true
        }

        ContentResolver.SCHEME_FILE -> {
            val fileExtension = MimeTypeMap.getFileExtensionFromUrl(uri.toString())
            val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExtension)
            mimeType?.startsWith("image/") == true
        }

        else -> false
    }
}

fun Context.getFileName(uri: Uri): String? {
    return when (uri.scheme) {
        "content" -> {
            var name: String? = null
            val cursor: Cursor? = contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) {
                        name = it.getString(index)
                    }
                }
            }
            name
        }

        "file" -> {
            uri.path?.let { path ->
                val file = File(path)
                file.name
            }
        }

        else -> null
    }
}

fun Context.findSpecificSubDirectory(baseUri: Uri, pathSegments: List<String>): DocumentFile? {
    var currentDir: DocumentFile? = DocumentFile.fromTreeUri(this, baseUri)

    for (segment in pathSegments) {
        currentDir = currentDir?.findFile(segment)
        if (currentDir == null || !currentDir.isDirectory) {
            return null
        }
    }

    return currentDir
}

fun Context.isAppInstalled(packageName: String): Boolean {
    return try {
        packageManager.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}

fun Context.isServiceRunning(serviceClass: Class<out Any>): Boolean {
    val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val services = activityManager.getRunningServices(Int.MAX_VALUE)
    for (runningService in services) {
        if (serviceClass.name == runningService.service.className) {
            return true
        }
    }
    return false
}


fun Context.shareFile(uri: Uri) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = getMimeType(this@shareFile, uri)
        val myUri = if (uri.scheme == ContentResolver.SCHEME_CONTENT) {
            uri
        } else {
            FileProvider.getUriForFile(
                this@shareFile,
                BuildConfig.APPLICATION_ID + ".provider",
                uri.toFile()
            )
        }
        putExtra(Intent.EXTRA_STREAM, myUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        startActivity(Intent.createChooser(intent, "Share File"))
    } catch (e: Exception) {
        startActivity(intent)
    }
}


fun Context.shareWhatsApp(uri: Uri, packageName: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = getMimeType(this@shareWhatsApp, uri)
        `package` = packageName
        val myUri = if (uri.scheme == ContentResolver.SCHEME_CONTENT) {
            uri
        } else {
            FileProvider.getUriForFile(
                this@shareWhatsApp,
                BuildConfig.APPLICATION_ID + ".provider",
                uri.toFile()
            )
        }
        putExtra(Intent.EXTRA_STREAM, myUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    startActivity(intent)
}
fun Application.registerAppOpen() {
    val appOpenAd = AppOpenAd(this)
    val_overall_app_open?.let {
        appOpenAd.appOpenInit(
            remoteValue = it,
            adID = getString(R.string.open_app_overall)
        )
    }
    registerActivityLifecycleCallbacks(appOpenAd)
}

fun getMimeType(context: Context, uri: Uri): String? {
    return if (uri.scheme == ContentResolver.SCHEME_CONTENT) {
        context.contentResolver.getType(uri)
    } else {
        val fileExtension = MimeTypeMap.getFileExtensionFromUrl(uri.toString())
        MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExtension.lowercase())
    }
}

suspend fun DataStore<Preferences>.saveString(key: Preferences.Key<String>, value: String) {
    edit { preferences ->
        preferences[key] = value
    }
}

fun DataStore<Preferences>.getString(key: Preferences.Key<String>): Flow<String?> {
    return data.map { preferences ->
        preferences[key]
    }
}

suspend fun DataStore<Preferences>.saveBoolean(key: Preferences.Key<Boolean>, value: Boolean) {
    edit { preferences ->
        preferences[key] = value
    }
}

fun DataStore<Preferences>.getBoolean(key: Preferences.Key<Boolean>): Flow<Boolean?> {
    return data.map { preferences ->
        preferences[key]
    }
}

suspend fun DataStore<Preferences>.saveInt(key: Preferences.Key<Int>, value: Int) {
    edit { preferences ->
        preferences[key] = value
    }
}

fun DataStore<Preferences>.getInt(key: Preferences.Key<Int>): Flow<Int?> {
    return data.map { preferences ->
        preferences[key]
    }
}

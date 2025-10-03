package com.oziapps.gpsmapcameraapplication.viewmodels

import android.annotation.SuppressLint
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.PointF
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.room.Room
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.tasks.Task
import com.oziapps.gpsmapcameraapplication.DataBase.ImageDatabase
import com.oziapps.gpsmapcameraapplication.DataBase.ImageModel
import com.oziapps.gpsmapcameraapplication.DataBase.ImageWithLocation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ImageSavingViewModelsmb : ViewModel() {
    var windspeed: String = ""
    var pulsecode: String = ""
    var ShortAddress: String = ""
    var Address: String = ""
    var Weather: String = ""
    var humidity: String = ""
    var pressure: String = ""
    var Accuracy: String = ""
    var Altitude: String = ""
    lateinit var database: ImageDatabase
    var isDefaultFolderSelected = true
    var isSiteOneFolderSelected = true
    var isSiteTwoFolderSelected = true
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    // Variables to hold latitude and longitude values
    var latitude: Double? = null
    var longitude: Double? = null
    fun initLocationClient(context: Context) {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    }

     fun getAddressFromLocation(latitude: Double, longitude: Double, context: Context) {
        val geocoder = Geocoder(context, Locale.getDefault())
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                if (addresses != null) {
                    if (addresses.isNotEmpty()) {
                        // Get the address components
                        val address = addresses[0]
                        ShortAddress = address.thoroughfare ?: ""
                        Address = address.getAddressLine(0) ?: ""

                        // Optionally update UI or notify user
                        CoroutineScope(Dispatchers.Main).launch {
//                            Toast.makeText(
//                                context,
//                                "Short Address: $ShortAddress\nFull Address: $Address",
//                                Toast.LENGTH_LONG
//                            ).show()

                            Log.e("TAG", "Image capture failed: ${ShortAddress}", )
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(
                        context,
                        "Error retrieving address: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun getCurrentDateTime(): String {
        val calendar = Calendar.getInstance()
        return calendar.time.toString()
    }

    // Get current timezone
    private fun getTimeZone(): String {
        return TimeZone.getDefault().id
    }


    fun getAddressAndLocationBefore(context: Context) {
        // Step 1: Get current location
        getCurrentLocation(context)

        // Step 2: Ensure latitude and longitude are not null
        if (latitude != null && longitude != null) {
            try {
                // Step 3: Convert location to address
                getAddressFromLocation(latitude!!, longitude!!, context)
            } catch (e: IOException) {
                e.printStackTrace()
                Toast.makeText(context, "Unable to fetch address. Check network and try again.", Toast.LENGTH_LONG).show()
            }
        } else {
            // Handle null location data gracefully
           // Toast.makeText(context, "Location data unavailable. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }


    @SuppressLint("MissingPermission")
    fun getCurrentLocation(context: Context) {
        // Initialize the FusedLocationProviderClient if not done yet
        if (!::fusedLocationClient.isInitialized) {
            initLocationClient(context)
        }

        val locationTask: Task<Location> = fusedLocationClient.lastLocation

        locationTask.addOnSuccessListener { location: Location? ->
            if (location != null) {
                // Assign latitude and longitude to the variables
                latitude = location.latitude
                longitude = location.longitude
                Accuracy = "${location.accuracy} meters"
                Altitude = "${location.altitude} meters"

                val geocoder = Geocoder(context, Locale.getDefault())
                val addresses = geocoder.getFromLocation(latitude!!, longitude!!, 1)

                if (addresses != null && addresses.isNotEmpty()) {
                    pulsecode = addresses[0].postalCode ?: "N/A"
                } else {
                    pulsecode = "N/A"
                }

//                Toast.makeText(context, "Lat: $latitude, Long: $longitude", Toast.LENGTH_SHORT)
//                    .show()
            } else {
                Toast.makeText(context, "Unable to get location", Toast.LENGTH_SHORT).show()
            }
        }

        locationTask.addOnFailureListener { exception ->
            Toast.makeText(
                context,
                "Failed to get location: ${exception.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun getWeatherInfo(lat: Double, lon: Double) {
        val apiKey = "460e52bf1c4593ea00b1bbc5dbf99311"
        val url =
            "https://api.openweathermap.org/data/2.5/weather?lat=$lat&lon=$lon&appid=$apiKey&units=metric"

        // Initialize OkHttp client
        val client = OkHttpClient()

        // Build the request
        val request = Request.Builder()
            .url(url)
            .build()

        // Make the network request in a coroutine
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Execute the request
                val response = client.newCall(request).execute()

                // Parse the response
                response.body?.let { responseBody ->
                    val jsonResponse = JSONObject(responseBody.string())

                    // Extract data from JSON
                    Weather = jsonResponse.getJSONArray("weather").getJSONObject(0)
                        .getString("description")
                    windspeed = jsonResponse.getJSONObject("wind").getString("speed") + " m/s"
                    humidity = jsonResponse.getJSONObject("main").getString("humidity") + "%"
                    pressure = jsonResponse.getJSONObject("main").getString("pressure") + " hPa"

                    // Post results to the main thread if needed
                    withContext(Dispatchers.Main) {
                        // Update your UI or notify changes here if required
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    @SuppressLint("InflateParams")



    private fun captureImageDefault(
        context: Context,
        previewView: PreviewView,
        cardView1: View,
        cardView2: View,
        mapFragment: SupportMapFragment,
        selector: CameraSelector
    ) {

         var isImageSaved = false
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)

                    .build()
                val preview = Preview.Builder()
                    .build()
                    .also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val file = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM),
                    "Camera/IMG_${
                        SimpleDateFormat(
                            "yyyyMMdd_HHmmss",
                            Locale.US
                        ).format(Date())
                    }.jpg"
                )
                val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
                //val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                val cameraSelector = selector
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    context as LifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )

                imageCapture.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            // Check if image has already been saved
                            if (isImageSaved) return

                            // Mark the image as saved
                            isImageSaved = true

                            // Continue with the image saving and processing logic
                          /*  getCurrentLocation(context)
                            latitude?.let {
                                longitude?.let { it1 ->
                                    getAddressFromLocation(
                                        it,
                                        it1,
                                        context
                                    )
                                }
                            }*/
                            latitude?.let { longitude?.let { it1 -> getWeatherInfo(it, it1) } }
                            outputFileResults.savedUri ?: Uri.fromFile(file)
                            val capturedBitmap = BitmapFactory.decodeFile(file.absolutePath)
                            val combinedBitmap = Bitmap.createBitmap(
                                capturedBitmap.width,
                                capturedBitmap.height,
                                Bitmap.Config.ARGB_8888
                            )
                            val canvas = Canvas(combinedBitmap)
                            canvas.drawBitmap(capturedBitmap, 0f, 0f, null)

                            val scaleFactor = 3.5f
                            val card1Position = PointF(800f, 2480f)
                            val card2Position = PointF(30f, 2480f)

                            drawViewOnCanvas(cardView1, canvas, scaleFactor, card1Position)
                            drawViewOnCanvas(cardView2, canvas, scaleFactor, card2Position)

                            mapFragment.getMapAsync { googleMap ->
                                googleMap.snapshot { mapBitmap ->
                                    if (mapBitmap != null) {
                                        drawMapOnCanvas(
                                            mapBitmap,
                                            canvas,
                                            scaleFactor,
                                            card2Position
                                        )
                                        saveCombinedBitmap(combinedBitmap, file)
                                        database = Room.databaseBuilder(
                                            context,
                                            ImageDatabase::class.java, "ImageDB"
                                        ).build()
                                        GlobalScope.launch {
                                            latitude?.let {
                                                longitude?.let { it1 ->
                                                    ImageWithLocation(
                                                        0,
                                                        (outputFileResults.savedUri
                                                            ?: Uri.fromFile(file)).toString(),
                                                        it,
                                                        it1
                                                    )
                                                }
                                            }?.let { database.imageDao().InsertImage(it) }
                                            withContext(Dispatchers.Main) {
//                                                Toast.makeText(
//                                                    context,
//                                                    "Image saved to gallery with lat/long",
//                                                    Toast.LENGTH_SHORT
//                                                ).show()
                                            }

                                            latitude?.let {
                                                longitude?.let { it1 ->
                                                    ImageModel(
                                                        0,
                                                        it,
                                                        it1,
                                                        (outputFileResults.savedUri
                                                            ?: Uri.fromFile(file)).toString(),
                                                        windspeed,
                                                        pulsecode,
                                                        ShortAddress,
                                                        Address,
                                                        getCurrentDateTime(),
                                                        getTimeZone(),
                                                        Weather,
                                                        humidity,
                                                        pressure,
                                                        Accuracy,
                                                        Altitude
                                                    )
                                                }
                                            }?.let {
                                                database.imageDao().insertImage(
                                                    it
                                                )
                                            }
                                        }

                                        Toast.makeText(
                                            context,
                                            "Image saved to gallery",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        val mediaScanIntent =
                                            Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                                        mediaScanIntent.data = Uri.fromFile(file)
                                        context.sendBroadcast(mediaScanIntent)
                                    }
                                }
                            }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            Log.e(TAG, "Image capture failed: ${exception.message}", exception)
                            Toast.makeText(context, "Failed to save image", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error binding camera use cases: ${e.message}", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }



   /* private fun captureImageDefault(
        context: Context,
        previewView: PreviewView,
        cardView1: View,
        cardView2: View,
        mapFragment: SupportMapFragment
    ) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .build()
                val preview = Preview.Builder()
                    .build()
                    .also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val file = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM),
                    "Camera/IMG_${
                        SimpleDateFormat(
                            "yyyyMMdd_HHmmss",
                            Locale.US
                        ).format(Date())
                    }.jpg"
                )
                val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    context as LifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )

                imageCapture.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            getCurrentLocation(context)
                            latitude?.let {
                                longitude?.let { it1 ->
                                    getAddressFromLocation(
                                        it,
                                        it1,
                                        context
                                    )
                                }
                            }
                            latitude?.let { longitude?.let { it1 -> getWeatherInfo(it, it1) } }
                            outputFileResults.savedUri ?: Uri.fromFile(file)
                            val capturedBitmap = BitmapFactory.decodeFile(file.absolutePath)
                            val combinedBitmap = Bitmap.createBitmap(
                                capturedBitmap.width,
                                capturedBitmap.height,
                                Bitmap.Config.ARGB_8888
                            )
                            val canvas = Canvas(combinedBitmap)
                            canvas.drawBitmap(capturedBitmap, 0f, 0f, null)

                            val scaleFactor = 3.5f
                            val card1Position = PointF(800f, 2480f)
                            val card2Position = PointF(30f, 2480f)

                            drawViewOnCanvas(cardView1, canvas, scaleFactor, card1Position)
                            drawViewOnCanvas(cardView2, canvas, scaleFactor, card2Position)

                            mapFragment.getMapAsync { googleMap ->
                                googleMap.snapshot { mapBitmap ->
                                    if (mapBitmap != null) {
                                        drawMapOnCanvas(
                                            mapBitmap,
                                            canvas,
                                            scaleFactor,
                                            card2Position
                                        )
                                        saveCombinedBitmap(combinedBitmap, file)
                                        database = Room.databaseBuilder(
                                            context,
                                            ImageDatabase::class.java, "ImageDB"
                                        ).build()
                                        GlobalScope.launch {
                                            latitude?.let {
                                                longitude?.let { it1 ->
                                                    ImageWithLocation(
                                                        0,
                                                        (outputFileResults.savedUri
                                                            ?: Uri.fromFile(file)).toString(),
                                                        it,
                                                        it1
                                                    )
                                                }
                                            }?.let { database.imageDao().InsertImage(it) }
                                            withContext(Dispatchers.Main) {
                                                Toast.makeText(
                                                    context,
                                                    "Image saved to gallery with lat/long",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }

                                            latitude?.let {
                                                longitude?.let { it1 ->
                                                    ImageModel(
                                                        0,
                                                        it,
                                                        it1,
                                                        (outputFileResults.savedUri
                                                            ?: Uri.fromFile(file)).toString(),
                                                        windspeed,
                                                        pulsecode,
                                                        ShortAddress,
                                                        Address,
                                                        getCurrentDateTime(),
                                                        getTimeZone(),
                                                        Weather,
                                                        humidity,
                                                        pressure,
                                                        Accuracy,
                                                        Altitude
                                                    )
                                                }
                                            }?.let {
                                                database.imageDao().insertImage(
                                                    it
                                                )
                                            }

                                        }
                                        Log.d(
                                            "CheckPath",
                                            "onImageSaved: " + latitude?.let {
                                                longitude?.let { it1 ->
                                                    ImageModel(
                                                        0,
                                                        it,
                                                        it1,
                                                        (outputFileResults.savedUri
                                                            ?: Uri.fromFile(file)).toString(),
                                                        windspeed,
                                                        "21",
                                                        "1",
                                                        "1",
                                                        "2",
                                                        "3",
                                                        Weather,
                                                        humidity,
                                                        pressure,
                                                        "21",
                                                        "32"
                                                    )
                                                }
                                            }
                                        )

                                        Toast.makeText(
                                            context,
                                            "Image saved to gallery",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        val mediaScanIntent =
                                            Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                                        mediaScanIntent.data = Uri.fromFile(file)
                                        context.sendBroadcast(mediaScanIntent)
                                    }
                                }
                            }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            Log.e(TAG, "Image capture failed: ${exception.message}", exception)
                            Toast.makeText(context, "Failed to save image", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error binding camera use cases: ${e.message}", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }*/

    private fun drawViewOnCanvas(view: View, canvas: Canvas, scaleFactor: Float, position: PointF) {
        val tempBitmap = Bitmap.createBitmap(
            (view.width * scaleFactor).toInt(),
            (view.height * scaleFactor).toInt(),
            Bitmap.Config.ARGB_8888
        )
        val tempCanvas = Canvas(tempBitmap)
        tempCanvas.scale(scaleFactor, scaleFactor)
        view.draw(tempCanvas)
        canvas.drawBitmap(tempBitmap, position.x, position.y, null)
    }

    private fun drawMapOnCanvas(
        mapBitmap: Bitmap,
        canvas: Canvas,
        scaleFactor: Float,
        position: PointF
    ) {
        val scaledMapBitmap = Bitmap.createScaledBitmap(
            mapBitmap,
            (mapBitmap.width * scaleFactor).toInt(),
            (mapBitmap.height * scaleFactor).toInt(),
            true
        )
        canvas.drawBitmap(scaledMapBitmap, position.x, position.y, null)
    }

    private fun saveCombinedBitmap(bitmap: Bitmap, file: File) {
        val outputStream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
        outputStream.flush()
        outputStream.close()
    }

    private fun captureImageSiteOne(
        context: Context,
        previewView: PreviewView,
        cardView1: View,
        cardView2: View,
        mapFragment: SupportMapFragment,
        selector: CameraSelector
    ) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .build()
                val preview = Preview.Builder()
                    .build()
                    .also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val file = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM),
                    "GPS Map Camera App/Site 1/IMG_${
                        SimpleDateFormat(
                            "yyyyMMdd_HHmmss",
                            Locale.US
                        ).format(Date())
                    }.jpg"
                )
                file.parentFile?.mkdirs()
                val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
                //val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                val cameraSelector =selector
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    context as LifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )

                imageCapture.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            outputFileResults.savedUri ?: Uri.fromFile(file)
                            val capturedBitmap = BitmapFactory.decodeFile(file.absolutePath)
                            val combinedBitmap = Bitmap.createBitmap(
                                capturedBitmap.width,
                                capturedBitmap.height,
                                Bitmap.Config.ARGB_8888
                            )
                            val canvas = Canvas(combinedBitmap)
                            canvas.drawBitmap(capturedBitmap, 0f, 0f, null)

                            val scaleFactor = 3.5f
                            val card1Position = PointF(800f, 2480f)
                            val card2Position = PointF(30f, 2480f)

                            drawViewOnCanvas(cardView1, canvas, scaleFactor, card1Position)
                            drawViewOnCanvas(cardView2, canvas, scaleFactor, card2Position)

                            mapFragment.getMapAsync { googleMap ->
                                googleMap.snapshot { mapBitmap ->
                                    if (mapBitmap != null) {
                                        drawMapOnCanvas(
                                            mapBitmap,
                                            canvas,
                                            scaleFactor,
                                            card2Position
                                        )
                                        saveCombinedBitmap(combinedBitmap, file)
                                        database = Room.databaseBuilder(
                                            context,
                                            ImageDatabase::class.java, "ImageDB"
                                        ).build()
                                        GlobalScope.launch {
                                            latitude?.let {
                                                longitude?.let { it1 ->
                                                    ImageWithLocation(
                                                        0,
                                                        (outputFileResults.savedUri
                                                            ?: Uri.fromFile(file)).toString(),
                                                        it,
                                                        it1
                                                    )
                                                }
                                            }?.let { database.imageDao().InsertImage(it) }
                                            withContext(Dispatchers.Main) {
//                                                Toast.makeText(
//                                                    context,
//                                                    "Image saved to gallery with lat/long",
//                                                    Toast.LENGTH_SHORT
//                                                ).show()
                                            }

                                            latitude?.let {
                                                longitude?.let { it1 ->
                                                    ImageModel(
                                                        0,
                                                        it,
                                                        it1,
                                                        (outputFileResults.savedUri
                                                            ?: Uri.fromFile(file)).toString(),
                                                        windspeed,
                                                        pulsecode,
                                                        ShortAddress,
                                                        Address,
                                                        getCurrentDateTime(),
                                                        getTimeZone(),
                                                        Weather,
                                                        humidity,
                                                        pressure,
                                                        Accuracy,
                                                        Altitude
                                                    )
                                                }
                                            }?.let {
                                                database.imageDao().insertImage(
                                                    it
                                                )
                                            }
                                        }
                                        Toast.makeText(
                                            context,
                                            "Image saved to DCIM/GPS Map Camera App/Site 1",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        val mediaScanIntent =
                                            Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                                        mediaScanIntent.data = Uri.fromFile(file)
                                        context.sendBroadcast(mediaScanIntent)
                                    }
                                }
                            }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            Log.e(TAG, "Image capture failed: ${exception.message}", exception)
                            Toast.makeText(context, "Failed to save image", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error binding camera use cases: ${e.message}", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    private fun captureImageSiteTwo(
        context: Context,
        previewView: PreviewView,
        cardView1: View,
        cardView2: View,
        mapFragment: SupportMapFragment,
        selector: CameraSelector
    ) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .build()
                val preview = Preview.Builder()
                    .build()
                    .also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val file = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM),
                    "GPS Map Camera App/Site 2/IMG_${
                        SimpleDateFormat(
                            "yyyyMMdd_HHmmss",
                            Locale.US
                        ).format(Date())
                    }.jpg"
                )
                file.parentFile?.mkdirs()
                val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
                val cameraSelector = selector
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    context as LifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )

                imageCapture.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            outputFileResults.savedUri ?: Uri.fromFile(file)
                            val capturedBitmap = BitmapFactory.decodeFile(file.absolutePath)
                            val combinedBitmap = Bitmap.createBitmap(
                                capturedBitmap.width,
                                capturedBitmap.height,
                                Bitmap.Config.ARGB_8888
                            )
                            val canvas = Canvas(combinedBitmap)
                            canvas.drawBitmap(capturedBitmap, 0f, 0f, null)

                            val scaleFactor = 3.5f
                            val card1Position = PointF(800f, 2480f)
                            val card2Position = PointF(30f, 2480f)

                            drawViewOnCanvas(cardView1, canvas, scaleFactor, card1Position)
                            drawViewOnCanvas(cardView2, canvas, scaleFactor, card2Position)

                            mapFragment.getMapAsync { googleMap ->
                                googleMap.snapshot { mapBitmap ->
                                    if (mapBitmap != null) {
                                        drawMapOnCanvas(
                                            mapBitmap,
                                            canvas,
                                            scaleFactor,
                                            card2Position
                                        )
                                        saveCombinedBitmap(combinedBitmap, file)
                                        database = Room.databaseBuilder(
                                            context,
                                            ImageDatabase::class.java, "ImageDB"
                                        ).build()
                                        GlobalScope.launch {
                                            latitude?.let {
                                                longitude?.let { it1 ->
                                                    ImageWithLocation(
                                                        0,
                                                        (outputFileResults.savedUri
                                                            ?: Uri.fromFile(file)).toString(),
                                                        it,
                                                        it1
                                                    )
                                                }
                                            }?.let { database.imageDao().InsertImage(it) }
                                            withContext(Dispatchers.Main) {
//                                                Toast.makeText(
//                                                    context,
//                                                    "Image saved to gallery with lat/long",
//                                                    Toast.LENGTH_SHORT
//                                                ).show()
                                            }

                                            latitude?.let {
                                                longitude?.let { it1 ->
                                                    ImageModel(
                                                        0,
                                                        it,
                                                        it1,
                                                        (outputFileResults.savedUri
                                                            ?: Uri.fromFile(file)).toString(),
                                                        windspeed,
                                                        pulsecode,
                                                        ShortAddress,
                                                        Address,
                                                        getCurrentDateTime(),
                                                        getTimeZone(),
                                                        Weather,
                                                        humidity,
                                                        pressure,
                                                        Accuracy,
                                                        Altitude
                                                    )
                                                }
                                            }?.let {
                                                database.imageDao().insertImage(
                                                    it
                                                )
                                            }
                                        }
                                        Toast.makeText(
                                            context,
                                            "Image saved to DCIM/GPS Map Camera App/Site 2",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        val mediaScanIntent =
                                            Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                                        mediaScanIntent.data = Uri.fromFile(file)
                                        context.sendBroadcast(mediaScanIntent)
                                    }
                                }
                            }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            Log.e(TAG, "Image capture failed: ${exception.message}", exception)
                            Toast.makeText(context, "Failed to save image", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error binding camera use cases: ${e.message}", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun captureAndSaveImageDefault(
        context: Context,
        previewView: PreviewView,
        cardView1: View,
        cardView2: View,
        mapFragment: SupportMapFragment,
        selector: CameraSelector
    ) {
        if (isDefaultFolderSelected) {
            captureImageDefault(context, previewView, cardView1, cardView2, mapFragment,selector)
        } else {
            Toast.makeText(context, "Default folder not selected", Toast.LENGTH_SHORT).show()
        }
    }

    fun captureAndSaveImageSiteOne(
        context: Context,
        previewView: PreviewView,
        cardView1: View,
        cardView2: View,
        mapFragment: SupportMapFragment,
        selector: CameraSelector
    ) {
        if (isSiteOneFolderSelected) {
            captureImageSiteOne(context, previewView, cardView1, cardView2, mapFragment,selector)
        } else {
            Toast.makeText(context, "Site 1 folder not selected", Toast.LENGTH_SHORT).show()
        }
    }


    fun captureAndSaveImageSiteTwo(
        context: Context,
        previewView: PreviewView,
        cardView1: View,
        cardView2: View,
        mapFragment: SupportMapFragment,
        selector: CameraSelector
    ) {
        if (isSiteTwoFolderSelected) {
            captureImageSiteTwo(context, previewView, cardView1, cardView2, mapFragment, selector)
        } else {
            Toast.makeText(context, "Site 2 folder not selected", Toast.LENGTH_SHORT).show()
        }
    }

}
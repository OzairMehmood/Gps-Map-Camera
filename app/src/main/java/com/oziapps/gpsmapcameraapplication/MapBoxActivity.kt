package com.oziapps.gpsmapcameraapplication

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.TextView
import android.util.Log
import android.view.Gravity
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.room.Room
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.Style
import com.mapbox.maps.extension.style.image.image
import com.mapbox.maps.extension.style.layers.generated.symbolLayer
import com.mapbox.maps.extension.style.layers.properties.generated.IconAnchor
import com.mapbox.maps.extension.style.sources.generated.geoJsonSource
import com.mapbox.maps.extension.style.style
import com.mapbox.maps.plugin.gestures.addOnMapClickListener
import com.oziapps.gpsmapcameraapplication.DataBase.ImageDatabase
import com.oziapps.gpsmapcameraapplication.DataBase.ImageModel
import com.smbapps.cameragpsphotomaker.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MapBoxActivity : AppCompatActivity() {

    private lateinit var database: ImageDatabase
    private lateinit var mapView: MapView
    private var isMapStyleLoaded = false
    private var imageModel = listOf<ImageModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map_box)
        mapView = findViewById(R.id.mapView)

        // Initialize Room database
        database = Room.databaseBuilder(this, ImageDatabase::class.java, "ImageDB").build()

        checkPermissionsAndInitializeMap()
    }

    private fun checkPermissionsAndInitializeMap() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_MEDIA_IMAGES
        )

        if (permissions.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) {
            fetchImagesFromDatabaseAndShowOnMap()
        } else {
            ActivityCompat.requestPermissions(this, permissions, LOCATION_REQUEST_CODE)
        }
    }

    private fun fetchImagesFromDatabaseAndShowOnMap() {
        CoroutineScope(Dispatchers.IO).launch {
            imageModel = database.imageDao().getImageData()

            withContext(Dispatchers.Main) {
                if (imageModel.isNotEmpty()) {
                    showImagesOnMap(imageModel)
                    Log.e("Found", "Images found with location in database")
                } else {
                    Log.e("NOT", "No images found with location in database")
                }
            }
        }
    }

    private fun showImagesOnMap(images: List<ImageModel>) {
        val firstImage = images.firstOrNull() ?: return
        mapView.getMapboxMap().apply {
            setCamera(
                CameraOptions.Builder()
                    .center(Point.fromLngLat(firstImage.Long, firstImage.Lat))
                    .zoom(7.0)
                    .build()
            )
        }.loadStyle(
            styleExtension = style(Style.MAPBOX_STREETS) {
                images.forEachIndexed { index, imageModel ->
                    val imageUri = Uri.parse(imageModel.Imagepath)
                    val imageFile = File(imageUri.path)
                    if (imageFile.exists()) {
                        val bitmap = BitmapFactory.decodeFile(imageUri.path)
                        if (bitmap != null) {
                            val resizedBitmap = resizeBitmapToFit(bitmap, 150)
                            val circularBitmap = getCircularBitmap(resizedBitmap)

                            val imageId = "$CUSTOM_IMAGE_ID$index"
                            val sourceId = "$SOURCE_ID$index"
                            val layerId = "$LAYER_ID$index"

                            +image(imageId, circularBitmap)
                            +geoJsonSource(sourceId) {
                                geometry(Point.fromLngLat(imageModel.Long, imageModel.Lat))
                            }
                            +symbolLayer(layerId, sourceId) {
                                iconImage(imageId)
                                iconAnchor(IconAnchor.BOTTOM)
                            }

                            // Attach click listener specific to each marker
                            mapView.getMapboxMap().addOnMapClickListener { point ->
                                val clickedPoint = Point.fromLngLat(imageModel.Long, imageModel.Lat)
                                if (isPointCloseTo(point, clickedPoint)) {
                                    showImageDetailsDialog(imageModel)  // Display details for the clicked image
                                    return@addOnMapClickListener true
                                }
                                false
                            }
                        }
                    }
                }
            }
        ) {
            isMapStyleLoaded = true
        }
    }


    @SuppressLint("SetTextI18n")
    private fun showImageDetailsDialog(imageModel: ImageModel) {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            setPadding(24, 24, 24, 24)
        }

        val imageView = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                700
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
        }

        val imageUri = Uri.parse(imageModel.Imagepath)
        val imageFile = File(imageUri.path)
        if (imageFile.exists()) {
            val bitmap = BitmapFactory.decodeFile(imageUri.path)
            imageView.setImageBitmap(bitmap)
        }

        dialogLayout.addView(imageView)

        val textView = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            gravity = Gravity.CENTER_VERTICAL
            text = """ 
            Location: ${imageModel.Lat}, ${imageModel.Long}
            Wind Speed: ${imageModel.windspeed}
            Pulse Code: ${imageModel.pulsecode}
            Short Address: ${imageModel.ShortAddress}          
            Address: ${imageModel.Address}
            Date & Time: ${imageModel.Date_time}
            Time Zone: ${imageModel.TimeZoon}
            Weather: ${imageModel.Weather}
            Humidity: ${imageModel.humidity}
            Pressure: ${imageModel.pressure}
            Accuracy: ${imageModel.Accuracy}
            Altitude: ${imageModel.Altitude}
        """.trimIndent()
            setPadding(24, 24, 24, 24)
        }

        dialogLayout.addView(textView)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Image Details")
            .setView(dialogLayout)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .create()

        dialog.setOnShowListener {
            dialog.window?.setLayout(
                (resources.displayMetrics.widthPixels * 0.9).toInt(),
                (resources.displayMetrics.heightPixels * 0.8).toInt()
            )
        }

        dialog.show()
    }

    private fun isPointCloseTo(clickPoint: Point, targetPoint: Point): Boolean {
        val thresholdDistance = 0.0005
        val distance = Math.sqrt(
            Math.pow(clickPoint.latitude() - targetPoint.latitude(), 2.0) +
                    Math.pow(clickPoint.longitude() - targetPoint.longitude(), 2.0)
        )
        return distance < thresholdDistance
    }

    private fun resizeBitmapToFit(bitmap: Bitmap, maxSize: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val aspectRatio: Float = width.toFloat() / height.toFloat()
        val newWidth: Int
        val newHeight: Int

        if (aspectRatio > 1) {
            newWidth = maxSize

            newHeight = (maxSize / aspectRatio).toInt()
        } else {
            newHeight = maxSize
            newWidth = (maxSize * aspectRatio).toInt()
        }

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, false)
    }

    private fun getCircularBitmap(bitmap: Bitmap): Bitmap {
        val size = Math.min(bitmap.width, bitmap.height) + 40
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)

        val canvas = android.graphics.Canvas(output)
        val paint = android.graphics.Paint()
        paint.isAntiAlias = true
        paint.shader = android.graphics.BitmapShader(bitmap, android.graphics.Shader.TileMode.CLAMP, android.graphics.Shader.TileMode.CLAMP)

        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
        return output
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_REQUEST_CODE) {
            if (grantResults.isNotEmpty()) {
                permissions.forEachIndexed { index, permission ->
                    if (grantResults[index] == PackageManager.PERMISSION_DENIED) {
                        if (!ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", packageName, null)
                            }
                            startActivity(intent)
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val LOCATION_REQUEST_CODE = 101
        private const val CUSTOM_IMAGE_ID = "custom_image_id"
        private const val SOURCE_ID = "source_id"
        private const val LAYER_ID = "layer_id"
    }
}

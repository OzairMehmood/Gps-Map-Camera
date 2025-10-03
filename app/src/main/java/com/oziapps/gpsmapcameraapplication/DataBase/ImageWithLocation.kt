package com.oziapps.gpsmapcameraapplication.DataBase

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Image_Location")
data class ImageWithLocation(
    @PrimaryKey(autoGenerate = true)
    val id:Int=0,
    val ImagePath: String,
    val Lat: Double,
    val Long: Double
)


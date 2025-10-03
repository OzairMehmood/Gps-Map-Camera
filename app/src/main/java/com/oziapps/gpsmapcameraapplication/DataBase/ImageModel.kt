package com.oziapps.gpsmapcameraapplication.DataBase

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "image_table")
data class ImageModel(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val Lat: Double,
    val Long:Double,
    val Imagepath: String,
    val windspeed:String,
    val pulsecode:String,
    val ShortAddress:String,
    val Address:String,
    val Date_time:String,
    val TimeZoon:String,
    val Weather:String,
    val humidity:String,
    val pressure:String,
    val Accuracy:String,
    val Altitude:String
)





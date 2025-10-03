package com.oziapps.gpsmapcameraapplication.DataBase

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ImageModel::class,ImageWithLocation::class], version = 2)
abstract  class ImageDatabase : RoomDatabase(){
abstract fun  imageDao():ImageDao

}
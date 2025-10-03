package com.oziapps.gpsmapcameraapplication.DataBase

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface ImageDao {
    @Insert
 fun insertImage(image:ImageModel)
    @Insert
    fun InsertImage(image:ImageWithLocation)
    @Update
    suspend fun updateImage(image:ImageModel)
    @Delete
    suspend fun deleteImage(image:ImageModel)
    @Query("SELECT * FROM image_table")
    suspend fun getImageData(): List<ImageModel>
    @Query("SELECT id,Imagepath, Lat, Long FROM Image_Location")
    fun  getAllImagesWithLocation(): List<ImageWithLocation>



}

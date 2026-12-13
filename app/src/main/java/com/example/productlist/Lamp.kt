package com.example.productlist

import android.graphics.Bitmap
import java.util.UUID

data class Lamp(
    val id : String = UUID.randomUUID().toString(),
    val title : String,
    val price : Double,
    val photoId : Int,
    val photo : Bitmap? = null,
    val isInCard : Boolean = false
)

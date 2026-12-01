package com.example.productlist.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lamps")
data class LampEntity(
    @PrimaryKey val id : String,
    val title : String,
    val price : Double,
    val photoId : Int,
    val isInCard : Boolean = false

)

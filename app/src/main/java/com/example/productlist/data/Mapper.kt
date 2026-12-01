package com.example.productlist.data

import com.example.productlist.Lamp
import kotlin.String


fun LampEntity.toModel() : Lamp = Lamp(
    id = id,
    title = title,
    price = price,
    photoId = photoId,
    isInCard = isInCard
)

fun Lamp.toEntity() : LampEntity = LampEntity(
    id = id,
    title = title,
    price = price,
    photoId = photoId,
    isInCard = isInCard
)
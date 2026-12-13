package com.example.productlist.data

import com.example.productlist.Lamp

fun LampEntity.toModel(): Lamp = Lamp(
    id = id,
    title = title,
    price = price,
    photoId = photoId,
    photo = photo,
    isInCard = isInCard
)

fun Lamp.toEntity(): LampEntity = LampEntity(
    id = id,
    title = title,
    price = price,
    photoId = photoId,
    photo = photo,
    isInCard = isInCard
)

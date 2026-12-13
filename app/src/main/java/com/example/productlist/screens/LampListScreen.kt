package com.example.productlist.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.productlist.Lamp
import com.example.productlist.R
import com.example.productlist.ui.theme.ProductListTheme

@Composable
fun LampList(
    lamps: List<Lamp>,
    emptyText: String,
    modifier: Modifier = Modifier,
    onItemClick: (Lamp) -> Unit = {},
    onItemLongClick: (Lamp) -> Unit = {},
    onFavoriteClick: (Lamp) -> Unit = {}
) {
    if (lamps.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = emptyText, color = Color.Gray, fontSize = 14.sp)
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(lamps, key = { it.id }) { lamp ->
            LampItem(
                lamp = lamp,
                onItemClick = onItemClick,
                onItemLongClick = onItemLongClick,
                onFavoriteClick = onFavoriteClick
            )
        }
    }
}

@Composable
private fun LampItem(
    lamp: Lamp,
    onItemClick: (Lamp) -> Unit,
    onItemLongClick: (Lamp) -> Unit,
    onFavoriteClick: (Lamp) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onItemClick(lamp) },
                onLongClick = { onItemLongClick(lamp) }
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.LightGray)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val imageModifier = Modifier
                .size(70.dp)
                .clip(CircleShape)

            if (lamp.photo != null) {
                Image(
                    bitmap = lamp.photo.asImageBitmap(),
                    contentDescription = lamp.title,
                    modifier = imageModifier,
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(lamp.photoId),
                    contentDescription = lamp.title,
                    modifier = imageModifier,
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = lamp.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = "${lamp.price}", fontSize = 14.sp)
            }
            IconButton(onClick = { onFavoriteClick(lamp) }) {
                Icon(
                    painter = painterResource(
                        if (lamp.isInCard) R.drawable.baseline_favorite_24
                        else R.drawable.outline_favorite_24
                    ),
                    contentDescription = if (lamp.isInCard) "Убрать из избранного"
                    else "В избранное",
                    tint = if (lamp.isInCard) Color.Red else Color.DarkGray
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LampListPreview() {
    ProductListTheme {
        LampList(
            lamps = listOf(
                Lamp(id = "1", title = "Лампа настольная", price = 100.0, photoId = R.drawable.lamp1),
                Lamp(id = "2", title = "Лампа-торшер", price = 99.9, photoId = R.drawable.lamp2, isInCard = true),
                Lamp(id = "3", title = "Лампа подвесная", price = 79.9, photoId = R.drawable.lamp3)
            ),
            emptyText = "Список пуст"
        )
    }
}

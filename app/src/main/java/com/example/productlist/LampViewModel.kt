package com.example.productlist

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.productlist.data.AppDatabase
import com.example.productlist.data.LampDao
import com.example.productlist.data.LampEntity
import com.example.productlist.data.toEntity
import com.example.productlist.data.toModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class LampViewModel(private val dao: LampDao) : ViewModel() {

    val lamps: StateFlow<List<Lamp>> = dao.getAll()
        .map { entities -> entities.map { it.toModel() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favorites: StateFlow<List<Lamp>> = dao.getFavorites()
        .map { entities -> entities.map { it.toModel() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            if (dao.getCount() == 0) dao.insertAll(DEFAULT_LAMPS)
        }
    }

    fun addLamp(title: String, price: Double, photo: Bitmap?) {
        val lamp = Lamp(
            id = UUID.randomUUID().toString(),
            title = title,
            price = price,
            photoId = R.drawable.image,
            photo = photo
        )
        viewModelScope.launch { dao.insert(lamp.toEntity()) }
    }

    fun removeLamp(lamp: Lamp) = viewModelScope.launch {
        dao.delete(lamp.toEntity())
    }

    fun removeAll() = viewModelScope.launch {
        dao.deleteAll()
    }

    fun toggleFavorite(lamp: Lamp) = viewModelScope.launch {
        dao.toggleFavorite(lamp.id, !lamp.isInCard)
    }

    companion object {

        private val DEFAULT_LAMPS = listOf(
            LampEntity("1", "Лампа настольная", 100.0, R.drawable.lamp1),
            LampEntity("2", "Лампа-торшер", 99.9, R.drawable.lamp2),
            LampEntity("3", "Лампа подвесная", 79.9, R.drawable.lamp3)
        )

        fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                LampViewModel(AppDatabase.getDatabase(context).lampDao())
            }
        }
    }
}

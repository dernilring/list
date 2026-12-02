package com.example.productlist

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.productlist.data.AppDatabase
import com.example.productlist.data.LampDao
import com.example.productlist.data.LampEntity
import com.example.productlist.data.toEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.nio.file.Files.delete

class LampViewModel(private val dao : LampDao) : ViewModel() {

    val lampList = mutableStateListOf(
        LampEntity( id = "1", title = "lamp1", price = 100.0, photoId = R.drawable.lamp1),
        LampEntity(id = "2", title ="lamp2", price = 99.9, photoId =  R.drawable.lamp2, ),
        LampEntity(id = "3", title = "lamp3", price =79.9, photoId = R.drawable.lamp3 )
    )
    init {
        viewModelScope.launch {
            if (dao.getCount() == 0) dao.insertAll(lampList)
        }
    }

    companion object{
        fun factory(context: Context) : ViewModelProvider.Factory = viewModelFactory {
            initializer {
                LampViewModel(AppDatabase.getDatabase(context).lampDao())
            }

        }
    }
    val lampsFromDB= dao.getAll().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
    )

    fun addLamp(lamp: Lamp){
        lampList.add( lamp.toEntity())
        viewModelScope.launch {
        dao.insert(lamp.toEntity())
        }
    }
    fun removeLamp(lamp: Lamp){
        viewModelScope.launch {
           dao.delete(lamp.toEntity())
        }
    }
    fun removeAll(){
        viewModelScope.launch {
            dao.deleteAll()
        }
    }
    fun toggleFavorite(lamp: Lamp) {
        viewModelScope.launch {
            dao.toggleFavorite(lamp.id,  !lamp.isInCard)
        }
    }
}


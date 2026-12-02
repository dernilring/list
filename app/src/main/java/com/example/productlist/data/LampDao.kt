package com.example.productlist.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.productlist.Lamp
import kotlinx.coroutines.flow.Flow

@Dao
interface LampDao {
    @Query("SELECT COUNT(*) FROM lamps")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lamps: List<LampEntity>)

    @Query("SELECT * FROM lamps")
    fun getAll() : Flow<List<LampEntity>>

    @Insert
    suspend fun insert(lamp: LampEntity)

    @Delete
    suspend fun delete(lamp: LampEntity)

    @Query("DELETE FROM lamps")
    suspend fun deleteAll()

    @Query("UPDATE lamps SET isInCard = :value WHERE id = :id")
    suspend fun toggleFavorite(id: String, value: Boolean)

}
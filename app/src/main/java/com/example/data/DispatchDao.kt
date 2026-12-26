package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DispatchDao {
  @Query("SELECT * FROM drivers ORDER BY id ASC")
  fun observeDrivers(): Flow<List<DriverEntity>>

  @Query("SELECT COUNT(*) FROM drivers")
  suspend fun getDriverCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDrivers(drivers: List<DriverEntity>)

  @Query("SELECT * FROM dispatches ORDER BY date ASC, departureTime ASC, id DESC")
  fun observeDispatches(): Flow<List<DispatchEntity>>

  @Query("SELECT COUNT(*) FROM dispatches")
  suspend fun getDispatchCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDispatch(dispatch: DispatchEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDispatches(dispatches: List<DispatchEntity>)

  @Update
  suspend fun updateDispatch(dispatch: DispatchEntity)

  @Query("DELETE FROM dispatches WHERE id = :id")
  suspend fun deleteDispatchById(id: Long)

  @Query(
    "UPDATE dispatches SET status = :status, confirmedAt = :confirmedAt WHERE id = :id"
  )
  suspend fun confirmDispatch(id: Long, status: String, confirmedAt: String)

  @Query(
    "UPDATE dispatches SET status = :status, completedAt = :completedAt WHERE id = :id"
  )
  suspend fun completeDispatch(id: Long, status: String, completedAt: String)
}

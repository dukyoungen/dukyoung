package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dispatches")
data class DispatchEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val date: String,
  val vehicleNumber: String,
  val driverName: String,
  val origin: String,
  val destination: String,
  val departureTime: String,
  val cargoNote: String,
  val status: String = DispatchStatus.PENDING.name,
  val confirmedAt: String? = null,
  val completedAt: String? = null,
  val createdAt: Long = System.currentTimeMillis(),
) {
  val statusEnum: DispatchStatus
    get() = DispatchStatus.fromName(status)
}

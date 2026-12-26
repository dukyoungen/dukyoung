package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "drivers")
data class DriverEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val vehicleNumber: String,
  val phone: String,
  val truckType: String,
)

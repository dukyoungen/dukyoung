package com.example.data

import kotlinx.coroutines.flow.Flow

class DispatchRepository(private val dao: DispatchDao) {
  val drivers: Flow<List<DriverEntity>> = dao.observeDrivers()
  val dispatches: Flow<List<DispatchEntity>> = dao.observeDispatches()

  suspend fun ensureSeeded() {
    if (dao.getDriverCount() == 0) {
      dao.insertDrivers(SeedData.drivers)
    }
    if (dao.getDispatchCount() == 0) {
      dao.insertDispatches(SeedData.buildDispatches())
    }
  }

  suspend fun createDispatch(
    date: String,
    vehicleNumber: String,
    driverName: String,
    origin: String,
    destination: String,
    departureTime: String,
    cargoNote: String,
  ) {
    dao.insertDispatch(
      DispatchEntity(
        date = date.trim(),
        vehicleNumber = vehicleNumber.trim(),
        driverName = driverName.trim(),
        origin = origin.trim(),
        destination = destination.trim(),
        departureTime = departureTime.trim(),
        cargoNote = cargoNote.trim(),
        status = DispatchStatus.PENDING.name,
      )
    )
  }

  suspend fun updateDispatch(dispatch: DispatchEntity) {
    dao.updateDispatch(dispatch)
  }

  suspend fun deleteDispatch(id: Long) {
    dao.deleteDispatchById(id)
  }

  suspend fun confirmDispatch(id: Long): String {
    val now = DateTimeUtils.nowTimestamp()
    dao.confirmDispatch(
      id = id,
      status = DispatchStatus.CONFIRMED.name,
      confirmedAt = now,
    )
    return now
  }

  suspend fun completeDispatch(id: Long): String {
    val now = DateTimeUtils.nowTimestamp()
    dao.completeDispatch(
      id = id,
      status = DispatchStatus.COMPLETED.name,
      completedAt = now,
    )
    return now
  }
}

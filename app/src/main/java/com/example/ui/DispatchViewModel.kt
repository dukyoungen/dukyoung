package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdminStatusFilter
import com.example.data.AppMode
import com.example.data.DateTimeUtils
import com.example.data.DispatchEntity
import com.example.data.DispatchRepository
import com.example.data.DispatchStatus
import com.example.data.DriverEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DispatchFormState(
  val editingId: Long? = null,
  val date: String = DateTimeUtils.today(),
  val vehicleNumber: String = "",
  val driverName: String = "",
  val origin: String = "",
  val destination: String = "",
  val departureTime: String = "09:00",
  val cargoNote: String = "",
  val errorMessage: String? = null,
) {
  val isEditing: Boolean
    get() = editingId != null
}

data class DispatchUiState(
  val appMode: AppMode = AppMode.ADMIN,
  val drivers: List<DriverEntity> = emptyList(),
  val allDispatches: List<DispatchEntity> = emptyList(),
  val filteredAdminDispatches: List<DispatchEntity> = emptyList(),
  val adminFilter: AdminStatusFilter = AdminStatusFilter.ALL,
  val selectedDriverName: String = "",
  val driverDispatches: List<DispatchEntity> = emptyList(),
  val pendingCount: Int = 0,
  val confirmedCount: Int = 0,
  val completedCount: Int = 0,
  val formState: DispatchFormState = DispatchFormState(),
  val isCompactFormOpen: Boolean = false,
  val deleteTarget: DispatchEntity? = null,
)

class DispatchViewModel(private val repository: DispatchRepository) : ViewModel() {

  private val appMode = MutableStateFlow(AppMode.ADMIN)
  private val adminFilter = MutableStateFlow(AdminStatusFilter.ALL)
  private val selectedDriverName = MutableStateFlow("")
  private val formState = MutableStateFlow(DispatchFormState())
  private val isCompactFormOpen = MutableStateFlow(false)
  private val deleteTarget = MutableStateFlow<DispatchEntity?>(null)

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val messages = _messages.asSharedFlow()

  init {
    viewModelScope.launch { repository.ensureSeeded() }
  }

  private val baseDataFlow =
    combine(repository.drivers, repository.dispatches) { drivers, dispatches ->
      drivers to dispatches
    }

  private val uiControlFlow =
    combine(appMode, adminFilter, selectedDriverName, formState, isCompactFormOpen) {
      mode,
      filter,
      driver,
      form,
      formOpen ->
      ControlSnapshot(mode, filter, driver, form, formOpen)
    }

  val uiState: StateFlow<DispatchUiState> =
    combine(baseDataFlow, uiControlFlow, deleteTarget) { (drivers, dispatches), ctrl, delTarget ->
        val resolvedDriver =
          ctrl.selectedDriverName.ifEmpty { drivers.firstOrNull()?.name.orEmpty() }

        val adminList =
          when (ctrl.adminFilter) {
            AdminStatusFilter.ALL -> dispatches
            AdminStatusFilter.UNCONFIRMED ->
              dispatches.filter { it.statusEnum == DispatchStatus.PENDING }
          }

        val driverList =
          dispatches
            .filter { it.driverName == resolvedDriver }
            .sortedWith(
              compareBy<DispatchEntity> { statusPriority(it.statusEnum) }
                .thenBy { it.date }
                .thenBy { it.departureTime }
            )

        DispatchUiState(
          appMode = ctrl.appMode,
          drivers = drivers,
          allDispatches = dispatches,
          filteredAdminDispatches = adminList,
          adminFilter = ctrl.adminFilter,
          selectedDriverName = resolvedDriver,
          driverDispatches = driverList,
          pendingCount = dispatches.count { it.statusEnum == DispatchStatus.PENDING },
          confirmedCount = dispatches.count { it.statusEnum == DispatchStatus.CONFIRMED },
          completedCount = dispatches.count { it.statusEnum == DispatchStatus.COMPLETED },
          formState = ctrl.formState,
          isCompactFormOpen = ctrl.isCompactFormOpen,
          deleteTarget = delTarget,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DispatchUiState(),
      )

  fun switchMode(mode: AppMode) {
    appMode.value = mode
  }

  fun setAdminFilter(filter: AdminStatusFilter) {
    adminFilter.value = filter
  }

  fun selectDriver(name: String) {
    selectedDriverName.value = name
  }

  fun openNewDispatchForm() {
    val firstDriver = uiState.value.drivers.firstOrNull()
    formState.value =
      DispatchFormState(
        date = DateTimeUtils.today(),
        driverName = firstDriver?.name.orEmpty(),
        vehicleNumber = firstDriver?.vehicleNumber.orEmpty(),
        departureTime = "09:00",
      )
    isCompactFormOpen.value = true
  }

  fun closeCompactForm() {
    isCompactFormOpen.value = false
  }

  fun startEditDispatch(dispatch: DispatchEntity) {
    formState.value =
      DispatchFormState(
        editingId = dispatch.id,
        date = dispatch.date,
        vehicleNumber = dispatch.vehicleNumber,
        driverName = dispatch.driverName,
        origin = dispatch.origin,
        destination = dispatch.destination,
        departureTime = dispatch.departureTime,
        cargoNote = dispatch.cargoNote,
        errorMessage = null,
      )
    isCompactFormOpen.value = true
  }

  fun cancelEdit() {
    formState.value = DispatchFormState()
    isCompactFormOpen.value = false
  }

  fun updateFormDate(value: String) {
    formState.update { it.copy(date = value, errorMessage = null) }
  }

  fun updateFormDriver(driver: DriverEntity) {
    formState.update {
      it.copy(
        driverName = driver.name,
        vehicleNumber = driver.vehicleNumber,
        errorMessage = null,
      )
    }
  }

  fun updateFormDriverName(value: String) {
    formState.update { it.copy(driverName = value, errorMessage = null) }
  }

  fun updateFormVehicleNumber(value: String) {
    formState.update { it.copy(vehicleNumber = value, errorMessage = null) }
  }

  fun updateFormOrigin(value: String) {
    formState.update { it.copy(origin = value, errorMessage = null) }
  }

  fun updateFormDestination(value: String) {
    formState.update { it.copy(destination = value, errorMessage = null) }
  }

  fun updateFormDepartureTime(value: String) {
    formState.update { it.copy(departureTime = value, errorMessage = null) }
  }

  fun updateFormCargoNote(value: String) {
    formState.update { it.copy(cargoNote = value, errorMessage = null) }
  }

  fun submitForm() {
    val current = formState.value
    when {
      current.date.isBlank() -> {
        formState.update { it.copy(errorMessage = "날짜를 선택해 주세요.") }
        return
      }
      current.driverName.isBlank() -> {
        formState.update { it.copy(errorMessage = "기사명을 선택하거나 입력해 주세요.") }
        return
      }
      current.vehicleNumber.isBlank() -> {
        formState.update { it.copy(errorMessage = "차량번호를 입력해 주세요.") }
        return
      }
      current.origin.isBlank() || current.destination.isBlank() -> {
        formState.update { it.copy(errorMessage = "상차지와 하차지를 모두 입력해 주세요.") }
        return
      }
      current.departureTime.isBlank() -> {
        formState.update { it.copy(errorMessage = "출발시간을 입력해 주세요.") }
        return
      }
    }

    viewModelScope.launch {
      val editingId = current.editingId
      if (editingId == null) {
        repository.createDispatch(
          date = current.date,
          vehicleNumber = current.vehicleNumber,
          driverName = current.driverName,
          origin = current.origin,
          destination = current.destination,
          departureTime = current.departureTime,
          cargoNote = current.cargoNote,
        )
        _messages.emit("${current.driverName} 기사 배차가 등록되었습니다.")
      } else {
        val original = uiState.value.allDispatches.firstOrNull { it.id == editingId }
        if (original != null) {
          repository.updateDispatch(
            original.copy(
              date = current.date.trim(),
              vehicleNumber = current.vehicleNumber.trim(),
              driverName = current.driverName.trim(),
              origin = current.origin.trim(),
              destination = current.destination.trim(),
              departureTime = current.departureTime.trim(),
              cargoNote = current.cargoNote.trim(),
            )
          )
          _messages.emit("배차 정보가 수정되었습니다.")
        }
      }
      formState.value = DispatchFormState()
      isCompactFormOpen.value = false
    }
  }

  fun requestDelete(dispatch: DispatchEntity) {
    deleteTarget.value = dispatch
  }

  fun dismissDeleteDialog() {
    deleteTarget.value = null
  }

  fun confirmDelete() {
    val target = deleteTarget.value ?: return
    deleteTarget.value = null
    viewModelScope.launch {
      repository.deleteDispatch(target.id)
      if (formState.value.editingId == target.id) {
        formState.value = DispatchFormState()
      }
      _messages.emit("${target.driverName} 기사 배차가 삭제되었습니다.")
    }
  }

  fun confirmDispatch(dispatch: DispatchEntity) {
    viewModelScope.launch {
      val time = repository.confirmDispatch(dispatch.id)
      _messages.emit("배차 확인 완료 ($time)")
    }
  }

  fun completeDispatch(dispatch: DispatchEntity) {
    viewModelScope.launch {
      val time = repository.completeDispatch(dispatch.id)
      _messages.emit("운행 완료 처리됨 ($time)")
    }
  }

  private fun statusPriority(status: DispatchStatus): Int =
    when (status) {
      DispatchStatus.PENDING -> 0
      DispatchStatus.CONFIRMED -> 1
      DispatchStatus.COMPLETED -> 2
    }

  private data class ControlSnapshot(
    val appMode: AppMode,
    val adminFilter: AdminStatusFilter,
    val selectedDriverName: String,
    val formState: DispatchFormState,
    val isCompactFormOpen: Boolean,
  )

  class Factory(private val repository: DispatchRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return DispatchViewModel(repository) as T
    }
  }
}

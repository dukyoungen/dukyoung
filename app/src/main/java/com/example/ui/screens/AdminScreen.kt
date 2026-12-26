package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.TableRows
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdminStatusFilter
import com.example.data.DateTimeUtils
import com.example.data.DispatchEntity
import com.example.data.DispatchStatus
import com.example.data.DriverEntity
import com.example.ui.DispatchUiState
import com.example.ui.components.EmptyDispatchState
import com.example.ui.components.KpiSummaryCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.VehiclePlateChip
import com.example.ui.theme.DispatchThemeTokens
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
  uiState: DispatchUiState,
  onFilterChange: (AdminStatusFilter) -> Unit,
  onOpenNewForm: () -> Unit,
  onCloseCompactForm: () -> Unit,
  onEditClick: (DispatchEntity) -> Unit,
  onDeleteRequest: (DispatchEntity) -> Unit,
  onDeleteConfirm: () -> Unit,
  onDeleteDismiss: () -> Unit,
  onDateChange: (String) -> Unit,
  onSelectDriver: (DriverEntity) -> Unit,
  onDriverNameChange: (String) -> Unit,
  onVehicleNumberChange: (String) -> Unit,
  onOriginChange: (String) -> Unit,
  onDestinationChange: (String) -> Unit,
  onDepartureTimeChange: (String) -> Unit,
  onCargoNoteChange: (String) -> Unit,
  onSubmitForm: () -> Unit,
  onCancelEdit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var compactTableMode by rememberSaveable { mutableStateOf(false) }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWideWorkspace = maxWidth >= 880.dp

    if (isWideWorkspace) {
      // PC-friendly two-pane side-by-side workspace
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        DispatchFormPanel(
          formState = uiState.formState,
          drivers = uiState.drivers,
          onDateChange = onDateChange,
          onSelectDriver = onSelectDriver,
          onDriverNameChange = onDriverNameChange,
          onVehicleNumberChange = onVehicleNumberChange,
          onOriginChange = onOriginChange,
          onDestinationChange = onDestinationChange,
          onDepartureTimeChange = onDepartureTimeChange,
          onCargoNoteChange = onCargoNoteChange,
          onSubmit = onSubmitForm,
          onCancel = onCancelEdit,
          modifier = Modifier.width(360.dp).verticalScroll(rememberScrollState()),
        )

        Column(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          AdminKpiStrip(
            totalCount = uiState.allDispatches.size,
            pendingCount = uiState.pendingCount,
            confirmedCount = uiState.confirmedCount,
            completedCount = uiState.completedCount,
            currentFilter = uiState.adminFilter,
            onFilterChange = onFilterChange,
            compactGrid = false,
          )
          AdminFilterToolbar(
            currentFilter = uiState.adminFilter,
            filteredCount = uiState.filteredAdminDispatches.size,
            onFilterChange = onFilterChange,
            showViewToggle = false,
            isTableMode = true,
            onToggleViewMode = {},
          )
          DispatchDataTable(
            dispatches = uiState.filteredAdminDispatches,
            editingId = uiState.formState.editingId,
            onEditClick = onEditClick,
            onDeleteClick = onDeleteRequest,
            modifier = Modifier.weight(1f),
          )
        }
      }
    } else {
      // Mobile / Tablet vertical workspace with bottom sheet registration form
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          AdminKpiStrip(
            totalCount = uiState.allDispatches.size,
            pendingCount = uiState.pendingCount,
            confirmedCount = uiState.confirmedCount,
            completedCount = uiState.completedCount,
            currentFilter = uiState.adminFilter,
            onFilterChange = onFilterChange,
            compactGrid = true,
          )
        }

        item {
          Button(
            onClick = onOpenNewForm,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("open_new_dispatch_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.form_title_create),
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        item {
          AdminFilterToolbar(
            currentFilter = uiState.adminFilter,
            filteredCount = uiState.filteredAdminDispatches.size,
            onFilterChange = onFilterChange,
            showViewToggle = true,
            isTableMode = compactTableMode,
            onToggleViewMode = { compactTableMode = !compactTableMode },
          )
        }

        if (uiState.filteredAdminDispatches.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, DispatchThemeTokens.colors.cardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              EmptyDispatchState(
                title = stringResource(R.string.empty_dispatches_admin),
                subtitle =
                  if (uiState.adminFilter == AdminStatusFilter.UNCONFIRMED) {
                    "모든 배차가 확인되었습니다."
                  } else {
                    "상단 버튼으로 새 배차를 등록해 보세요."
                  },
                icon =
                  if (uiState.adminFilter == AdminStatusFilter.UNCONFIRMED) {
                    Icons.Rounded.CheckCircle
                  } else {
                    Icons.Rounded.FilterList
                  },
              )
            }
          }
        } else if (compactTableMode) {
          item {
            DispatchDataTable(
              dispatches = uiState.filteredAdminDispatches,
              editingId = uiState.formState.editingId,
              onEditClick = onEditClick,
              onDeleteClick = onDeleteRequest,
              modifier = Modifier.fillMaxWidth().heightIn(max = 540.dp),
            )
          }
        } else {
          itemsIndexed(
            items = uiState.filteredAdminDispatches,
            key = { _, item -> item.id },
          ) { _, dispatch ->
            AdminDispatchCard(
              dispatch = dispatch,
              onEditClick = { onEditClick(dispatch) },
              onDeleteClick = { onDeleteRequest(dispatch) },
            )
          }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
      }

      if (uiState.isCompactFormOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
          onDismissRequest = onCloseCompactForm,
          sheetState = sheetState,
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
          ) {
            DispatchFormContent(
              formState = uiState.formState,
              drivers = uiState.drivers,
              onDateChange = onDateChange,
              onSelectDriver = onSelectDriver,
              onDriverNameChange = onDriverNameChange,
              onVehicleNumberChange = onVehicleNumberChange,
              onOriginChange = onOriginChange,
              onDestinationChange = onDestinationChange,
              onDepartureTimeChange = onDepartureTimeChange,
              onCargoNoteChange = onCargoNoteChange,
              onSubmit = onSubmitForm,
              onCancel = onCancelEdit,
              showHeader = true,
            )
          }
        }
      }
    }
  }

  val deleteTarget = uiState.deleteTarget
  if (deleteTarget != null) {
    AlertDialog(
      onDismissRequest = onDeleteDismiss,
      title = { Text("배차를 삭제할까요?", fontWeight = FontWeight.Bold) },
      text = {
        Text(
          "${deleteTarget.date} ${deleteTarget.departureTime} · ${deleteTarget.driverName} (${deleteTarget.origin} → ${deleteTarget.destination}) 배차 내역이 영구 삭제됩니다.",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = onDeleteConfirm,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = DispatchThemeTokens.colors.danger,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
          modifier = Modifier.testTag("confirm_delete_button"),
        ) {
          Text(stringResource(R.string.btn_delete), fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(
          onClick = onDeleteDismiss,
          modifier = Modifier.testTag("dismiss_delete_button"),
        ) {
          Text(stringResource(R.string.btn_cancel))
        }
      },
    )
  }
}

@Composable
private fun AdminKpiStrip(
  totalCount: Int,
  pendingCount: Int,
  confirmedCount: Int,
  completedCount: Int,
  currentFilter: AdminStatusFilter,
  onFilterChange: (AdminStatusFilter) -> Unit,
  compactGrid: Boolean,
) {
  val semantic = DispatchThemeTokens.colors
  if (compactGrid) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        KpiSummaryCard(
          label = "전체 배차",
          count = totalCount,
          accentColor = MaterialTheme.colorScheme.primary,
          selected = currentFilter == AdminStatusFilter.ALL,
          onClick = { onFilterChange(AdminStatusFilter.ALL) },
          modifier = Modifier.weight(1f).testTag("kpi_all"),
        )
        KpiSummaryCard(
          label = "대기 (미확인)",
          count = pendingCount,
          accentColor = semantic.pendingDot,
          selected = currentFilter == AdminStatusFilter.UNCONFIRMED,
          onClick = { onFilterChange(AdminStatusFilter.UNCONFIRMED) },
          modifier = Modifier.weight(1f).testTag("kpi_pending"),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        KpiSummaryCard(
          label = "확인완료",
          count = confirmedCount,
          accentColor = semantic.confirmedDot,
          selected = false,
          onClick = { onFilterChange(AdminStatusFilter.ALL) },
          modifier = Modifier.weight(1f).testTag("kpi_confirmed"),
        )
        KpiSummaryCard(
          label = "운행완료",
          count = completedCount,
          accentColor = semantic.completedDot,
          selected = false,
          onClick = { onFilterChange(AdminStatusFilter.ALL) },
          modifier = Modifier.weight(1f).testTag("kpi_completed"),
        )
      }
    }
  } else {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      KpiSummaryCard(
        label = "전체 배차",
        count = totalCount,
        accentColor = MaterialTheme.colorScheme.primary,
        selected = currentFilter == AdminStatusFilter.ALL,
        onClick = { onFilterChange(AdminStatusFilter.ALL) },
        modifier = Modifier.weight(1f).testTag("kpi_all"),
      )
      KpiSummaryCard(
        label = "대기 (미확인)",
        count = pendingCount,
        accentColor = semantic.pendingDot,
        selected = currentFilter == AdminStatusFilter.UNCONFIRMED,
        onClick = { onFilterChange(AdminStatusFilter.UNCONFIRMED) },
        modifier = Modifier.weight(1f).testTag("kpi_pending"),
      )
      KpiSummaryCard(
        label = "확인완료",
        count = confirmedCount,
        accentColor = semantic.confirmedDot,
        selected = false,
        onClick = { onFilterChange(AdminStatusFilter.ALL) },
        modifier = Modifier.weight(1f).testTag("kpi_confirmed"),
      )
      KpiSummaryCard(
        label = "운행완료",
        count = completedCount,
        accentColor = semantic.completedDot,
        selected = false,
        onClick = { onFilterChange(AdminStatusFilter.ALL) },
        modifier = Modifier.weight(1f).testTag("kpi_completed"),
      )
    }
  }
}

@Composable
private fun AdminFilterToolbar(
  currentFilter: AdminStatusFilter,
  filteredCount: Int,
  onFilterChange: (AdminStatusFilter) -> Unit,
  showViewToggle: Boolean,
  isTableMode: Boolean,
  onToggleViewMode: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilterChip(
        selected = currentFilter == AdminStatusFilter.ALL,
        onClick = { onFilterChange(AdminStatusFilter.ALL) },
        label = { Text(stringResource(R.string.filter_all), fontWeight = FontWeight.SemiBold) },
        modifier = Modifier.testTag("filter_all_chip"),
      )
      FilterChip(
        selected = currentFilter == AdminStatusFilter.UNCONFIRMED,
        onClick = { onFilterChange(AdminStatusFilter.UNCONFIRMED) },
        label = {
          Text(stringResource(R.string.filter_unconfirmed), fontWeight = FontWeight.SemiBold)
        },
        modifier = Modifier.testTag("filter_unconfirmed_chip"),
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = "총 ${filteredCount}건",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (showViewToggle) {
        IconButton(
          onClick = onToggleViewMode,
          modifier = Modifier.testTag("toggle_table_view_button"),
        ) {
          Icon(
            imageVector = if (isTableMode) Icons.Rounded.ViewAgenda else Icons.Rounded.TableRows,
            contentDescription = if (isTableMode) "카드 보기로 전환" else "표 보기로 전환",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun DispatchDataTable(
  dispatches: List<DispatchEntity>,
  editingId: Long?,
  onEditClick: (DispatchEntity) -> Unit,
  onDeleteClick: (DispatchEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = DispatchThemeTokens.colors
  val hScroll = rememberScrollState()

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, semantic.cardBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    if (dispatches.isEmpty()) {
      EmptyDispatchState(
        title = stringResource(R.string.empty_dispatches_admin),
        subtitle = "좌측 등록 폼에서 새 배차를 추가하거나 필터를 변경해 보세요.",
      )
    } else {
      Column(modifier = Modifier.horizontalScroll(hScroll)) {
        // Table Header
        Row(
          modifier =
            Modifier.background(semantic.tableHeaderBg)
              .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TableHeaderCell("날짜 / 시간", 104.dp)
          TableHeaderCell("차량번호", 122.dp)
          TableHeaderCell("기사명", 78.dp)
          TableHeaderCell("상차지 → 하차지", 220.dp)
          TableHeaderCell("품목 / 특이사항", 210.dp)
          TableHeaderCell("상태", 112.dp)
          TableHeaderCell("관리", 96.dp)
        }
        HorizontalDivider(color = semantic.cardBorder)

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
          itemsIndexed(items = dispatches, key = { _, item -> item.id }) { index, item ->
            val isEditing = item.id == editingId
            val rowBg =
              when {
                isEditing -> semantic.confirmedBg.copy(alpha = 0.45f)
                index % 2 == 1 -> semantic.tableStripeBg
                else -> MaterialTheme.colorScheme.surface
              }

            Row(
              modifier =
                Modifier.background(rowBg).padding(horizontal = 16.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              // Date / Time
              Column(modifier = Modifier.width(104.dp)) {
                Text(
                  text = DateTimeUtils.formatMonthDay(item.date),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontFamily = JetBrainsMonoFontFamily,
                )
                Text(
                  text = item.departureTime,
                  style = MaterialTheme.typography.titleSmall,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              // Vehicle number
              Box(modifier = Modifier.width(122.dp)) {
                VehiclePlateChip(item.vehicleNumber)
              }

              // Driver name
              Text(
                text = item.driverName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.width(78.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )

              // Route
              Row(
                modifier = Modifier.width(220.dp).padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = item.origin,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Medium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false),
                )
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = item.destination,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false),
                )
              }

              // Cargo note
              Text(
                text = item.cargoNote.ifBlank { "-" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(210.dp).padding(end = 8.dp),
              )

              // Status + Timestamp
              Column(
                modifier = Modifier.width(112.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                StatusBadge(item.statusEnum)
                val timeMeta =
                  when (item.statusEnum) {
                    DispatchStatus.COMPLETED -> item.completedAt?.let { "완료 $it" }
                    DispatchStatus.CONFIRMED -> item.confirmedAt?.let { "확인 $it" }
                    DispatchStatus.PENDING -> null
                  }
                if (timeMeta != null) {
                  Text(
                    text = timeMeta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = JetBrainsMonoFontFamily,
                    maxLines = 1,
                  )
                }
              }

              // Actions
              Row(
                modifier = Modifier.width(96.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                IconButton(
                  onClick = { onEditClick(item) },
                  modifier = Modifier.testTag("edit_dispatch_${item.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "수정",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp),
                  )
                }
                IconButton(
                  onClick = { onDeleteClick(item) },
                  modifier = Modifier.testTag("delete_dispatch_${item.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "삭제",
                    tint = semantic.danger,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          }
        }
      }
    }
  }
}

@Composable
private fun TableHeaderCell(text: String, width: androidx.compose.ui.unit.Dp) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelMedium,
    fontWeight = FontWeight.Bold,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.width(width),
    maxLines = 1,
  )
}

@Composable
private fun AdminDispatchCard(
  dispatch: DispatchEntity,
  onEditClick: () -> Unit,
  onDeleteClick: () -> Unit,
) {
  val semantic = DispatchThemeTokens.colors
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, semantic.cardBorder),
    modifier = Modifier.fillMaxWidth().testTag("admin_card_${dispatch.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "${DateTimeUtils.formatMonthDay(dispatch.date)} ${dispatch.departureTime}",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          StatusBadge(dispatch.statusEnum)
        }
        VehiclePlateChip(dispatch.vehicleNumber)
      }

      // Route row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = dispatch.origin,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f, fill = false),
        )
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = dispatch.destination,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f, fill = false),
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "담당 기사: ${dispatch.driverName}",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        val meta =
          when (dispatch.statusEnum) {
            DispatchStatus.COMPLETED -> dispatch.completedAt?.let { "완료 $it" }
            DispatchStatus.CONFIRMED -> dispatch.confirmedAt?.let { "확인 $it" }
            DispatchStatus.PENDING -> null
          }
        if (meta != null) {
          Text(
            text = "· $meta",
            style = MaterialTheme.typography.bodySmall,
            fontFamily = JetBrainsMonoFontFamily,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (dispatch.cargoNote.isNotBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Inventory2,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = dispatch.cargoNote,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onEditClick,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("edit_card_${dispatch.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = null,
            modifier = Modifier.size(17.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.btn_edit), fontWeight = FontWeight.SemiBold)
        }
        OutlinedButton(
          onClick = onDeleteClick,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, semantic.danger.copy(alpha = 0.45f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.danger),
          modifier =
            Modifier.weight(1f).heightIn(min = 48.dp).testTag("delete_card_${dispatch.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = null,
            modifier = Modifier.size(17.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.btn_delete), fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

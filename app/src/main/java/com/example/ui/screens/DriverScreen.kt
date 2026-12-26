package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DateTimeUtils
import com.example.data.DispatchEntity
import com.example.data.DispatchStatus
import com.example.data.DriverEntity
import com.example.ui.DispatchUiState
import com.example.ui.components.EmptyDispatchState
import com.example.ui.components.StatusBadge
import com.example.ui.components.VehiclePlateChip
import com.example.ui.theme.DispatchThemeTokens
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun DriverScreen(
  uiState: DispatchUiState,
  onSelectDriver: (String) -> Unit,
  onConfirmDispatch: (DispatchEntity) -> Unit,
  onCompleteDispatch: (DispatchEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedDriver = uiState.drivers.firstOrNull { it.name == uiState.selectedDriverName }
  val pendingByDriver =
    uiState.allDispatches
      .filter { it.statusEnum == DispatchStatus.PENDING }
      .groupingBy { it.driverName }
      .eachCount()

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val useTwoColumns = maxWidth >= 820.dp

    if (useTwoColumns) {
      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        item(span = { GridItemSpan(2) }) {
          DriverSelectorHeader(
            drivers = uiState.drivers,
            selectedDriverName = uiState.selectedDriverName,
            pendingByDriver = pendingByDriver,
            selectedDriver = selectedDriver,
            dispatches = uiState.driverDispatches,
            onSelectDriver = onSelectDriver,
          )
        }

        if (uiState.driverDispatches.isEmpty()) {
          item(span = { GridItemSpan(2) }) {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, DispatchThemeTokens.colors.cardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              EmptyDispatchState(
                title = stringResource(R.string.empty_dispatches_driver),
                subtitle = "다른 기사를 선택하거나 관리자 모드에서 배차를 등록해 주세요.",
              )
            }
          }
        } else {
          items(items = uiState.driverDispatches, key = { it.id }) { dispatch ->
            DriverDispatchCard(
              dispatch = dispatch,
              onConfirmClick = { onConfirmDispatch(dispatch) },
              onCompleteClick = { onCompleteDispatch(dispatch) },
            )
          }
        }
      }
    } else {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            DriverSelectorHeader(
              drivers = uiState.drivers,
              selectedDriverName = uiState.selectedDriverName,
              pendingByDriver = pendingByDriver,
              selectedDriver = selectedDriver,
              dispatches = uiState.driverDispatches,
              onSelectDriver = onSelectDriver,
            )
          }

          if (uiState.driverDispatches.isEmpty()) {
            item {
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, DispatchThemeTokens.colors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                EmptyDispatchState(
                  title = stringResource(R.string.empty_dispatches_driver),
                  subtitle = "다른 기사를 선택하거나 관리자 모드에서 배차를 등록해 주세요.",
                )
              }
            }
          } else {
            items(items = uiState.driverDispatches, key = { it.id }) { dispatch ->
              DriverDispatchCard(
                dispatch = dispatch,
                onConfirmClick = { onConfirmDispatch(dispatch) },
                onCompleteClick = { onCompleteDispatch(dispatch) },
              )
            }
          }

          item { Spacer(modifier = Modifier.height(20.dp)) }
        }
      }
    }
  }
}

@Composable
private fun DriverSelectorHeader(
  drivers: List<DriverEntity>,
  selectedDriverName: String,
  pendingByDriver: Map<String, Int>,
  selectedDriver: DriverEntity?,
  dispatches: List<DispatchEntity>,
  onSelectDriver: (String) -> Unit,
) {
  val semantic = DispatchThemeTokens.colors
  val pendingCount = dispatches.count { it.statusEnum == DispatchStatus.PENDING }
  val confirmedCount = dispatches.count { it.statusEnum == DispatchStatus.CONFIRMED }
  val completedCount = dispatches.count { it.statusEnum == DispatchStatus.COMPLETED }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Large Driver Picker Chips
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, semantic.cardBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "기사 선택",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "선택한 기사의 배차만 표시됩니다",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          drivers.forEach { driver ->
            val selected = driver.name == selectedDriverName
            val unread = pendingByDriver[driver.name] ?: 0
            Surface(
              onClick = { onSelectDriver(driver.name) },
              shape = RoundedCornerShape(14.dp),
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant,
              border =
                BorderStroke(
                  width = if (selected) 0.dp else 1.dp,
                  color = if (selected) Color.Transparent else semantic.cardBorder,
                ),
              modifier = Modifier.heightIn(min = 60.dp).testTag("driver_chip_${driver.name}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Column {
                  Text(
                    text = "${driver.name} 기사",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color =
                      if (selected) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = driver.vehicleNumber,
                    style = MaterialTheme.typography.labelSmall,
                    color =
                      if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (unread > 0) {
                  Surface(
                    shape = CircleShape,
                    color =
                      if (selected) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = unread.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFontFamily,
                        color =
                          if (selected) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.onPrimary,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    // Selected Driver Summary Banner
    if (selectedDriver != null) {
      val headerBrush =
        Brush.horizontalGradient(
          colors =
            listOf(
              MaterialTheme.colorScheme.secondary,
              MaterialTheme.colorScheme.primary,
            )
        )
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier =
            Modifier.background(headerBrush).padding(horizontal = 18.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "${selectedDriver.name} 기사님",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
              Surface(
                color = Color.White.copy(alpha = 0.18f),
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = selectedDriver.truckType,
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text = "${selectedDriver.vehicleNumber} · ${selectedDriver.phone}",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.88f),
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DriverMiniStat("대기", pendingCount)
            DriverMiniStat("운행", confirmedCount)
            DriverMiniStat("완료", completedCount)
          }
        }
      }
    }
  }
}

@Composable
private fun DriverMiniStat(label: String, count: Int) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = count.toString(),
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 18.sp,
      color = Color.White,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = Color.White.copy(alpha = 0.82f),
    )
  }
}

@Composable
private fun DriverDispatchCard(
  dispatch: DispatchEntity,
  onConfirmClick: () -> Unit,
  onCompleteClick: () -> Unit,
) {
  val semantic = DispatchThemeTokens.colors
  val status = dispatch.statusEnum

  val borderColor =
    when (status) {
      DispatchStatus.PENDING -> semantic.cardBorder
      DispatchStatus.CONFIRMED -> semantic.confirmedDot.copy(alpha = 0.6f)
      DispatchStatus.COMPLETED -> semantic.completedDot.copy(alpha = 0.45f)
    }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(if (status == DispatchStatus.CONFIRMED) 1.5.dp else 1.dp, borderColor),
    shadowElevation = if (status == DispatchStatus.COMPLETED) 0.dp else 2.dp,
    modifier =
      Modifier.fillMaxWidth()
        .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
        .testTag("driver_dispatch_card_${dispatch.id}"),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top row: Date/Time + Status Badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = DateTimeUtils.formatShortDate(dispatch.date),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Schedule,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = "${dispatch.departureTime} 출발",
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        StatusBadge(status = status, large = true)
      }

      // Large High-Contrast Route Block (상차지 -> 하차지)
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier.size(12.dp).clip(CircleShape).background(semantic.originDot)
            )
            Column {
              Text(
                text = "상차지",
                style = MaterialTheme.typography.labelSmall,
                color = semantic.originDot,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = dispatch.origin,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 1.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ArrowDownward,
              contentDescription = "이동 방향",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            VehiclePlateChip(dispatch.vehicleNumber)
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier =
                Modifier.size(12.dp).clip(CircleShape).background(semantic.destinationDot)
            )
            Column {
              Text(
                text = "하차지",
                style = MaterialTheme.typography.labelSmall,
                color = semantic.destinationDot,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = dispatch.destination,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Highlighted Cargo & Special Notes
      if (dispatch.cargoNote.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = semantic.noteBg,
          border = BorderStroke(1.dp, semantic.noteBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.WarningAmber,
              contentDescription = null,
              tint = semantic.noteFg,
              modifier = Modifier.size(20.dp).padding(top = 1.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "품목 / 특이사항",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = semantic.noteFg,
              )
              Text(
                text = dispatch.cargoNote,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = semantic.noteFg,
              )
            }
          }
        }
      }

      // Recorded timestamps (Confirmation / Completion)
      if (dispatch.confirmedAt != null || dispatch.completedAt != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (dispatch.confirmedAt != null) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = semantic.confirmedFg,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "확인 ${dispatch.confirmedAt}",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = JetBrainsMonoFontFamily,
                color = semantic.confirmedFg,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
          if (dispatch.completedAt != null) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.TaskAlt,
                contentDescription = null,
                tint = semantic.completedFg,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "완료 ${dispatch.completedAt}",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = JetBrainsMonoFontFamily,
                color = semantic.completedFg,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }

      // Big Bottom Action Button
      when (status) {
        DispatchStatus.PENDING -> {
          Button(
            onClick = onConfirmClick,
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = semantic.confirmedDot,
                contentColor = Color.White,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 58.dp)
                .testTag("confirm_dispatch_btn_${dispatch.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.action_confirm_dispatch),
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        DispatchStatus.CONFIRMED -> {
          Button(
            onClick = onCompleteClick,
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = semantic.completedDot,
                contentColor = Color.White,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 58.dp)
                .testTag("complete_trip_btn_${dispatch.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Flag,
              contentDescription = null,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.action_complete_trip),
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        DispatchStatus.COMPLETED -> {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = semantic.completedBg,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 54.dp)
                .testTag("completed_banner_${dispatch.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.LocalShipping,
                contentDescription = null,
                tint = semantic.completedFg,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text =
                  if (dispatch.completedAt != null) {
                    "${stringResource(R.string.action_trip_completed)} (${dispatch.completedAt})"
                  } else {
                    stringResource(R.string.action_trip_completed)
                  },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = semantic.completedFg,
              )
            }
          }
        }
      }
    }
  }
}

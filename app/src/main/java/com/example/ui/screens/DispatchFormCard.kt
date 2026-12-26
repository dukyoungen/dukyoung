package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateTimeUtils
import com.example.data.DriverEntity
import com.example.ui.DispatchFormState
import com.example.ui.components.DispatchInputField
import com.example.ui.components.HangulInputDialog
import com.example.ui.theme.DispatchThemeTokens
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DispatchFormContent(
  formState: DispatchFormState,
  drivers: List<DriverEntity>,
  onDateChange: (String) -> Unit,
  onSelectDriver: (DriverEntity) -> Unit,
  onDriverNameChange: (String) -> Unit,
  onVehicleNumberChange: (String) -> Unit,
  onOriginChange: (String) -> Unit,
  onDestinationChange: (String) -> Unit,
  onDepartureTimeChange: (String) -> Unit,
  onCargoNoteChange: (String) -> Unit,
  onSubmit: () -> Unit,
  onCancel: () -> Unit,
  showHeader: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val semantic = DispatchThemeTokens.colors
  var driverMenuExpanded by remember { mutableStateOf(false) }
  var activeHangulField by remember { mutableStateOf<DispatchInputField?>(null) }

  val todayStr = remember { DateTimeUtils.today() }
  val tomorrowStr = remember { DateTimeUtils.offsetDays(1) }

  val openDatePicker = {
    val cal = Calendar.getInstance()
    val parts = formState.date.split("-")
    if (parts.size == 3) {
      val y = parts[0].toIntOrNull()
      val m = parts[1].toIntOrNull()
      val d = parts[2].toIntOrNull()
      if (y != null && m != null && d != null) {
        cal.set(y, m - 1, d)
      }
    }
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
          onDateChange(String.format(Locale.KOREA, "%04d-%02d-%02d", year, month + 1, dayOfMonth))
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH),
      )
      .show()
  }

  val openTimePicker = {
    val parts = formState.departureTime.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 9
    val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
    TimePickerDialog(
        context,
        { _, selectedHour, selectedMinute ->
          onDepartureTimeChange(
            String.format(Locale.KOREA, "%02d:%02d", selectedHour, selectedMinute)
          )
        },
        hour,
        minute,
        true,
      )
      .show()
  }

  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (showHeader) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector =
              if (formState.isEditing) Icons.Rounded.Edit else Icons.Rounded.PlaylistAdd,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
          Text(
            text =
              stringResource(
                if (formState.isEditing) R.string.form_title_edit else R.string.form_title_create
              ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Surface(
            onClick = { activeHangulField = DispatchInputField.ORIGIN },
            shape = RoundedCornerShape(10.dp),
            color = semantic.confirmedBg,
            modifier = Modifier.heightIn(min = 48.dp).testTag("open_hangul_keyboard_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Keyboard,
                contentDescription = "한글 입력기 열기",
                tint = semantic.confirmedFg,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "한글 입력",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = semantic.confirmedFg,
              )
            }
          }
          if (formState.isEditing) {
            IconButton(
              onClick = onCancel,
              modifier = Modifier.testTag("cancel_edit_icon_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "수정 취소",
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
      HorizontalDivider(color = semantic.cardBorder)
    }

    if (formState.isEditing) {
      Surface(
        color = semantic.confirmedBg,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "선택한 배차를 수정 중입니다. 저장하면 즉시 현황판에 반영됩니다.",
          style = MaterialTheme.typography.bodySmall,
          color = semantic.confirmedFg,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }

    // 날짜 + 빠른 선택 칩
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = formState.date,
          onValueChange = onDateChange,
          label = { Text("날짜") },
          placeholder = { Text("YYYY-MM-DD") },
          singleLine = true,
          trailingIcon = {
            IconButton(
              onClick = openDatePicker,
              modifier = Modifier.testTag("date_picker_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.CalendarToday,
                contentDescription = "달력에서 날짜 선택",
                modifier = Modifier.size(18.dp),
              )
            }
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).testTag("form_date_input"),
        )
        FilterChip(
          selected = formState.date == todayStr,
          onClick = { onDateChange(todayStr) },
          label = { Text("오늘") },
          modifier = Modifier.testTag("quick_date_today"),
        )
        FilterChip(
          selected = formState.date == tomorrowStr,
          onClick = { onDateChange(tomorrowStr) },
          label = { Text("내일") },
          modifier = Modifier.testTag("quick_date_tomorrow"),
        )
      }
    }

    // 기사명 선택 드롭다운
    ExposedDropdownMenuBox(
      expanded = driverMenuExpanded,
      onExpandedChange = { driverMenuExpanded = it },
    ) {
      OutlinedTextField(
        value = formState.driverName,
        onValueChange = onDriverNameChange,
        label = { Text("기사명") },
        placeholder = { Text("기사 선택 또는 직접 입력") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = driverMenuExpanded) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier =
          Modifier.fillMaxWidth()
            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
            .testTag("form_driver_input"),
      )
      ExposedDropdownMenu(
        expanded = driverMenuExpanded,
        onDismissRequest = { driverMenuExpanded = false },
      ) {
        drivers.forEach { driver ->
          DropdownMenuItem(
            text = {
              Column {
                Text(
                  text = "${driver.name} (${driver.truckType})",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = "${driver.vehicleNumber} · ${driver.phone}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            },
            onClick = {
              onSelectDriver(driver)
              driverMenuExpanded = false
            },
          )
        }
      }
    }

      // 기사명 빠른 한글 입력 버튼
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Keyboard,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(15.dp),
        )
        Text(
          text = "한글이 안 쳐질 때: 우측 ⌨ 버튼을 눌러 내장 한글 입력기를 사용하세요.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // 차량번호 & 출발시간
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      OutlinedTextField(
        value = formState.vehicleNumber,
        onValueChange = onVehicleNumberChange,
        label = { Text("차량번호") },
        placeholder = { Text("경기82바 4120") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.DirectionsCar,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        },
        trailingIcon = {
          IconButton(
            onClick = { activeHangulField = DispatchInputField.VEHICLE },
            modifier = Modifier.testTag("hangul_btn_vehicle"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Keyboard,
              contentDescription = "차량번호 한글 입력",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
          }
        },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1.3f).testTag("form_vehicle_input"),
      )
      OutlinedTextField(
        value = formState.departureTime,
        onValueChange = onDepartureTimeChange,
        label = { Text("출발시간") },
        placeholder = { Text("08:30") },
        trailingIcon = {
          IconButton(
            onClick = openTimePicker,
            modifier = Modifier.testTag("time_picker_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Schedule,
              contentDescription = "출발시간 선택",
              modifier = Modifier.size(18.dp),
            )
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f).testTag("form_time_input"),
      )
    }

    // 상차지 & 하차지
    OutlinedTextField(
      value = formState.origin,
      onValueChange = onOriginChange,
      label = { Text("상차지") },
      placeholder = { Text("예: 인천항 제3부두") },
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.MyLocation,
          contentDescription = null,
          tint = semantic.originDot,
          modifier = Modifier.size(18.dp),
        )
      },
      trailingIcon = {
        IconButton(
          onClick = { activeHangulField = DispatchInputField.ORIGIN },
          modifier = Modifier.testTag("hangul_btn_origin"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Keyboard,
            contentDescription = "상차지 한글 입력",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      },
      singleLine = true,
      keyboardOptions =
        KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth().testTag("form_origin_input"),
    )

    OutlinedTextField(
      value = formState.destination,
      onValueChange = onDestinationChange,
      label = { Text("하차지") },
      placeholder = { Text("예: 용인 물류센터") },
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.LocationOn,
          contentDescription = null,
          tint = semantic.destinationDot,
          modifier = Modifier.size(18.dp),
        )
      },
      trailingIcon = {
        IconButton(
          onClick = { activeHangulField = DispatchInputField.DESTINATION },
          modifier = Modifier.testTag("hangul_btn_destination"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Keyboard,
            contentDescription = "하차지 한글 입력",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      },
      singleLine = true,
      keyboardOptions =
        KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth().testTag("form_destination_input"),
    )

    // 품목 / 특이사항
    OutlinedTextField(
      value = formState.cargoNote,
      onValueChange = onCargoNoteChange,
      label = { Text("품목 / 특이사항") },
      placeholder = { Text("예: 전자부품 팔레트 12EA / 도착 전 연락") },
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Inventory2,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
      },
      trailingIcon = {
        IconButton(
          onClick = { activeHangulField = DispatchInputField.CARGO },
          modifier = Modifier.testTag("hangul_btn_cargo"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Keyboard,
            contentDescription = "품목/특이사항 한글 입력",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
      minLines = 2,
      maxLines = 4,
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth().testTag("form_cargo_input"),
    )

    val hangulField = activeHangulField
    if (hangulField != null) {
      HangulInputDialog(
        activeField = hangulField,
        fieldValues =
          mapOf(
            DispatchInputField.DRIVER to formState.driverName,
            DispatchInputField.VEHICLE to formState.vehicleNumber,
            DispatchInputField.ORIGIN to formState.origin,
            DispatchInputField.DESTINATION to formState.destination,
            DispatchInputField.CARGO to formState.cargoNote,
          ),
        onFieldSelected = { activeHangulField = it },
        onValueChange = { field, newValue ->
          when (field) {
            DispatchInputField.DRIVER -> onDriverNameChange(newValue)
            DispatchInputField.VEHICLE -> onVehicleNumberChange(newValue)
            DispatchInputField.ORIGIN -> onOriginChange(newValue)
            DispatchInputField.DESTINATION -> onDestinationChange(newValue)
            DispatchInputField.CARGO -> onCargoNoteChange(newValue)
          }
        },
        onDismiss = { activeHangulField = null },
      )
    }

    if (formState.errorMessage != null) {
      Surface(
        color = semantic.dangerSoft,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, semantic.danger.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = semantic.danger,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = formState.errorMessage,
            style = MaterialTheme.typography.bodySmall,
            color = semantic.danger,
            fontWeight = FontWeight.Medium,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(2.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      if (formState.isEditing) {
        OutlinedButton(
          onClick = onCancel,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("form_cancel_button"),
        ) {
          Text(stringResource(R.string.btn_cancel))
        }
      }
      Button(
        onClick = onSubmit,
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        modifier =
          Modifier.weight(if (formState.isEditing) 1.5f else 1f)
            .heightIn(min = 50.dp)
            .testTag("form_submit_button"),
      ) {
        Icon(
          imageVector = if (formState.isEditing) Icons.Rounded.Save else Icons.Rounded.PlaylistAdd,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text =
            stringResource(
              if (formState.isEditing) R.string.btn_save_edit else R.string.btn_register_dispatch
            ),
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
fun DispatchFormPanel(
  formState: DispatchFormState,
  drivers: List<DriverEntity>,
  onDateChange: (String) -> Unit,
  onSelectDriver: (DriverEntity) -> Unit,
  onDriverNameChange: (String) -> Unit,
  onVehicleNumberChange: (String) -> Unit,
  onOriginChange: (String) -> Unit,
  onDestinationChange: (String) -> Unit,
  onDepartureTimeChange: (String) -> Unit,
  onCargoNoteChange: (String) -> Unit,
  onSubmit: () -> Unit,
  onCancel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, DispatchThemeTokens.colors.cardBorder),
    modifier = modifier,
  ) {
    DispatchFormContent(
      formState = formState,
      drivers = drivers,
      onDateChange = onDateChange,
      onSelectDriver = onSelectDriver,
      onDriverNameChange = onDriverNameChange,
      onVehicleNumberChange = onVehicleNumberChange,
      onOriginChange = onOriginChange,
      onDestinationChange = onDestinationChange,
      onDepartureTimeChange = onDepartureTimeChange,
      onCargoNoteChange = onCargoNoteChange,
      onSubmit = onSubmit,
      onCancel = onCancel,
      showHeader = true,
      modifier = Modifier.padding(18.dp),
    )
  }
}

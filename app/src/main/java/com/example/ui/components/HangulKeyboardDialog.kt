package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.DispatchThemeTokens

enum class DispatchInputField(val label: String, val placeholder: String) {
  DRIVER("기사명", "예: 홍길동"),
  VEHICLE("차량번호", "예: 경기82바 4120"),
  ORIGIN("상차지", "예: 인천항 제3부두"),
  DESTINATION("하차지", "예: 용인 물류센터"),
  CARGO("품목/특이사항", "예: 전자부품 팔레트 12EA"),
}

private enum class KeyboardLayoutMode(val label: String) {
  KOREAN("한글"),
  ENGLISH("ABC"),
  SYMBOL("123"),
}

private val KR_ROW_1 = listOf("ㅂ", "ㅈ", "ㄷ", "ㄱ", "ㅅ", "ㅛ", "ㅕ", "ㅑ", "ㅐ", "ㅔ")
private val KR_ROW_1_SHIFT = listOf("ㅃ", "ㅉ", "ㄸ", "ㄲ", "ㅆ", "ㅛ", "ㅕ", "ㅑ", "ㅒ", "ㅖ")
private val KR_ROW_2 = listOf("ㅁ", "ㄴ", "ㅇ", "ㄹ", "ㅎ", "ㅗ", "ㅓ", "ㅏ", "ㅣ")
private val KR_ROW_3 = listOf("ㅋ", "ㅌ", "ㅊ", "ㅍ", "ㅠ", "ㅜ", "ㅡ")

private val EN_ROW_1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
private val EN_ROW_2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
private val EN_ROW_3 = listOf("z", "x", "c", "v", "b", "n", "m")

private val NUM_ROW_1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
private val NUM_ROW_2 = listOf("-", "/", ":", "(", ")", "℃", ",", ".", "·")
private val NUM_ROW_3 = listOf("톤", "개", "EA", "~", "+", "!", "?")

private val VEHICLE_QUICK_PREFIXES = listOf("서울", "경기", "인천", "부산", "대구", "충남", "경남", "바", "사", "아", "자")

@Composable
fun HangulInputDialog(
  activeField: DispatchInputField,
  fieldValues: Map<DispatchInputField, String>,
  onFieldSelected: (DispatchInputField) -> Unit,
  onValueChange: (DispatchInputField, String) -> Unit,
  onDismiss: () -> Unit,
) {
  val semantic = DispatchThemeTokens.colors
  var layoutMode by remember { mutableStateOf(KeyboardLayoutMode.KOREAN) }
  var isShifted by remember { mutableStateOf(false) }

  val currentValue = fieldValues[activeField].orEmpty()

  val handleCharInput: (Char) -> Unit = { ch ->
    val updated = HangulComposer.inputChar(currentValue, ch)
    onValueChange(activeField, updated)
    if (isShifted) isShifted = false
  }

  val handleTextAppend: (String) -> Unit = { token ->
    onValueChange(activeField, currentValue + token)
  }

  val handleBackspace: () -> Unit = {
    val updated = HangulComposer.backspace(currentValue)
    onValueChange(activeField, updated)
  }

  val handleClear: () -> Unit = {
    onValueChange(activeField, "")
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties =
      DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false,
      ),
  ) {
    Box(
      modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)),
      contentAlignment = Alignment.BottomCenter,
    ) {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        border = BorderStroke(1.dp, semantic.cardBorder),
        shadowElevation = 8.dp,
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 640.dp)
            .navigationBarsPadding()
            .testTag("hangul_keyboard_dialog"),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          // Header
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Keyboard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = "한글 입력기",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Surface(
                color = semantic.confirmedBg,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = activeField.label,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = semantic.confirmedFg,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
              }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = handleClear,
                modifier = Modifier.testTag("hangul_clear_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteSweep,
                  contentDescription = "전체 지우기",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp),
                )
              }
              IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("hangul_close_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "키패드 닫기",
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }

          // Field Switcher Chips
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            DispatchInputField.entries.forEach { field ->
              FilterChip(
                selected = field == activeField,
                onClick = { onFieldSelected(field) },
                label = {
                  Text(
                    text = field.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (field == activeField) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                  )
                },
                modifier = Modifier.testTag("hangul_field_chip_${field.name}"),
              )
            }
          }

          // Live Preview Box
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = if (currentValue.isEmpty()) activeField.placeholder else "$currentValue│",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (currentValue.isEmpty()) FontWeight.Normal else FontWeight.SemiBold,
                color =
                  if (currentValue.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant
                  else MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).testTag("hangul_preview_text"),
              )
            }
          }

          // Quick Korean license plate prefixes when VEHICLE field is active
          if (activeField == DispatchInputField.VEHICLE) {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .horizontalScroll(rememberScrollState())
                  .padding(horizontal = 6.dp),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              VEHICLE_QUICK_PREFIXES.forEach { prefix ->
                Surface(
                  onClick = { handleTextAppend(prefix) },
                  shape = RoundedCornerShape(8.dp),
                  color = semantic.confirmedBg,
                  border = BorderStroke(1.dp, semantic.confirmedDot.copy(alpha = 0.25f)),
                  modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 38.dp),
                ) {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  ) {
                    Text(
                      text = prefix,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = semantic.confirmedFg,
                    )
                  }
                }
              }
            }
          }

          // Keyboard Body
          Surface(
            color = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              val row1 =
                when (layoutMode) {
                  KeyboardLayoutMode.KOREAN -> if (isShifted) KR_ROW_1_SHIFT else KR_ROW_1
                  KeyboardLayoutMode.ENGLISH ->
                    if (isShifted) EN_ROW_1.map { it.uppercase() } else EN_ROW_1
                  KeyboardLayoutMode.SYMBOL -> NUM_ROW_1
                }
              val row2 =
                when (layoutMode) {
                  KeyboardLayoutMode.KOREAN -> KR_ROW_2
                  KeyboardLayoutMode.ENGLISH ->
                    if (isShifted) EN_ROW_2.map { it.uppercase() } else EN_ROW_2
                  KeyboardLayoutMode.SYMBOL -> NUM_ROW_2
                }
              val row3 =
                when (layoutMode) {
                  KeyboardLayoutMode.KOREAN -> KR_ROW_3
                  KeyboardLayoutMode.ENGLISH ->
                    if (isShifted) EN_ROW_3.map { it.uppercase() } else EN_ROW_3
                  KeyboardLayoutMode.SYMBOL -> NUM_ROW_3
                }

              // Row 1
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                row1.forEach { key ->
                  KeyCap(
                    label = key,
                    compactText = key.length > 1,
                    onClick = {
                      if (layoutMode == KeyboardLayoutMode.SYMBOL) handleTextAppend(key)
                      else handleCharInput(key.first())
                    },
                    modifier = Modifier.weight(1f).testTag("key_$key"),
                  )
                }
              }

              // Row 2
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                row2.forEach { key ->
                  KeyCap(
                    label = key,
                    compactText = key.length > 1,
                    onClick = {
                      if (layoutMode == KeyboardLayoutMode.SYMBOL) handleTextAppend(key)
                      else handleCharInput(key.first())
                    },
                    modifier = Modifier.weight(1f).testTag("key_$key"),
                  )
                }
              }

              // Row 3 (Shift + Keys + Backspace)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (layoutMode != KeyboardLayoutMode.SYMBOL) {
                  SpecialKeyCap(
                    active = isShifted,
                    onClick = { isShifted = !isShifted },
                    modifier = Modifier.weight(1.35f).testTag("key_shift"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.ArrowUpward,
                      contentDescription = "쌍자음/대문자 전환",
                      tint =
                        if (isShifted) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.size(19.dp),
                    )
                  }
                } else {
                  Spacer(modifier = Modifier.weight(0.5f))
                }

                row3.forEach { key ->
                  KeyCap(
                    label = key,
                    compactText = key.length > 1,
                    onClick = {
                      if (layoutMode == KeyboardLayoutMode.SYMBOL) handleTextAppend(key)
                      else handleCharInput(key.first())
                    },
                    modifier = Modifier.weight(1f).testTag("key_$key"),
                  )
                }

                SpecialKeyCap(
                  active = false,
                  onClick = handleBackspace,
                  modifier = Modifier.weight(1.35f).testTag("key_backspace"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "한 글자 지우기",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp),
                  )
                }
              }

              // Row 4 (Mode toggle + Space + Confirm)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                val nextLangMode =
                  if (layoutMode == KeyboardLayoutMode.KOREAN) KeyboardLayoutMode.ENGLISH
                  else KeyboardLayoutMode.KOREAN
                SpecialKeyCap(
                  active = false,
                  onClick = {
                    layoutMode = nextLangMode
                    isShifted = false
                  },
                  modifier = Modifier.weight(1.5f).testTag("key_lang_toggle"),
                ) {
                  Text(
                    text = if (layoutMode == KeyboardLayoutMode.KOREAN) "한/영" else "한글",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }

                SpecialKeyCap(
                  active = layoutMode == KeyboardLayoutMode.SYMBOL,
                  onClick = {
                    layoutMode =
                      if (layoutMode == KeyboardLayoutMode.SYMBOL) KeyboardLayoutMode.KOREAN
                      else KeyboardLayoutMode.SYMBOL
                    isShifted = false
                  },
                  modifier = Modifier.weight(1.2f).testTag("key_num_toggle"),
                ) {
                  Text(
                    text = if (layoutMode == KeyboardLayoutMode.SYMBOL) "가나다" else "123",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color =
                      if (layoutMode == KeyboardLayoutMode.SYMBOL)
                        MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.onSurface,
                  )
                }

                KeyCap(
                  label = "띄어쓰기",
                  compactText = true,
                  onClick = { handleTextAppend(" ") },
                  modifier = Modifier.weight(3.2f).testTag("key_space"),
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Rounded.SpaceBar,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(16.dp),
                    )
                  },
                )

                Button(
                  onClick = onDismiss,
                  shape = RoundedCornerShape(9.dp),
                  modifier = Modifier.weight(1.8f).heightIn(min = 48.dp).testTag("key_done"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                  )
                  Spacer(modifier = Modifier.width(3.dp))
                  Text(
                    text = "완료",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
        }
      }
    }
  }
}

@Composable
private fun KeyCap(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  compactText: Boolean = false,
  leadingIcon: (@Composable () -> Unit)? = null,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(8.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, DispatchThemeTokens.colors.cardBorder),
    shadowElevation = 0.5.dp,
    modifier = modifier.heightIn(min = 48.dp),
  ) {
    Row(
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 2.dp),
    ) {
      if (leadingIcon != null) {
        leadingIcon()
        Spacer(modifier = Modifier.width(3.dp))
      }
      Text(
        text = label,
        fontSize = if (compactText) 12.sp else 16.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun SpecialKeyCap(
  active: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(8.dp),
    color =
      if (active) MaterialTheme.colorScheme.primary
      else MaterialTheme.colorScheme.surfaceVariant,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (active) MaterialTheme.colorScheme.primary
          else DispatchThemeTokens.colors.cardBorder,
      ),
    modifier = modifier.heightIn(min = 48.dp),
  ) {
    Box(contentAlignment = Alignment.Center) { content() }
  }
}

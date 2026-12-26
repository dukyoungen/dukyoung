package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppMode
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.DriverScreen
import com.example.ui.theme.DispatchThemeTokens

@Composable
fun DispatchApp(viewModel: DispatchViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(viewModel) {
    viewModel.messages.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.navigationBarsPadding(),
      ) { data ->
        Snackbar(
          snackbarData = data,
          containerColor = MaterialTheme.colorScheme.secondary,
          contentColor = MaterialTheme.colorScheme.onSecondary,
          shape = RoundedCornerShape(12.dp),
        )
      }
    },
    topBar = {
      DispatchTopModeBar(
        currentMode = uiState.appMode,
        pendingCount = uiState.pendingCount,
        onModeSelected = viewModel::switchMode,
      )
    },
  ) { innerPadding ->
    AnimatedContent(
      targetState = uiState.appMode,
      transitionSpec = {
        fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(160))
      },
      label = "mode_switch_transition",
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) { mode ->
      when (mode) {
        AppMode.ADMIN -> {
          AdminScreen(
            uiState = uiState,
            onFilterChange = viewModel::setAdminFilter,
            onOpenNewForm = viewModel::openNewDispatchForm,
            onCloseCompactForm = viewModel::closeCompactForm,
            onEditClick = viewModel::startEditDispatch,
            onDeleteRequest = viewModel::requestDelete,
            onDeleteConfirm = viewModel::confirmDelete,
            onDeleteDismiss = viewModel::dismissDeleteDialog,
            onDateChange = viewModel::updateFormDate,
            onSelectDriver = viewModel::updateFormDriver,
            onDriverNameChange = viewModel::updateFormDriverName,
            onVehicleNumberChange = viewModel::updateFormVehicleNumber,
            onOriginChange = viewModel::updateFormOrigin,
            onDestinationChange = viewModel::updateFormDestination,
            onDepartureTimeChange = viewModel::updateFormDepartureTime,
            onCargoNoteChange = viewModel::updateFormCargoNote,
            onSubmitForm = viewModel::submitForm,
            onCancelEdit = viewModel::cancelEdit,
          )
        }
        AppMode.DRIVER -> {
          DriverScreen(
            uiState = uiState,
            onSelectDriver = viewModel::selectDriver,
            onConfirmDispatch = viewModel::confirmDispatch,
            onCompleteDispatch = viewModel::completeDispatch,
          )
        }
      }
    }
  }
}

@Composable
private fun DispatchTopModeBar(
  currentMode: AppMode,
  pendingCount: Int,
  onModeSelected: (AppMode) -> Unit,
) {
  val semantic = DispatchThemeTokens.colors

  Surface(
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.statusBarsPadding()) {
      BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
      ) {
        val wideHeader = maxWidth >= 700.dp
        if (wideHeader) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            BrandTitleRow()
            ModeSegmentedTabs(
              currentMode = currentMode,
              pendingCount = pendingCount,
              onModeSelected = onModeSelected,
              modifier = Modifier.width(420.dp),
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              BrandTitleRow()
              if (pendingCount > 0) {
                Surface(
                  color = semantic.pendingBg,
                  shape = RoundedCornerShape(999.dp),
                ) {
                  Text(
                    text = "미확인 ${pendingCount}건",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = semantic.pendingFg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }
            }
            ModeSegmentedTabs(
              currentMode = currentMode,
              pendingCount = pendingCount,
              onModeSelected = onModeSelected,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
      HorizontalDivider(color = semantic.cardBorder)
    }
  }
}

@Composable
private fun BrandTitleRow() {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier =
        Modifier.size(36.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.primary),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.LocalShipping,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.size(21.dp),
      )
    }
    Column {
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "화물차 배차 현황 시스템",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun ModeSegmentedTabs(
  currentMode: AppMode,
  pendingCount: Int,
  onModeSelected: (AppMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, DispatchThemeTokens.colors.cardBorder),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      ModeTabItem(
        label = stringResource(R.string.mode_admin),
        icon = Icons.Rounded.AdminPanelSettings,
        selected = currentMode == AppMode.ADMIN,
        badgeCount = 0,
        onClick = { onModeSelected(AppMode.ADMIN) },
        modifier = Modifier.weight(1f).testTag("tab_admin_mode"),
      )
      ModeTabItem(
        label = stringResource(R.string.mode_driver),
        icon = Icons.Rounded.LocalShipping,
        selected = currentMode == AppMode.DRIVER,
        badgeCount = pendingCount,
        onClick = { onModeSelected(AppMode.DRIVER) },
        modifier = Modifier.weight(1f).testTag("tab_driver_mode"),
      )
    }
  }
}

@Composable
private fun ModeTabItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  badgeCount: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor by
    animateColorAsState(
      targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
      animationSpec = tween(180),
      label = "tab_bg_color",
    )
  val fgColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      animationSpec = tween(180),
      label = "tab_fg_color",
    )

  Surface(
    onClick = onClick,
    color = bgColor,
    shape = RoundedCornerShape(10.dp),
    modifier = modifier.heightIn(min = 48.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = fgColor,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        color = fgColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (badgeCount > 0) {
        Spacer(modifier = Modifier.width(6.dp))
        Surface(
          shape = RoundedCornerShape(999.dp),
          color =
            if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)
            else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
        ) {
          Text(
            text = badgeCount.toString(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
          )
        }
      }
    }
  }
}

package com.ishara.app.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ishara.app.core.InstalledAppsLoader
import com.ishara.app.data.GestureAction
import com.ishara.app.data.InstalledApp
import com.ishara.app.ui.theme.IsharaColors

/**
 * Displays an Urdu primary label with its English translation neatly underneath.
 */
@Composable
fun BilingualText(
    urdu: String,
    english: String,
    modifier: Modifier = Modifier,
    urduColor: Color = IsharaColors.TextPrimary,
    englishColor: Color = IsharaColors.TextSecondary,
    urduSize: TextUnit = 15.sp,
    englishSize: TextUnit = 11.5.sp,
    urduBold: Boolean = true,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start
) {
    Column(modifier = modifier, horizontalAlignment = horizontalAlignment) {
        Text(
            text = urdu,
            color = urduColor,
            fontSize = urduSize,
            lineHeight = urduSize * 1.45f,
            fontWeight = if (urduBold) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = english,
            color = englishColor,
            fontSize = englishSize,
            lineHeight = englishSize * 1.35f,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BilingualTopBar(
    titleUrdu: String,
    titleEnglish: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(IsharaColors.SurfaceElevated)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = IsharaColors.TextPrimary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        BilingualText(
            urdu = titleUrdu,
            english = titleEnglish,
            urduSize = 19.sp,
            englishSize = 12.sp
        )
    }
}

@Composable
fun CardSection(
    modifier: Modifier = Modifier,
    borderColor: Color = IsharaColors.SurfaceStroke,
    containerColor: Color = IsharaColors.Surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        content = content
    )
}

@Composable
fun IsharaSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color(0xFF042F2E),
            checkedTrackColor = IsharaColors.Accent,
            uncheckedThumbColor = IsharaColors.TextSecondary,
            uncheckedTrackColor = IsharaColors.SurfaceElevated,
            uncheckedBorderColor = IsharaColors.SurfaceStroke
        )
    )
}

@Composable
fun FeatureSwitchCard(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    urduTitle: String,
    englishTitle: String,
    urduSubtitle: String,
    englishSubtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CardSection(
        modifier = modifier.clickable(onClick = onClick),
        borderColor = if (checked) iconTint.copy(alpha = 0.35f) else IsharaColors.SurfaceStroke
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = englishTitle,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                BilingualText(
                    urdu = urduTitle,
                    english = englishTitle,
                    urduSize = 15.sp,
                    englishSize = 11.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$urduSubtitle • $englishSubtitle",
                    color = IsharaColors.TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IsharaSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = IsharaColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun PermissionBannerCard(
    urduTitle: String,
    englishTitle: String,
    urduDesc: String,
    englishDesc: String,
    buttonUrdu: String,
    buttonEnglish: String,
    isGranted: Boolean,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (isGranted) IsharaColors.Success else IsharaColors.Amber
    val bg = if (isGranted) IsharaColors.SuccessSoft else IsharaColors.AmberSoft

    CardSection(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.4f),
        containerColor = IsharaColors.Surface
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(bg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isGranted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                BilingualText(
                    urdu = urduTitle,
                    english = englishTitle,
                    modifier = Modifier.weight(1f),
                    urduSize = 14.5.sp,
                    englishSize = 11.sp
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = bg
                ) {
                    Text(
                        text = if (isGranted) "فعال / OK" else "درکار / Needed",
                        color = accent,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            BilingualText(
                urdu = urduDesc,
                english = englishDesc,
                urduBold = false,
                urduSize = 12.5.sp,
                englishSize = 11.sp,
                urduColor = IsharaColors.TextSecondary,
                englishColor = IsharaColors.TextMuted
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (isGranted) {
                OutlinedButton(
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, IsharaColors.SurfaceStroke)
                ) {
                    Text(
                        text = "$buttonUrdu  •  $buttonEnglish",
                        color = IsharaColors.TextSecondary,
                        fontSize = 12.5.sp
                    )
                }
            } else {
                Button(
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IsharaColors.Accent,
                        contentColor = Color(0xFF042F2E)
                    )
                ) {
                    Text(
                        text = "$buttonUrdu  •  $buttonEnglish",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ActionRowCard(
    triggerUrdu: String,
    triggerEnglish: String,
    selectedAction: GestureAction,
    selectedAppPackage: String,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val appLabel = remember(selectedAppPackage) {
        if (selectedAction == GestureAction.OPEN_APP && selectedAppPackage.isNotBlank()) {
            InstalledAppsLoader.getAppLabel(context, selectedAppPackage)
        } else {
            ""
        }
    }

    CardSection(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(IsharaColors.AccentSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = actionIcon(selectedAction),
                    contentDescription = null,
                    tint = IsharaColors.Accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                BilingualText(
                    urdu = triggerUrdu,
                    english = triggerEnglish,
                    urduSize = 14.5.sp,
                    englishSize = 11.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                val actionText = if (appLabel.isNotBlank()) {
                    "${selectedAction.urdu} ($appLabel) / ${selectedAction.english}"
                } else {
                    "${selectedAction.urdu} / ${selectedAction.english}"
                }
                Text(
                    text = actionText,
                    color = IsharaColors.Accent,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = IsharaColors.TextMuted
            )
        }
    }
}

@Composable
fun <T> SegmentedChoiceRow(
    options: List<T>,
    selected: T,
    labelProvider: (T) -> Pair<String, String>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(IsharaColors.Background)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val (urdu, english) = labelProvider(option)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (isSelected) IsharaColors.Accent else Color.Transparent)
                    .clickable { onSelect(option) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                BilingualText(
                    urdu = urdu,
                    english = english,
                    urduSize = 13.sp,
                    englishSize = 10.5.sp,
                    urduColor = if (isSelected) Color(0xFF042F2E) else IsharaColors.TextPrimary,
                    englishColor = if (isSelected) Color(0xFF115E59) else IsharaColors.TextSecondary,
                    horizontalAlignment = Alignment.CenterHorizontally
                )
            }
        }
    }
}

fun actionIcon(action: GestureAction): ImageVector = when (action) {
    GestureAction.TORCH -> Icons.Rounded.FlashOn
    GestureAction.SCREENSHOT -> Icons.Rounded.Screenshot
    GestureAction.LOCK_SCREEN -> Icons.Rounded.Lock
    GestureAction.OPEN_CAMERA -> Icons.Rounded.CameraAlt
    GestureAction.OPEN_WHATSAPP -> Icons.Rounded.Message
    GestureAction.OPEN_APP -> Icons.Rounded.Apps
    GestureAction.PLAY_PAUSE -> Icons.Rounded.PlayArrow
    GestureAction.NEXT_SONG -> Icons.Rounded.SkipNext
    GestureAction.PREVIOUS_SONG -> Icons.Rounded.SkipPrevious
    GestureAction.RINGER_TOGGLE -> Icons.Rounded.VolumeOff
    GestureAction.FLASHLIGHT_BLINK -> Icons.Rounded.Highlight
    GestureAction.OPEN_ISHARA -> Icons.Rounded.TouchApp
    GestureAction.NONE -> Icons.Rounded.DoNotDisturbOn
}

@Composable
fun ActionPickerDialog(
    titleUrdu: String,
    titleEnglish: String,
    currentAction: GestureAction,
    onDismiss: () -> Unit,
    onActionSelected: (GestureAction) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 580.dp),
            shape = RoundedCornerShape(24.dp),
            color = IsharaColors.Surface,
            border = BorderStroke(1.dp, IsharaColors.SurfaceStroke)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BilingualText(
                        urdu = titleUrdu,
                        english = titleEnglish,
                        modifier = Modifier.weight(1f),
                        urduSize = 16.sp,
                        englishSize = 11.5.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = IsharaColors.TextSecondary
                        )
                    }
                }
                HorizontalDivider(color = IsharaColors.SurfaceStroke)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(GestureAction.entries) { action ->
                        val selected = action == currentAction
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) IsharaColors.AccentSoft else IsharaColors.SurfaceElevated
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) IsharaColors.Accent.copy(alpha = 0.6f) else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onActionSelected(action) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = actionIcon(action),
                                contentDescription = null,
                                tint = if (selected) IsharaColors.Accent else IsharaColors.TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                BilingualText(
                                    urdu = action.urdu,
                                    english = action.english,
                                    urduSize = 14.sp,
                                    englishSize = 11.sp
                                )
                                if (action.requiresAccessibility) {
                                    Text(
                                        text = "Accessibility اجازت درکار / Needs Accessibility",
                                        color = IsharaColors.Amber,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = IsharaColors.Accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppPickerDialog(
    titleUrdu: String,
    titleEnglish: String,
    multiSelect: Boolean,
    initialSelection: List<String>,
    maxSelection: Int = 8,
    onDismiss: () -> Unit,
    onConfirmSingle: ((String) -> Unit)? = null,
    onConfirmMulti: ((List<String>) -> Unit)? = null
) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(initialSelection) }

    LaunchedEffect(Unit) {
        apps = InstalledAppsLoader.loadLaunchableApps(context)
        isLoading = false
    }

    val filtered = remember(apps, query) {
        if (query.isBlank()) apps
        else apps.filter {
            it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 620.dp),
            shape = RoundedCornerShape(24.dp),
            color = IsharaColors.Surface,
            border = BorderStroke(1.dp, IsharaColors.SurfaceStroke)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BilingualText(
                        urdu = titleUrdu,
                        english = if (multiSelect) "$titleEnglish (${selected.size}/$maxSelection)" else titleEnglish,
                        modifier = Modifier.weight(1f),
                        urduSize = 16.sp,
                        englishSize = 11.5.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = IsharaColors.TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "تلاش کریں / Search apps...",
                            color = IsharaColors.TextMuted,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = IsharaColors.TextMuted
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IsharaColors.Accent,
                        unfocusedBorderColor = IsharaColors.SurfaceStroke,
                        focusedTextColor = IsharaColors.TextPrimary,
                        unfocusedTextColor = IsharaColors.TextPrimary,
                        cursorColor = IsharaColors.Accent
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = IsharaColors.Accent)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered, key = { it.packageName }) { app ->
                            val isSelected = selected.contains(app.packageName)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) IsharaColors.AccentSoft else IsharaColors.SurfaceElevated
                                    )
                                    .clickable {
                                        if (multiSelect) {
                                            selected = if (isSelected) {
                                                selected - app.packageName
                                            } else if (selected.size < maxSelection) {
                                                selected + app.packageName
                                            } else {
                                                selected
                                            }
                                        } else {
                                            onConfirmSingle?.invoke(app.packageName)
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIconImage(packageName = app.packageName, sizeDp = 36)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.label,
                                        color = IsharaColors.TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = app.packageName,
                                        color = IsharaColors.TextMuted,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = IsharaColors.Accent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (multiSelect) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onConfirmMulti?.invoke(selected) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IsharaColors.Accent,
                            contentColor = Color(0xFF042F2E)
                        )
                    ) {
                        Text(
                            text = "محفوظ کریں / Save (${selected.size}/$maxSelection)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppIconImage(packageName: String, sizeDp: Int = 36) {
    val context = LocalContext.current
    val bitmap = remember(packageName) {
        val drawable: Drawable? = InstalledAppsLoader.getAppIcon(context, packageName)
        drawable?.let { d ->
            val w = d.intrinsicWidth.coerceAtLeast(1).coerceAtMost(96)
            val h = d.intrinsicHeight.coerceAtLeast(1).coerceAtMost(96)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            d.setBounds(0, 0, canvas.width, canvas.height)
            d.draw(canvas)
            bmp.asImageBitmap()
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(10.dp))
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(IsharaColors.SurfaceStroke),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = null,
                tint = IsharaColors.TextSecondary,
                modifier = Modifier.size((sizeDp * 0.55f).dp)
            )
        }
    }
}

package com.ishara.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BackHand
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.ishara.app.core.PermissionHelper
import com.ishara.app.data.IsharaSettings
import com.ishara.app.data.RuntimeState
import com.ishara.app.ui.components.BilingualText
import com.ishara.app.ui.components.CardSection
import com.ishara.app.ui.components.FeatureSwitchCard
import com.ishara.app.ui.components.IsharaSwitch
import com.ishara.app.ui.components.PermissionBannerCard
import com.ishara.app.ui.theme.IsharaColors

@Composable
fun HomeScreen(
    settings: IsharaSettings,
    onToggleMaster: (Boolean) -> Unit,
    onToggleBackTap: (Boolean) -> Unit,
    onToggleVolume: (Boolean) -> Unit,
    onToggleFlip: (Boolean) -> Unit,
    onToggleCharge: (Boolean) -> Unit,
    onToggleSideDeck: (Boolean) -> Unit,
    onOpenBackTap: () -> Unit,
    onOpenVolume: () -> Unit,
    onOpenFlip: () -> Unit,
    onOpenCharge: () -> Unit,
    onOpenSideDeck: () -> Unit,
    onOpenTestMode: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val isInPocket by RuntimeState.isInPocket.collectAsState()
    val isServiceRunning by RuntimeState.isServiceRunning.collectAsState()
    val batteryLevel by RuntimeState.batteryLevel.collectAsState()
    val isCharging by RuntimeState.isCharging.collectAsState()

    var batteryIgnored by remember { mutableStateOf(PermissionHelper.isIgnoringBatteryOptimizations(context)) }
    var accessibilityOn by remember { mutableStateOf(PermissionHelper.isAccessibilityEnabled(context)) }
    var overlayGranted by remember { mutableStateOf(PermissionHelper.canDrawOverlays(context)) }
    var notifGranted by remember { mutableStateOf(PermissionHelper.hasNotificationPermission(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                batteryIgnored = PermissionHelper.isIgnoringBatteryOptimizations(context)
                accessibilityOn = PermissionHelper.isAccessibilityEnabled(context)
                overlayGranted = PermissionHelper.canDrawOverlays(context)
                notifGranted = PermissionHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
    }

    val masterGlow by animateColorAsState(
        targetValue = if (settings.masterEnabled) IsharaColors.Accent else IsharaColors.SurfaceStroke,
        label = "masterGlow"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(IsharaColors.Background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF134E4A), Color(0xFF0F172A))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = IsharaColors.Accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    BilingualText(
                        urdu = "اشارہ",
                        english = "Ishara • Offline Gesture Control",
                        urduSize = 24.sp,
                        englishSize = 11.5.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = IsharaColors.SurfaceElevated,
                    border = BorderStroke(1.dp, IsharaColors.SurfaceStroke)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = IsharaColors.Accent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Offline",
                            color = IsharaColors.TextSecondary,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Master Switch Card
        item {
            CardSection(
                borderColor = masterGlow.copy(alpha = if (settings.masterEnabled) 0.7f else 1f),
                containerColor = if (settings.masterEnabled) Color(0xFF0F2229) else IsharaColors.Surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                if (settings.masterEnabled) IsharaColors.AccentSoft else IsharaColors.SurfaceElevated
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = null,
                            tint = if (settings.masterEnabled) IsharaColors.Accent else IsharaColors.TextMuted,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        BilingualText(
                            urdu = "سب اشارے چالو",
                            english = "All Gestures",
                            urduSize = 18.sp,
                            englishSize = 12.5.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (settings.masterEnabled && isServiceRunning) {
                                "سروس چل رہی ہے • Service Running"
                            } else if (settings.masterEnabled) {
                                "شروع ہو رہا ہے • Starting..."
                            } else {
                                "تمام سینسرز بند ہیں • All Sensors Stopped"
                            },
                            color = if (settings.masterEnabled) IsharaColors.Accent else IsharaColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    IsharaSwitch(
                        checked = settings.masterEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            onToggleMaster(enable)
                        }
                    )
                }
            }
        }

        // Live Pocket Status + Battery Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val pocketColor = if (isInPocket) IsharaColors.Rose else IsharaColors.Success
                val pocketBg = if (isInPocket) IsharaColors.RoseSoft else IsharaColors.SuccessSoft
                CardSection(
                    modifier = Modifier.weight(1.35f),
                    borderColor = pocketColor.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(pocketBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isInPocket) Icons.Rounded.PhoneAndroid else Icons.Rounded.PanTool,
                                contentDescription = null,
                                tint = pocketColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        BilingualText(
                            urdu = if (isInPocket) "جیب میں ہے" else "ہاتھ میں ہے",
                            english = if (isInPocket) "In Pocket" else "In Hand",
                            urduColor = pocketColor,
                            urduSize = 15.sp,
                            englishSize = 11.sp
                        )
                    }
                }

                CardSection(
                    modifier = Modifier.weight(0.95f),
                    borderColor = if (isCharging) IsharaColors.Amber.copy(alpha = 0.45f) else IsharaColors.SurfaceStroke
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = if (isCharging) IsharaColors.Amber else IsharaColors.TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        BilingualText(
                            urdu = if (batteryLevel > 0) "$batteryLevel%" else "--",
                            english = if (isCharging) "Charging" else "Battery",
                            urduColor = if (isCharging) IsharaColors.Amber else IsharaColors.TextPrimary,
                            urduSize = 15.sp,
                            englishSize = 11.sp
                        )
                    }
                }
            }
        }

        // Battery Optimization Permission Button (always accessible as requested)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!batteryIgnored) {
                    Button(
                        onClick = { PermissionHelper.openBatteryOptimizationSettings(context) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IsharaColors.SurfaceElevated,
                            contentColor = IsharaColors.Accent
                        ),
                        border = BorderStroke(1.dp, IsharaColors.Accent.copy(alpha = 0.45f)),
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatterySaver,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        BilingualText(
                            urdu = "بیٹری کی اجازت",
                            english = "Allow Battery",
                            urduColor = IsharaColors.TextPrimary,
                            englishColor = IsharaColors.Accent,
                            urduSize = 13.sp,
                            englishSize = 10.5.sp
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { PermissionHelper.openBatteryOptimizationSettings(context) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, IsharaColors.Success.copy(alpha = 0.4f)),
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatterySaver,
                            contentDescription = null,
                            tint = IsharaColors.Success,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        BilingualText(
                            urdu = "بیٹری کی اجازت ✓",
                            english = "Allow Battery (OK)",
                            urduColor = IsharaColors.Success,
                            englishColor = IsharaColors.TextSecondary,
                            urduSize = 12.5.sp,
                            englishSize = 10.sp
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenTestMode,
                    modifier = Modifier.weight(0.85f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, IsharaColors.SurfaceStroke),
                    contentPadding = PaddingValues(vertical = 10.dp, horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        tint = IsharaColors.Indigo,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BilingualText(
                        urdu = "ٹیسٹ موڈ",
                        english = "Test Mode",
                        urduSize = 13.sp,
                        englishSize = 10.5.sp
                    )
                }
            }
        }

        // Section Label: Features
        item {
            Spacer(modifier = Modifier.height(2.dp))
            BilingualText(
                urdu = "اشارے اور سہولیات",
                english = "Features & Gestures",
                urduSize = 16.sp,
                englishSize = 11.5.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // Feature 1: Back Tap
        item {
            FeatureSwitchCard(
                icon = Icons.Rounded.TouchApp,
                iconTint = IsharaColors.Accent,
                iconBg = IsharaColors.AccentSoft,
                urduTitle = "بیک ٹیپ",
                englishTitle = "Back Tap",
                urduSubtitle = "ڈبل / ٹرپل ٹیپ",
                englishSubtitle = "Double & triple tap • ${settings.backTapSensitivity.english}",
                checked = settings.backTapEnabled,
                onCheckedChange = onToggleBackTap,
                onClick = onOpenBackTap
            )
        }

        // Feature 2: Volume Button Gestures
        item {
            FeatureSwitchCard(
                icon = Icons.Rounded.VolumeUp,
                iconTint = IsharaColors.Indigo,
                iconBg = IsharaColors.IndigoSoft,
                urduTitle = "والیوم بٹن اشارے",
                englishTitle = "Volume Button Gestures",
                urduSubtitle = "اسکرین بند ہونے پر",
                englishSubtitle = "Screen-off double & long press",
                checked = settings.volumeGesturesEnabled,
                onCheckedChange = onToggleVolume,
                onClick = onOpenVolume
            )
        }

        // Feature 3: Flip to Shhh
        item {
            FeatureSwitchCard(
                icon = Icons.Rounded.ScreenRotation,
                iconTint = IsharaColors.Rose,
                iconBg = IsharaColors.RoseSoft,
                urduTitle = "الٹا کریں خاموش",
                englishTitle = "Flip to Shhh",
                urduSubtitle = settings.flipMode.urdu,
                englishSubtitle = "2s face down → ${settings.flipMode.english}",
                checked = settings.flipToShhhEnabled,
                onCheckedChange = onToggleFlip,
                onClick = onOpenFlip
            )
        }

        // Feature 4: Full Charge Alert
        item {
            FeatureSwitchCard(
                icon = Icons.Rounded.BatteryChargingFull,
                iconTint = IsharaColors.Amber,
                iconBg = IsharaColors.AmberSoft,
                urduTitle = "فل چارج الرٹ",
                englishTitle = "Full Charge Alert",
                urduSubtitle = "${settings.chargeTargetLevel}% پر الرٹ",
                englishSubtitle = "Alert at ${settings.chargeTargetLevel}% • ${settings.chargeSound.english}",
                checked = settings.chargeAlertEnabled,
                onCheckedChange = onToggleCharge,
                onClick = onOpenCharge
            )
        }

        // Feature 5: Side Deck
        item {
            FeatureSwitchCard(
                icon = Icons.Rounded.Layers,
                iconTint = IsharaColors.Success,
                iconBg = IsharaColors.SuccessSoft,
                urduTitle = "سائیڈ ڈیک",
                englishTitle = "Side Deck",
                urduSubtitle = "${settings.sideDeckEdge.urdu} • ${settings.sideDeckApps.size}/8 ایپس",
                englishSubtitle = "${settings.sideDeckEdge.english} • ${settings.sideDeckApps.size}/8 apps" +
                    if (!overlayGranted) " (Overlay needed)" else "",
                checked = settings.sideDeckEnabled,
                onCheckedChange = onToggleSideDeck,
                onClick = onOpenSideDeck
            )
        }

        // Accessibility Permission Banner with clear Urdu explanation
        item {
            Spacer(modifier = Modifier.height(4.dp))
            PermissionBannerCard(
                urduTitle = "اسکرین شاٹ اور لاک کے لیے Accessibility",
                englishTitle = "Accessibility Service (Screenshot & Lock Screen)",
                urduDesc = "اشارہ کو Accessibility اجازت صرف اسکرین شاٹ لینے اور اسکرین لاک کرنے کے لیے چاہیے۔ ہم آپ کی اسکرین کا کوئی مواد نہیں پڑھتے اور ایپ میں انٹرنیٹ اجازت نہیں ہے۔",
                englishDesc = "Needed only to trigger global Screenshot and Lock Screen actions. No personal data is read and no internet permission exists.",
                buttonUrdu = "Accessibility اجازت دیں",
                buttonEnglish = "Grant Accessibility",
                isGranted = accessibilityOn,
                onAction = { PermissionHelper.openAccessibilitySettings(context) }
            )
        }

        // Notification permission prompt on Android 13+ if denied
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
            item {
                PermissionBannerCard(
                    urduTitle = "نوٹیفکیشن کی اجازت",
                    englishTitle = "Notifications Permission",
                    urduDesc = "چارج الرٹ اور بیک گراؤنڈ سروس کی اطلاع کے لیے نوٹیفکیشن اجازت ضروری ہے۔",
                    englishDesc = "Required to display the foreground service indicator and Full Charge Alert Stop button.",
                    buttonUrdu = "نوٹیفکیشن اجازت دیں",
                    buttonEnglish = "Allow Notifications",
                    isGranted = false,
                    onAction = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                )
            }
        }

        // Feature 6 info note (Pocket Detection)
        item {
            CardSection(containerColor = IsharaColors.SurfaceElevated.copy(alpha = 0.6f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = IsharaColors.Accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    BilingualText(
                        urdu = "جیب کی پہچان خودکار طور پر فعال ہے: جب فون جیب میں ہو تو بیک ٹیپ اور سائیڈ ڈیک رک جاتے ہیں۔",
                        english = "Pocket Detection runs automatically when Master Switch is ON, pausing Back Tap & Side Deck inside pockets.",
                        urduBold = false,
                        urduSize = 12.sp,
                        englishSize = 10.5.sp,
                        urduColor = IsharaColors.TextSecondary,
                        englishColor = IsharaColors.TextMuted
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

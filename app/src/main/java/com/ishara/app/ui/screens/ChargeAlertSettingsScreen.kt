package com.ishara.app.ui.screens

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ishara.app.core.ChargeAlertManager
import com.ishara.app.data.ChargeSound
import com.ishara.app.data.IsharaSettings
import com.ishara.app.data.RuntimeState
import com.ishara.app.service.IsharaService
import com.ishara.app.ui.components.BilingualText
import com.ishara.app.ui.components.BilingualTopBar
import com.ishara.app.ui.components.CardSection
import com.ishara.app.ui.components.IsharaSwitch
import com.ishara.app.ui.theme.IsharaColors
import kotlin.math.roundToInt

@Composable
fun ChargeAlertSettingsScreen(
    settings: IsharaSettings,
    onBack: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onTargetLevelChange: (Int) -> Unit,
    onSoundChange: (ChargeSound) -> Unit
) {
    val context = LocalContext.current
    val batteryLevel by RuntimeState.batteryLevel.collectAsState()
    val isCharging by RuntimeState.isCharging.collectAsState()
    val isAlertActive by RuntimeState.isChargeAlertActive.collectAsState()

    val previewManager = remember { ChargeAlertManager(context.applicationContext) }
    DisposableEffect(Unit) {
        onDispose { previewManager.stopAll() }
    }

    // Refresh battery readout even if master service is currently OFF
    LaunchedEffect(Unit) {
        val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (sticky != null) {
            val level = sticky.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = sticky.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val pct = if (level >= 0) ((level * 100f) / scale).toInt() else 0
            val plugged = sticky.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
            RuntimeState.setBatteryState(pct, plugged != 0)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IsharaColors.Background)
    ) {
        BilingualTopBar(
            titleUrdu = "فل چارج الرٹ",
            titleEnglish = "Full Charge Alert",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Battery Card
            item {
                CardSection(
                    borderColor = if (isCharging) IsharaColors.Amber.copy(alpha = 0.5f) else IsharaColors.SurfaceStroke
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = if (isCharging) IsharaColors.Amber else IsharaColors.TextSecondary,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        BilingualText(
                            urdu = if (isCharging) "بیٹری چارج ہو رہی ہے: $batteryLevel%" else "موجودہ بیٹری: $batteryLevel%",
                            english = if (isCharging) "Charging now • Target ${settings.chargeTargetLevel}%" else "Not charging • Target ${settings.chargeTargetLevel}%",
                            urduColor = if (isCharging) IsharaColors.Amber else IsharaColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (isAlertActive) {
                item {
                    Button(
                        onClick = {
                            val stopIntent = Intent(context, IsharaService::class.java).apply {
                                action = IsharaService.ACTION_STOP_CHARGE_ALERT
                            }
                            runCatching { context.startService(stopIntent) }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IsharaColors.Rose,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.StopCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "الرٹ بند کریں  •  Stop Ringing Alert",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Enable toggle
            item {
                CardSection {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BilingualText(
                            urdu = "فل چارج الرٹ چالو کریں",
                            english = "Enable Full Charge Alert",
                            modifier = Modifier.weight(1f)
                        )
                        IsharaSwitch(
                            checked = settings.chargeAlertEnabled,
                            onCheckedChange = onToggleEnabled
                        )
                    }
                }
            }

            // Target Level Slider (80..100, default 100)
            item {
                CardSection {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BilingualText(
                                urdu = "بیٹری کی حد",
                                english = "Alert Battery Level (80% - 100%)",
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${settings.chargeTargetLevel}%",
                                color = IsharaColors.Amber,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Slider(
                            value = settings.chargeTargetLevel.toFloat(),
                            onValueChange = { onTargetLevelChange(it.roundToInt().coerceIn(80, 100)) },
                            valueRange = 80f..100f,
                            steps = 19,
                            colors = SliderDefaults.colors(
                                thumbColor = IsharaColors.Amber,
                                activeTrackColor = IsharaColors.Amber,
                                inactiveTrackColor = IsharaColors.SurfaceStroke
                            )
                        )
                        Text(
                            text = "ہر 2 منٹ بعد الرٹ دہرایا جائے گا جب تک چارجر نہ ہٹائیں یا نوٹیفکیشن سے بند نہ کریں۔\nRepeats every 2 minutes until unplugged or stopped from the notification.",
                            color = IsharaColors.TextMuted,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Sound choice
            item {
                CardSection {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BilingualText(
                            urdu = "الرٹ کی آواز",
                            english = "Alert Sound Choice"
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        ChargeSound.entries.forEach { sound ->
                            val selected = sound == settings.chargeSound
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) IsharaColors.AmberSoft else IsharaColors.SurfaceElevated
                                    )
                                    .clickable { onSoundChange(sound) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (sound == ChargeSound.VOICE) Icons.Rounded.VolumeUp else Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (selected) IsharaColors.Amber else IsharaColors.TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                BilingualText(
                                    urdu = sound.urdu,
                                    english = sound.english,
                                    modifier = Modifier.weight(1f),
                                    urduSize = 14.sp,
                                    englishSize = 11.sp
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = IsharaColors.Amber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = { previewManager.previewSound(settings.chargeSound) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, IsharaColors.Amber.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = IsharaColors.Amber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "آواز سن کر چیک کریں  •  Preview Sound",
                                color = IsharaColors.Amber,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

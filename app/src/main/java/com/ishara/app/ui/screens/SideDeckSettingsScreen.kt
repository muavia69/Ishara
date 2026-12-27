package com.ishara.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.ishara.app.core.InstalledAppsLoader
import com.ishara.app.core.PermissionHelper
import com.ishara.app.data.IsharaSettings
import com.ishara.app.data.SensitivityLevel
import com.ishara.app.data.SideEdge
import com.ishara.app.service.IsharaService
import com.ishara.app.ui.components.AppIconImage
import com.ishara.app.ui.components.AppPickerDialog
import com.ishara.app.ui.components.BilingualText
import com.ishara.app.ui.components.BilingualTopBar
import com.ishara.app.ui.components.CardSection
import com.ishara.app.ui.components.IsharaSwitch
import com.ishara.app.ui.components.PermissionBannerCard
import com.ishara.app.ui.components.SegmentedChoiceRow
import com.ishara.app.ui.theme.IsharaColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SideDeckSettingsScreen(
    settings: IsharaSettings,
    onBack: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onEdgeChange: (SideEdge) -> Unit,
    onWidthChange: (Int) -> Unit,
    onSensitivityChange: (SensitivityLevel) -> Unit,
    onAppsChange: (List<String>) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var overlayGranted by remember { mutableStateOf(PermissionHelper.canDrawOverlays(context)) }
    var showAppPicker by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val nowGranted = PermissionHelper.canDrawOverlays(context)
                if (nowGranted != overlayGranted) {
                    overlayGranted = nowGranted
                    if (nowGranted) IsharaService.refreshOverlay(context)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IsharaColors.Background)
    ) {
        BilingualTopBar(
            titleUrdu = "سائیڈ ڈیک",
            titleEnglish = "Side Deck Settings",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PermissionBannerCard(
                    urduTitle = "اوورلے کی اجازت",
                    englishTitle = "Display Over Other Apps (Overlay Permission)",
                    urduDesc = "کنارے پر غیر مرئی پٹی اور فلوٹنگ پینل دکھانے کے لیے یہ اجازت ضروری ہے۔",
                    englishDesc = "Required to display the invisible edge swipe strip and floating Side Deck panel.",
                    buttonUrdu = "اوورلے اجازت دیں",
                    buttonEnglish = "Grant Overlay Permission",
                    isGranted = overlayGranted,
                    onAction = { PermissionHelper.openOverlaySettings(context) }
                )
            }

            item {
                CardSection {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BilingualText(
                            urdu = "سائیڈ ڈیک چالو کریں",
                            english = "Enable Side Deck Edge Strip",
                            modifier = Modifier.weight(1f)
                        )
                        IsharaSwitch(
                            checked = settings.sideDeckEnabled,
                            onCheckedChange = onToggleEnabled
                        )
                    }
                }
            }

            // Edge selector (Left / Right)
            item {
                CardSection {
                    Column(modifier = Modifier.padding(16.dp)) {
                        BilingualText(
                            urdu = "اسکرین کا کنارہ",
                            english = "Strip Position"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SegmentedChoiceRow(
                            options = SideEdge.entries,
                            selected = settings.sideDeckEdge,
                            labelProvider = { it.urdu to it.english },
                            onSelect = onEdgeChange
                        )
                    }
                }
            }

            // Width & Sensitivity
            item {
                CardSection {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BilingualText(
                                urdu = "پٹی کی چوڑائی",
                                english = "Strip Width",
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${settings.sideDeckWidthDp} dp",
                                color = IsharaColors.Accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Slider(
                            value = settings.sideDeckWidthDp.toFloat(),
                            onValueChange = { onWidthChange(it.roundToInt().coerceIn(8, 36)) },
                            valueRange = 8f..36f,
                            colors = SliderDefaults.colors(
                                thumbColor = IsharaColors.Accent,
                                activeTrackColor = IsharaColors.Accent,
                                inactiveTrackColor = IsharaColors.SurfaceStroke
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        BilingualText(
                            urdu = "سوائپ کی حساسیت",
                            english = "Swipe Sensitivity: ${settings.sideDeckSensitivity.english}"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SegmentedChoiceRow(
                            options = SensitivityLevel.entries,
                            selected = settings.sideDeckSensitivity,
                            labelProvider = { it.urdu to it.english },
                            onSelect = onSensitivityChange
                        )
                    }
                }
            }

            // Included quick tools preview
            item {
                CardSection(containerColor = IsharaColors.SurfaceElevated.copy(alpha = 0.6f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        BilingualText(
                            urdu = "پینل میں شامل فوری بٹن",
                            english = "Built-in Quick Action Buttons",
                            urduSize = 14.sp,
                            englishSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple(Icons.Rounded.FlashOn, "ٹارچ", "Torch"),
                                Triple(Icons.Rounded.Screenshot, "اسکرین شاٹ", "Screenshot"),
                                Triple(Icons.Rounded.Lock, "لاک", "Lock")
                            ).forEach { (icon, urdu, eng) ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = IsharaColors.Surface,
                                    border = BorderStroke(1.dp, IsharaColors.SurfaceStroke)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = eng,
                                            tint = IsharaColors.Accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        BilingualText(
                                            urdu = urdu,
                                            english = eng,
                                            urduSize = 11.5.sp,
                                            englishSize = 9.5.sp,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Favourite Apps (up to 8)
            item {
                CardSection {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BilingualText(
                                urdu = "پسندیدہ ایپس (${settings.sideDeckApps.size}/8)",
                                english = "Favourite Apps (max 8)",
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { showAppPicker = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = IsharaColors.Accent,
                                    contentColor = Color(0xFF042F2E)
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "منتخب / Choose",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        if (settings.sideDeckApps.isEmpty()) {
                            BilingualText(
                                urdu = "ابھی کوئی ایپ منتخب نہیں کی گئی۔ اوپر بٹن دبا کر 8 پسندیدہ ایپس شامل کریں۔",
                                english = "No apps added yet. Tap Choose above to pick up to 8 apps.",
                                urduBold = false,
                                urduSize = 12.sp,
                                englishSize = 11.sp,
                                urduColor = IsharaColors.TextSecondary,
                                englishColor = IsharaColors.TextMuted
                            )
                        } else {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                settings.sideDeckApps.forEach { pkg ->
                                    val label = remember(pkg) { InstalledAppsLoader.getAppLabel(context, pkg) }
                                    Box(
                                        modifier = Modifier
                                            .width(72.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(IsharaColors.SurfaceElevated)
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            AppIconImage(packageName = pkg, sizeDp = 38)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = label,
                                                color = IsharaColors.TextPrimary,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(IsharaColors.Rose)
                                                .clickable { onAppsChange(settings.sideDeckApps - pkg) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove",
                                                tint = Color.White,
                                                modifier = Modifier.size(11.dp)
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
    }

    if (showAppPicker) {
        AppPickerDialog(
            titleUrdu = "پسندیدہ ایپس منتخب کریں",
            titleEnglish = "Pick Favourite Apps",
            multiSelect = true,
            initialSelection = settings.sideDeckApps,
            maxSelection = 8,
            onDismiss = { showAppPicker = false },
            onConfirmMulti = { list ->
                showAppPicker = false
                onAppsChange(list)
            }
        )
    }
}

package com.ishara.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ishara.app.data.GestureAction
import com.ishara.app.data.IsharaSettings
import com.ishara.app.data.SensitivityLevel
import com.ishara.app.ui.components.ActionPickerDialog
import com.ishara.app.ui.components.ActionRowCard
import com.ishara.app.ui.components.AppPickerDialog
import com.ishara.app.ui.components.BilingualText
import com.ishara.app.ui.components.BilingualTopBar
import com.ishara.app.ui.components.CardSection
import com.ishara.app.ui.components.IsharaSwitch
import com.ishara.app.ui.components.SegmentedChoiceRow
import com.ishara.app.ui.theme.IsharaColors
import kotlin.math.roundToInt

private enum class BackTapTarget { DOUBLE, TRIPLE }

@Composable
fun BackTapSettingsScreen(
    settings: IsharaSettings,
    onBack: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onSensitivityChange: (SensitivityLevel) -> Unit,
    onDoubleActionChange: (GestureAction, String) -> Unit,
    onTripleActionChange: (GestureAction, String) -> Unit,
    onOpenTestMode: () -> Unit
) {
    var pickingActionFor by remember { mutableStateOf<BackTapTarget?>(null) }
    var pickingAppFor by remember { mutableStateOf<BackTapTarget?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IsharaColors.Background)
    ) {
        BilingualTopBar(
            titleUrdu = "بیک ٹیپ سیٹنگز",
            titleEnglish = "Back Tap Settings",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CardSection {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BilingualText(
                            urdu = "بیک ٹیپ چالو کریں",
                            english = "Enable Back Tap Detection",
                            modifier = Modifier.weight(1f)
                        )
                        IsharaSwitch(
                            checked = settings.backTapEnabled,
                            onCheckedChange = onToggleEnabled
                        )
                    }
                }
            }

            // Sensitivity Slider (Low / Medium / High)
            item {
                CardSection {
                    Column(modifier = Modifier.padding(16.dp)) {
                        BilingualText(
                            urdu = "حساسیت (سینسٹیویٹی)",
                            english = "Tap Sensitivity: ${settings.backTapSensitivity.english}",
                            urduSize = 15.sp,
                            englishSize = 11.5.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SegmentedChoiceRow(
                            options = SensitivityLevel.entries,
                            selected = settings.backTapSensitivity,
                            labelProvider = { it.urdu to it.english },
                            onSelect = onSensitivityChange
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Slider(
                            value = settings.backTapSensitivity.index.toFloat(),
                            onValueChange = { v ->
                                onSensitivityChange(SensitivityLevel.fromIndex(v.roundToInt()))
                            },
                            valueRange = 0f..2f,
                            steps = 1,
                            colors = SliderDefaults.colors(
                                thumbColor = IsharaColors.Accent,
                                activeTrackColor = IsharaColors.Accent,
                                inactiveTrackColor = IsharaColors.SurfaceStroke
                            )
                        )
                        Text(
                            text = "کم: مضبوط ٹیپ • درمیانہ: متوازن • تیز: ہلکا ٹیپ\nLow: Firm tap • Medium: Balanced • High: Light tap",
                            color = IsharaColors.TextMuted,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            item {
                BilingualText(
                    urdu = "ٹیپ کے عمل",
                    english = "Assigned Actions",
                    urduSize = 15.5.sp,
                    englishSize = 11.5.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            item {
                ActionRowCard(
                    triggerUrdu = "ڈبل ٹیپ",
                    triggerEnglish = "Double Tap on Back",
                    selectedAction = settings.backDoubleTapAction,
                    selectedAppPackage = settings.backDoubleTapApp,
                    onClick = { pickingActionFor = BackTapTarget.DOUBLE }
                )
            }

            item {
                ActionRowCard(
                    triggerUrdu = "ٹرپل ٹیپ",
                    triggerEnglish = "Triple Tap on Back",
                    selectedAction = settings.backTripleTapAction,
                    selectedAppPackage = settings.backTripleTapApp,
                    onClick = { pickingActionFor = BackTapTarget.TRIPLE }
                )
            }

            item {
                Button(
                    onClick = onOpenTestMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IsharaColors.Accent,
                        contentColor = Color(0xFF042F2E)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ٹیسٹ موڈ کھولیں  •  Open Test Mode",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            item {
                CardSection(
                    containerColor = IsharaColors.SurfaceElevated.copy(alpha = 0.65f),
                    borderColor = IsharaColors.SurfaceStroke
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = IsharaColors.Accent,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        BilingualText(
                            urdu = "جب فون جیب میں ہو (proximity ڈھکا ہو) یا میز پر سیدھا چہرہ اوپر رکھا ہو تو غلط ٹیپ نظرانداز کر دیے جاتے ہیں۔",
                            english = "Taps are automatically ignored when the phone is in a pocket or lying flat face up on a table.",
                            urduBold = false,
                            urduSize = 12.sp,
                            englishSize = 11.sp,
                            urduColor = IsharaColors.TextSecondary,
                            englishColor = IsharaColors.TextMuted
                        )
                    }
                }
            }
        }
    }

    pickingActionFor?.let { target ->
        val current = if (target == BackTapTarget.DOUBLE) settings.backDoubleTapAction else settings.backTripleTapAction
        ActionPickerDialog(
            titleUrdu = if (target == BackTapTarget.DOUBLE) "ڈبل ٹیپ کا عمل" else "ٹرپل ٹیپ کا عمل",
            titleEnglish = if (target == BackTapTarget.DOUBLE) "Double Tap Action" else "Triple Tap Action",
            currentAction = current,
            onDismiss = { pickingActionFor = null },
            onActionSelected = { chosen ->
                pickingActionFor = null
                if (chosen == GestureAction.OPEN_APP) {
                    pickingAppFor = target
                } else {
                    if (target == BackTapTarget.DOUBLE) onDoubleActionChange(chosen, "")
                    else onTripleActionChange(chosen, "")
                }
            }
        )
    }

    pickingAppFor?.let { target ->
        AppPickerDialog(
            titleUrdu = "ایپ منتخب کریں",
            titleEnglish = "Select App",
            multiSelect = false,
            initialSelection = emptyList(),
            onDismiss = { pickingAppFor = null },
            onConfirmSingle = { pkg ->
                pickingAppFor = null
                if (target == BackTapTarget.DOUBLE) onDoubleActionChange(GestureAction.OPEN_APP, pkg)
                else onTripleActionChange(GestureAction.OPEN_APP, pkg)
            }
        )
    }
}

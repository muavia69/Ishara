package com.ishara.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ishara.app.data.GestureAction
import com.ishara.app.data.IsharaSettings
import com.ishara.app.ui.components.ActionPickerDialog
import com.ishara.app.ui.components.ActionRowCard
import com.ishara.app.ui.components.AppPickerDialog
import com.ishara.app.ui.components.BilingualText
import com.ishara.app.ui.components.BilingualTopBar
import com.ishara.app.ui.components.CardSection
import com.ishara.app.ui.components.IsharaSwitch
import com.ishara.app.ui.theme.IsharaColors

private enum class VolumeTarget(val urdu: String, val english: String) {
    UP_DOUBLE("والیوم اپ ڈبل پریس", "Volume Up Double Press"),
    DOWN_DOUBLE("والیوم ڈاؤن ڈبل پریس", "Volume Down Double Press"),
    UP_LONG("والیوم اپ لانگ پریس", "Volume Up Long Press"),
    DOWN_LONG("والیوم ڈاؤن لانگ پریس", "Volume Down Long Press")
}

@Composable
fun VolumeButtonSettingsScreen(
    settings: IsharaSettings,
    onBack: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onUpdateUpDouble: (GestureAction, String) -> Unit,
    onUpdateDownDouble: (GestureAction, String) -> Unit,
    onUpdateUpLong: (GestureAction, String) -> Unit,
    onUpdateDownLong: (GestureAction, String) -> Unit
) {
    var pickingActionFor by remember { mutableStateOf<VolumeTarget?>(null) }
    var pickingAppFor by remember { mutableStateOf<VolumeTarget?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IsharaColors.Background)
    ) {
        BilingualTopBar(
            titleUrdu = "والیوم بٹن اشارے",
            titleEnglish = "Volume Button Gestures",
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
                            urdu = "والیوم بٹن اشارے چالو کریں",
                            english = "Enable Screen-Off Volume Gestures",
                            modifier = Modifier.weight(1f)
                        )
                        IsharaSwitch(
                            checked = settings.volumeGesturesEnabled,
                            onCheckedChange = onToggleEnabled
                        )
                    }
                }
            }

            item {
                CardSection(containerColor = IsharaColors.IndigoSoft.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = IsharaColors.Indigo,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        BilingualText(
                            urdu = "یہ اشارے صرف اس وقت کام کرتے ہیں جب اسکرین بند ہو (MediaSession کے ذریعے)۔ اسکرین آن ہونے پر عام والیوم کنٹرول بالکل ویسے ہی کام کرتا ہے۔",
                            english = "Works only when the screen is OFF via MediaSession. Normal volume controls remain untouched while the screen is ON.",
                            urduBold = false,
                            urduSize = 12.sp,
                            englishSize = 11.sp,
                            urduColor = IsharaColors.TextSecondary,
                            englishColor = IsharaColors.TextMuted
                        )
                    }
                }
            }

            item {
                ActionRowCard(
                    triggerUrdu = VolumeTarget.UP_DOUBLE.urdu,
                    triggerEnglish = VolumeTarget.UP_DOUBLE.english,
                    selectedAction = settings.volUpDoubleAction,
                    selectedAppPackage = settings.volUpDoubleApp,
                    onClick = { pickingActionFor = VolumeTarget.UP_DOUBLE }
                )
            }

            item {
                ActionRowCard(
                    triggerUrdu = VolumeTarget.DOWN_DOUBLE.urdu,
                    triggerEnglish = VolumeTarget.DOWN_DOUBLE.english,
                    selectedAction = settings.volDownDoubleAction,
                    selectedAppPackage = settings.volDownDoubleApp,
                    onClick = { pickingActionFor = VolumeTarget.DOWN_DOUBLE }
                )
            }

            item {
                ActionRowCard(
                    triggerUrdu = VolumeTarget.UP_LONG.urdu,
                    triggerEnglish = VolumeTarget.UP_LONG.english,
                    selectedAction = settings.volUpLongAction,
                    selectedAppPackage = settings.volUpLongApp,
                    onClick = { pickingActionFor = VolumeTarget.UP_LONG }
                )
            }

            item {
                ActionRowCard(
                    triggerUrdu = VolumeTarget.DOWN_LONG.urdu,
                    triggerEnglish = VolumeTarget.DOWN_LONG.english,
                    selectedAction = settings.volDownLongAction,
                    selectedAppPackage = settings.volDownLongApp,
                    onClick = { pickingActionFor = VolumeTarget.DOWN_LONG }
                )
            }
        }
    }

    pickingActionFor?.let { target ->
        val current = when (target) {
            VolumeTarget.UP_DOUBLE -> settings.volUpDoubleAction
            VolumeTarget.DOWN_DOUBLE -> settings.volDownDoubleAction
            VolumeTarget.UP_LONG -> settings.volUpLongAction
            VolumeTarget.DOWN_LONG -> settings.volDownLongAction
        }
        ActionPickerDialog(
            titleUrdu = target.urdu,
            titleEnglish = target.english,
            currentAction = current,
            onDismiss = { pickingActionFor = null },
            onActionSelected = { chosen ->
                pickingActionFor = null
                if (chosen == GestureAction.OPEN_APP) {
                    pickingAppFor = target
                } else {
                    when (target) {
                        VolumeTarget.UP_DOUBLE -> onUpdateUpDouble(chosen, "")
                        VolumeTarget.DOWN_DOUBLE -> onUpdateDownDouble(chosen, "")
                        VolumeTarget.UP_LONG -> onUpdateUpLong(chosen, "")
                        VolumeTarget.DOWN_LONG -> onUpdateDownLong(chosen, "")
                    }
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
                when (target) {
                    VolumeTarget.UP_DOUBLE -> onUpdateUpDouble(GestureAction.OPEN_APP, pkg)
                    VolumeTarget.DOWN_DOUBLE -> onUpdateDownDouble(GestureAction.OPEN_APP, pkg)
                    VolumeTarget.UP_LONG -> onUpdateUpLong(GestureAction.OPEN_APP, pkg)
                    VolumeTarget.DOWN_LONG -> onUpdateDownLong(GestureAction.OPEN_APP, pkg)
                }
            }
        )
    }
}

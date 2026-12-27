package com.ishara.app.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.ishara.app.core.PermissionHelper
import com.ishara.app.data.FlipMode
import com.ishara.app.data.IsharaSettings
import com.ishara.app.data.RuntimeState
import com.ishara.app.ui.components.BilingualText
import com.ishara.app.ui.components.BilingualTopBar
import com.ishara.app.ui.components.CardSection
import com.ishara.app.ui.components.IsharaSwitch
import com.ishara.app.ui.components.PermissionBannerCard
import com.ishara.app.ui.components.SegmentedChoiceRow
import com.ishara.app.ui.theme.IsharaColors

@Composable
fun FlipSettingsScreen(
    settings: IsharaSettings,
    onBack: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onModeChange: (FlipMode) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isFlipSilenced by RuntimeState.isFlipSilenced.collectAsState()
    var hasDnd by remember { mutableStateOf(PermissionHelper.hasDndAccess(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasDnd = PermissionHelper.hasDndAccess(context)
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
            titleUrdu = "الٹا کریں خاموش",
            titleEnglish = "Flip to Shhh Settings",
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
                            urdu = "فلپ ٹو شش چالو کریں",
                            english = "Enable Flip to Shhh",
                            modifier = Modifier.weight(1f)
                        )
                        IsharaSwitch(
                            checked = settings.flipToShhhEnabled,
                            onCheckedChange = onToggleEnabled
                        )
                    }
                }
            }

            item {
                CardSection {
                    Column(modifier = Modifier.padding(16.dp)) {
                        BilingualText(
                            urdu = "الٹا رکھنے پر موڈ",
                            english = "Sound Mode When Face Down",
                            urduSize = 15.sp,
                            englishSize = 11.5.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SegmentedChoiceRow(
                            options = FlipMode.entries,
                            selected = settings.flipMode,
                            labelProvider = { it.urdu to it.english },
                            onSelect = onModeChange
                        )
                    }
                }
            }

            if (settings.flipMode == FlipMode.SILENT) {
                item {
                    PermissionBannerCard(
                        urduTitle = "خاموش موڈ کے لیے DND اجازت",
                        englishTitle = "Do Not Disturb Access for Silent Mode",
                        urduDesc = "فون کو مکمل خاموش (Silent) کرنے کے لیے Android کو Do Not Disturb اجازت درکار ہے۔",
                        englishDesc = "Android requires Do Not Disturb permission to switch ringer to full Silent mode.",
                        buttonUrdu = "DND اجازت دیں",
                        buttonEnglish = "Grant DND Access",
                        isGranted = hasDnd,
                        onAction = { PermissionHelper.openDndSettings(context) }
                    )
                }
            }

            item {
                CardSection(
                    borderColor = if (isFlipSilenced) IsharaColors.Rose.copy(alpha = 0.5f) else IsharaColors.SurfaceStroke
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ScreenRotation,
                            contentDescription = null,
                            tint = if (isFlipSilenced) IsharaColors.Rose else IsharaColors.Accent,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        BilingualText(
                            urdu = if (isFlipSilenced) {
                                "ابھی فعال ہے — فون اٹھاتے ہی پچھلا موڈ بحال ہوگا"
                            } else {
                                "کیسے کام کرتا ہے: فون کو 2 سیکنڈ الٹا (اسکرین نیچے) رکھیں، ہلکی وائبریشن کے ساتھ خاموش/وائبریٹ ہو جائے گا۔ اٹھانے پر پچھلا موڈ واپس آ جائے گا۔"
                            },
                            english = if (isFlipSilenced) {
                                "Active now — pick up face up to restore previous sound mode."
                            } else {
                                "How it works: Place phone face down for 2 seconds. A gentle vibration confirms activation. Pick it up face up to restore your previous mode."
                            },
                            urduBold = false,
                            urduSize = 12.5.sp,
                            englishSize = 11.sp,
                            urduColor = IsharaColors.TextSecondary,
                            englishColor = IsharaColors.TextMuted
                        )
                    }
                }
            }
        }
    }
}

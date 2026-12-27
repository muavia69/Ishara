package com.ishara.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ishara.app.core.BackTapDetector
import com.ishara.app.core.HapticHelper
import com.ishara.app.core.PocketDetector
import com.ishara.app.data.IsharaSettings
import com.ishara.app.data.RuntimeState
import com.ishara.app.ui.components.BilingualText
import com.ishara.app.ui.components.BilingualTopBar
import com.ishara.app.ui.components.CardSection
import com.ishara.app.ui.theme.IsharaColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@Composable
fun TestModeScreen(
    settings: IsharaSettings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isServiceRunning by RuntimeState.isServiceRunning.collectAsState()
    val isInPocket by RuntimeState.isInPocket.collectAsState()
    val isFlatFaceUp by RuntimeState.isFlatFaceUp.collectAsState()

    var flashActive by remember { mutableStateOf(false) }
    var lastTapType by remember { mutableIntStateOf(0) }
    var doubleCount by remember { mutableIntStateOf(0) }
    var tripleCount by remember { mutableIntStateOf(0) }
    var flashNonce by remember { mutableIntStateOf(0) }

    // Tell IsharaService to suppress actual actions while on Test Mode screen
    DisposableEffect(Unit) {
        RuntimeState.setTestModeActive(true)
        onDispose {
            RuntimeState.setTestModeActive(false)
        }
    }

    // If the master service is OFF (or Back Tap toggle is OFF), run a temporary local detector
    // so users can still test Back Tap sensitivity without turning on actions or background service.
    val needsLocalDetector = !isServiceRunning || !settings.backTapEnabled
    DisposableEffect(needsLocalDetector, settings.backTapSensitivity) {
        if (!needsLocalDetector) {
            onDispose { }
        } else {
            val localPocket = PocketDetector(context.applicationContext) { }
            val localBackTap = BackTapDetector(
                context = context.applicationContext,
                isBlockedByPocket = { localPocket.isInPocket() || localPocket.isProximityCovered() },
                onDoubleTap = { peak ->
                    HapticHelper.doublePulse(context.applicationContext)
                    RuntimeState.emitTestTap(2, peak)
                },
                onTripleTap = { peak ->
                    HapticHelper.triplePulse(context.applicationContext)
                    RuntimeState.emitTestTap(3, peak)
                }
            )
            localBackTap.setSensitivity(settings.backTapSensitivity)
            localPocket.start()
            localBackTap.start()
            onDispose {
                localBackTap.stop()
                localPocket.stop()
            }
        }
    }

    LaunchedEffect(Unit) {
        RuntimeState.testTapEvents.collectLatest { event ->
            lastTapType = event.tapCount
            if (event.tapCount == 2) doubleCount++
            else if (event.tapCount >= 3) tripleCount++
            flashActive = true
            flashNonce++
        }
    }

    LaunchedEffect(flashNonce) {
        if (flashNonce > 0) {
            delay(520)
            flashActive = false
        }
    }

    val targetScale = if (flashActive) 1.18f else 1f
    val circleScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "circleScale"
    )

    val flashColor by animateColorAsState(
        targetValue = when {
            flashActive && lastTapType >= 3 -> IsharaColors.Amber
            flashActive && lastTapType == 2 -> IsharaColors.Accent
            else -> IsharaColors.SurfaceElevated
        },
        animationSpec = tween(durationMillis = if (flashActive) 90 else 360),
        label = "flashColor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IsharaColors.Background)
    ) {
        BilingualTopBar(
            titleUrdu = "بیک ٹیپ ٹیسٹ موڈ",
            titleEnglish = "Back Tap Test Mode",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Instructions
            CardSection(containerColor = IsharaColors.Surface) {
                BilingualText(
                    urdu = "فون کی پشت پر ڈبل یا ٹرپل ٹیپ کریں۔ کوئی ایکشن نہیں چلے گا، صرف یہ دائرہ چمکے گا اور فون وائبریٹ ہوگا۔",
                    english = "Double or triple tap the back of your phone. No action runs — only flash & vibration trigger.",
                    urduBold = false,
                    urduSize = 13.sp,
                    englishSize = 11.sp,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(14.dp)
                )
            }

            // Giant Animated Flash Circle
            Box(
                modifier = Modifier.size(280.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer ripple halo
                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .scale(if (flashActive) 1.1f else 0.92f)
                        .clip(CircleShape)
                        .background(
                            if (flashActive) flashColor.copy(alpha = 0.28f)
                            else IsharaColors.Accent.copy(alpha = 0.05f)
                        )
                )
                // Main glowing circle
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .scale(circleScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = if (flashActive) {
                                    listOf(flashColor, flashColor.copy(alpha = 0.7f))
                                } else {
                                    listOf(IsharaColors.SurfaceElevated, IsharaColors.Surface)
                                }
                            )
                        )
                        .border(
                            width = if (flashActive) 3.dp else 1.5.dp,
                            color = if (flashActive) Color.White.copy(alpha = 0.8f) else IsharaColors.Accent.copy(alpha = 0.35f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = if (flashActive) Color(0xFF042F2E) else IsharaColors.Accent,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val urduLabel = when {
                            lastTapType >= 3 -> "ٹرپل ٹیپ!"
                            lastTapType == 2 -> "ڈبل ٹیپ!"
                            else -> "ٹیپ کریں"
                        }
                        val engLabel = when {
                            lastTapType >= 3 -> "Triple Tap Detected"
                            lastTapType == 2 -> "Double Tap Detected"
                            else -> "Ready • ${settings.backTapSensitivity.english}"
                        }
                        BilingualText(
                            urdu = urduLabel,
                            english = engLabel,
                            urduSize = 20.sp,
                            englishSize = 12.sp,
                            urduColor = if (flashActive) Color(0xFF042F2E) else IsharaColors.TextPrimary,
                            englishColor = if (flashActive) Color(0xFF0F172A) else IsharaColors.TextSecondary,
                            horizontalAlignment = Alignment.CenterHorizontally
                        )
                    }
                }
            }

            // Bottom stats & live guard indicators
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CardSection(modifier = Modifier.weight(1f)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$doubleCount",
                                color = IsharaColors.Accent,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                            BilingualText(
                                urdu = "ڈبل ٹیپ",
                                english = "Double Taps",
                                urduSize = 13.sp,
                                englishSize = 10.5.sp,
                                horizontalAlignment = Alignment.CenterHorizontally
                            )
                        }
                    }
                    CardSection(modifier = Modifier.weight(1f)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$tripleCount",
                                color = IsharaColors.Amber,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                            BilingualText(
                                urdu = "ٹرپل ٹیپ",
                                english = "Triple Taps",
                                urduSize = 13.sp,
                                englishSize = 10.5.sp,
                                horizontalAlignment = Alignment.CenterHorizontally
                            )
                        }
                    }
                }

                // Live filter pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isInPocket) IsharaColors.RoseSoft else IsharaColors.SurfaceElevated
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isInPocket) Icons.Rounded.PhoneAndroid else Icons.Rounded.PanTool,
                                contentDescription = null,
                                tint = if (isInPocket) IsharaColors.Rose else IsharaColors.Success,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isInPocket) "جیب میں (معطل)" else "ہاتھ میں (فعال)",
                                color = if (isInPocket) IsharaColors.Rose else IsharaColors.Success,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isFlatFaceUp) IsharaColors.AmberSoft else IsharaColors.SurfaceElevated
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TableRestaurant,
                                contentDescription = null,
                                tint = if (isFlatFaceUp) IsharaColors.Amber else IsharaColors.TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isFlatFaceUp) "میز پر سیدھا (معطل)" else "ٹیسٹ تیار",
                                color = if (isFlatFaceUp) IsharaColors.Amber else IsharaColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

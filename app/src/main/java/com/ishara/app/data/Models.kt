package com.ishara.app.data

enum class GestureAction(
    val urdu: String,
    val english: String,
    val requiresAccessibility: Boolean = false,
    val requiresAppPicker: Boolean = false
) {
    TORCH("ٹارچ آن / آف", "Torch On / Off"),
    SCREENSHOT("اسکرین شاٹ", "Screenshot", requiresAccessibility = true),
    LOCK_SCREEN("اسکرین لاک", "Lock Screen", requiresAccessibility = true),
    OPEN_CAMERA("کیمرہ کھولیں", "Open Camera"),
    OPEN_WHATSAPP("واٹس ایپ کھولیں", "Open WhatsApp"),
    OPEN_APP("منتخب ایپ کھولیں", "Open Any Chosen App", requiresAppPicker = true),
    PLAY_PAUSE("میوزک چلائیں / روکیں", "Play / Pause Music"),
    NEXT_SONG("اگلا گانا", "Next Song"),
    PREVIOUS_SONG("پچھلا گانا", "Previous Song"),
    RINGER_TOGGLE("خاموش / وائبریٹ / رِنگ", "Silent / Vibrate / Ring Toggle"),
    FLASHLIGHT_BLINK("فلیش لائٹ بلنک", "Flashlight Blink"),
    OPEN_ISHARA("اشارہ ایپ کھولیں", "Open Ishara App"),
    NONE("کچھ نہ کریں", "Do Nothing");

    companion object {
        fun fromName(name: String?): GestureAction =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class SensitivityLevel(val index: Int, val urdu: String, val english: String) {
    LOW(0, "کم", "Low"),
    MEDIUM(1, "درمیانہ", "Medium"),
    HIGH(2, "تیز", "High");

    companion object {
        fun fromIndex(index: Int): SensitivityLevel =
            entries.firstOrNull { it.index == index } ?: MEDIUM
    }
}

enum class FlipMode(val urdu: String, val english: String) {
    SILENT("خاموش", "Silent"),
    VIBRATE("وائبریٹ", "Vibrate");

    companion object {
        fun fromName(name: String?): FlipMode =
            entries.firstOrNull { it.name == name } ?: VIBRATE
    }
}

enum class ChargeSound(val urdu: String, val english: String) {
    BEEP("بیپ", "Beep"),
    BELL("گھنٹی", "Bell"),
    VOICE("آواز (Charging complete)", "Voice: Charging complete");

    companion object {
        fun fromName(name: String?): ChargeSound =
            entries.firstOrNull { it.name == name } ?: BELL
    }
}

enum class SideEdge(val urdu: String, val english: String) {
    LEFT("بائیں جانب", "Left Edge"),
    RIGHT("دائیں جانب", "Right Edge");

    companion object {
        fun fromName(name: String?): SideEdge =
            entries.firstOrNull { it.name == name } ?: RIGHT
    }
}

data class InstalledApp(
    val packageName: String,
    val label: String
)

data class TapEvent(
    val tapCount: Int,
    val timestampMs: Long,
    val peakG: Float
)

data class IsharaSettings(
    val masterEnabled: Boolean = false,

    // Feature 1: Back Tap
    val backTapEnabled: Boolean = true,
    val backTapSensitivity: SensitivityLevel = SensitivityLevel.MEDIUM,
    val backDoubleTapAction: GestureAction = GestureAction.TORCH,
    val backDoubleTapApp: String = "",
    val backTripleTapAction: GestureAction = GestureAction.SCREENSHOT,
    val backTripleTapApp: String = "",

    // Feature 2: Volume Button Gestures (screen off)
    val volumeGesturesEnabled: Boolean = false,
    val volUpDoubleAction: GestureAction = GestureAction.TORCH,
    val volUpDoubleApp: String = "",
    val volDownDoubleAction: GestureAction = GestureAction.PLAY_PAUSE,
    val volDownDoubleApp: String = "",
    val volUpLongAction: GestureAction = GestureAction.NEXT_SONG,
    val volUpLongApp: String = "",
    val volDownLongAction: GestureAction = GestureAction.PREVIOUS_SONG,
    val volDownLongApp: String = "",

    // Feature 3: Flip to Shhh
    val flipToShhhEnabled: Boolean = false,
    val flipMode: FlipMode = FlipMode.VIBRATE,

    // Feature 4: Full Charge Alert
    val chargeAlertEnabled: Boolean = false,
    val chargeTargetLevel: Int = 100,
    val chargeSound: ChargeSound = ChargeSound.BELL,

    // Feature 5: Side Deck
    val sideDeckEnabled: Boolean = false,
    val sideDeckEdge: SideEdge = SideEdge.RIGHT,
    val sideDeckWidthDp: Int = 18,
    val sideDeckSensitivity: SensitivityLevel = SensitivityLevel.MEDIUM,
    val sideDeckApps: List<String> = emptyList()
)

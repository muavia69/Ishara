package com.ishara.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ishara_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val MASTER_ENABLED = booleanPreferencesKey("master_enabled")

        val BACK_TAP_ENABLED = booleanPreferencesKey("back_tap_enabled")
        val BACK_TAP_SENSITIVITY = intPreferencesKey("back_tap_sensitivity")
        val BACK_DOUBLE_ACTION = stringPreferencesKey("back_double_action")
        val BACK_DOUBLE_APP = stringPreferencesKey("back_double_app")
        val BACK_TRIPLE_ACTION = stringPreferencesKey("back_triple_action")
        val BACK_TRIPLE_APP = stringPreferencesKey("back_triple_app")

        val VOLUME_ENABLED = booleanPreferencesKey("volume_gestures_enabled")
        val VOL_UP_DOUBLE_ACTION = stringPreferencesKey("vol_up_double_action")
        val VOL_UP_DOUBLE_APP = stringPreferencesKey("vol_up_double_app")
        val VOL_DOWN_DOUBLE_ACTION = stringPreferencesKey("vol_down_double_action")
        val VOL_DOWN_DOUBLE_APP = stringPreferencesKey("vol_down_double_app")
        val VOL_UP_LONG_ACTION = stringPreferencesKey("vol_up_long_action")
        val VOL_UP_LONG_APP = stringPreferencesKey("vol_up_long_app")
        val VOL_DOWN_LONG_ACTION = stringPreferencesKey("vol_down_long_action")
        val VOL_DOWN_LONG_APP = stringPreferencesKey("vol_down_long_app")

        val FLIP_ENABLED = booleanPreferencesKey("flip_enabled")
        val FLIP_MODE = stringPreferencesKey("flip_mode")

        val CHARGE_ENABLED = booleanPreferencesKey("charge_enabled")
        val CHARGE_TARGET_LEVEL = intPreferencesKey("charge_target_level")
        val CHARGE_SOUND = stringPreferencesKey("charge_sound")

        val SIDE_DECK_ENABLED = booleanPreferencesKey("side_deck_enabled")
        val SIDE_DECK_EDGE = stringPreferencesKey("side_deck_edge")
        val SIDE_DECK_WIDTH_DP = intPreferencesKey("side_deck_width_dp")
        val SIDE_DECK_SENSITIVITY = intPreferencesKey("side_deck_sensitivity")
        val SIDE_DECK_APPS = stringPreferencesKey("side_deck_apps")
    }

    val settingsFlow: Flow<IsharaSettings> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { p -> mapPreferences(p) }

    suspend fun getSettings(): IsharaSettings = settingsFlow.first()

    private fun mapPreferences(p: Preferences): IsharaSettings {
        val appsRaw = p[Keys.SIDE_DECK_APPS].orEmpty()
        val appsList = if (appsRaw.isBlank()) {
            emptyList()
        } else {
            appsRaw.split(APP_SEPARATOR).filter { it.isNotBlank() }.take(MAX_SIDE_DECK_APPS)
        }

        return IsharaSettings(
            masterEnabled = p[Keys.MASTER_ENABLED] ?: false,
            backTapEnabled = p[Keys.BACK_TAP_ENABLED] ?: true,
            backTapSensitivity = SensitivityLevel.fromIndex(p[Keys.BACK_TAP_SENSITIVITY] ?: 1),
            backDoubleTapAction = p[Keys.BACK_DOUBLE_ACTION]?.let { GestureAction.fromName(it) }
                ?: GestureAction.TORCH,
            backDoubleTapApp = p[Keys.BACK_DOUBLE_APP].orEmpty(),
            backTripleTapAction = p[Keys.BACK_TRIPLE_ACTION]?.let { GestureAction.fromName(it) }
                ?: GestureAction.SCREENSHOT,
            backTripleTapApp = p[Keys.BACK_TRIPLE_APP].orEmpty(),

            volumeGesturesEnabled = p[Keys.VOLUME_ENABLED] ?: false,
            volUpDoubleAction = p[Keys.VOL_UP_DOUBLE_ACTION]?.let { GestureAction.fromName(it) }
                ?: GestureAction.TORCH,
            volUpDoubleApp = p[Keys.VOL_UP_DOUBLE_APP].orEmpty(),
            volDownDoubleAction = p[Keys.VOL_DOWN_DOUBLE_ACTION]?.let { GestureAction.fromName(it) }
                ?: GestureAction.PLAY_PAUSE,
            volDownDoubleApp = p[Keys.VOL_DOWN_DOUBLE_APP].orEmpty(),
            volUpLongAction = p[Keys.VOL_UP_LONG_ACTION]?.let { GestureAction.fromName(it) }
                ?: GestureAction.NEXT_SONG,
            volUpLongApp = p[Keys.VOL_UP_LONG_APP].orEmpty(),
            volDownLongAction = p[Keys.VOL_DOWN_LONG_ACTION]?.let { GestureAction.fromName(it) }
                ?: GestureAction.PREVIOUS_SONG,
            volDownLongApp = p[Keys.VOL_DOWN_LONG_APP].orEmpty(),

            flipToShhhEnabled = p[Keys.FLIP_ENABLED] ?: false,
            flipMode = FlipMode.fromName(p[Keys.FLIP_MODE]),

            chargeAlertEnabled = p[Keys.CHARGE_ENABLED] ?: false,
            chargeTargetLevel = (p[Keys.CHARGE_TARGET_LEVEL] ?: 100).coerceIn(80, 100),
            chargeSound = ChargeSound.fromName(p[Keys.CHARGE_SOUND]),

            sideDeckEnabled = p[Keys.SIDE_DECK_ENABLED] ?: false,
            sideDeckEdge = SideEdge.fromName(p[Keys.SIDE_DECK_EDGE]),
            sideDeckWidthDp = (p[Keys.SIDE_DECK_WIDTH_DP] ?: 18).coerceIn(8, 36),
            sideDeckSensitivity = SensitivityLevel.fromIndex(p[Keys.SIDE_DECK_SENSITIVITY] ?: 1),
            sideDeckApps = appsList
        )
    }

    suspend fun setMasterEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MASTER_ENABLED] = enabled }
    }

    suspend fun setBackTapEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BACK_TAP_ENABLED] = enabled }
    }

    suspend fun setBackTapSensitivity(level: SensitivityLevel) {
        context.dataStore.edit { it[Keys.BACK_TAP_SENSITIVITY] = level.index }
    }

    suspend fun setBackDoubleTap(action: GestureAction, appPackage: String = "") {
        context.dataStore.edit {
            it[Keys.BACK_DOUBLE_ACTION] = action.name
            if (action == GestureAction.OPEN_APP) it[Keys.BACK_DOUBLE_APP] = appPackage
        }
    }

    suspend fun setBackTripleTap(action: GestureAction, appPackage: String = "") {
        context.dataStore.edit {
            it[Keys.BACK_TRIPLE_ACTION] = action.name
            if (action == GestureAction.OPEN_APP) it[Keys.BACK_TRIPLE_APP] = appPackage
        }
    }

    suspend fun setVolumeGesturesEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOLUME_ENABLED] = enabled }
    }

    suspend fun setVolUpDouble(action: GestureAction, appPackage: String = "") {
        context.dataStore.edit {
            it[Keys.VOL_UP_DOUBLE_ACTION] = action.name
            if (action == GestureAction.OPEN_APP) it[Keys.VOL_UP_DOUBLE_APP] = appPackage
        }
    }

    suspend fun setVolDownDouble(action: GestureAction, appPackage: String = "") {
        context.dataStore.edit {
            it[Keys.VOL_DOWN_DOUBLE_ACTION] = action.name
            if (action == GestureAction.OPEN_APP) it[Keys.VOL_DOWN_DOUBLE_APP] = appPackage
        }
    }

    suspend fun setVolUpLong(action: GestureAction, appPackage: String = "") {
        context.dataStore.edit {
            it[Keys.VOL_UP_LONG_ACTION] = action.name
            if (action == GestureAction.OPEN_APP) it[Keys.VOL_UP_LONG_APP] = appPackage
        }
    }

    suspend fun setVolDownLong(action: GestureAction, appPackage: String = "") {
        context.dataStore.edit {
            it[Keys.VOL_DOWN_LONG_ACTION] = action.name
            if (action == GestureAction.OPEN_APP) it[Keys.VOL_DOWN_LONG_APP] = appPackage
        }
    }

    suspend fun setFlipToShhhEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FLIP_ENABLED] = enabled }
    }

    suspend fun setFlipMode(mode: FlipMode) {
        context.dataStore.edit { it[Keys.FLIP_MODE] = mode.name }
    }

    suspend fun setChargeAlertEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CHARGE_ENABLED] = enabled }
    }

    suspend fun setChargeTargetLevel(level: Int) {
        context.dataStore.edit { it[Keys.CHARGE_TARGET_LEVEL] = level.coerceIn(80, 100) }
    }

    suspend fun setChargeSound(sound: ChargeSound) {
        context.dataStore.edit { it[Keys.CHARGE_SOUND] = sound.name }
    }

    suspend fun setSideDeckEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SIDE_DECK_ENABLED] = enabled }
    }

    suspend fun setSideDeckEdge(edge: SideEdge) {
        context.dataStore.edit { it[Keys.SIDE_DECK_EDGE] = edge.name }
    }

    suspend fun setSideDeckWidthDp(widthDp: Int) {
        context.dataStore.edit { it[Keys.SIDE_DECK_WIDTH_DP] = widthDp.coerceIn(8, 36) }
    }

    suspend fun setSideDeckSensitivity(level: SensitivityLevel) {
        context.dataStore.edit { it[Keys.SIDE_DECK_SENSITIVITY] = level.index }
    }

    suspend fun setSideDeckApps(packages: List<String>) {
        context.dataStore.edit {
            it[Keys.SIDE_DECK_APPS] = packages.distinct().take(MAX_SIDE_DECK_APPS).joinToString(APP_SEPARATOR)
        }
    }

    companion object {
        const val MAX_SIDE_DECK_APPS = 8
        private const val APP_SEPARATOR = ","
    }
}

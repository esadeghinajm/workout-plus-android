package com.workoutplus.app.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

enum class BiologicalSex(val value: String) {
    MALE("Male"), FEMALE("Female"), UNSPECIFIED("Prefer not to say");

    companion object {
        fun from(v: String?): BiologicalSex = entries.firstOrNull { it.value == v } ?: UNSPECIFIED
    }
}

data class SettingsState(
    val restTimerEnabled: Boolean = true,
    val restAlertsEnabled: Boolean = false,
    val heightCm: Double = 0.0,
    val birthDate: Long? = null,
    val biologicalSex: BiologicalSex = BiologicalSex.UNSPECIFIED,
)

@Singleton
class AppSettings @Inject constructor(@ApplicationContext context: Context) {

    private val prefs = context.getSharedPreferences("workoutplus_settings", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    val current: SettingsState get() = _state.value

    private fun load(): SettingsState {
        val birth = if (prefs.contains("profileBirthDate")) prefs.getLong("profileBirthDate", 0L) else null
        return SettingsState(
            restTimerEnabled = prefs.getBoolean("restTimerEnabled", true),
            restAlertsEnabled = prefs.getBoolean("restAlertsEnabled", false),
            heightCm = prefs.getFloat("profileHeightCm", 0f).toDouble(),
            birthDate = birth,
            biologicalSex = BiologicalSex.from(prefs.getString("profileSex", null)),
        )
    }

    fun setRestTimerEnabled(v: Boolean) {
        prefs.edit().putBoolean("restTimerEnabled", v).apply()
        _state.value = _state.value.copy(restTimerEnabled = v)
    }

    fun setRestAlertsEnabled(v: Boolean) {
        prefs.edit().putBoolean("restAlertsEnabled", v).apply()
        _state.value = _state.value.copy(restAlertsEnabled = v)
    }

    fun setHeightCm(v: Double) {
        prefs.edit().putFloat("profileHeightCm", v.toFloat()).apply()
        _state.value = _state.value.copy(heightCm = v)
    }

    fun setBirthDate(v: Long?) {
        if (v == null) prefs.edit().remove("profileBirthDate").apply()
        else prefs.edit().putLong("profileBirthDate", v).apply()
        _state.value = _state.value.copy(birthDate = v)
    }

    fun setBiologicalSex(v: BiologicalSex) {
        prefs.edit().putString("profileSex", v.value).apply()
        _state.value = _state.value.copy(biologicalSex = v)
    }

    /** Whole years between the birth date and today. */
    val age: Int?
        get() {
            val birth = _state.value.birthDate ?: return null
            val now = System.currentTimeMillis()
            if (birth >= now) return null
            val cal = Calendar.getInstance()
            val nowCal = Calendar.getInstance()
            cal.timeInMillis = birth
            var years = nowCal.get(Calendar.YEAR) - cal.get(Calendar.YEAR)
            if (nowCal.get(Calendar.DAY_OF_YEAR) < cal.get(Calendar.DAY_OF_YEAR)) years--
            return if (years in 1..129) years else null
        }
}

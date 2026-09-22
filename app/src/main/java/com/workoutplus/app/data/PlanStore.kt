package com.workoutplus.app.data

import android.content.Context
import android.util.Log
import com.workoutplus.app.data.seed.SeedData
import com.workoutplus.app.data.service.PlanValidator
import com.workoutplus.app.domain.model.Plan
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlanStore @Inject constructor(@ApplicationContext context: Context) {

    private val file = File(context.filesDir, "plans.json")
    private val prefs = context.getSharedPreferences("workoutplus", Context.MODE_PRIVATE)

    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        prettyPrint = true
        allowSpecialFloatingPointValues = true
    }

    private val _plans = MutableStateFlow(loadPlans())
    val plans: StateFlow<List<Plan>> = _plans.asStateFlow()

    private val _activePlanID = MutableStateFlow(resolveActiveID(_plans.value))
    val activePlanID: StateFlow<String> = _activePlanID.asStateFlow()

    var lastSaveError: String? = null
        private set

    private fun loadPlans(): List<Plan> {
        return try {
            if (file.exists()) {
                val decoded = json.decodeFromString<List<Plan>>(file.readText())
                if (decoded.isNotEmpty()) decoded else listOf(SeedData.plan)
            } else {
                listOf(SeedData.plan)
            }
        } catch (e: Exception) {
            Log.e("PlanStore", "Reading plans.json failed: ${e.message}")
            listOf(SeedData.plan)
        }
    }

    private fun resolveActiveID(plans: List<Plan>): String {
        val saved = prefs.getString("activePlanID", null)
        return if (saved != null && plans.any { it.id == saved }) saved else plans.firstOrNull()?.id ?: SeedData.plan.id
    }

    val activePlan: Plan
        get() = _plans.value.firstOrNull { it.id == _activePlanID.value }
            ?: _plans.value.firstOrNull() ?: SeedData.plan

    fun setActivePlanID(id: String) {
        prefs.edit().putString("activePlanID", id).apply()
        _activePlanID.value = id
    }

    fun save() {
        try {
            file.writeText(json.encodeToString(_plans.value))
            lastSaveError = null
        } catch (e: Exception) {
            Log.e("PlanStore", "Writing plans.json failed: ${e.message}")
            lastSaveError = e.message
        }
    }

    fun wouldReplacePlan(id: String): Plan? = _plans.value.firstOrNull { it.id == id }

    /** Decodes, validates and stores a plan. Returns the stored plan. */
    fun importPlan(jsonText: String, makeActive: Boolean = true): Plan {
        val decoded = json.decodeFromString<Plan>(jsonText)
        val plan = PlanValidator.validated(decoded).disambiguated()
        val current = _plans.value.toMutableList()
        val idx = current.indexOfFirst { it.id == plan.id }
        if (idx >= 0) current[idx] = plan else current.add(plan)
        _plans.value = current
        if (makeActive) setActivePlanID(plan.id)
        save()
        return plan
    }

    /** Same as [importPlan] but from an already-decoded [Plan]. */
    fun importPlan(plan: Plan, makeActive: Boolean = true): Plan {
        val clean = PlanValidator.validated(plan).disambiguated()
        val current = _plans.value.toMutableList()
        val idx = current.indexOfFirst { it.id == clean.id }
        if (idx >= 0) current[idx] = clean else current.add(clean)
        _plans.value = current
        if (makeActive) setActivePlanID(clean.id)
        save()
        return clean
    }

    fun delete(plan: Plan) {
        val current = _plans.value.toMutableList()
        current.removeAll { it.id == plan.id }
        _plans.value = if (current.isEmpty()) listOf(SeedData.plan) else current
        if (_plans.value.none { it.id == _activePlanID.value }) {
            setActivePlanID(_plans.value.first().id)
        }
        save()
    }

    /** Creates an editable plan with the given number of empty days. */
    fun createPlan(name: String, days: Int = 3): Plan {
        val id = "plan-" + java.util.UUID.randomUUID()
        val labels = listOf("A", "B", "C", "D", "E", "F")
        val workouts = labels.take(days.coerceIn(1, 6)).map { label ->
            com.workoutplus.app.domain.model.Workout(
                id = label,
                name = "Workout $label",
                focus = "",
                exercises = emptyList()
            )
        }
        val plan = Plan(
            id = id,
            name = name.ifBlank { "My Plan" },
            summary = "",
            daysPerWeek = workouts.size,
            rotation = workouts.map { it.id },
            workouts = workouts
        )
        _plans.value = _plans.value + plan
        setActivePlanID(plan.id)
        save()
        return plan
    }

    /** Replaces a plan (by id) with an edited copy and persists it. */
    fun updatePlan(plan: Plan) {
        val current = _plans.value.toMutableList()
        val idx = current.indexOfFirst { it.id == plan.id }
        val clean = plan.copy(
            daysPerWeek = plan.workouts.size,
            rotation = plan.workouts.map { it.id }
        )
        if (idx >= 0) current[idx] = clean else current.add(clean)
        _plans.value = current
        save()
    }

    fun planById(id: String): Plan? = _plans.value.firstOrNull { it.id == id }

    fun planContaining(workoutID: String): Plan? =
        _plans.value.firstOrNull { p -> p.workouts.any { it.id == workoutID } }

    val allImageURLs: List<String>
        get() = _plans.value
            .flatMap { it.workouts }
            .flatMap { it.exercises }
            .flatMap { it.imageURLs }
}

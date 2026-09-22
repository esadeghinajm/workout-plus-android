package com.workoutplus.app.data.service

import com.workoutplus.app.data.local.entity.BodyStat
import com.workoutplus.app.data.local.entity.WorkoutSessionWithSets
import com.workoutplus.app.util.Fmt
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object ExportService {

    private fun isoDate(millis: Long): String {
        val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        df.timeZone = TimeZone.getDefault()
        return df.format(Date(millis))
    }

    private fun field(s: String): String = "\"" + s.replace("\"", "\"\"") + "\""

    fun setsCSV(sessions: List<WorkoutSessionWithSets>): String {
        val lines = mutableListOf(
            "date,plan_id,workout_id,workout_name,duration_min,exercise_order,exercise,category,set_number,is_warmup,weight_kg,reps,seconds,is_timed,rir,target_low,target_high,substituted_for,note"
        )
        for (session in sessions.sortedBy { it.session.date }) {
            val dateStr = isoDate(session.session.date)
            val duration = session.session.endDate?.let {
                (((it - session.session.date) / 60000.0).toInt()).toString()
            } ?: ""
            val ordered = session.sets.sortedWith(
                compareBy({ it.orderIndex }, { it.exerciseName }, { it.setNumber })
            )
            for (e in ordered) {
                val row = listOf(
                    dateStr,
                    field(session.session.planID),
                    field(session.session.workoutID),
                    field(session.session.workoutName),
                    duration,
                    e.orderIndex.toString(),
                    field(e.exerciseName),
                    field(e.category),
                    e.setNumber.toString(),
                    if (e.isWarmup) "true" else "false",
                    Fmt.two(e.weightKg),
                    e.reps.toString(),
                    e.seconds.toString(),
                    if (e.isTimed) "true" else "false",
                    e.rir?.toString() ?: "",
                    e.targetLow.toString(),
                    e.targetHigh.toString(),
                    field(e.substitutedFor ?: ""),
                    field(e.note)
                ).joinToString(",")
                lines.add(row)
            }
        }
        return lines.joinToString("\n")
    }

    fun bodyCSV(stats: List<BodyStat>): String {
        val lines = mutableListOf("date,weight_kg,waist_cm,has_photo,note")
        for (s in stats.sortedBy { it.date }) {
            val weightStr = s.weightKg?.let { Fmt.two(it) } ?: ""
            val waistStr = s.waistCm?.let { Fmt.two(it) } ?: ""
            val row = listOf(
                isoDate(s.date),
                weightStr,
                waistStr,
                if (s.photoFilename == null) "false" else "true",
                field(s.note)
            ).joinToString(",")
            lines.add(row)
        }
        return lines.joinToString("\n")
    }
}

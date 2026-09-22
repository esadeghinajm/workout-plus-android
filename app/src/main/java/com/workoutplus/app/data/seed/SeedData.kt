package com.workoutplus.app.data.seed

import com.workoutplus.app.domain.model.ExerciseTemplate
import com.workoutplus.app.domain.model.Plan
import com.workoutplus.app.domain.model.Workout

private fun dbImages(folder: String, count: Int = 2): List<String> {
    val base = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises"
    return (0 until count).map { "$base/$folder/$it.jpg" }
}

object SeedData {

    val workoutA = Workout(
        id = "A", name = "Workout A",
        focus = "Full body — chest, back, quads, side delts, arms, core",
        exercises = listOf(
            ExerciseTemplate(
                name = "Leg Press", category = "Legs", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Leg_Press"),
                feel = "Front of the thighs (quads) and glutes.",
                steps = listOf(
                    "Sit with your back and head flat against the pad, feet shoulder-width on the platform.",
                    "Release the safety handles and lower the platform by bending your knees to about 90 degrees.",
                    "Drive back up through your heels and mid-foot until your legs are almost straight — don't slam the knees into a hard lock."
                ),
                tip = "Keep your lower back glued to the pad. If your hips curl up off the seat at the bottom, you're going too deep — stop higher."
            ),
            ExerciseTemplate(
                name = "Lat Pulldown", category = "Back", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Wide-Grip_Lat_Pulldown"),
                feel = "The wing muscles down the sides of your upper back (lats).",
                steps = listOf(
                    "Grip the bar wider than shoulder-width, palms facing forward, thighs locked under the pads.",
                    "Lean back very slightly with your chest up. Pull the bar to your upper chest by driving your elbows down and back.",
                    "Squeeze your back at the bottom, then let the bar rise under control until your arms are straight."
                ),
                tip = "Lead with your elbows, not your hands — think 'elbows into your back pockets.' Don't swing your torso to yank it down."
            ),
            ExerciseTemplate(
                name = "Dumbbell Flat Bench Press", category = "Chest", sets = 3,
                repRangeLow = 10, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Dumbbell_Bench_Press"),
                feel = "Across the chest, with help from the front shoulders and triceps.",
                steps = listOf(
                    "Lie flat, a dumbbell in each hand, arms extended over your chest, shoulder blades pulled back into the bench.",
                    "Lower the dumbbells out and down until they're level with your chest, elbows about 45 degrees from your body.",
                    "Press back up to the start without banging the dumbbells together."
                ),
                tip = "Don't flare your elbows straight out to the sides — that stresses the shoulder. Keep them tucked to roughly 45 degrees."
            ),
            ExerciseTemplate(
                name = "Machine / Cable Lateral Raise", category = "Shoulders", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Cable_Seated_Lateral_Raise"),
                feel = "The outer cap of the shoulder — this is what builds width.",
                steps = listOf(
                    "Set up so the resistance pulls across your body; keep a slight bend in the elbow.",
                    "Raise your arm out to the side up to about shoulder height, leading with the elbow.",
                    "Lower slowly under control — the lowering half builds a lot of the muscle."
                ),
                tip = "Keep your shoulders pulled down, away from your ears. If you feel it mostly in your traps (by your neck), drop the weight."
            ),
            ExerciseTemplate(
                name = "Dumbbell Biceps Curl", category = "Biceps", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Dumbbell_Bicep_Curl"),
                feel = "Front of the upper arm (biceps).",
                steps = listOf(
                    "Stand tall, a dumbbell in each hand, palms facing forward, elbows pinned to your sides.",
                    "Curl the weights up toward your shoulders, squeeze at the top.",
                    "Lower all the way down slowly until your arms are straight."
                ),
                tip = "No swinging and don't let your elbows drift forward. Control the lowering phase — don't just drop the weight."
            ),
            ExerciseTemplate(
                name = "Triceps Rope Pushdown", category = "Triceps", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Triceps_Pushdown_-_Rope_Attachment"),
                feel = "Back of the upper arm (triceps).",
                steps = listOf(
                    "Attach a rope high, grab both ends, elbows tucked at your sides.",
                    "Push down until your arms are straight, spreading the rope apart at the bottom.",
                    "Let it rise back to about chest height under control."
                ),
                tip = "Only your forearms move — keep your elbows locked at your sides. Don't lean your bodyweight over the rope to force it down."
            ),
            ExerciseTemplate(
                name = "Plank", category = "Abs", sets = 3,
                repRangeLow = 30, repRangeHigh = 45, isTimed = true,
                imageURLs = dbImages("Plank"),
                feel = "Your whole midsection bracing — deep abs.",
                steps = listOf(
                    "Forearms under your shoulders, legs extended behind you on your toes.",
                    "Make a straight line from head to heels; squeeze your glutes and brace your abs like you're about to be poked in the stomach.",
                    "Hold and breathe steadily."
                ),
                tip = "Don't let your hips sag down or pike up. If your lower back aches, your hips have dropped — reset the line."
            )
        )
    )

    val workoutB = Workout(
        id = "B", name = "Workout B",
        focus = "Full body — hamstrings, back, shoulders, rear delts, arms, core",
        exercises = listOf(
            ExerciseTemplate(
                name = "Seated Leg Curl", category = "Legs", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Seated_Leg_Curl"),
                feel = "Back of the thighs (hamstrings).",
                steps = listOf(
                    "Sit with your back against the pad, the lower pad resting just above your heels, thigh pad locked snug.",
                    "Curl your heels down and under toward the seat by bending your knees; squeeze at the bottom.",
                    "Return slowly without letting the stack slam."
                ),
                tip = "Keep your thighs and hips planted — don't let them lift. This is your RDL replacement; a 45-degree back extension is a good alternative."
            ),
            ExerciseTemplate(
                name = "Seated Cable Row", category = "Back", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Seated_Cable_Rows"),
                feel = "Between and around your shoulder blades (mid-back).",
                steps = listOf(
                    "Sit tall with feet on the platform, knees slightly bent, holding the handle, back straight.",
                    "Pull the handle to your stomach by driving your elbows back and squeezing your shoulder blades together.",
                    "Return under control without rounding your back forward."
                ),
                tip = "Lead with the elbows and keep your torso still — don't rock back and forth to move the weight."
            ),
            ExerciseTemplate(
                name = "Dumbbell Shoulder Press", category = "Shoulders", sets = 3,
                repRangeLow = 10, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Dumbbell_Shoulder_Press"),
                feel = "The tops of your shoulders (front and side delts).",
                steps = listOf(
                    "Sit upright, dumbbells at shoulder height, palms facing forward.",
                    "Press up and slightly in until your arms are nearly straight overhead.",
                    "Lower under control back down to ear level."
                ),
                tip = "Don't arch your lower back to heave the weight up — keep your ribs down and core braced."
            ),
            ExerciseTemplate(
                name = "Dumbbell Lateral Raise", category = "Shoulders", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Side_Lateral_Raise"),
                feel = "The outer shoulder (side delts) — width again.",
                steps = listOf(
                    "Stand with a dumbbell in each hand at your sides, slight bend in the elbows.",
                    "Raise your arms out to the sides up to shoulder height, leading with the elbows.",
                    "Lower slowly."
                ),
                tip = "Light weight, strict form. If you're heaving the dumbbells up or shrugging, go lighter."
            ),
            ExerciseTemplate(
                name = "Reverse Pec Deck (Rear Delts)", category = "Shoulders", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Reverse_Machine_Flyes"),
                feel = "The back of your shoulders — the great posture fixer.",
                steps = listOf(
                    "Sit facing the machine, chest against the pad, grab the handles with arms straight out in front.",
                    "Keeping a slight elbow bend, pull the handles back in a wide arc until your arms are level with your body.",
                    "Squeeze, then return slowly."
                ),
                tip = "Lead with your elbows and keep your chest on the pad. Don't arch your back or use momentum."
            ),
            ExerciseTemplate(
                name = "Hammer Curl", category = "Biceps", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Hammer_Curls"),
                feel = "Front of the upper arm plus the top of the forearm.",
                steps = listOf(
                    "Stand with a dumbbell in each hand, palms facing your body (thumbs up).",
                    "Keeping elbows at your sides, curl the weights up holding that neutral 'hammer' grip.",
                    "Lower slowly."
                ),
                tip = "Same rules as a normal curl — no swinging, elbows stay pinned to your sides."
            ),
            ExerciseTemplate(
                name = "Overhead Dumbbell Triceps Extension", category = "Triceps", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Seated_Triceps_Press"),
                feel = "Back of the upper arm, especially the inner-rear part.",
                steps = listOf(
                    "Sit or stand, holding one dumbbell with both hands directly overhead, arms extended.",
                    "Keeping your elbows pointing forward and close to your head, lower the weight behind your head.",
                    "Extend back up to straight."
                ),
                tip = "Keep your upper arms still and elbows from flaring wide — only the forearms move. Start light; this position can strain the elbow if rushed."
            ),
            ExerciseTemplate(
                name = "Hanging Knee / Leg Raise", category = "Abs", sets = 3,
                repRangeLow = 10, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Hanging_Leg_Raise"),
                feel = "Lower belly (lower abs).",
                steps = listOf(
                    "Hang from a bar with straight arms.",
                    "Without swinging, raise your knees toward your chest by curling your pelvis up.",
                    "Lower slowly with control."
                ),
                tip = "Move slowly — if you're swinging, your hip flexors take over from your abs. Knees bent is easier; straight legs is harder."
            )
        )
    )

    val workoutC = Workout(
        id = "C", name = "Workout C",
        focus = "Full body — quads, upper chest, back, rear delts, forearms, core",
        exercises = listOf(
            ExerciseTemplate(
                name = "Hack Squat", category = "Legs", sets = 3,
                repRangeLow = 10, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Hack_Squat"),
                feel = "Front of the thighs (quads) and glutes.",
                steps = listOf(
                    "Shoulders under the pads, back flat against the backrest, feet shoulder-width on the platform.",
                    "Release the safeties and lower by bending your knees until your thighs are about parallel.",
                    "Drive back up through your heels."
                ),
                tip = "Keep your whole back flat against the pad and your knees tracking over your toes — don't let them cave inward."
            ),
            ExerciseTemplate(
                name = "Incline Chest Press (Machine)", category = "Chest", sets = 3,
                repRangeLow = 10, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Leverage_Incline_Chest_Press"),
                feel = "The upper part of your chest.",
                steps = listOf(
                    "Set the seat so the handles line up with your upper chest; back flat against the pad.",
                    "Press the handles forward and slightly up until your arms are nearly straight.",
                    "Return under control."
                ),
                tip = "Don't let your shoulders shrug up toward your ears as you press — keep them down and back."
            ),
            ExerciseTemplate(
                name = "Chest-Supported Row", category = "Back", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Lying_T-Bar_Row"),
                feel = "Between the shoulder blades — with zero lower-back strain.",
                steps = listOf(
                    "Lie chest-down on the angled pad and grab the handles.",
                    "Row them up and back by driving your elbows behind you, squeezing your shoulder blades.",
                    "Lower under control, letting the shoulder blades stretch forward at the bottom."
                ),
                tip = "Use a full range each rep — big stretch at the bottom, hard squeeze at the top."
            ),
            ExerciseTemplate(
                name = "Cable Face Pull", category = "Shoulders", sets = 3,
                repRangeLow = 15, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Face_Pull"),
                feel = "Back of the shoulders and upper back — the desk-posture antidote.",
                steps = listOf(
                    "Set a rope at about face height; grab both ends with thumbs pointing back toward you.",
                    "Pull the rope toward your face, hands splitting apart toward your ears, elbows high.",
                    "Squeeze, then return slowly."
                ),
                tip = "Aim the rope at your forehead and lead with your elbows up and out. Keep it light — this is a posture/health move, not an ego lift."
            ),
            ExerciseTemplate(
                name = "Reverse Curl", category = "Forearms", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Standing_Dumbbell_Reverse_Curl"),
                feel = "The top side of your forearm, plus the biceps.",
                steps = listOf(
                    "Hold a barbell or dumbbells with an overhand grip (palms down), arms straight.",
                    "Keeping elbows at your sides, curl the weight up.",
                    "Lower slowly."
                ),
                tip = "Use noticeably lighter weight than a normal curl — the overhand grip is much harder. Keep your wrists firm and straight."
            ),
            ExerciseTemplate(
                name = "Triceps Dip Machine", category = "Triceps", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Dip_Machine"),
                feel = "Back of the upper arms (triceps).",
                steps = listOf(
                    "Sit with your back against the pad and grab the handles.",
                    "Press down until your arms are straight.",
                    "Return under control to about a 90-degree elbow bend."
                ),
                tip = "Keep your torso upright and elbows pointing back, not flaring out, to keep the work on your triceps."
            ),
            ExerciseTemplate(
                name = "Cable Crunch", category = "Abs", sets = 3,
                repRangeLow = 12, repRangeHigh = 15, isTimed = false,
                imageURLs = dbImages("Cable_Crunch"),
                feel = "The front of your stomach (the six-pack muscle) contracting.",
                steps = listOf(
                    "Kneel facing a high cable, holding a rope by your head.",
                    "Crunch down by curling your spine, bringing your elbows toward your thighs — use your abs, not your arms.",
                    "Return slowly."
                ),
                tip = "Keep your hips still; the movement happens at your spine, not your hip joint. Add weight over time as it gets easy."
            )
        )
    )

    val plan: Plan = Plan(
        id = "full-body-3day",
        name = "Your 3-Day Full-Body Plan",
        summary = "Built for staying healthy at a desk job, with a focus on broader shoulders, bigger arms, better posture, and a leaner middle. Three workouts, run in order each week: A → B → C.",
        daysPerWeek = 3,
        rotation = listOf("A", "B", "C"),
        workouts = listOf(workoutA, workoutB, workoutC)
    )

}

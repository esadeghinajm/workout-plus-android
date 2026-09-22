package com.workoutplus.app.data.seed

import com.workoutplus.app.data.local.entity.LibraryExercise

/**
 * The built-in exercise library: 57 movements across the eight groups,
 * bilingual. Images are bundled in assets/exercises/<folder>. Movements with no
 * close match in the source library get an empty image list and are listed for
 * the user to supply a photo.
 */
object ExerciseCatalog {

    private fun img(folder: String, count: Int = 2): String {
        val base = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises"
        return (0 until count).joinToString(",") { "$base/$folder/$it.jpg" }
    }

    private fun ex(
        id: String,
        category: String,
        en: String,
        fa: String,
        noteEn: String? = null,
        noteFa: String? = null,
        folder: String? = null,
        isTimed: Boolean = false,
        sets: Int = 3,
        repLow: Int = 10,
        repHigh: Int = 15,
        rest: Int = 90,
    ) = LibraryExercise(
        id = id,
        category = category,
        nameEn = en,
        nameFa = fa,
        noteEn = noteEn,
        noteFa = noteFa,
        imageURLs = folder?.let { img(it) } ?: "",
        isTimed = isTimed,
        sets = sets,
        repLow = repLow,
        repHigh = repHigh,
        restSeconds = rest,
        isCustom = false,
        seeded = true,
    )

    fun seed(): List<LibraryExercise> = listOf(
        // ── Shoulders ───────────────────────────────────────────────────────
        ex(
            "sh_seated_barbell_press", "Shoulders",
            "Seated Barbell Shoulder Press", "پرس سرشانه هالتر از جلو نشسته",
            "Set the bench backrest to about 80°.",
            "زاویهی صندلی حدود ۸۰ درجه.",
            "Barbell_Shoulder_Press", sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "sh_smith_press", "Shoulders",
            "Smith Machine Shoulder Press", "پرس سرشانه اسمیت",
            "Set the bench backrest to about 80°.",
            "زاویهی صندلی حدود ۸۰ درجه.",
            null, sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "sh_seated_dumbbell_press", "Shoulders",
            "Seated Dumbbell Shoulder Press", "پرس سرشانه دمبل نشسته",
            "Set the bench backrest to about 80°.",
            "زاویهی صندلی حدود ۸۰ درجه.",
            "Dumbbell_Shoulder_Press", sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "sh_cable_lateral_raise", "Shoulders",
            "Cable Lateral Raise", "نشر جانب با سیم‌کش",
            "Front position is best, middle is worst; front/back/middle all work.",
            "فرقی نمی‌کند سیم‌کش از جلو، عقب یا وسط باشد؛ جلو بهتر از همه و وسط بدتر از همه.",
            "Cable_Seated_Lateral_Raise", rest = 60
        ),
        ex(
            "sh_standing_lateral_raise", "Shoulders",
            "Standing Lateral Raise", "نشر جانب ایستاده",
            null, null,
            "Side_Lateral_Raise", rest = 60
        ),
        ex(
            "sh_incline_reverse_fly", "Shoulders",
            "Incline Single-Arm Reverse Fly", "باترفلای معکوس تک‌دست به‌صورت مایل",
            "Keep about an 80–90° angle between the arm and the body.",
            "زاویهی دست با بدن حدود ۸۰ تا ۹۰ درجه.",
            "Reverse_Machine_Flyes", rest = 60
        ),

        // ── Chest ───────────────────────────────────────────────────────────
        ex(
            "ch_barbell_bench", "Chest",
            "Barbell Bench Press", "پرس سینه هالتر",
            "Touch the mid-chest. Elbows 45–70° from the body (more open is better). Feet slightly behind vertical.",
            "محل فرود هالتر وسط سینه؛ زاویهی دست و بدن ۴۵ تا ۷۰ درجه (هرچه بازتر بهتر)؛ پاها کمی عقب‌تر از عمود.",
            "Barbell_Bench_Press_-_Medium_Grip", sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "ch_dumbbell_bench", "Chest",
            "Dumbbell Bench Press", "پرس سینه دمبل",
            "Elbows 45–70° from the body. Press in line with the mid-chest.",
            "زاویهی دست و بدن ۴۵ تا ۷۰ درجه؛ مسیر هم‌راستای وسط سینه.",
            "Dumbbell_Bench_Press", sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "ch_dips", "Chest",
            "Chest Dips", "پارالل",
            "Lean the torso forward to shift the work onto the chest.",
            "بالاتنه را کمی جلو بده تا فشار روی سینه بیفتد.",
            "Dips_-_Chest_Version", sets = 3, repLow = 8, repHigh = 12, rest = 90
        ),
        ex(
            "ch_pushups", "Chest",
            "Push-ups", "شنا با فاصله از زمین",
            "Keep the body in one straight line; lower until the chest is a fist off the floor.",
            "بدن یک خط صاف؛ تا حدود یک مشت از زمین پایین بیا.",
            "Pushups", sets = 3, repLow = 10, repHigh = 20, rest = 60
        ),
        ex(
            "ch_butterfly", "Chest",
            "Butterfly / Pec Deck", "باترفلای",
            "Keep about an 80–90° angle at the elbow.",
            "زاویهی آرنج حدود ۸۰ تا ۹۰ درجه.",
            "Butterfly", rest = 60
        ),
        ex(
            "ch_dumbbell_flyes", "Chest",
            "Dumbbell Flyes", "قفس سینه دمبل خوابیده",
            "Keep about an 80–90° angle at the elbow.",
            "زاویهی دست ۸۰ یا ۹۰ درجه با بدن.",
            "Dumbbell_Flyes", rest = 60
        ),
        ex(
            "ch_machine_press", "Chest",
            "Machine Chest Press", "پرس سینه دستگاه",
            null, null,
            "Machine_Bench_Press", sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "ch_smith_incline", "Chest",
            "Smith Machine Incline Press", "پرس بالا سینه اسمیت",
            "Bench incline 15–30°. Touch the upper chest.",
            "شیب میز ۱۵ تا ۳۰ درصد؛ فرود هالتر روی بالای سینه.",
            null, sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "ch_incline_dumbbell", "Chest",
            "Incline Dumbbell Press", "پرس بالا سینه دمبل",
            "Bench incline 15–30°.",
            "شیب میز ۱۵ تا ۳۰ درصد.",
            "Incline_Dumbbell_Press", sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "ch_incline_barbell", "Chest",
            "Incline Barbell Press", "پرس بالا سینه هالتر",
            "Bench incline 15–30°. Touch the upper chest. Elbows 45–70°.",
            "شیب میز ۱۵ تا ۳۰ درصد؛ فرود روی بالای سینه؛ زاویهی دست ۴۵ تا ۷۰ درجه.",
            "Barbell_Incline_Bench_Press_-_Medium_Grip", sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),

        // ── Back ────────────────────────────────────────────────────────────
        ex(
            "bk_pullup", "Back",
            "Pull-up", "بارفیکس",
            "Both a normal and a reverse (underhand) grip work.",
            "هم معمولی و هم مچ برعکس.",
            "Pullups", sets = 3, repLow = 6, repHigh = 12, rest = 120
        ),
        ex(
            "bk_close_chinup", "Back",
            "Close-Grip Chin-up", "بارفیکس دست جمع",
            null, null,
            "Chin-Up", sets = 3, repLow = 6, repHigh = 12, rest = 120
        ),
        ex(
            "bk_dumbbell_row", "Back",
            "Bent-over Dumbbell Row", "زیر بغل دمبل خم",
            null, null,
            "Bent_Over_Two-Dumbbell_Row", sets = 3, repLow = 8, repHigh = 12, rest = 90
        ),
        ex(
            "bk_barbell_row", "Back",
            "Bent-over Barbell Row", "زیر بغل هالتر خم",
            "Both a normal and a reverse grip work.",
            "هم مچ معمولی و هم برعکس.",
            "Bent_Over_Barbell_Row", sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "bk_lat_wide", "Back",
            "Wide-Grip Lat Pulldown", "لت سیم‌کش دست باز",
            null, null,
            "Wide-Grip_Lat_Pulldown", sets = 3, repLow = 10, repHigh = 15, rest = 90
        ),
        ex(
            "bk_lat_close", "Back",
            "Close-Grip Lat Pulldown", "لت سیم‌کش دست جمع",
            null, null,
            "Close-Grip_Front_Lat_Pulldown", sets = 3, repLow = 10, repHigh = 15, rest = 90
        ),
        ex(
            "bk_tbar", "Back",
            "Seated T-Bar Row", "حرکات T بار نشسته",
            null, null,
            "Lying_T-Bar_Row", sets = 3, repLow = 8, repHigh = 12, rest = 90
        ),
        ex(
            "bk_h_row", "Back",
            "Seated H-Grip Row", "حرکات H نشسته",
            null, null,
            null, sets = 3, repLow = 8, repHigh = 12, rest = 90
        ),
        ex(
            "bk_row_close", "Back",
            "Close-Grip Cable Row", "قایقی دست جمع",
            null, null,
            "Seated_Cable_Rows", sets = 3, repLow = 10, repHigh = 15, rest = 90
        ),
        ex(
            "bk_row_wide", "Back",
            "Wide-Grip Cable Row", "قایقی دست باز",
            null, null,
            "Seated_Cable_Rows", sets = 3, repLow = 10, repHigh = 15, rest = 90
        ),
        ex(
            "bk_deadlift", "Back",
            "Deadlift", "ددلیفت",
            "Keep the back flat and the bar close to the shins.",
            "کمر صاف و هالتر نزدیک ساق.",
            "Barbell_Deadlift", sets = 3, repLow = 5, repHigh = 8, rest = 180
        ),
        ex(
            "bk_back_extension", "Back",
            "Back Extension", "فیله",
            "Use high reps.",
            "با تکرار بالا.",
            "Hyperextensions_Back_Extensions", sets = 3, repLow = 15, repHigh = 20, rest = 60
        ),
        ex(
            "bk_rdl", "Back",
            "Romanian Deadlift", "ددلیفت رومانی",
            "Hinge at the hips; feel the hamstrings stretch.",
            "از لگن خم شو و کشش همسترینگ را حس کن.",
            "Romanian_Deadlift", sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),

        // ── Biceps ──────────────────────────────────────────────────────────
        ex(
            "bi_preacher", "Biceps",
            "Preacher Curl", "لاری",
            null, null,
            "Preacher_Curl", rest = 60
        ),
        ex(
            "bi_seated_curl", "Biceps",
            "Seated Dumbbell Curl", "جلو بازو نشسته",
            null, null,
            "Seated_Dumbbell_Curl", rest = 60
        ),
        ex(
            "bi_cable_curl", "Biceps",
            "Cable Curl", "جلو بازو سیم‌کش",
            null, null,
            "Standing_Biceps_Cable_Curl", rest = 60
        ),
        ex(
            "bi_cable_back", "Biceps",
            "Cable Curl (back to machine)", "جلو بازو پشت به دستگاه سیم‌کش",
            null, null,
            "Standing_Biceps_Cable_Curl", rest = 60
        ),
        ex(
            "bi_hammer", "Biceps",
            "Hammer Curl", "جلو بازو چکشی",
            null, null,
            "Hammer_Curls", rest = 60
        ),
        ex(
            "bi_rope_curl", "Biceps",
            "Rope Cable Curl", "جلو بازو سیم‌کش با طناب",
            null, null,
            null, rest = 60
        ),
        ex(
            "bi_reverse_barbell", "Biceps",
            "Reverse Barbell Curl", "جلو بازو مچ برعکس هالتر",
            null, null,
            "Reverse_Barbell_Curl", rest = 60
        ),
        ex(
            "bi_barbell_curl", "Biceps",
            "Standing Barbell Curl", "جلو بازو هالتر ایستاده",
            null, null,
            "Barbell_Curl", rest = 60
        ),

        // ── Triceps ─────────────────────────────────────────────────────────
        ex(
            "tr_pushdown", "Triceps",
            "Triceps Pushdown", "پشت بازو سیم‌کش",
            null, null,
            "Triceps_Pushdown", rest = 60
        ),
        ex(
            "tr_rope_overhead", "Triceps",
            "Rope Overhead Triceps Extension", "پشت بازو طناب بالای سر",
            null, null,
            "Cable_Rope_Overhead_Triceps_Extension", rest = 60
        ),
        ex(
            "tr_kickback", "Triceps",
            "Dumbbell Kickback", "کیک بک",
            null, null,
            "Tricep_Dumbbell_Kickback", rest = 60
        ),
        ex(
            "tr_cable_overhead", "Triceps",
            "Cable Overhead Triceps Extension", "پشت بازو سیم‌کش بالای سر",
            null, null,
            "Standing_Overhead_Barbell_Triceps_Extension", rest = 60
        ),
        ex(
            "tr_ez_skullcrusher", "Triceps",
            "EZ-Bar Skullcrusher", "پشت بازو خوابیده با هالتر EZ",
            null, null,
            "EZ-Bar_Skullcrusher", rest = 60
        ),
        ex(
            "tr_dip_machine", "Triceps",
            "Dip Machine", "پشت بازو دیپ دستگاه",
            null, null,
            "Dip_Machine", rest = 60
        ),

        // ── Legs ────────────────────────────────────────────────────────────
        ex(
            "lg_squat", "Legs",
            "Barbell Squat", "اسکات",
            null, null,
            "Barbell_Squat", sets = 3, repLow = 6, repHigh = 10, rest = 150
        ),
        ex(
            "lg_leg_press", "Legs",
            "Leg Press", "پرس پا",
            null, null,
            "Leg_Press", sets = 3, repLow = 10, repHigh = 15, rest = 120
        ),
        ex(
            "lg_leg_extension", "Legs",
            "Leg Extension", "جلو پا ماشین",
            "Sit as far back as you can.",
            "تا می‌توانی عقب بنشین.",
            "Leg_Extensions", rest = 60
        ),
        ex(
            "lg_hack_squat", "Legs",
            "Hack Squat", "هک اسکوات",
            null, null,
            "Hack_Squat", sets = 3, repLow = 8, repHigh = 12, rest = 150
        ),
        ex(
            "lg_smith_squat", "Legs",
            "Smith Machine Squat", "اسکات با اسمیت",
            null, null,
            null, sets = 3, repLow = 8, repHigh = 12, rest = 150
        ),
        ex(
            "lg_bulgarian", "Legs",
            "Bulgarian Split Squat", "اسکات بلغاری",
            null, null,
            "One_Leg_Barbell_Squat", sets = 3, repLow = 8, repHigh = 12, rest = 90
        ),
        ex(
            "lg_seated_leg_curl", "Legs",
            "Seated Leg Curl", "پشت پا نشسته",
            null, null,
            "Seated_Leg_Curl", rest = 60
        ),
        ex(
            "lg_standing_calf", "Legs",
            "Standing Calf Raise", "ساق پا دستگاه ایستاده",
            "Use high reps.",
            "با تکرار بالا.",
            "Standing_Calf_Raises", repLow = 15, repHigh = 20, rest = 60
        ),
        ex(
            "lg_calf_press", "Legs",
            "Calf Press on the Leg Press", "ساق پا با دستگاه پرس پا",
            "Use high reps.",
            "با تکرار بالا.",
            "Calf_Press_On_The_Leg_Press_Machine", repLow = 15, repHigh = 20, rest = 60
        ),

        // ── Abs ─────────────────────────────────────────────────────────────
        ex(
            "ab_crunch", "Abs",
            "Crunch", "کرانچ",
            "From lying to about 45°.",
            "از خوابیده تا ۴۵ درجه.",
            "Crunches", repLow = 15, repHigh = 20, rest = 45
        ),
        ex(
            "ab_leg_raise", "Abs",
            "Lying Leg Raise", "زیر شکم خلبانی",
            "From 45° upward.",
            "از ۴۵ درجه به بالا.",
            "Flat_Bench_Lying_Leg_Raise", repLow = 12, repHigh = 20, rest = 45
        ),
        ex(
            "ab_burpee", "Abs",
            "Burpee", "طبرزنی",
            null, null,
            "Mountain_Climbers", repLow = 10, repHigh = 15, rest = 45
        ),
        ex(
            "ab_plank", "Abs",
            "Plank", "پلانک",
            "Keep the body in one straight line.",
            "بدن را در یک خط صاف نگه دار.",
            "Plank", isTimed = true, repLow = 30, repHigh = 45, rest = 60
        ),

        // ── Forearms ────────────────────────────────────────────────────────
        ex(
            "fa_seated_wrist_curl", "Forearms",
            "Seated Dumbbell Wrist Curl", "ساعد نشسته با دمبل",
            "Let the hand open so the fingers get worked too.",
            "دست باز شود تا انگشت‌ها هم تقویت شوند.",
            "Seated_Palm-Up_Barbell_Wrist_Curl", repLow = 15, repHigh = 20, rest = 45
        ),
    )
}

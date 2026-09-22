package com.workoutplus.app.data.seed

import com.workoutplus.app.data.local.entity.LibraryExercise

/**
 * The built-in exercise library: 58 movements across the eight groups,
 * bilingual, each with a form tip. Images are bundled in
 * assets/exercises/<folder>. Movements with no close match in the source
 * library get an empty image list and are listed for the user to supply a photo.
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
        noteEn: String,
        noteFa: String,
        images: String? = null,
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
        imageURLs = images ?: "",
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
            "Backrest ~80°. Grip slightly wider than shoulders; keep the core tight and press the bar past the face.",
            "زاویه صندلی حدود ۸۰ درجه؛ هالتر را کمی بازتر از شانه بگیر، مرکز تنه سفت و میله را از جلوی صورت بالا ببر؛ آرنج کمی جلوتر بماند.",
            img("Barbell_Shoulder_Press"), sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "sh_smith_press", "Shoulders",
            "Smith Machine Shoulder Press", "پرس سرشانه اسمیت",
            "Set the bench so the bar lowers in front of the face. Hands slightly wider than shoulders; don't slam the elbows straight.",
            "صندلی را طوری بگذار که میله جلوی صورت پایین بیاید؛ دست‌ها کمی بازتر از شانه؛ آرنج را در بالا با ضربه قفل نکن.",
            img("Smith_Machine_Overhead_Shoulder_Press"), sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "sh_seated_dumbbell_press", "Shoulders",
            "Seated Dumbbell Shoulder Press", "پرس سرشانه دمبل نشسته",
            "Backrest ~80°. Palms forward, elbows slightly in front of the body; lower to ear level.",
            "زاویه صندلی حدود ۸۰ درجه؛ کف دست رو به جلو و آرنج کمی جلوتر از بدن؛ پایین تا سطح گوش و بالا بدون کوبیدن دمبل‌ها.",
            img("Dumbbell_Shoulder_Press"), sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "sh_cable_lateral_raise", "Shoulders",
            "Standing One-Arm Cable Lateral Raise", "نشر جانب سیم‌کش ایستاده تک‌دست",
            "One arm at a time; raise to shoulder height, leading with the elbow, body still. Front cable is best, middle is worst.",
            "هر بار با یک دست؛ بازو را تا ارتفاع شانه (با آرنج جلوتر) بالا ببر و بدن را ثابت نگه دار. سیم از جلو بهتر و از وسط بدتر است.",
            img("Bent_Over_Low-Pulley_Side_Lateral"), rest = 60
        ),
        ex(
            "sh_standing_lateral_raise", "Shoulders",
            "Standing Lateral Raise", "نشر جانب ایستاده",
            "Light weight, strict form. Raise to shoulder height with a slight elbow bend; lower slowly.",
            "وزنه سبک و فرم سخت‌گیرانه؛ تا ارتفاع شانه با آرنج کمی خم بالا ببر و آرام پایین بیاور؛ اگر تاب می‌دهی سبک‌تر کن.",
            img("Side_Lateral_Raise"), rest = 60
        ),
        ex(
            "sh_reverse_fly_seated", "Shoulders",
            "Seated Single-Arm Reverse Fly", "باترفلای معکوس نشسته تک‌دست",
            "Chest against the pad/knee, one arm at a time with a slight elbow bend, ~80–90° between arm and body.",
            "سینه را به پد/زانو بچسبان و با یک دست و آرنج کمی خم به عقب باز کن؛ زاویه دست با بدن حدود ۸۰ تا ۹۰ درجه؛ بدون تاب.",
            img("Seated_Bent-Over_Rear_Delt_Raise"), rest = 60
        ),

        // ── Chest ───────────────────────────────────────────────────────────
        ex(
            "ch_barbell_bench", "Chest",
            "Barbell Bench Press", "پرس سینه هالتر",
            "Hands slightly wider than shoulders. Bar to mid-chest, elbows 45–70° from the body, feet slightly behind vertical.",
            "دست‌ها کمی بازتر از شانه؛ فرود هالتر روی وسط سینه؛ زاویه دست ۴۵ تا ۷۰ درجه (هرچه بازتر بهتر)؛ پاها کمی عقب‌تر از عمود.",
            img("Barbell_Bench_Press_-_Medium_Grip"), sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "ch_dumbbell_bench", "Chest",
            "Dumbbell Bench Press", "پرس سینه دمبل",
            "Hands shoulder-width, palms forward. Lower to chest level; don't bang the dumbbells together.",
            "دست‌ها هم‌عرض شانه و کف دست رو به جلو؛ پایین تا هم‌سطح سینه و بالا بدون کوبیدن دمبل‌ها؛ مسیر هم‌راستای وسط سینه.",
            img("Dumbbell_Bench_Press"), sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "ch_dips", "Chest",
            "Chest Dips", "پارالل",
            "Hands shoulder-width or a little wider; lean the torso forward and stop when the chest stretches.",
            "دست‌ها به عرض شانه یا کمی بازتر؛ بالاتنه را کمی جلو بده و تا احساس کشش در سینه پایین برو، نه بیشتر.",
            img("Dips_-_Chest_Version"), sets = 3, repLow = 8, repHigh = 12, rest = 90
        ),
        ex(
            "ch_pushups", "Chest",
            "Elevated Push-ups", "شنا با فاصله از زمین",
            "Put your hands on a raised surface so the body is at an incline. Hands slightly wider than shoulders, one straight line.",
            "زیر دست چیزی بگذار تا ارتفاع بگیری؛ دست‌ها کمی بازتر از شانه؛ بدن یک خط صاف و آرنج حدود ۴۵ درجه.",
            img("Incline_Push-Up"), sets = 3, repLow = 10, repHigh = 20, rest = 60
        ),
        ex(
            "ch_butterfly", "Chest",
            "Butterfly / Pec Deck", "باترفلای",
            "Elbows ~80–90°, squeeze the chest at the end and control the return.",
            "آرنج حدود ۸۰ تا ۹۰ درجه؛ در انتها سینه را جمع کن و بازگشت را کنترل کن.",
            img("Butterfly"), rest = 60
        ),
        ex(
            "ch_dumbbell_flyes", "Chest",
            "Dumbbell Flyes", "قفس سینه دمبل خوابیده",
            "Arms nearly straight with a slight bend (~80–90°); open in a wide arc and feel the stretch.",
            "دست‌ها تقریباً صاف با کمی خم (۸۰ تا ۹۰ درجه)؛ در قوسی باز حرکت کن و کشش سینه را حس کن.",
            img("Dumbbell_Flyes"), rest = 60
        ),
        ex(
            "ch_machine_press", "Chest",
            "Machine Chest Press", "پرس سینه دستگاه",
            "Set the seat so the handles line up with mid-chest; keep the shoulder blades back.",
            "صندلی را طوری بگذار که دستگیره‌ها هم‌سطح وسط سینه باشند؛ کتف‌ها را عقب نگه دار.",
            img("Machine_Bench_Press"), sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "ch_smith_incline", "Chest",
            "Smith Machine Incline Press", "پرس بالا سینه اسمیت",
            "Bench incline 15–30°, bar to the upper chest, hands slightly wider than shoulders.",
            "شیب میز ۱۵ تا ۳۰ درصد؛ فرود میله روی بالای سینه؛ دست‌ها کمی بازتر از شانه.",
            img("Smith_Machine_Incline_Bench_Press"), sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "ch_incline_dumbbell", "Chest",
            "Incline Dumbbell Press", "پرس بالا سینه دمبل",
            "Bench incline 15–30°; hands shoulder-width, lower to the upper chest.",
            "شیب میز ۱۵ تا ۳۰ درصد؛ دست‌ها هم‌عرض شانه و پایین تا بالای سینه.",
            img("Incline_Dumbbell_Press"), sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "ch_incline_barbell", "Chest",
            "Incline Barbell Press", "پرس بالا سینه هالتر",
            "Bench incline 15–30°; bar to the upper chest, elbows 45–70° from the body.",
            "شیب میز ۱۵ تا ۳۰ درصد؛ فرود روی بالای سینه؛ زاویه دست ۴۵ تا ۷۰ درجه.",
            img("Barbell_Incline_Bench_Press_-_Medium_Grip"), sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),

        // ── Back ────────────────────────────────────────────────────────────
        ex(
            "bk_pullup", "Back",
            "Pull-up", "بارفیکس",
            "Hands slightly wider than shoulders — normal and reverse (underhand) grips both work. Pull with the elbows.",
            "دست‌ها کمی بازتر از شانه — هم مچ معمولی و هم برعکس. با آوردن آرنج‌ها به پایین بکش.",
            imgs2("Pullups", "Chin-Up"), sets = 3, repLow = 6, repHigh = 12, rest = 120
        ),
        ex(
            "bk_close_chinup", "Back",
            "Close-Grip Chin-up", "بارفیکس دست جمع",
            "Hands shoulder-width with an underhand grip; bring the chest toward the bar.",
            "دست‌ها به عرض شانه با مچ برعکس؛ سینه را به میله نزدیک کن.",
            img("Chin-Up"), sets = 3, repLow = 6, repHigh = 12, rest = 120
        ),
        ex(
            "bk_dumbbell_row", "Back",
            "One-Arm Dumbbell Row", "زیر بغل دمبل خم تک‌دست",
            "One hand and one knee on the bench; pull the dumbbell toward the hip with the elbow, back flat.",
            "یک دست و یک زانو روی میز؛ دمبل را با آرنج به سمت لگن بکش و کمر را صاف نگه دار.",
            img("One-Arm_Dumbbell_Row"), sets = 3, repLow = 8, repHigh = 12, rest = 90
        ),
        ex(
            "bk_barbell_row", "Back",
            "Bent-over Barbell Row", "زیر بغل هالتر خم",
            "Hands slightly wider than shoulders — normal and reverse grips both work. Knees soft, back flat, pull to the belly.",
            "دست‌ها کمی بازتر از شانه — هم مچ معمولی و هم برعکس. زانوها کمی خم، پشت صاف و هالتر را به شکم بکش.",
            imgs2("Bent_Over_Barbell_Row", "Reverse_Grip_Bent-Over_Rows"), sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "bk_lat_wide", "Back",
            "Wide-Grip Lat Pulldown", "لت سیم‌کش دست باز",
            "Grip wider than shoulders, chest up; pull the bar to the upper chest.",
            "میله را بازتر از شانه بگیر، سینه را بالا نگه دار و میله را تا بالای سینه بکش.",
            img("Wide-Grip_Lat_Pulldown"), sets = 3, repLow = 10, repHigh = 15, rest = 90
        ),
        ex(
            "bk_lat_close", "Back",
            "Close-Grip Lat Pulldown", "لت سیم‌کش دست جمع",
            "Hands shoulder-width or closer; drive the elbows down to the sides.",
            "دسته را به عرض شانه یا جمع‌تر بگیر و آرنج‌ها را به پهلو پایین بکش.",
            img("Close-Grip_Front_Lat_Pulldown"), sets = 3, repLow = 10, repHigh = 15, rest = 90
        ),
        ex(
            "bk_tbar", "Back",
            "Seated T-Bar Row", "حرکات T بار نشسته",
            "Chest on the pad, hands on the handles; pull the elbows back and squeeze the shoulder blades.",
            "سینه چسبیده به پد؛ دستگیره‌ها را بگیر و آرنج‌ها را با جمع‌کردن کتف به عقب ببر.",
            img("Lying_T-Bar_Row"), sets = 3, repLow = 8, repHigh = 12, rest = 90
        ),
        ex(
            "bk_h_row", "Back",
            "Seated H-Grip Row", "حرکات H نشسته",
            "Grip the parallel handles; pull the elbows back and keep the torso still.",
            "دستگیره‌های موازی را بگیر و آرنج‌ها را به عقب بکش؛ تنه را ثابت نگه دار.",
            null, sets = 3, repLow = 8, repHigh = 12, rest = 90
        ),
        ex(
            "bk_row_close", "Back",
            "Close-Grip Cable Row", "قایقی دست جمع",
            "Close grip; pull the handle to the stomach and keep the torso still.",
            "دسته را جمع بگیر و به شکم بکش؛ تنه را جلو و عقب نبر.",
            img("Seated_Cable_Rows"), sets = 3, repLow = 10, repHigh = 15, rest = 90
        ),
        ex(
            "bk_row_wide", "Back",
            "Wide-Grip Cable Row", "قایقی دست باز",
            "Use a wide grip and pull the handle to the stomach with the elbows higher.",
            "دستگیره را بازتر بگیر و با آرنج‌های بالاتر به سمت شکم بکش.",
            img("Elevated_Cable_Rows"), sets = 3, repLow = 10, repHigh = 15, rest = 90
        ),
        ex(
            "bk_deadlift", "Back",
            "Stiff-Legged Deadlift", "ددلیفت پا صاف",
            "Knees slightly bent and still; hinge from the hips, bar close to the shins, back flat.",
            "زانوها کمی خم و ثابت؛ از لگن خم شو، هالتر نزدیک ساق و پشت صاف بماند.",
            img("Stiff-Legged_Barbell_Deadlift"), sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),
        ex(
            "bk_back_extension", "Back",
            "Back Extension", "فیله",
            "High reps. Move from the lower back, pause briefly at the top.",
            "با تکرار بالا؛ حرکت را از کمر کنترل کن و در بالا کمی توقف کن.",
            img("Hyperextensions_Back_Extensions"), sets = 3, repLow = 15, repHigh = 20, rest = 60
        ),
        ex(
            "bk_rdl", "Back",
            "Romanian Deadlift", "ددلیفت رومانی",
            "Feet fixed, hinge at the hips, feel the hamstrings stretch; keep a natural back arch.",
            "پا ثابت، از لگن خم شو و کشش همسترینگ را حس کن؛ قوس طبیعی کمر را نگه دار.",
            img("Romanian_Deadlift"), sets = 3, repLow = 8, repHigh = 12, rest = 120
        ),

        // ── Biceps ──────────────────────────────────────────────────────────
        ex("bi_preacher", "Biceps", "Preacher Curl", "لاری",
            "Back of the arms on the pad, elbows fixed; open fully and curl all the way.",
            "پشت بازوها روی پد و آرنج ثابت؛ کامل باز کن و کامل جمع کن.",
            img("Preacher_Curl"), rest = 60),
        ex("bi_seated_curl", "Biceps", "Seated Dumbbell Curl", "جلو بازو نشسته",
            "Palms forward, elbows pinned to the sides; no swinging.",
            "کف دست رو به جلو و آرنج‌ها چسبیده به پهلو؛ بدون تاب دادن.",
            img("Seated_Dumbbell_Curl"), rest = 60),
        ex("bi_cable_curl", "Biceps", "Cable Curl", "جلو بازو سیم‌کش",
            "Grip the bar at shoulder width; keep the elbows fixed at the sides.",
            "دسته را به عرض شانه بگیر؛ آرنج‌ها را ثابت کنار بدن نگه دار.",
            img("Standing_Biceps_Cable_Curl"), rest = 60),
        ex("bi_cable_back", "Biceps", "Cable Curl (back to machine)", "جلو بازو پشت به دستگاه سیم‌کش",
            "Stand with your back to the machine, grip from below/behind and keep the elbows still.",
            "پشت به دستگاه بایست، دسته را از پایین/عقب بگیر و آرنج را ثابت نگه دار.",
            img("High_Cable_Curls"), rest = 60),
        ex("bi_hammer", "Biceps", "Hammer Curl", "جلو بازو چکشی",
            "Palms facing each other, elbows fixed.",
            "کف دست رو به هم و آرنج ثابت.",
            img("Hammer_Curls"), rest = 60),
        ex("bi_rope_curl", "Biceps", "Rope Cable Curl", "جلو بازو سیم‌کش با طناب",
            "Hold the rope with a neutral grip and turn the hands slightly out at the top.",
            "طناب را با گریپ خنثی بگیر و در بالا کمی به بیرون بچرخان.",
            null, rest = 60),
        ex("bi_reverse_barbell", "Biceps", "Reverse Barbell Curl", "جلو بازو مچ برعکس هالتر",
            "Overhand grip at shoulder width; keep the wrists straight.",
            "هالتر را با گریپ رو (به عرض شانه) بگیر؛ مچ‌ها را صاف نگه دار.",
            img("Reverse_Barbell_Curl"), rest = 60),
        ex("bi_barbell_curl", "Biceps", "Standing Barbell Curl", "جلو بازو هالتر ایستاده",
            "Hands shoulder-width, elbows fixed; don't swing the lower back.",
            "دست‌ها به عرض شانه، آرنج ثابت و بدون تاب دادن کمر.",
            img("Barbell_Curl"), rest = 60),

        // ── Triceps ─────────────────────────────────────────────────────────
        ex("tr_pushdown", "Triceps", "Triceps Pushdown", "پشت بازو سیم‌کش",
            "Grip at shoulder width, elbows fixed at the sides; only the forearms move.",
            "دسته را به عرض شانه بگیر و آرنج‌ها را کنار بدن قفل کن؛ فقط ساعد حرکت کند.",
            img("Triceps_Pushdown"), rest = 60),
        ex("tr_rope_overhead", "Triceps", "Rope Overhead Triceps Extension", "پشت بازو طناب بالای سر",
            "Hold the rope, elbows close to the head; open only the forearms.",
            "طناب را بگیر، آرنج‌ها نزدیک سر و فقط ساعد را باز کن.",
            img("Cable_Rope_Overhead_Triceps_Extension"), rest = 60),
        ex("tr_kickback", "Triceps", "Standing One-Arm Kickback", "پشت بازو کیک بک ایستاده تک‌دست",
            "One arm, torso slightly bent, elbow fixed; straighten the arm fully.",
            "یک دست، بدن کمی خم و آرنج ثابت؛ در انتها بازو را کاملاً صاف کن.",
            img("Tricep_Dumbbell_Kickback"), rest = 60),
        ex("tr_cable_overhead", "Triceps", "Cable Overhead Triceps Extension", "پشت بازو سیم‌کش بالای سر",
            "Grip at shoulder width, elbows close to the head; extend from behind the head.",
            "میله را به عرض شانه بگیر، آرنج‌ها نزدیک سر و از پشت سر باز کن.",
            img("Low_Cable_Triceps_Extension"), rest = 60),
        ex("tr_ez_skullcrusher", "Triceps", "EZ-Bar Skullcrusher", "پشت بازو خوابیده با هالتر EZ",
            "Grip the EZ bar at shoulder width, elbows fixed; lower to the forehead/behind the head.",
            "هالتر EZ را به عرض شانه بگیر و آرنج ثابت؛ هالتر را به پیشانی/پشت سر پایین بیاور.",
            img("Lying_Triceps_Press"), rest = 60),
        ex("tr_dip_machine", "Triceps", "Dip Machine", "پشت بازو دیپ دستگاه",
            "Back on the pad, grip the handles, elbows back; lower to ~90° and press down.",
            "پشت به پد، دستگیره‌ها را بگیر و آرنج‌ها به عقب؛ تا حدود ۹۰ درجه پایین و بالا.",
            img("Dip_Machine"), rest = 60),

        // ── Legs ────────────────────────────────────────────────────────────
        ex("lg_squat", "Legs", "Barbell Squat", "اسکات",
            "Feet shoulder-width, chest up; squat to parallel and drive up through the heels.",
            "پاها به عرض شانه، سینه بالا؛ تا موازی پایین برو و از پاشنه بالا بیا.",
            img("Barbell_Squat"), sets = 3, repLow = 6, repHigh = 10, rest = 150),
        ex("lg_leg_press", "Legs", "Leg Press", "پرس پا",
            "Feet shoulder-width, back glued to the pad; don't lock the knees hard.",
            "پاها به عرض شانه و کمر چسبیده به پد؛ زانو را در بالا با ضربه قفل نکن.",
            img("Leg_Press"), sets = 3, repLow = 10, repHigh = 15, rest = 120),
        ex("lg_leg_extension", "Legs", "Leg Extension", "جلو پا ماشین",
            "Sit as far back as you can; pause briefly at the top.",
            "تا می‌توانی عقب بنشین؛ در بالا کمی توقف کن.",
            img("Leg_Extensions"), rest = 60),
        ex("lg_hack_squat", "Legs", "Hack Squat", "هک اسکوات",
            "Feet shoulder-width, back flat on the pad; don't let the knees cave in.",
            "پاها به عرض شانه و پشت صاف روی پشتی؛ نگذار زانو به داخل بیفتد.",
            img("Hack_Squat"), sets = 3, repLow = 8, repHigh = 12, rest = 150),
        ex("lg_smith_squat", "Legs", "Smith Machine Squat", "اسکات با اسمیت",
            "Feet slightly forward of the bar, chest up; rest the bar on your back.",
            "پاها کمی جلوتر از میله و سینه بالا؛ میله را روی پشت قرار بده.",
            img("Smith_Machine_Squat"), sets = 3, repLow = 8, repHigh = 12, rest = 150),
        ex("lg_bulgarian", "Legs", "Bulgarian Split Squat", "اسکات بلغاری",
            "Rear foot on a bench, front foot hip-width; keep the weight on the front leg.",
            "پای عقب روی میز و پای جلو به عرض لگن؛ وزن را روی پای جلو نگه دار.",
            img("One_Leg_Barbell_Squat"), sets = 3, repLow = 8, repHigh = 12, rest = 90),
        ex("lg_seated_leg_curl", "Legs", "Seated Leg Curl", "پشت پا نشسته",
            "Pad on the ankle, thighs fixed; return under control.",
            "پد روی مچ پا و ران‌ها ثابت؛ با کنترل برگردان.",
            img("Seated_Leg_Curl"), rest = 60),
        ex("lg_standing_calf", "Legs", "Standing Calf Raise", "ساق پا دستگاه ایستاده",
            "High reps. Get a full stretch and squeeze at the top.",
            "با تکرار بالا؛ کامل کشش بده و در بالا فشار بیاور.",
            img("Standing_Calf_Raises"), repLow = 15, repHigh = 20, rest = 60),
        ex("lg_calf_press", "Legs", "Calf Press on the Leg Press", "ساق پا با دستگاه پرس پا",
            "High reps. Point the toes slightly in/out for variety.",
            "با تکرار بالا؛ پنجه‌ها را کمی به داخل یا بیرون بچرخان.",
            img("Calf_Press_On_The_Leg_Press_Machine"), repLow = 15, repHigh = 20, rest = 60),

        // ── Abs ─────────────────────────────────────────────────────────────
        ex("ab_crunch", "Abs", "Crunch", "کرانچ",
            "From lying to about 45°. Hands beside the head, not pulling the neck.",
            "از خوابیده تا ۴۵ درجه؛ دست‌ها کنار سر باشد نه پشت گردن.",
            img("Crunches"), repLow = 15, repHigh = 20, rest = 45),
        ex("ab_leg_raise", "Abs", "Standing Leg Raise", "زیر شکم خلبانی ایستاده",
            "Hang from the bar and raise the knees/legs from 45° upward; no swinging.",
            "از میله آویزان شو و از ۴۵ درجه به بالا زانو/پا را بالا بیاور؛ بدون تاب دادن.",
            img("Hanging_Leg_Raise"), repLow = 12, repHigh = 20, rest = 45),
        ex("ab_woodchop", "Abs", "Standing Cable Wood Chop", "تبرزنی با سیم‌کش",
            "Hold the handle with both hands and rotate from the waist (not the arms).",
            "دسته را با دو دست بگیر و چرخش را از کمر انجام بده (نه با بازوها).",
            img("Standing_Cable_Wood_Chop"), repLow = 12, repHigh = 15, rest = 45),
        ex("ab_plank", "Abs", "Plank", "پلانک",
            "Forearms under the shoulders, one straight line; hips neither sag nor pike.",
            "ساعد زیر شانه و بدن یک خط صاف؛ باسن نه بیفتد و نه بالا برود.",
            img("Plank"), isTimed = true, repLow = 30, repHigh = 45, rest = 60),

        // ── Forearms ────────────────────────────────────────────────────────
        ex("fa_seated_barbell_wrist_curl", "Forearms", "Seated Barbell Wrist Curl", "ساعد نشسته با هالتر",
            "Forearms on the thighs, grip at shoulder width; open and close the wrists fully.",
            "ساعد را روی ران بگذار و هالتر را به عرض شانه بگیر؛ مچ را کامل باز و بسته کن.",
            img("Seated_Palm-Up_Barbell_Wrist_Curl"), repLow = 15, repHigh = 20, rest = 45),
        ex("fa_seated_dumbbell_wrist_curl", "Forearms", "Seated Dumbbell Wrist Curl", "ساعد نشسته با دمبل",
            "A dumbbell in each hand, forearms on the thighs; let the hand open so the fingers work too.",
            "دمبل در هر دست و ساعد روی ران؛ دست باز شود تا انگشت‌ها هم تقویت شوند.",
            img("Seated_Dumbbell_Palms-Up_Wrist_Curl"), repLow = 15, repHigh = 20, rest = 45),
    )

    /** Images from two folders, in order. */
    private fun imgs2(a: String, b: String, count: Int = 2): String {
        val base = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises"
        return (listOf(a, b)).flatMap { f -> (0 until count).map { "$base/$f/$it.jpg" } }.joinToString(",")
    }
}

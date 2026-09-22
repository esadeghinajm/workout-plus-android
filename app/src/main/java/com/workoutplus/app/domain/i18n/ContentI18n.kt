package com.workoutplus.app.domain.i18n

import com.workoutplus.app.domain.model.ExerciseTemplate
import com.workoutplus.app.domain.model.Plan
import com.workoutplus.app.domain.model.Workout
import java.util.Locale

/**
 * Localisation for the seed plan's CONTENT (names, cues, plan text), which is
 * not UI chrome and so does not live in string resources. The stored/canonical
 * value is always English — only what is displayed is translated — so history,
 * PR matching and renames stay stable when the language changes.
 */
object ContentI18n {

    val isFa: Boolean get() = Locale.getDefault().language == "fa"

    private val faDigitsMap = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    /** Converts ASCII digits to Persian digits when the locale is Persian. */
    fun digits(s: String): String {
        if (!isFa) return s
        val sb = StringBuilder(s.length)
        for (c in s) sb.append(if (c in '0'..'9') faDigitsMap[c - '0'] else c)
        return sb.toString()
    }

    private fun fmt(d: Double): String {
        val r = Math.round(d * 10.0) / 10.0
        return if (r == r.toLong().toDouble()) r.toLong().toString() else r.toString()
    }

    data class Ex(val name: String, val feel: String, val steps: List<String>, val tip: String)

    private val faExercises: Map<String, Ex> = mapOf(
        "Leg Press" to Ex(
            "پرس پا", "جلوی ران (چهارسر) و سرین.",
            listOf(
                "روی دستگاه بنشین، پشت و سر کاملاً به پشتی بچسبد و پاها به عرض شانه روی صفحه.",
                "دسته‌های ایمنی را آزاد کن و با خم‌کردن زانوها صفحه را تا حدود ۹۰ درجه پایین بیاور.",
                "از پاشنه و کف پا به بالا فشار بده تا پاها تقریباً صاف شوند — زانو را با ضربه قفل نکن."
            ),
            "کمر پایین را چسبیده به پشتی نگه دار. اگر در پایین حرکت باسن از صندلی بلند شد، زیادی عمیق رفته‌ای — بالاتر بایست."
        ),
        "Lat Pulldown" to Ex(
            "لت سیم‌کش", "عضلات کناری بالای پشت (لت).",
            listOf(
                "میله را بیشتر از عرض شانه بگیر، کف دست‌ها رو به جلو، ران‌ها زیر پد قفل.",
                "کمی به عقب خم شو و سینه را بالا نگه دار؛ با آوردن آرنج‌ها به پایین و عقب، میله را تا بالای سینه بکش.",
                "در پایین پشت را جمع کن، سپس میله را با کنترل تا صاف‌شدن دست‌ها رها کن."
            ),
            "با آرنج‌ها شروع کن نه دست‌ها — «آرنج‌ها را به جیب پشتت ببر». تنه را تاب نده."
        ),
        "Dumbbell Flat Bench Press" to Ex(
            "پرس سینه دمبل تخت", "سراسر سینه با کمک سرشانه جلو و پشت‌بازو.",
            listOf(
                "صاف دراز بکش، دمبل در هر دست، دست‌ها بالای سینه و تیغه‌های شانه به نیمکت چسبیده.",
                "دمبل‌ها را پایین و کنار ببر تا هم‌سطح سینه شوند، آرنج حدود ۴۵ درجه از بدن.",
                "بدون به‌هم‌کوبیدن دمبل‌ها به حالت اول برگردان."
            ),
            "آرنج‌ها را کاملاً به طرفین باز نکن — به شانه فشار می‌آورد. حدود ۴۵ درجه نگه دار."
        ),
        "Machine / Cable Lateral Raise" to Ex(
            "نشر جانب دستگاه/سیم", "کلاهک بیرونی شانه — همین عرض شانه را می‌سازد.",
            listOf(
                "طوری تنظیم کن که مقاومت از جلوی بدن بکشد؛ آرنج کمی خم.",
                "بازو را به طرفین تا حدود ارتفاع شانه بالا ببر، با آرنج جلوتر.",
                "آرام و با کنترل پایین بیاور — فاز پایین حجم زیادی می‌سازد."
            ),
            "شانه‌ها را از گوش دور و پایین نگه دار. اگر بیشتر در گردن حس می‌کنی، وزنه را کم کن."
        ),
        "Dumbbell Biceps Curl" to Ex(
            "جلوبازو دمبل", "جلوی بازو (دو سر).",
            listOf(
                "صاف بایست، دمبل در هر دست، کف دست رو به جلو، آرنج‌ها چسبیده به پهلوی بدن.",
                "وزنه‌ها را به سمت شانه بالا ببر و در بالا جمع کن.",
                "آرام و کامل تا صاف‌شدن دست‌ها پایین بیاور."
            ),
            "تاب نده و نگذار آرنج جلو برود. فاز پایین را کنترل کن."
        ),
        "Triceps Rope Pushdown" to Ex(
            "پشت‌بازو طناب", "پشت بازو (سه سر).",
            listOf(
                "طناب را بالا نصب کن، دو سر را بگیر، آرنج‌ها کنار بدن.",
                "تا صاف‌شدن دست‌ها پایین فشار بده و در پایین طناب را باز کن.",
                "با کنترل تا حدود سینه بالا بیاور."
            ),
            "فقط ساعد حرکت می‌کند — آرنج‌ها را کنار بدن قفل کن."
        ),
        "Plank" to Ex(
            "پلانک", "کل میان‌تنه در حال انقباض — شکم عمقی.",
            listOf(
                "ساعدها زیر شانه، پاها کشیده و روی پنجه.",
                "از سر تا پاشنه یک خط صاف؛ باسن را جمع و شکم را سفت کن.",
                "نگه دار و آرام نفس بکش."
            ),
            "نگذار باسن بیفتد یا بالا برود. اگر کمر درد گرفت، باسن افتاده — خط را دوباره تنظیم کن."
        ),
        "Seated Leg Curl" to Ex(
            "پشت پا نشسته", "پشت ران (همسترینگ).",
            listOf(
                "پشت به پشتی بنشین، پد پایین کمی بالای پاشنه، پد ران محکم.",
                "با خم‌کردن زانو پاشنه‌ها را به سمت صندلی جمع کن؛ در پایین فشار بده.",
                "آرام برگردان و نگذار وزنه برخورد کند."
            ),
            "ران‌ها و لگن را ثابت نگه دار — بلند نشوند."
        ),
        "Seated Cable Row" to Ex(
            "قایقی سیم نشسته", "بین و دور کتف‌ها (میان پشت).",
            listOf(
                "صاف بنشین، پاها روی تکیه‌گاه، زانو کمی خم، دستگیره را بگیر.",
                "با آوردن آرنج‌ها به عقب و جمع‌کردن کتف‌ها دستگیره را به شکم بکش.",
                "با کنترل برگردان بدون گردکردن پشت."
            ),
            "با آرنج‌ها شروع کن و تنه را ثابت نگه دار."
        ),
        "Dumbbell Shoulder Press" to Ex(
            "پرس سرشانه دمبل", "بالای شانه‌ها (سرشانه جلو و کنار).",
            listOf(
                "صاف بنشین، دمبل‌ها هم‌سطح شانه، کف دست رو به جلو.",
                "تا تقریباً صاف‌شدن بالای سر بالا فشار بده.",
                "با کنترل تا سطح گوش پایین بیاور."
            ),
            "کمر را قوس نده؛ دنده‌ها پایین و مرکز تنه سفت."
        ),
        "Dumbbell Lateral Raise" to Ex(
            "نشر جانب دمبل", "شانه بیرونی (سرشانه کناری) — دوباره عرض.",
            listOf(
                "دمبل در هر دست کنار بدن، آرنج کمی خم.",
                "بازوها را به طرفین تا ارتفاع شانه بالا ببر.",
                "آرام پایین بیاور."
            ),
            "وزنه سبک و فرم سخت‌گیرانه. اگر بالا می‌اندازی، سبک‌تر کن."
        ),
        "Reverse Pec Deck (Rear Delts)" to Ex(
            "پشت سرشانه دستگاه", "پشت شانه‌ها — بهترین اصلاح‌کننده وضعیت.",
            listOf(
                "رو به دستگاه بنشین، سینه به پد، دستگیره‌ها را با دست صاف بگیر.",
                "با آرنج کمی خم، دستگیره‌ها را در قوسی باز به عقب بکش تا هم‌سطح بدن.",
                "جمع کن و آرام برگردان."
            ),
            "با آرنج شروع کن و سینه را روی پد نگه دار."
        ),
        "Hammer Curl" to Ex(
            "جلوبازو چکشی", "جلوی بازو به‌علاوه بالای ساعد.",
            listOf(
                "دمبل در هر دست، کف دست رو به بدن (شست بالا).",
                "با آرنج کنار بدن، وزنه را با همین گریپ خنثی بالا ببر.",
                "آرام پایین بیاور."
            ),
            "مثل جلوبازو معمولی — تاب نده، آرنج ثابت."
        ),
        "Overhead Dumbbell Triceps Extension" to Ex(
            "پشت‌بازو بالای سر دمبل", "پشت بازو، به‌ویژه بخش داخلی-عقبی.",
            listOf(
                "بنشین یا بایست، یک دمبل را با دو دست بالای سر و دست صاف نگه دار.",
                "با آرنج رو به جلو و نزدیک سر، وزنه را پشت سر پایین بیاور.",
                "تا صاف‌شدن بالا ببر."
            ),
            "بازوها را ثابت نگه دار و فقط ساعد حرکت کند. سبک شروع کن."
        ),
        "Hanging Knee / Leg Raise" to Ex(
            "بالا آوردن زانو/پا آویزان", "شکم پایین.",
            listOf(
                "با دست صاف از میله آویزان شو.",
                "بدون تاب، زانوها را با جمع‌کردن لگن به سمت سینه بالا بیاور.",
                "آرام پایین بیاور."
            ),
            "آرام حرکت کن — اگر تاب می‌خوری، خم‌کننده‌های لگن کار را می‌گیرند."
        ),
        "Hack Squat" to Ex(
            "هک اسکات", "جلوی ران (چهارسر) و سرین.",
            listOf(
                "شانه‌ها زیر پد، پشت صاف به پشتی، پاها به عرض شانه.",
                "ایمنی را آزاد کن و با خم‌کردن زانو تا موازی پایین برو.",
                "از پاشنه به بالا فشار بده."
            ),
            "کل پشت را صاف نگه دار و زانوها روی انگشتان حرکت کنند."
        ),
        "Incline Chest Press (Machine)" to Ex(
            "پرس سینه شیب‌دار دستگاه", "بخش بالای سینه.",
            listOf(
                "صندلی را طوری بگذار که دستگیره‌ها هم‌سطح بالای سینه باشند.",
                "دستگیره‌ها را به جلو و کمی بالا فشار بده تا دست‌ها تقریباً صاف شوند.",
                "با کنترل برگردان."
            ),
            "شانه‌ها را به گوش بالا نبر؛ پایین و عقب نگه دار."
        ),
        "Chest-Supported Row" to Ex(
            "زیربغل سینه‌متکی", "بین کتف‌ها — بدون فشار به کمر.",
            listOf(
                "سینه به پد خم بنشین و دستگیره‌ها را بگیر.",
                "با آوردن آرنج‌ها به عقب و جمع‌کردن کتف‌ها به بالا بکش.",
                "با کنترل پایین بیاور و در پایین کتف‌ها را کشیده بگذار."
            ),
            "دامنه کامل در هر تکرار."
        ),
        "Cable Face Pull" to Ex(
            "فیس پول سیم", "پشت شانه و بالای پشت — پادزهر نشستن پشت میز.",
            listOf(
                "طناب را حدود ارتفاع صورت تنظیم کن؛ دو سر را با شست به عقب بگیر.",
                "طناب را به سمت صورت بکش و دست‌ها را به سمت گوش‌ها باز کن، آرنج بالا.",
                "جمع کن و آرام برگردان."
            ),
            "طناب را به پیشانی هدف بگیر. سبک باشد."
        ),
        "Reverse Curl" to Ex(
            "جلوبازو معکوس", "بالای ساعد به‌علاوه دو سر.",
            listOf(
                "هالتر یا دمبل را با گریپ رو (کف دست پایین) و دست صاف بگیر.",
                "با آرنج کنار بدن وزنه را بالا ببر.",
                "آرام پایین بیاور."
            ),
            "وزنه به‌مراتب سبک‌تر از جلوبازو معمولی. مچ‌ها را صاف نگه دار."
        ),
        "Triceps Dip Machine" to Ex(
            "پشت‌بازو دستگاه (دیپ)", "پشت بازو (سه سر).",
            listOf(
                "پشت به پد بنشین و دستگیره‌ها را بگیر.",
                "تا صاف‌شدن دست‌ها پایین فشار بده.",
                "با کنترل تا حدود ۹۰ درجه برگردان."
            ),
            "تنه را صاف و آرنج‌ها را به عقب نگه دار."
        ),
        "Cable Crunch" to Ex(
            "کرانچ سیم", "جلوی شکم (عضله شش‌تیکه) در انقباض.",
            listOf(
                "رو به سیم بالا زانو بزن و طناب را کنار سر بگیر.",
                "با جمع‌کردن ستون فقرات و آوردن آرنج‌ها به سمت ران‌ها پایین کرانچ کن.",
                "آرام برگردان."
            ),
            "لگن را ثابت نگه دار؛ حرکت در ستون فقرات است."
        ),
    )

    private val faCategories: Map<String, String> = mapOf(
        "Shoulders" to "سرشانه",
        "Chest" to "سینه",
        "Back" to "پشت",
        "Biceps" to "جلوبازو",
        "Triceps" to "پشت‌بازو",
        "Legs" to "پا",
        "Abs" to "شکم",
        "Forearms" to "ساعد",
        "Other" to "سایر",
    )

    private val faPlanName = "برنامه ۳ روزه تمام‌بدن شما"
    private val faPlanSummary =
        "برای سالم‌ماندن در کار پشت‌میز نشینی طراحی شده، با تمرکز روی شانه‌های پهن‌تر، بازوهای بزرگ‌تر، وضعیت بدنی بهتر و میان‌تنه‌ی خوش‌فرم. سه تمرین، هر هفته به ترتیب: A → B → C."

    private val faWorkouts: Map<String, Pair<String, String>> = mapOf(
        "A" to ("تمرین A" to "تمام‌بدن — سینه، پشت، چهارسر، سرشانه کناری، بازو، مرکز تنه"),
        "B" to ("تمرین B" to "تمام‌بدن — همسترینگ، پشت، شانه، پشت سرشانه، بازو، مرکز تنه"),
        "C" to ("تمرین C" to "تمام‌بدن — چهارسر، بالای سینه، پشت، پشت سرشانه، ساعد، مرکز تنه"),
    )

    // MARK: Display accessors

    fun exerciseName(name: String): String =
        if (isFa) faExercises[name]?.name ?: name else name

    fun category(tag: String): String =
        if (isFa) faCategories[tag] ?: tag else tag

    fun feel(exercise: ExerciseTemplate): String =
        if (isFa) faExercises[exercise.name]?.feel ?: exercise.feel else exercise.feel

    fun steps(exercise: ExerciseTemplate): List<String> =
        if (isFa) faExercises[exercise.name]?.steps ?: exercise.steps else exercise.steps

    fun tip(exercise: ExerciseTemplate): String =
        if (isFa) faExercises[exercise.name]?.tip ?: exercise.tip else exercise.tip

    fun planName(plan: Plan): String =
        if (isFa && plan.id == "full-body-3day") faPlanName else plan.name

    fun planSummary(plan: Plan): String =
        if (isFa && plan.id == "full-body-3day") faPlanSummary else plan.summary

    fun workoutName(workout: Workout): String {
        if (!isFa) return workout.name
        val isDefault = workout.name.isBlank() || workout.name == "Workout ${workout.id}"
        return if (isDefault) "تمرین ${workout.id}" else workout.name
    }

    fun workoutFocus(workout: Workout): String =
        if (isFa) faWorkouts[workout.id]?.second ?: workout.focus else workout.focus

    fun prescription(exercise: ExerciseTemplate): String {
        if (!isFa) return exercise.prescription
        val unit = if (exercise.isTimed) " ثانیه" else ""
        val range = if (exercise.repRangeLow == exercise.repRangeHigh)
            "${digits(exercise.repRangeLow.toString())}$unit"
        else "${digits(exercise.repRangeLow.toString())}–${digits(exercise.repRangeHigh.toString())}$unit"
        return "${digits(exercise.sets.toString())} × $range"
    }

    fun restText(exercise: ExerciseTemplate): String {
        val s = exercise.prescribedRest
        if (!isFa) return exercise.restText
        return if (s % 60 == 0 && s >= 60) "${digits((s / 60).toString())} دقیقه"
        else "${digits(s.toString())} ثانیه"
    }
}

fun ExerciseTemplate.localName(): String =
    if (ContentI18n.isFa) nameFa ?: ContentI18n.exerciseName(name)
    else nameEn ?: name

fun ExerciseTemplate.localNote(): String =
    if (ContentI18n.isFa) noteFa ?: noteEn ?: tip
    else noteEn ?: noteFa ?: tip
fun ExerciseTemplate.localCategory(): String = ContentI18n.category(category)
fun ExerciseTemplate.localForeignCategory(): String = category
fun ExerciseTemplate.localFeel(): String = ContentI18n.feel(this)
fun ExerciseTemplate.localSteps(): List<String> = ContentI18n.steps(this)
fun ExerciseTemplate.localTip(): String = ContentI18n.tip(this)
fun ExerciseTemplate.localPrescription(): String = ContentI18n.prescription(this)
fun ExerciseTemplate.localRestText(): String = ContentI18n.restText(this)

fun Plan.localName(): String = ContentI18n.planName(this)
fun Plan.localSummary(): String = ContentI18n.planSummary(this)
fun Workout.localName(): String = ContentI18n.workoutName(this)
fun Workout.localFocus(): String = ContentI18n.workoutFocus(this)

/** A category tag that may be stored on logged history. */
fun localizeCategory(tag: String): String = ContentI18n.category(tag)

/** An exercise name as stored on logged history. */
fun localizeExerciseName(name: String): String = ContentI18n.exerciseName(name)

/** A workout name as stored on logged history (keeps the A/B/C label). */
fun localizeWorkoutName(workoutID: String, fallback: String): String {
    if (!ContentI18n.isFa) return fallback
    val isDefault = fallback.isBlank() || fallback == "Workout $workoutID"
    return if (isDefault) "تمرین ${workoutID.ifEmpty { fallback }}" else fallback
}

fun localizeDigits(s: String): String = ContentI18n.digits(s)

/** Library entry name in the current language. */
fun localizeLibraryName(item: com.workoutplus.app.data.local.entity.LibraryExercise): String =
    if (ContentI18n.isFa) item.nameFa ?: item.nameEn ?: item.id
    else item.nameEn ?: item.nameFa ?: item.id

/** Library entry note in the current language. */
fun localizeLibraryNote(item: com.workoutplus.app.data.local.entity.LibraryExercise): String? =
    if (ContentI18n.isFa) item.noteFa ?: item.noteEn
    else item.noteEn ?: item.noteFa

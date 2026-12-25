package com.example.data

enum class LogType {
    DAYDREAM_ENTRY,
    EXERCISE_COMPLETE,
    INTERVENTION_USED,
    SLEEP_SESSION
}

enum class ExerciseCategory(val label: String) {
    ALL("Tümü"),
    SENSES("Çevre & Duyular"),
    BREATH("Nefes"),
    INTERVENTION("Zihinsel Müdahale"),
    QUICK("Hızlı")
}

enum class InterventionMethod(
    val title: String,
    val shortTitle: String,
    val description: String,
    val notificationPrompt: String
) {
    GROUNDING_54321(
        title = "5-4-3-2-1 Gerçeklik Çapası",
        shortTitle = "5-4-3-2-1",
        description = "Beş duyunla bulunduğun ortama nazikçe dön.",
        notificationPrompt = "Kısa bir mola: Etrafında şu an gördüğün 2 nesneyi fark et."
    ),
    BREATH_BOX(
        title = "Kutu Nefesi (4-4-4-4)",
        shortTitle = "Kutu Nefesi",
        description = "Eşit aralıklı nefesle zihnini ve nabzını dengele.",
        notificationPrompt = "Bir nefes al: 4 saniye al, 4 saniye tut, sakince bırak."
    ),
    BODY_SCAN(
        title = "Beden & Temas Farkındalığı",
        shortTitle = "Beden Teması",
        description = "Ayak tabanların ve omuzlarındaki fiziksel hisleri yokla.",
        notificationPrompt = "Omuzlarını gevşet ve ayaklarının yere temasını hisset."
    ),
    QUESTION_ANCHOR(
        title = "3 Net Soru Yönlendirmesi",
        shortTitle = "3 Net Soru",
        description = "Zihnini somut gerçekliğe bağlayan sakin sorular.",
        notificationPrompt = "Şu an neredeyim ve önümdeki en küçük gerçek adım ne?"
    ),
    SOUND_ANCHOR(
        title = "Ses Haritası Odağı",
        shortTitle = "Ses Odağı",
        description = "Uzak ve yakın sesleri ayırarak ana yerleş.",
        notificationPrompt = "10 saniye dur ve çevrendeki en uzak sesi duymayı dene."
    );

    companion object {
        fun fromKey(key: String): InterventionMethod =
            entries.firstOrNull { it.name == key } ?: GROUNDING_54321
    }
}

enum class VibrationPattern(val label: String, val pattern: LongArray) {
    GENTLE("Hafif", longArrayOf(0, 120, 140, 90)),
    RHYTHMIC("Ritmik", longArrayOf(0, 90, 110, 90, 110, 160)),
    OFF("Kapalı", longArrayOf());

    companion object {
        fun fromKey(key: String): VibrationPattern =
            entries.firstOrNull { it.name == key } ?: GENTLE
    }
}

enum class ThemeMode(val label: String) {
    DARK("Koyu"),
    LIGHT("Açık"),
    SYSTEM("Sistem");

    companion object {
        fun fromKey(key: String): ThemeMode =
            entries.firstOrNull { it.name == key } ?: DARK
    }
}

enum class AmbientSoundType(
    val title: String,
    val subtitle: String,
    val description: String
) {
    RAIN("Yumuşak Yağmur", "Durağan ve sakinleştirici", "Pencereye vuran hafif yağmur dokusu"),
    OCEAN("Gece Dalgaları", "Ritmik gelgit nefesi", "Yavaşça kıyıya ulaşan dingin dalga döngüsü"),
    BROWN_NOISE("Derin Uyku Sesi", "Zihinsel gürültüyü örter", "Sıcak, kadifemsi düşük frekanslı uğultu"),
    WIND("Akşam Rüzgarı", "Hafif ve ferahlatıcı", "Ağaç yaprakları arasında yumuşak esinti"),
    SINGING_BOWL("Kase Tınısı", "Meditatif harmonik titreşim", "Yavaşça nefes alan sıcak harmonik ton")
}

data class ExerciseStep(
    val title: String,
    val instruction: String,
    val durationSeconds: Int,
    val breathPhase: BreathPhase? = null
)

enum class BreathPhase(val label: String) {
    INHALE("Nefes Al"),
    HOLD("Tut"),
    EXHALE("Nefes Ver"),
    REST("Bekle")
}

data class FocusExercise(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: ExerciseCategory,
    val method: InterventionMethod,
    val totalSeconds: Int,
    val isSleepRoutine: Boolean = false,
    val steps: List<ExerciseStep>
)

data class DayContextOption(val key: String, val label: String)

object DreamBreakerContent {

    val contextOptions = listOf(
        DayContextOption("WORK", "İş / Ders"),
        DayContextOption("FREE", "Boş Zaman"),
        DayContextOption("COMMUTE", "Yolda"),
        DayContextOption("TIRED", "Yorgunluk"),
        DayContextOption("BEDTIME", "Yatak Öncesi"),
        DayContextOption("STRESS", "Gerginlik")
    )

    val supportiveQuotes = listOf(
        "Dikkatini fark ettiğin her an, nazik bir geri dönüş fırsatıdır.",
        "Kendini yargılamak yerine merakla gözlemle ve ana dön.",
        "Büyük değişimler, birkaç saniyelik küçük farkındalıklarla başlar.",
        "Zihin dağılabilir; önemli olan şefkatle buraya yeniden uğramaktır."
    )

    val gentleReminderMessages = listOf(
        "Şu an neredesin? Bir anlığına bulunduğun odayı ve ışığı fark et.",
        "Küçük bir nefes molası: Omuzlarını bırak ve ayaklarının yere değdiğini hisset.",
        "Zihninden biraz uzaklaş; etrafında dokunabileceğin en yakın yüzeyi hisset.",
        "Burada ve şimdi: Dışarıdaki en hafif sesi 5 saniye boyunca dinle.",
        "Hangi düşüncede olursan ol, şu an önündeki tek gerçek ana dönebilirsin.",
        "Nazik hatırlatma: Gözlerini uzak bir noktaya odakla ve 2 derin nefes al."
    )

    val focusExercises: List<FocusExercise> = listOf(
        FocusExercise(
            id = "ex_54321",
            title = "5-4-3-2-1 Gerçeklik Çapası",
            subtitle = "Çevrendeki duyularla ana hızlı dönüş",
            category = ExerciseCategory.SENSES,
            method = InterventionMethod.GROUNDING_54321,
            totalSeconds = 90,
            steps = listOf(
                ExerciseStep("5 Nesne Gör", "Etrafına bak ve renkleriyle birlikte 5 gerçek nesne say.", 20),
                ExerciseStep("4 Dokunuş Hisset", "Elini koyduğun yüzey, kıyafetin, ayak tabanların gibi 4 hissi fark et.", 20),
                ExerciseStep("3 Ses Duy", "Yakından veya uzaktan gelen 3 farklı sesi dikkatle ayır.", 20),
                ExerciseStep("2 Koku Fark Et", "Havadaki kokuyu al veya temiz bir kokuyu hatırla.", 15),
                ExerciseStep("1 Tat / Nefes", "Ağzındaki tadı fark et ve derin bir nefesle ana yerleş.", 15)
            )
        ),
        FocusExercise(
            id = "ex_box_breath",
            title = "Kutu Nefesi",
            subtitle = "4-4-4-4 ritmiyle sakin zihinsel kontrol",
            category = ExerciseCategory.BREATH,
            method = InterventionMethod.BREATH_BOX,
            totalSeconds = 64,
            steps = listOf(
                ExerciseStep("Nefes Al", "Burnundan yavaşça ve sessizce nefes al.", 4, BreathPhase.INHALE),
                ExerciseStep("Tut", "Akciğerlerin dolu haldeyken omuzlarını serbest bırak.", 4, BreathPhase.HOLD),
                ExerciseStep("Nefes Ver", "Ağzından yumuşakça ve eşit hızda bırak.", 4, BreathPhase.EXHALE),
                ExerciseStep("Bekle", "Sakin kal, bir sonraki nefese yumuşakça hazırlan.", 4, BreathPhase.REST),
                ExerciseStep("Nefes Al", "İkinci döngü: Sadece havanın serinliğine odaklan.", 4, BreathPhase.INHALE),
                ExerciseStep("Tut", "Göz kapaklarını ve çeneni gevşet.", 4, BreathPhase.HOLD),
                ExerciseStep("Nefes Ver", "Düşüncelerin nefesle birlikte uzaklaşsın.", 4, BreathPhase.EXHALE),
                ExerciseStep("Bekle", "Kısa bir sessizlik anı.", 4, BreathPhase.REST),
                ExerciseStep("Nefes Al", "Üçüncü döngü: Karnının nazikçe yükselişini izle.", 4, BreathPhase.INHALE),
                ExerciseStep("Tut", "Bulunduğun an güvende ve sade.", 4, BreathPhase.HOLD),
                ExerciseStep("Nefes Ver", "Tüm fazlalıkları bırak.", 4, BreathPhase.EXHALE),
                ExerciseStep("Bekle", "Durağanlığı hisset.", 4, BreathPhase.REST),
                ExerciseStep("Nefes Al", "Son döngü: Taze ve berrak bir dikkat al.", 4, BreathPhase.INHALE),
                ExerciseStep("Tut", "Hafifçe dengede kal.", 4, BreathPhase.HOLD),
                ExerciseStep("Nefes Ver", "Sakince ver ve odaya dön.", 4, BreathPhase.EXHALE),
                ExerciseStep("Bekle", "Hazırsın. Şimdi etrafına bak.", 4, BreathPhase.REST)
            )
        ),
        FocusExercise(
            id = "ex_3_questions",
            title = "3 Net Soru",
            subtitle = "Dikkatini yeniden gerçek hayata çevir",
            category = ExerciseCategory.INTERVENTION,
            method = InterventionMethod.QUESTION_ANCHOR,
            totalSeconds = 45,
            steps = listOf(
                ExerciseStep("1. Şu an neredeyim?", "İçinden bulunduğun yeri, zamanı ve oturma pozisyonunu netleştir.", 15),
                ExerciseStep("2. Şu an ne yapıyorum?", "Gerçek dünyada yarım kalan veya önündeki işi adlandır.", 15),
                ExerciseStep("3. En küçük sonraki adım?", "Önümüzdeki 2 dakika içinde yapabileceğin tek bir basit hareket seç.", 15)
            )
        ),
        FocusExercise(
            id = "ex_sound_map",
            title = "Ses Haritası",
            subtitle = "İşitme duyunla zihnini odada topla",
            category = ExerciseCategory.SENSES,
            method = InterventionMethod.SOUND_ANCHOR,
            totalSeconds = 60,
            steps = listOf(
                ExerciseStep("En Uzak Ses", "Gözlerini yarı kapat. Dışarıdan gelen en uzak sesi yakalamaya çalış.", 20),
                ExerciseStep("Odadaki Sesler", "Saat, cihaz, kumaş veya rüzgar gibi orta mesafe seslerini say.", 20),
                ExerciseStep("Kendi Nefesin", "Şimdi en yakın sese, yani kendi sakin nefes ritmine odaklan.", 20)
            )
        ),
        FocusExercise(
            id = "ex_body_ground",
            title = "Ayak Tabanı & Beden Teması",
            subtitle = "Yerçekimini hissederek somut ana bağlan",
            category = ExerciseCategory.INTERVENTION,
            method = InterventionMethod.BODY_SCAN,
            totalSeconds = 60,
            steps = listOf(
                ExerciseStep("Ayaklarını Bastır", "Ayak tabanlarını yere sağlamca yerleştir ve ağırlığını hisset.", 15),
                ExerciseStep("Omuzları Düşür", "Omuzlarını kulaklarından uzaklaştırıp aşağıya doğru serbest bırak.", 15),
                ExerciseStep("Ellerin Isısı", "Avuç içlerini hafifçe birbirine sürtüp sıcaklığı fark et.", 15),
                ExerciseStep("Dik Duruş", "Omurganı nazikçe dikleştir ve etrafındaki ışığı fark et.", 15)
            )
        ),
        FocusExercise(
            id = "ex_quick_object",
            title = "Hızlı Nesne İncelemesi",
            subtitle = "Önündeki bir eşyayı merakla keşfet",
            category = ExerciseCategory.QUICK,
            method = InterventionMethod.GROUNDING_54321,
            totalSeconds = 35,
            steps = listOf(
                ExerciseStep("Bir Nesne Seç", "Elinin altındaki herhangi bir eşyayı al veya gözünle seç.", 10),
                ExerciseStep("Doku ve Işık", "Kenarlarını, ışığın düştüğü yerleri ve yüzey pürüzünü incele.", 15),
                ExerciseStep("Kısa Not Al", "Bu nesnenin rengini ve ağırlığını içinden tarif et.", 10)
            )
        ),
        FocusExercise(
            id = "ex_quick_touch",
            title = "Soğuk Dokunuş Sıfırlaması",
            subtitle = "Anlık zihinsel sis için 30 saniyelik canlanma",
            category = ExerciseCategory.QUICK,
            method = InterventionMethod.BODY_SCAN,
            totalSeconds = 30,
            steps = listOf(
                ExerciseStep("Serin Bir Yüzey", "Ellerini serin bir masa, bardak veya suya dokundur.", 15),
                ExerciseStep("Net Odak", "Serinliğin parmak uçlarındaki hissini 15 saniye sadece izle.", 15)
            )
        ),
        FocusExercise(
            id = "ex_478",
            title = "4-7-8 Sakinleşme Nefesi",
            subtitle = "Zihinsel yoğunluğu yumuşatan ritmik nefes",
            category = ExerciseCategory.BREATH,
            method = InterventionMethod.BREATH_BOX,
            totalSeconds = 76,
            steps = listOf(
                ExerciseStep("Nefes Al", "Burnundan sessizce 4 saniye nefes al.", 4, BreathPhase.INHALE),
                ExerciseStep("Tut", "Nefesini zorlanmadan 7 saniye tut.", 7, BreathPhase.HOLD),
                ExerciseStep("Yavaşça Ver", "Ağzından uzun ve yumuşak şekilde 8 saniyede bırak.", 8, BreathPhase.EXHALE),
                ExerciseStep("Nefes Al", "İkinci tur: Yumuşakça doldur.", 4, BreathPhase.INHALE),
                ExerciseStep("Tut", "Omuzlarını gevşeterek tut.", 7, BreathPhase.HOLD),
                ExerciseStep("Yavaşça Ver", "Tüm gerilim nefesle çıksın.", 8, BreathPhase.EXHALE),
                ExerciseStep("Nefes Al", "Üçüncü tur: Sakin ve düzenli.", 4, BreathPhase.INHALE),
                ExerciseStep("Tut", "Sessiz bir an.", 7, BreathPhase.HOLD),
                ExerciseStep("Yavaşça Ver", "Yavaşça bırak ve gevşe.", 8, BreathPhase.EXHALE),
                ExerciseStep("Nefes Al", "Son tur: Berrak bir nefes.", 4, BreathPhase.INHALE),
                ExerciseStep("Tut", "Dengede kal.", 7, BreathPhase.HOLD),
                ExerciseStep("Yavaşça Ver", "Sakince bitir ve gözlerini odakla.", 8, BreathPhase.EXHALE)
            )
        )
    )

    val sleepRoutines: List<FocusExercise> = listOf(
        FocusExercise(
            id = "sleep_pmr",
            title = "Progresif Kas Gevşetme",
            subtitle = "Ayaklardan yüze bedendeki gerginliği bırak",
            category = ExerciseCategory.BREATH,
            method = InterventionMethod.BODY_SCAN,
            totalSeconds = 120,
            isSleepRoutine = true,
            steps = listOf(
                ExerciseStep("Ayaklar ve Bacaklar", "Ayak parmaklarını 5 saniye hafifçe sık, sonra tamamen yatağa bırak.", 25),
                ExerciseStep("Bel ve Karın", "Karnını nazikçe kas ve nefes verirken tüm ağırlığını serbest bırak.", 25),
                ExerciseStep("Omuzlar ve Eller", "Yumruklarını hafifçe sık, omuzlarını yukarı çek ve ağırlaşarak bırak.", 25),
                ExerciseStep("Çene ve Alın", "Dilini damaktan indir, kaşlarının arasını yumuşat ve gevşe.", 25),
                ExerciseStep("Tam Dinlenme", "Artık hiçbir şeyi kontrol etmen gerekmiyor. Sadece nefesini izle.", 20)
            )
        ),
        FocusExercise(
            id = "sleep_46_breath",
            title = "Yavaşlayan 4-6 Gece Nefesi",
            subtitle = "Uzun nefes verişle uykuya yumuşak geçiş",
            category = ExerciseCategory.BREATH,
            method = InterventionMethod.BREATH_BOX,
            totalSeconds = 80,
            isSleepRoutine = true,
            steps = listOf(
                ExerciseStep("Nefes Al", "Yavaşça burnundan al.", 4, BreathPhase.INHALE),
                ExerciseStep("Uzun Bırak", "Daha uzun ve sakin şekilde ver.", 6, BreathPhase.EXHALE),
                ExerciseStep("Nefes Al", "Yumuşakça al, göğsün rahatça genişlesin.", 4, BreathPhase.INHALE),
                ExerciseStep("Uzun Bırak", "Yatağa biraz daha ağırlaş.", 6, BreathPhase.EXHALE),
                ExerciseStep("Nefes Al", "Günün gürültüsü dışarıda kalsın.", 4, BreathPhase.INHALE),
                ExerciseStep("Uzun Bırak", "Düşünceleri yarına ertele.", 6, BreathPhase.EXHALE),
                ExerciseStep("Nefes Al", "Sadece sakin ritim.", 4, BreathPhase.INHALE),
                ExerciseStep("Uzun Bırak", "Hafifçe uykuya doğru süzül.", 6, BreathPhase.EXHALE),
                ExerciseStep("Nefes Al", "Sessiz ve dingin.", 4, BreathPhase.INHALE),
                ExerciseStep("Uzun Bırak", "İyi geceler.", 6, BreathPhase.EXHALE),
                ExerciseStep("Nefes Al", "Derin rahatlama.", 4, BreathPhase.INHALE),
                ExerciseStep("Uzun Bırak", "Tamamen gevşe.", 6, BreathPhase.EXHALE),
                ExerciseStep("Nefes Al", "Sakin bir nefes daha.", 4, BreathPhase.INHALE),
                ExerciseStep("Uzun Bırak", "Gece sessiz ve huzurlu.", 6, BreathPhase.EXHALE),
                ExerciseStep("Nefes Al", "Son yavaş nefes.", 4, BreathPhase.INHALE),
                ExerciseStep("Uzun Bırak", "Gözlerini kapalı tut ve dinlen.", 6, BreathPhase.EXHALE)
            )
        ),
        FocusExercise(
            id = "sleep_thought_park",
            title = "Gün Sonu Zihin Boşaltma",
            subtitle = "Tekrarlayan senaryoları nazikçe kenara bırak",
            category = ExerciseCategory.INTERVENTION,
            method = InterventionMethod.QUESTION_ANCHOR,
            totalSeconds = 90,
            isSleepRoutine = true,
            steps = listOf(
                ExerciseStep("Bugünü Kapat", "Bugün olan 1 küçük olumlu anı veya çabanı fark et.", 25),
                ExerciseStep("Düşünceleri Park Et", "Açıkta kalan senaryoları zihninde bir deftere yazıp kapattığını hayal et.", 25),
                ExerciseStep("Yastığın Hissi", "Başının yastıktaki ağırlığını ve battaniyenin sıcaklığını hisset.", 20),
                ExerciseStep("Sessiz Bekleyiş", "Sabah her şey daha net olacak. Şimdi sadece dinlenme zamanı.", 20)
            )
        )
    )

    val allExercises: List<FocusExercise> = focusExercises + sleepRoutines

    fun findExercise(id: String): FocusExercise? = allExercises.firstOrNull { it.id == id }

    fun defaultExerciseForMethod(method: InterventionMethod): FocusExercise =
        focusExercises.firstOrNull { it.method == method } ?: focusExercises.first()
}

fun formatMinutesToTime(totalMinutes: Int): String {
    val safe = ((totalMinutes % 1440) + 1440) % 1440
    val h = safe / 60
    val m = safe % 60
    return "%02d:%02d".format(h, m)
}

fun formatDurationMMSS(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return "%02d:%02d".format(m, s)
}

fun isMinuteInWindow(minute: Int, startMinute: Int, endMinute: Int): Boolean {
    return if (startMinute <= endMinute) {
        minute in startMinute until endMinute
    } else {
        // Crosses midnight (e.g. 23:00 to 07:00)
        minute >= startMinute || minute < endMinute
    }
}

fun dayBitForCalendarDay(calendarDayOfWeek: Int): Int {
    // Calendar.MONDAY = 2 .. SATURDAY = 7, SUNDAY = 1 -> bits 0..6 (Mon..Sun)
    val index = when (calendarDayOfWeek) {
        java.util.Calendar.MONDAY -> 0
        java.util.Calendar.TUESDAY -> 1
        java.util.Calendar.WEDNESDAY -> 2
        java.util.Calendar.THURSDAY -> 3
        java.util.Calendar.FRIDAY -> 4
        java.util.Calendar.SATURDAY -> 5
        java.util.Calendar.SUNDAY -> 6
        else -> 0
    }
    return 1 shl index
}

fun formatDaysMask(mask: Int): String {
    if (mask == 0b1111111) return "Her gün"
    if (mask == 0b0011111) return "Hafta içi"
    if (mask == 0b1100000) return "Hafta sonu"
    val labels = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    return labels.filterIndexed { idx, _ -> (mask and (1 shl idx)) != 0 }
        .joinToString(", ")
        .ifEmpty { "Gün seçilmedi" }
}

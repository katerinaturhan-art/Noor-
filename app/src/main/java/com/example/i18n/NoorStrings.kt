package com.example.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.ContentCategory
import com.example.data.model.ContentType
import com.example.data.model.HighLatitudeRule
import com.example.data.model.PrayerName
import com.example.data.model.ThemeMode

enum class AppLanguage(val code: String, val label: String, val nativeName: String) {
    RU("ru", "RU", "Русский"),
    TR("tr", "TR", "Türkçe"),
    EN("en", "EN", "English");

    companion object {
        fun fromCode(code: String): AppLanguage = entries.find { it.code == code } ?: RU
    }
}

data class NoorStrings(
    val language: AppLanguage,
    // Bottom Navigation
    val navHome: String,
    val navPrayer: String,
    val navDhikr: String,
    val navLibrary: String,
    val navCycle: String,
    // Home
    val greeting: String,
    val nextPrayerLabel: String,
    val tomorrowPrefix: String,
    val inCountdown: (String) -> String,
    val prayersToday: String,
    val prayersTodaySubtitle: String,
    val prayersHaidSubtitle: String,
    val openFullSchedule: String,
    val weeklyRhythm: String,
    val haidCountedAsFive: String,
    val hadithOfDay: String,
    val duaOfDay: String,
    val articleOfDay: String,
    val readArticle: String,
    val minRead: (Int) -> String,
    val quickTasbih: String,
    val quickTodayCount: (Int) -> String,
    val quickCycle: String,
    val quickPauseDay: String,
    val quickCycleDay: (Int) -> String,
    val quickCalendar: String,
    val quickRead: String,
    val quickReadSub: String,
    // Menstruation / Prayer
    val haidBannerActiveTitle: String,
    val haidBannerIdleTitle: String,
    val haidBannerActiveDesc: String,
    val haidBannerIdleDesc: String,
    val nextBadge: String,
    val excusedHaidLabel: String,
    // Prayer Screen
    val prayerScreenTitle: String,
    val prayerScreenSub: String,
    val gpsLabel: String,
    val manualLabel: String,
    val btnLocation: String,
    val btnCity: String,
    val methodAndMadhhab: String,
    val btnChange: String,
    val scheduleAndReminders: String,
    val scheduleHint: String,
    val chooseCityTitle: String,
    val chooseCitySub: String,
    val calcMethodTitle: String,
    val asrMadhhabTitle: String,
    val highLatTitle: String,
    val qiblaTitle: String,
    val northDeg: (Int) -> String,
    val qiblaLiveSub: (String) -> String,
    val qiblaStaticSub: (String) -> String,
    val northShort: String,
    val hanafiShort: String,
    val shafiiShort: String,
    // Dhikr Screen
    val dhikrKicker: String,
    val dhikrTitle: String,
    val ofTarget: (Int) -> String,
    val noLimit: String,
    val tapHint: String,
    val statToday: String,
    val statCycles: String,
    val statTotal: String,
    val selectedAdhkarTitle: String,
    val selectedAdhkarSub: String,
    // Library Screen
    val libraryKicker: String,
    val libraryTitle: String,
    val librarySub: String,
    val searchPlaceholder: String,
    val filterAll: String,
    val savedCount: (Int) -> String,
    val emptyTitle: String,
    val emptySub: String,
    val repeatCount: (Int) -> String,
    val reflectionTitle: String,
    val sourceLabel: (String) -> String,
    val shareTitle: String,
    val shareFooter: String,
    // Cycle Screen
    val cycleKicker: String,
    val cycleTitle: String,
    val cycleSub: String,
    val cycleNowPause: String,
    val cycleNowRegular: String,
    val cycleStatusPrayersCredited: String,
    val cycleStatusDay: (Int) -> String,
    val cycleStatusEmpty: String,
    val cycleHintPause: String,
    val cycleHintNext: (Int) -> String,
    val cycleHintTap: String,
    val btnRemoveHaid: String,
    val btnTodayHaid: String,
    val btnAboutHaid: String,
    val legendHaid: String,
    val legendFast: String,
    val worship7Days: String,
    val worship7DaysSub: String,
    val qadaTitle: String,
    val qadaSub: String,
    val qadaFasts: String,
    val qadaFastsSub: String,
    val qadaPrayers: String,
    val qadaPrayersSub: String,
    val sheetHaidMarked: String,
    val sheetHaidBtn: String,
    val sheetFastMarked: String,
    val sheetFastBtn: String,
    val sheetHaidNote: String,
    val noteLabel: String,
    val btnSave: String,
    // Settings & Design Preview
    val settingsTitle: String,
    val languageTitle: String,
    val appearanceTitle: String,
    val iconPreviewTitle: String,
    val iconPreviewSub: String,
    val iconSquircle: String,
    val iconCircle: String,
    val iconRounded: String,
    val paletteTitle: String,
    val cycleLenTitle: String,
    val periodLenTitle: String,
    val daysUnit: (Int) -> String,
    val privacyNote: String,
    // Toast / Snackbar
    val msgHaidCredited: String,
    val msgHaidDayMarked: String,
    val msgHaidDayRemoved: String,
    val msgCitySelected: (String) -> String,
    val msgGpsUpdated: (String) -> String,
    val msgGpsFailed: String,
    val msgReminderOn: (String) -> String,
    val msgReminderOff: (String) -> String,
    // Calendar data
    val weekdaysShort: List<String>,
    val weekdaysFull: List<String>,
    val gregorianMonthsNom: List<String>,
    val gregorianMonthsGen: List<String>,
    val hijriMonthsGen: List<String>,
    val hijriYearSuffix: String,
    // Domain label resolvers
    val countdownFmt: (Long, Long, Long) -> String,
    val prayerTitle: (PrayerName) -> String,
    val methodTitle: (CalculationMethod) -> String,
    val asrTitle: (AsrMethod) -> String,
    val highLatLabel: (HighLatitudeRule) -> String,
    val themeTitle: (ThemeMode) -> String,
    val contentTypeTitle: (ContentType) -> String,
    val categoryTitle: (ContentCategory) -> String
)

val LocalNoorStrings = staticCompositionLocalOf { RussianStrings }

fun stringsFor(language: AppLanguage): NoorStrings = when (language) {
    AppLanguage.RU -> RussianStrings
    AppLanguage.TR -> TurkishStrings
    AppLanguage.EN -> EnglishStrings
}

val RussianStrings = NoorStrings(
    language = AppLanguage.RU,
    navHome = "Главная",
    navPrayer = "Намаз",
    navDhikr = "Зикр",
    navLibrary = "Чтение",
    navCycle = "Цикл",
    greeting = "Ассаляму алейкум",
    nextPrayerLabel = "Следующий намаз",
    tomorrowPrefix = "Завтра",
    inCountdown = { "Через $it" },
    prayersToday = "Намазы сегодня",
    prayersTodaySubtitle = "Нажмите на намаз, чтобы отметить выполнение",
    prayersHaidSubtitle = "Отмечен хайд — все молитвы засчитаны с милостью",
    openFullSchedule = "Полное расписание, Кибла и напоминания",
    weeklyRhythm = "Ритм недели",
    haidCountedAsFive = "Дни хайда засчитаны как 5/5",
    hadithOfDay = "Хадис дня",
    duaOfDay = "Дуа дня",
    articleOfDay = "Статья дня",
    readArticle = "Читать статью",
    minRead = { "$it мин чтения" },
    quickTasbih = "Тасбих",
    quickTodayCount = { "$it сегодня" },
    quickCycle = "Цикл",
    quickPauseDay = "День паузы",
    quickCycleDay = { "$it-й день" },
    quickCalendar = "Календарь",
    quickRead = "Чтение",
    quickReadSub = "Хадисы и стиль",
    haidBannerActiveTitle = "День хайда — намазы засчитаны",
    haidBannerIdleTitle = "Отметить день менструации",
    haidBannerActiveDesc = "По милости Всевышнего пауза не снижает ваш прогресс (5/5).",
    haidBannerIdleDesc = "В дни паузы все 5 намазов считаются выполненными.",
    nextBadge = "Следующий",
    excusedHaidLabel = "Засчитан · хайд",
    prayerScreenTitle = "Время намаза",
    prayerScreenSub = "Расчёт по геолокации, методу и напоминаниям",
    gpsLabel = "По GPS",
    manualLabel = "Выбран вручную",
    btnLocation = "Геолокация",
    btnCity = "Город",
    methodAndMadhhab = "Метод расчёта и мазхаб",
    btnChange = "Изменить",
    scheduleAndReminders = "Расписание и напоминания",
    scheduleHint = "Отметьте намаз слева или включите уведомление справа",
    chooseCityTitle = "Выберите город",
    chooseCitySub = "Точные координаты для расчёта намаза и Киблы",
    calcMethodTitle = "Метод расчёта",
    asrMadhhabTitle = "Мазхаб для Асра",
    highLatTitle = "Правило для высоких широт",
    qiblaTitle = "Направление Киблы",
    northDeg = { "$it° от севера" },
    qiblaLiveSub = { "Живой компас активен · $it" },
    qiblaStaticSub = { "Азимут на Каабу из г. $it. Поверните телефон для калибровки." },
    northShort = "С",
    hanafiShort = "Ханафи",
    shafiiShort = "Шафии",
    dhikrKicker = "Поминание Всевышнего",
    dhikrTitle = "Зикр и тасбих",
    ofTarget = { "из $it" },
    noLimit = "без лимита",
    tapHint = "Коснитесь",
    statToday = "Сегодня",
    statCycles = "Кругов",
    statTotal = "Всего",
    selectedAdhkarTitle = "Избранные азкары и дуа",
    selectedAdhkarSub = "Можно читать и в дни хайда без омовения",
    libraryKicker = "Вдохновение на каждый день",
    libraryTitle = "Чтение и польза",
    librarySub = "Хадисы, дуа, исламский образ жизни, мода и саморазвитие",
    searchPlaceholder = "Поиск по хадисам, дуа и статьям…",
    filterAll = "Всё",
    savedCount = { "Избранное ($it)" },
    emptyTitle = "Пока ничего не найдено",
    emptySub = "Попробуйте сбросить фильтр или изменить запрос",
    repeatCount = { "Повторить ×$it" },
    reflectionTitle = "Мысль на сегодня",
    sourceLabel = { "Источник: $it" },
    shareTitle = "Поделиться",
    shareFooter = "Из приложения Noor",
    cycleKicker = "Приватные локальные данные",
    cycleTitle = "Женский календарь",
    cycleSub = "Бережный учёт цикла, поста и поклонения по Хиджре",
    cycleNowPause = "Сейчас дни паузы (хайд)",
    cycleNowRegular = "Обычные дни",
    cycleStatusPrayersCredited = "Намазы засчитаны (5/5)",
    cycleStatusDay = { "$it-й день цикла" },
    cycleStatusEmpty = "Отметьте первый день",
    cycleHintPause = "Зикр, дуа и слушание Корана доступны в любое время",
    cycleHintNext = { "Ожидаемое начало через ~$it дн." },
    cycleHintTap = "Нажмите на любой день в календаре ниже",
    btnRemoveHaid = "Снять хайд",
    btnTodayHaid = "Сегодня хайд",
    btnAboutHaid = "О днях хайда",
    legendHaid = "Хайд (5/5 засчитано)",
    legendFast = "Пост",
    worship7Days = "Поклонение за 7 дней",
    worship7DaysSub = "Отмеченные дни менструации считаются выполненными полностью",
    qadaTitle = "Счётчик возмещения (Када)",
    qadaSub = "Ведите спокойный учёт пропущенных постов и намазов",
    qadaFasts = "Посты (ураза)",
    qadaFastsSub = "Пропущенные дни Рамадана",
    qadaPrayers = "Намазы",
    qadaPrayersSub = "Обязательные молитвы для восполнения",
    sheetHaidMarked = "Хайд отмечен",
    sheetHaidBtn = "День хайда",
    sheetFastMarked = "Пост отмечен",
    sheetFastBtn = "Пост",
    sheetHaidNote = "В этот день все 5 намазов автоматически засчитаны в вашем прогрессе.",
    noteLabel = "Заметка о самочувствии",
    btnSave = "Сохранить",
    settingsTitle = "Настройки Noor",
    languageTitle = "Язык приложения",
    appearanceTitle = "Оформление",
    iconPreviewTitle = "Оформление и иконка Noor",
    iconPreviewSub = "Так иконка выглядит на разных экранах Android",
    iconSquircle = "Сквиркл",
    iconCircle = "Круг",
    iconRounded = "Квадрат",
    paletteTitle = "Палитра: шалфей, пергамент, терракота и золото",
    cycleLenTitle = "Средняя длина цикла",
    periodLenTitle = "Средняя длительность хайда",
    daysUnit = { "$it дн." },
    privacyNote = "Ваши личные отметки цикла, намазов и зикра хранятся только на этом устройстве и никуда не передаются.",
    msgHaidCredited = "В дни хайда все намазы автоматически засчитаны",
    msgHaidDayMarked = "День отмечен как хайд — все 5 намазов засчитаны",
    msgHaidDayRemoved = "Отметка хайда снята",
    msgCitySelected = { "Выбран город: $it" },
    msgGpsUpdated = { "Геолокация обновлена: $it" },
    msgGpsFailed = "Не удалось получить координаты — выберите город вручную",
    msgReminderOn = { "Напоминание для $it включено" },
    msgReminderOff = { "Напоминание для $it выключено" },
    weekdaysShort = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"),
    weekdaysFull = listOf("Воскресенье", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота"),
    gregorianMonthsNom = listOf("Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"),
    gregorianMonthsGen = listOf("января", "февраля", "марта", "апреля", "мая", "июня", "июля", "августа", "сентября", "октября", "ноября", "декабря"),
    hijriMonthsGen = listOf("мухаррама", "сафара", "раби уль-авваль", "раби ус-сани", "джумада уль-уля", "джумада уль-ахира", "раджаба", "шаабана", "рамадана", "шавваля", "зуль-каада", "зуль-хиджа"),
    hijriYearSuffix = "г. х.",
    countdownFmt = { h, m, s -> if (h > 0) "%d ч %02d мин %02d с".format(h, m, s) else "%02d мин %02d с".format(m, s) },
    prayerTitle = { it.titleRu },
    methodTitle = { it.titleRu },
    asrTitle = { it.titleRu },
    highLatLabel = { it.titleRu },
    themeTitle = {
        when (it) {
            ThemeMode.SYSTEM -> "Авто"
            ThemeMode.LIGHT -> "Дневной"
            ThemeMode.DARK -> "Ночной"
        }
    },
    contentTypeTitle = { it.titleRu },
    categoryTitle = { it.titleRu }
)

val TurkishStrings = NoorStrings(
    language = AppLanguage.TR,
    navHome = "Ana Sayfa",
    navPrayer = "Namaz",
    navDhikr = "Zikir",
    navLibrary = "Okuma",
    navCycle = "Döngü",
    greeting = "Esselamu aleyküm",
    nextPrayerLabel = "Sıradaki namaz",
    tomorrowPrefix = "Yarın",
    inCountdown = { "$it kaldı" },
    prayersToday = "Bugünkü namazlar",
    prayersTodaySubtitle = "Kıldığınız namazı işaretlemek için dokunun",
    prayersHaidSubtitle = "Hayız günü — tüm namazlar rahmetle tamamlanmış sayıldı",
    openFullSchedule = "Tüm vakitler, Kıble ve hatırlatıcılar",
    weeklyRhythm = "Haftalık ritim",
    haidCountedAsFive = "Hayız günleri 5/5 olarak sayılır",
    hadithOfDay = "Günün hadisi",
    duaOfDay = "Günün duası",
    articleOfDay = "Günün yazısı",
    readArticle = "Yazıyı oku",
    minRead = { "$it dk okuma" },
    quickTasbih = "Tesbih",
    quickTodayCount = { "Bugün $it" },
    quickCycle = "Döngü",
    quickPauseDay = "Ara günü",
    quickCycleDay = { "$it. gün" },
    quickCalendar = "Takvim",
    quickRead = "Okuma",
    quickReadSub = "Hadis ve stil",
    haidBannerActiveTitle = "Hayız günü — namazlar sayıldı",
    haidBannerIdleTitle = "Regl (hayız) gününü işaretle",
    haidBannerActiveDesc = "Allah'ın rahmetiyle bu ara ilerlemenizi düşürmez (5/5).",
    haidBannerIdleDesc = "Ara günlerinde 5 vakit namaz tamamlanmış sayılır.",
    nextBadge = "Sıradaki",
    excusedHaidLabel = "Sayıldı · hayız",
    prayerScreenTitle = "Namaz Vakitleri",
    prayerScreenSub = "Konum, hesaplama yöntemi ve hatırlatıcılar",
    gpsLabel = "GPS ile",
    manualLabel = "Elle seçildi",
    btnLocation = "Konum",
    btnCity = "Şehir",
    methodAndMadhhab = "Hesaplama yöntemi ve mezhep",
    btnChange = "Değiştir",
    scheduleAndReminders = "Vakitler ve hatırlatıcılar",
    scheduleHint = "Soldan namazı işaretleyin, sağdan bildirimi açın",
    chooseCityTitle = "Şehir seçin",
    chooseCitySub = "Namaz ve Kıble hesabı için doğru koordinatlar",
    calcMethodTitle = "Hesaplama yöntemi",
    asrMadhhabTitle = "İkindi (Asr) mezhebi",
    highLatTitle = "Yüksek enlem kuralı",
    qiblaTitle = "Kıble Yönü",
    northDeg = { "Kuzeyden $it°" },
    qiblaLiveSub = { "Canlı pusula aktif · $it" },
    qiblaStaticSub = { "$it için Kâbe açısı. Kalibrasyon için telefonu çevirin." },
    northShort = "K",
    hanafiShort = "Hanefi",
    shafiiShort = "Şafii",
    dhikrKicker = "Zikir ve huzur",
    dhikrTitle = "Zikir ve Tesbih",
    ofTarget = { "/ $it" },
    noLimit = "sınırsız",
    tapHint = "Dokunun",
    statToday = "Bugün",
    statCycles = "Tur",
    statTotal = "Toplam",
    selectedAdhkarTitle = "Seçkin zikirler ve dualar",
    selectedAdhkarSub = "Hayız günlerinde abdestsiz de okunabilir",
    libraryKicker = "Her gün için ilham",
    libraryTitle = "Okuma ve Fayda",
    librarySub = "Hadisler, dualar, İslami yaşam, tesettür modası ve kişisel gelişim",
    searchPlaceholder = "Hadis, dua ve yazılarda ara…",
    filterAll = "Tümü",
    savedCount = { "Kaydedilenler ($it)" },
    emptyTitle = "Sonuç bulunamadı",
    emptySub = "Filtreyi sıfırlayın veya farklı bir kelime deneyin",
    repeatCount = { "×$it tekrar" },
    reflectionTitle = "Bugünün notu",
    sourceLabel = { "Kaynak: $it" },
    shareTitle = "Paylaş",
    shareFooter = "Noor uygulamasından",
    cycleKicker = "Cihazda gizli veriler",
    cycleTitle = "Kadın Takvimi",
    cycleSub = "Hicri takvim eşliğinde döngü, oruç ve ibadet takibi",
    cycleNowPause = "Şu an ara günleri (hayız)",
    cycleNowRegular = "Normal günler",
    cycleStatusPrayersCredited = "Namazlar sayıldı (5/5)",
    cycleStatusDay = { "Döngünün $it. günü" },
    cycleStatusEmpty = "İlk günü işaretleyin",
    cycleHintPause = "Zikir, dua ve Kur'an dinlemek her zaman serbesttir",
    cycleHintNext = { "Tahmini başlangıç ~$it gün sonra" },
    cycleHintTap = "Aşağıdaki takvimde herhangi bir güne dokunun",
    btnRemoveHaid = "Hayızı kaldır",
    btnTodayHaid = "Bugün hayız",
    btnAboutHaid = "Hayız günleri",
    legendHaid = "Hayız (5/5 sayılır)",
    legendFast = "Oruç",
    worship7Days = "7 günlük ibadet",
    worship7DaysSub = "İşaretlenen hayız günleri tam olarak sayılır",
    qadaTitle = "Kaza Sayacı",
    qadaSub = "Eksik oruç ve namazlarınızı huzurla takip edin",
    qadaFasts = "Oruç",
    qadaFastsSub = "Kaza edilecek Ramazan günleri",
    qadaPrayers = "Namaz",
    qadaPrayersSub = "Kaza edilecek farz namazlar",
    sheetHaidMarked = "Hayız işaretli",
    sheetHaidBtn = "Hayız günü",
    sheetFastMarked = "Oruç işaretli",
    sheetFastBtn = "Oruç",
    sheetHaidNote = "Bu günde 5 vakit namaz ilerlemenizde otomatik olarak tamamlanmış sayılır.",
    noteLabel = "Ruh hali / not",
    btnSave = "Kaydet",
    settingsTitle = "Noor Ayarları",
    languageTitle = "Uygulama dili",
    appearanceTitle = "Tema",
    iconPreviewTitle = "Noor simgesi ve görünüm",
    iconPreviewSub = "Uygulama simgesinin farklı Android şekillerinde görünümü",
    iconSquircle = "Yumuşak",
    iconCircle = "Daire",
    iconRounded = "Kare",
    paletteTitle = "Palet: adaçayı, parşömen, terrakota ve altın",
    cycleLenTitle = "Ortalama döngü süresi",
    periodLenTitle = "Ortalama hayız süresi",
    daysUnit = { "$it gün" },
    privacyNote = "Döngü, namaz ve zikir kayıtlarınız yalnızca bu cihazda saklanır ve paylaşılmaz.",
    msgHaidCredited = "Hayız günlerinde tüm namazlar otomatik olarak sayılır",
    msgHaidDayMarked = "Hayız günü işaretlendi — 5 namaz sayıldı",
    msgHaidDayRemoved = "Hayız işareti kaldırıldı",
    msgCitySelected = { "Seçilen şehir: $it" },
    msgGpsUpdated = { "Konum güncellendi: $it" },
    msgGpsFailed = "Konum alınamadı — lütfen şehri elle seçin",
    msgReminderOn = { "$it hatırlatıcısı açıldı" },
    msgReminderOff = { "$it hatırlatıcısı kapatıldı" },
    weekdaysShort = listOf("Pt", "Sa", "Ça", "Pe", "Cu", "Ct", "Pa"),
    weekdaysFull = listOf("Pazar", "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi"),
    gregorianMonthsNom = listOf("Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran", "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"),
    gregorianMonthsGen = listOf("Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran", "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"),
    hijriMonthsGen = listOf("Muharrem", "Safer", "Rebiülevvel", "Rebiülahir", "Cemaziyelevvel", "Cemaziyelahir", "Recep", "Şaban", "Ramazan", "Şevval", "Zilkade", "Zilhicce"),
    hijriYearSuffix = "H.",
    countdownFmt = { h, m, s -> if (h > 0) "%d sa %02d dk %02d sn".format(h, m, s) else "%02d dk %02d sn".format(m, s) },
    prayerTitle = {
        when (it) {
            PrayerName.FAJR -> "İmsak / Sabah"
            PrayerName.SUNRISE -> "Güneş"
            PrayerName.DHUHR -> "Öğle"
            PrayerName.ASR -> "İkindi"
            PrayerName.MAGHRIB -> "Akşam"
            PrayerName.ISHA -> "Yatsı"
        }
    },
    methodTitle = {
        when (it) {
            CalculationMethod.DUM_RF -> "DUM RF (16° / 15°)"
            CalculationMethod.MWL -> "Dünya İslam Birliği (18° / 17°)"
            CalculationMethod.ISNA -> "Kuzey Amerika, ISNA (15° / 15°)"
            CalculationMethod.UMM_AL_QURA -> "Ümmü'l-Kura, Mekke (18.5° / 90 dk)"
            CalculationMethod.EGYPT -> "Mısır Genel Kurumu (19.5° / 17.5°)"
            CalculationMethod.KARACHI -> "Karaçi Üniversitesi (18° / 18°)"
            CalculationMethod.DIYANET -> "Diyanet, Türkiye (18° / 17°)"
        }
    },
    asrTitle = {
        when (it) {
            AsrMethod.SHAFII -> "Şafii, Maliki, Hanbeli"
            AsrMethod.HANAFI -> "Hanefi"
        }
    },
    highLatLabel = {
        when (it) {
            HighLatitudeRule.MIDDLE_OF_NIGHT -> "Gecenin yarısı"
            HighLatitudeRule.ONE_SEVENTH -> "Gecenin 1/7'si"
            HighLatitudeRule.ANGLE_BASED -> "Açı bazlı"
        }
    },
    themeTitle = {
        when (it) {
            ThemeMode.SYSTEM -> "Otomatik"
            ThemeMode.LIGHT -> "Gündüz"
            ThemeMode.DARK -> "Gece"
        }
    },
    contentTypeTitle = {
        when (it) {
            ContentType.HADITH -> "Hadisler"
            ContentType.DUA -> "Dualar"
            ContentType.ARTICLE -> "Yazılar"
        }
    },
    categoryTitle = {
        when (it) {
            ContentCategory.ALL -> "Tümü"
            ContentCategory.LIFESTYLE -> "Yaşam"
            ContentCategory.MODEST_FASHION -> "Moda"
            ContentCategory.SELF_DEV -> "Gelişim"
            ContentCategory.MORNING -> "Sabah"
            ContentCategory.EVENING -> "Akşam"
            ContentCategory.PEACE -> "Huzur"
            ContentCategory.FAMILY -> "Aile"
            ContentCategory.HAID -> "Hayız"
        }
    }
)

val EnglishStrings = NoorStrings(
    language = AppLanguage.EN,
    navHome = "Home",
    navPrayer = "Prayer",
    navDhikr = "Dhikr",
    navLibrary = "Read",
    navCycle = "Cycle",
    greeting = "Assalamu alaykum",
    nextPrayerLabel = "Next prayer",
    tomorrowPrefix = "Tomorrow",
    inCountdown = { "In $it" },
    prayersToday = "Prayers today",
    prayersTodaySubtitle = "Tap a prayer to mark it completed",
    prayersHaidSubtitle = "Period day marked — all prayers credited with mercy",
    openFullSchedule = "Full timetable, Qibla & reminders",
    weeklyRhythm = "Weekly rhythm",
    haidCountedAsFive = "Period days count as 5/5",
    hadithOfDay = "Hadith of the day",
    duaOfDay = "Dua of the day",
    articleOfDay = "Article of the day",
    readArticle = "Read article",
    minRead = { "$it min read" },
    quickTasbih = "Tasbih",
    quickTodayCount = { "$it today" },
    quickCycle = "Cycle",
    quickPauseDay = "Pause day",
    quickCycleDay = { "Day $it" },
    quickCalendar = "Calendar",
    quickRead = "Read",
    quickReadSub = "Hadith & style",
    haidBannerActiveTitle = "Period day — prayers credited",
    haidBannerIdleTitle = "Mark menstruation day",
    haidBannerActiveDesc = "By Allah's mercy, your pause never lowers your progress (5/5).",
    haidBannerIdleDesc = "All 5 daily prayers automatically count as completed on pause days.",
    nextBadge = "Next",
    excusedHaidLabel = "Credited · pause",
    prayerScreenTitle = "Prayer Times",
    prayerScreenSub = "GPS location, calculation method & reminders",
    gpsLabel = "GPS",
    manualLabel = "Manual city",
    btnLocation = "Location",
    btnCity = "City",
    methodAndMadhhab = "Calculation method & madhhab",
    btnChange = "Change",
    scheduleAndReminders = "Schedule & reminders",
    scheduleHint = "Check off on the left or toggle alerts on the right",
    chooseCityTitle = "Choose city",
    chooseCitySub = "Accurate coordinates for prayer times & Qibla",
    calcMethodTitle = "Calculation method",
    asrMadhhabTitle = "Asr juristic school",
    highLatTitle = "High latitude rule",
    qiblaTitle = "Qibla Direction",
    northDeg = { "$it° from North" },
    qiblaLiveSub = { "Live compass active · $it" },
    qiblaStaticSub = { "Bearing to the Kaaba from $it. Move phone to calibrate." },
    northShort = "N",
    hanafiShort = "Hanafi",
    shafiiShort = "Shafi'i",
    dhikrKicker = "Remembrance",
    dhikrTitle = "Dhikr & Tasbih",
    ofTarget = { "of $it" },
    noLimit = "open count",
    tapHint = "Tap",
    statToday = "Today",
    statCycles = "Rounds",
    statTotal = "Total",
    selectedAdhkarTitle = "Selected adhkar & duas",
    selectedAdhkarSub = "Can be recited during period days too",
    libraryKicker = "Daily inspiration",
    libraryTitle = "Read & Reflect",
    librarySub = "Hadiths, duas, Islamic lifestyle, modest fashion & growth",
    searchPlaceholder = "Search hadiths, duas & articles…",
    filterAll = "All",
    savedCount = { "Saved ($it)" },
    emptyTitle = "Nothing found",
    emptySub = "Try clearing the filter or changing your search",
    repeatCount = { "Repeat ×$it" },
    reflectionTitle = "Reflection",
    sourceLabel = { "Source: $it" },
    shareTitle = "Share",
    shareFooter = "From Noor app",
    cycleKicker = "Private on-device data",
    cycleTitle = "Cycle Calendar",
    cycleSub = "Gentle tracking of cycle, fasting & Hijri dates",
    cycleNowPause = "Currently on pause (haid)",
    cycleNowRegular = "Regular days",
    cycleStatusPrayersCredited = "Prayers credited (5/5)",
    cycleStatusDay = { "Cycle day $it" },
    cycleStatusEmpty = "Mark your first day",
    cycleHintPause = "Dhikr, duas & listening to Quran are always welcome",
    cycleHintNext = { "Expected start in ~$it days" },
    cycleHintTap = "Tap any day on the calendar below",
    btnRemoveHaid = "Remove pause",
    btnTodayHaid = "Period today",
    btnAboutHaid = "About pause days",
    legendHaid = "Pause (5/5 credited)",
    legendFast = "Fast",
    worship7Days = "7-day worship",
    worship7DaysSub = "Marked period days count as fully completed",
    qadaTitle = "Qada Counter",
    qadaSub = "Keep gentle track of missed fasts & prayers",
    qadaFasts = "Fasts",
    qadaFastsSub = "Missed Ramadan days",
    qadaPrayers = "Prayers",
    qadaPrayersSub = "Obligatory prayers to make up",
    sheetHaidMarked = "Pause marked",
    sheetHaidBtn = "Period day",
    sheetFastMarked = "Fast marked",
    sheetFastBtn = "Fast",
    sheetHaidNote = "All 5 prayers for this day are automatically credited in your progress.",
    noteLabel = "Wellness note",
    btnSave = "Save",
    settingsTitle = "Noor Settings",
    languageTitle = "App language",
    appearanceTitle = "Theme",
    iconPreviewTitle = "Noor icon & visual style",
    iconPreviewSub = "Preview across Android launcher shapes",
    iconSquircle = "Squircle",
    iconCircle = "Circle",
    iconRounded = "Rounded",
    paletteTitle = "Palette: sage, parchment, terracotta & antique gold",
    cycleLenTitle = "Average cycle length",
    periodLenTitle = "Average period length",
    daysUnit = { "$it days" },
    privacyNote = "Your cycle, prayer, and dhikr logs stay private on this device and are never uploaded.",
    msgHaidCredited = "All prayers are automatically credited on period days",
    msgHaidDayMarked = "Marked as period day — all 5 prayers credited",
    msgHaidDayRemoved = "Period mark removed",
    msgCitySelected = { "City selected: $it" },
    msgGpsUpdated = { "Location updated: $it" },
    msgGpsFailed = "Could not get GPS coordinates — please choose a city",
    msgReminderOn = { "$it reminder turned on" },
    msgReminderOff = { "$it reminder turned off" },
    weekdaysShort = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"),
    weekdaysFull = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"),
    gregorianMonthsNom = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
    gregorianMonthsGen = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
    hijriMonthsGen = listOf("Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"),
    hijriYearSuffix = "AH",
    countdownFmt = { h, m, s -> if (h > 0) "%dh %02dm %02ds".format(h, m, s) else "%02dm %02ds".format(m, s) },
    prayerTitle = {
        when (it) {
            PrayerName.FAJR -> "Fajr"
            PrayerName.SUNRISE -> "Sunrise"
            PrayerName.DHUHR -> "Dhuhr"
            PrayerName.ASR -> "Asr"
            PrayerName.MAGHRIB -> "Maghrib"
            PrayerName.ISHA -> "Isha"
        }
    },
    methodTitle = {
        when (it) {
            CalculationMethod.DUM_RF -> "DUM RF (16° / 15°)"
            CalculationMethod.MWL -> "Muslim World League (18° / 17°)"
            CalculationMethod.ISNA -> "ISNA North America (15° / 15°)"
            CalculationMethod.UMM_AL_QURA -> "Umm al-Qura, Makkah (18.5° / 90m)"
            CalculationMethod.EGYPT -> "Egyptian Authority (19.5° / 17.5°)"
            CalculationMethod.KARACHI -> "Univ. of Karachi (18° / 18°)"
            CalculationMethod.DIYANET -> "Diyanet, Turkey (18° / 17°)"
        }
    },
    asrTitle = {
        when (it) {
            AsrMethod.SHAFII -> "Shafi'i, Maliki, Hanbali"
            AsrMethod.HANAFI -> "Hanafi"
        }
    },
    highLatLabel = {
        when (it) {
            HighLatitudeRule.MIDDLE_OF_NIGHT -> "Middle of night"
            HighLatitudeRule.ONE_SEVENTH -> "One-seventh"
            HighLatitudeRule.ANGLE_BASED -> "Angle based"
        }
    },
    themeTitle = {
        when (it) {
            ThemeMode.SYSTEM -> "Auto"
            ThemeMode.LIGHT -> "Day"
            ThemeMode.DARK -> "Night"
        }
    },
    contentTypeTitle = {
        when (it) {
            ContentType.HADITH -> "Hadiths"
            ContentType.DUA -> "Duas"
            ContentType.ARTICLE -> "Articles"
        }
    },
    categoryTitle = {
        when (it) {
            ContentCategory.ALL -> "All"
            ContentCategory.LIFESTYLE -> "Lifestyle"
            ContentCategory.MODEST_FASHION -> "Modest fashion"
            ContentCategory.SELF_DEV -> "Growth"
            ContentCategory.MORNING -> "Morning"
            ContentCategory.EVENING -> "Evening"
            ContentCategory.PEACE -> "Peace"
            ContentCategory.FAMILY -> "Family"
            ContentCategory.HAID -> "Period"
        }
    }
)

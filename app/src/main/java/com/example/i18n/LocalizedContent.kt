package com.example.i18n

import com.example.data.model.DhikrPreset
import com.example.data.model.LibraryItem

internal data class LocalizedText(
    val title: String,
    val subtitle: String,
    val body: String,
    val transliteration: String? = null,
    val source: String? = null,
    val takeaway: String? = null
)

private data class LocalizedPreset(
    val title: String,
    val transliteration: String,
    val translation: String,
    val virtue: String
)

fun DhikrPreset.localized(lang: AppLanguage): DhikrPreset {
    if (lang == AppLanguage.RU) return this
    val map = if (lang == AppLanguage.TR) trPresets else enPresets
    val t = map[id] ?: return this
    return copy(
        titleRu = t.title,
        transliteration = t.transliteration,
        translationRu = t.translation,
        virtueRu = t.virtue
    )
}

fun LibraryItem.localized(lang: AppLanguage): LibraryItem {
    if (lang == AppLanguage.RU) return this
    val map = if (lang == AppLanguage.TR) trLibrary else enLibrary
    val t = map[id] ?: return this
    return copy(
        titleRu = t.title,
        subtitleRu = t.subtitle,
        bodyRu = t.body,
        transliteration = t.transliteration ?: transliteration,
        source = t.source ?: source,
        takeawayRu = t.takeaway ?: takeawayRu
    )
}

private val trPresets = mapOf(
    "subhanallah" to LocalizedPreset("Sübhanallah", "Sübhanallah", "Allah her türlü noksanlıktan münezzehtir", "Her zikir kalbe huzur ve ferahlık verir."),
    "alhamdulillah" to LocalizedPreset("Elhamdülillah", "Elhamdülillah", "Hamd Allah'a mahsustur", "Şükür nimeti artırır ve gönlü yatıştırır."),
    "allahuakbar" to LocalizedPreset("Allahu Ekber", "Allahu Ekber", "Allah en büyüktür", "Her endişenin Allah'ın rahmetinden küçük olduğunu hatırlatır."),
    "astaghfirullah" to LocalizedPreset("İstiğfar", "Estağfirullah el-Azîm", "Yüce Allah'tan bağışlanma dilerim", "Huzur ve çıkış kapılarını açar."),
    "la_ilaha" to LocalizedPreset("Tehil", "Lâ ilâhe illallah", "Allah'tan başka ilah yoktur", "İmanı tazeleyen ve kalbe sekinet veren en faziletli zikir."),
    "salawat" to LocalizedPreset("Salavat", "Allahümme salli alâ Muhammed", "Allah'ım, Muhammed'e ﷺ salât eyle", "Bir salavata karşılık Allah on rahmet indirir."),
    "subhanallah_wabihamdihi" to LocalizedPreset("Hafif kelimeler", "Sübhanallahi ve bihamdihi", "Allah'ı hamd ile tesbih ederim", "Dilde hafif, mizanda ağır iki güzel kelime."),
    "hawqala" to LocalizedPreset("Havkale", "Lâ havle ve lâ kuvvete illâ billâh", "Güç ve kuvvet ancak Allah'tandır", "Zor günlerde gönle dayanak olan cennet hazinesi.")
)

private val enPresets = mapOf(
    "subhanallah" to LocalizedPreset("SubhanAllah", "SubhanAllah", "Glory be to Allah", "Every remembrance brings light and ease to the heart."),
    "alhamdulillah" to LocalizedPreset("Alhamdulillah", "Alhamdulillah", "All praise is due to Allah", "Gratitude multiplies blessings and calms the soul."),
    "allahuakbar" to LocalizedPreset("Allahu Akbar", "Allahu Akbar", "Allah is the Greatest", "A gentle reminder that every worry is smaller than His mercy."),
    "astaghfirullah" to LocalizedPreset("Istighfar", "Astaghfirullah al-Azim", "I seek forgiveness from Allah the Almighty", "Opens doors of peace, clarity, and barakah."),
    "la_ilaha" to LocalizedPreset("Tahlil", "La ilaha illa Allah", "There is no god worthy of worship except Allah", "The best remembrance — renews faith and stillness."),
    "salawat" to LocalizedPreset("Salawat", "Allahumma salli ala Muhammad", "O Allah, send blessings upon Muhammad ﷺ", "For every blessing sent, Allah grants ten mercies."),
    "subhanallah_wabihamdihi" to LocalizedPreset("Light words", "SubhanAllahi wa bihamdihi", "Glory and praise be to Allah", "Light on the tongue, heavy on the scale of good deeds."),
    "hawqala" to LocalizedPreset("Hawqalah", "La hawla wa la quwwata illa billah", "There is no power nor strength except through Allah", "A treasure from Paradise for strength on hard days.")
)

private val trLibrary = mapOf(
    "h1" to LocalizedText(
        "Tebessüm sadakadır", "Her kalbe ulaşabilen iyilik",
        "Resûlullah ﷺ şöyle buyurdu: \"Kardeşine gülümsemen sadakadır. İyiliği emretmek ve kötülükten sakındırmak da sadakadır.\"",
        "Tebessümüke fî vechi ahîke leke sadaka", "Tirmizî",
        "Bugün sevdiğin birine veya şükürle aynaya içten bir tebessüm hediye et."
    ),
    "h2" to LocalizedText(
        "Yumuşaklık her işi güzelleştirir", "Nazik olmanın gücü",
        "Peygamber Efendimiz ﷺ şöyle buyurdu: \"Yumuşaklık bir şeyde bulunursa onu mutlaka güzelleştirir; ondan çekilirse onu çirkinleştirir.\"",
        "İnne-r-rıfka lâ yekûnü fî şey'in illâ zâneh", "Müslim",
        "Özellikle yorgun olduğun anlarda yumuşak bir ton seçmek gerçek güçtür."
    ),
    "h3" to LocalizedText(
        "Az ama devamlı olan", "Kalıcı gelişimin sırrı",
        "Hz. Aişe (r.a.) rivayet etti: \"Allah'a en sevimli amel, az da olsa devamlı yapılan ameldir.\"",
        "Ehabbü-l-a'mâli ilallâhi edvemühâ ve in kalle", "Buhârî, Müslim",
        "Kendinden bir anda mükemmellik bekleme; günde beş dakikalık zikir bile yeterlidir."
    ),
    "h4" to LocalizedText(
        "Cennet annelerin ayakları altındadır", "Kadının ve şefkatin yüce değeri",
        "Bir sahâbi sordu: \"İyiliğime en layık kimdir?\" Peygamber ﷺ üç kez \"Annen\" buyurdu, dördüncüde \"Sonra baban\" dedi.",
        source = "Buhârî, Müslim",
        takeaway = "Bugün annene kısa bir dua veya sıcak bir mesaj gönder."
    ),
    "h5" to LocalizedText(
        "Ara günlerinde de ecir kesilmez", "Allah'ın kadınlara merhameti",
        "Resûlullah ﷺ şöyle buyurdu: \"Kul hastalandığında veya yolculuğa çıktığında, sağlıklı ve evindeyken yaptığı amellerin sevabı kendisine yazılır.\"",
        source = "Buhârî",
        takeaway = "Hayız günlerinde Allah'ın emriyle namaza ara veren kadın, niyetiyle sevabını kaybetmez."
    ),
    "h6" to LocalizedText(
        "Unutulan iki büyük nimet", "Sağlık ve boş vaktin kıymeti",
        "Peygamber ﷺ: \"İki nimet vardır ki insanların çoğu bunlarda aldanır: sağlık ve boş vakit.\"",
        source = "Buhârî",
        takeaway = "Ekranlardan uzak 15 sessiz dakika ayır."
    ),
    "h7" to LocalizedText(
        "Zorlukla beraber kolaylık vardır", "Yarına umutla bakış",
        "Muhakkak ki her zorlukla beraber bir kolaylık vardır. Yardım sabırla, ferahlık hüzünle birlikte gelir.",
        "Fe inne me'a-l-usri yüsrâ", "Kur'an 94:5 · Tirmizî",
        "Bugün ağırsa tüm yılı düşünme; yalnızca tek bir sakin adım at."
    ),
    "h8" to LocalizedText(
        "Hayâ ancak hayır getirir", "Zarafetin içsel kaynağı",
        "Resûlullah ﷺ şöyle buyurdu: \"Hayâ (edep ve zarafet) yalnızca hayır getirir.\"",
        "El-hayâü lâ ye'tî illâ bi-hayr", "Buhârî, Müslim",
        "Giyim ve tavırdaki zarafet bir kısıtlama değil, kendine duyulan saygıdır."
    ),
    "d1" to LocalizedText(
        "Sabah şükrü", "Güne huzurla başlangıç",
        "Allah'ım! Senin yardımınla sabaha çıktık, Seninle akşama erdik; Seninle yaşar, Seninle ölürüz ve dönüş sanadır.",
        "Allahümme bike asbahnâ ve bike emseynâ ve bike nahyâ ve bike nemûtü ve ileyke-n-nüşûr", "Ebû Dâvûd, Tirmizî"
    ),
    "d2" to LocalizedText(
        "Faydalı ilim ve helal rızık duası", "Sabah namazı sonrası",
        "Allah'ım! Senden faydalı ilim, temiz rızık ve kabul olunmuş amel dilerim.",
        "Allahümme innî es'elüke ilmen nâfian ve rızkan tayyiben ve amelen mütekabbelâ", "İbn Mâce"
    ),
    "d3" to LocalizedText(
        "Akşam koruması", "Uyku öncesi gönül ferahlığı",
        "Allah bana yeter! O'ndan başka ilah yoktur. O'na tevekkül ettim; O yüce Arş'ın Rabbidir.",
        "Hasbiyallâhu lâ ilâhe illâ hû, aleyhi tevekkeltü ve hüve rabbü-l-arşi-l-azîm", "Ebû Dâvûd"
    ),
    "d4" to LocalizedText(
        "Rab'den razı oluş", "Sabah ve akşam okunan zikir",
        "Rab olarak Allah'tan, din olarak İslam'dan, peygamber olarak Muhammed ﷺ'den razı oldum.",
        "Radîtü billâhi rabben ve bi-l-İslâmi dînen ve bi-Muhammedin ﷺ nebiyyâ", "Ahmed, Ebû Dâvûd"
    ),
    "d5" to LocalizedText(
        "Kaygı ve hüzünden sığınma", "Kalp yorulduğunda",
        "Allah'ım! Kederden ve üzüntüden, acizlikten ve tembellikten Sana sığınırım.",
        "Allahümme innî eûzü bike mine-l-hemmi ve-l-hazeni ve-l-aczi ve-l-kesel", "Buhârî"
    ),
    "d6" to LocalizedText(
        "Aile ve yuva için dua", "Kur'an-ı Kerim'den",
        "Rabbimiz! Bize eşlerimizden ve nesillerimizden göz aydınlığı ihsan et.",
        "Rabbenâ heb lenâ min ezvâcinâ ve zürriyyâtinâ kurrate a'yün", "Furkan Suresi, 25:74"
    ),
    "d7" to LocalizedText(
        "Hayız ve yorgunluk günlerinde dua", "Abdestsiz de okunabilir",
        "Ey Hayy ve Kayyûm olan Allah'ım! Rahmetinle yardım isterim; tüm işlerimi düzene koy ve beni göz açıp kapayıncaya kadar kendime bırakma.",
        "Yâ Hayyü yâ Kayyûm bi-rahmetike estağîs, aslih lî şe'nî külleh", "Nesâî, Hâkim"
    ),
    "d8" to LocalizedText(
        "Gönül genişliği duası", "Önemli görüşme ve eğitim öncesi",
        "Rabbim! Göğsümü genişlet ve işimi bana kolaylaştır.",
        "Rabbi-şrah lî sadrî ve yessir lî emrî", "Tâhâ Suresi, 20:25–28"
    ),
    "a1" to LocalizedText(
        "Sabah namazı sonrası bereket rutini", "Acele etmeden sakin bir sabah",
        "Sabah namazından sonraki ilk yarım saat günün duygusal tonunu belirler. Telefonu en az 20 dakika kenarda bırakın.\n\nIlık bir bardak su ve kısa sabah zikirleriyle başlayın. Pencereyi açıp sabah serinliğini hissedin ve bugün gerçekten önemli olan üç işi seçin.",
        source = "Noor Editör · Yaşam",
        takeaway = "Yarın sabah namazdan sonraki ilk 15 dakika telefona bakmamayı deneyin."
    ),
    "a2" to LocalizedText(
        "Her mevsime uygun kapsül tesettür gardırop", "Nefes alan kumaşlarla zarif kombinler",
        "Zarif bir gardırobun sırrı parça sayısında değil, kumaş kalitesi ve uyumlu renklerdedir.\n\nAdaçayı, ekru, karamel, gül kurusu ve yumuşak antrasit gibi doğal tonlarda 7–9 temel parça (maksi elbise, bol pantolon, uzun gömlek ve pamuk/bambu şal) seçerek sabah hazırlığınızı çok kolaylaştırabilirsiniz.",
        source = "Noor Editör · Moda",
        takeaway = "Dolabınızda birbirine en kolay uyan 3 temel parçayı belirleyin."
    ),
    "a3" to LocalizedText(
        "Başörtüsü altında saç ve cilt bakımı", "Her gün işe yarayan nazik alışkanlıklar",
        "Hava alan pamuk veya bambu bone seçin ve saçlarınızı çok sıkı toplamayın. Evde saçlarınıza nefes aldırıp haftada bir doğal yağla hafif masaj yapın; ipek yastık kılıfı da saç yapısını korur.",
        source = "Noor Editör · Moda",
        takeaway = "Sentetik bone yerine ince pamuk veya bambu tercih etmeyi deneyin."
    ),
    "a4" to LocalizedText(
        "Suçluluk hissetmeden alışkanlık kurmak", "İslami hikmetle yumuşak disiplin",
        "Büyük listeler yerine küçük ama sürekli adımlarla başlayın: bir ayet tefekkürü, uyumadan önce 33 istiğfar veya akşam yürüyüşü.\n\nNoor uygulamasında hayız günlerinde namazlar tamamlanmış sayılır — çünkü kadın döngüsü disiplin kopuşu değil, İlahi bir düzendir.",
        source = "Noor Editör · Gelişim",
        takeaway = "Önümüzdeki 7 gün için ertelemek istemeyeceğiniz tek bir küçük alışkanlık seçin."
    ),
    "a5" to LocalizedText(
        "Hayız günlerinde maneviyat: ara da bir ibadettir", "Allah ile bağı koparmadan dinlenmek",
        "Hayız günlerinde namazı bırakmak Allah'ın emrine itaattir ve ecirle doludur.\n\nBu günlerde zikir, istiğfar, ezan vakitlerinde kısa dua, Kur'an dinlemek ve sadaka vermekle kalbinizi canlı tutabilirsiniz.",
        source = "Noor Editör · Yaşam",
        takeaway = "Ezan okunduğunda 2 dakikalık sessiz bir dua molası verin."
    ),
    "a6" to LocalizedText(
        "Dijital hijyen ve kalp huzuru", "Karşılaştırma yorgunluğundan korunmak",
        "Sosyal medyadaki filtrelenmiş anlar farkında olmadan şükür duygusunu azaltır. Gereksiz bildirimleri kapatın ve akşam telefon yerine kitap ya da şükür defteri seçin.",
        source = "Noor Editör · Gelişim",
        takeaway = "Uyumadan önce içtenlikle 'Elhamdülillah' dediğiniz 3 şeyi yazın."
    ),
    "a7" to LocalizedText(
        "Cilt alt tonuna göre şal rengi seçimi", "Yüzü aydınlatan renk rehberi",
        "Sıcak alt tonlara karamel, zeytin yeşili ve krem; soğuk alt tonlara gül kurusu, adaçayı ve inci grisi; nötr tonlara ise derin zümrüt ve kakao çok yakışır. Gün ışığında yüzünüzü aydınlatan ton doğru renktir.",
        source = "Noor Editör · Moda",
        takeaway = "Sizi en dinlenmiş gösteren 2 şal rengini elinizin altında tutun."
    ),
    "a8" to LocalizedText(
        "Huzurlu bir yuva kurma sanatı", "Kusursuz düzen değil, sıcaklık",
        "Ev, kusursuz temizlikle değil kabul ve sıcaklık atmosferiyle huzur bulur. Sıcak bir ışık, nane çayı ve sessiz bir namaz köşesi bütün aileye sekinet verir.",
        source = "Noor Editör · Yaşam",
        takeaway = "Kendinize huzurla dua edeceğiniz küçük bir namaz köşesi ayırın."
    )
) + additionalTrLibrary + trHadithsWomen + trDuasAllAreas + trArticlesWomen

private val enLibrary = mapOf(
    "h1" to LocalizedText(
        "A smile is charity", "Warmth accessible to every heart",
        "The Messenger of Allah ﷺ said: \"Your smiling in the face of your brother or sister is charity. Enjoining good and forbidding wrong is also charity.\"",
        "Tabassumuka fi wajhi akhika laka sadaqah", "At-Tirmidhi",
        "Offer a genuine smile today to someone close to you — or to yourself in gratitude."
    ),
    "h2" to LocalizedText(
        "Gentleness adorns everything", "The strength of softness",
        "The Prophet ﷺ said: \"Verily, gentleness is not found in anything except that it adorns it, and it is not removed from anything except that it mars it.\"",
        "Inna ar-rifqa la yakunu fi shay'in illa zanahu", "Muslim",
        "Choosing a soft tone when tired is true spiritual strength."
    ),
    "h3" to LocalizedText(
        "Small, yet consistent", "The secret to lasting growth",
        "Aisha (may Allah be pleased with her) reported that the Prophet ﷺ said: \"The most beloved deeds to Allah are those done consistently, even if small.\"",
        "Ahabbu al-a'mali ila Allahi adwamuha wa in qall", "Al-Bukhari, Muslim",
        "Do not demand perfection overnight — five quiet minutes of dhikr daily is enough."
    ),
    "h4" to LocalizedText(
        "Paradise lies beneath mothers' feet", "Honoring motherhood and care",
        "A man asked the Prophet ﷺ who most deserved his good companionship. He answered \"Your mother\" three times before saying \"Then your father.\"",
        source = "Al-Bukhari, Muslim",
        takeaway = "Send a short loving message or make a silent dua for your mother today."
    ),
    "h5" to LocalizedText(
        "Reward continues during pause days", "Allah's mercy for women",
        "The Prophet ﷺ said: \"When a servant falls ill or travels, the like of what they used to do while healthy and at home is recorded for them.\"",
        source = "Al-Bukhari",
        takeaway = "Pausing prayer during haid out of obedience to Allah preserves your intention and reward."
    ),
    "h6" to LocalizedText(
        "Two overlooked blessings", "Health and free time",
        "The Prophet ﷺ said: \"There are two blessings which many people lose: health and free time.\"",
        source = "Al-Bukhari",
        takeaway = "Reserve 15 quiet minutes away from feeds for tea, rest, and reflection."
    ),
    "h7" to LocalizedText(
        "With hardship comes ease", "Hope for tomorrow",
        "Verily, with every hardship comes ease. Relief arrives alongside patience, and lightness follows difficulty.",
        "Fa-inna ma'a al-'usri yusra", "Quran 94:5 · At-Tirmidhi",
        "If today feels heavy, do not solve the whole year — take one calm step."
    ),
    "h8" to LocalizedText(
        "Modesty brings only good", "The beauty of dignity",
        "The Messenger of Allah ﷺ said: \"Modesty (haya) brings nothing except good.\"",
        "Al-haya'u la ya'ti illa bi-khayr", "Al-Bukhari, Muslim",
        "Modesty in dress and manners is not a restriction — it is quiet self-respect."
    ),
    "d1" to LocalizedText(
        "Morning gratitude", "Starting the day in peace",
        "O Allah, by Your leave we have reached the morning and by Your leave we reach the evening; by You we live and die, and to You is the return.",
        "Allahumma bika asbahna wa bika amsayna wa bika nahya wa bika namutu wa ilayka an-nushur", "Abu Dawud, At-Tirmidhi"
    ),
    "d2" to LocalizedText(
        "Beneficial knowledge & provision", "After Fajr prayer",
        "O Allah, indeed I ask You for beneficial knowledge, goodly provision, and deeds that will be accepted.",
        "Allahumma inni as'aluka 'ilman nafi'an, wa rizqan tayyiban, wa 'amalan mutaqabbalan", "Ibn Majah"
    ),
    "d3" to LocalizedText(
        "Evening protection", "Calm before rest",
        "Allah is sufficient for me; there is no deity except Him. On Him I rely, and He is the Lord of the Great Throne.",
        "Hasbiya Allahu la ilaha illa huwa, 'alayhi tawakkaltu wa huwa rabbu al-'arshi al-'azim", "Abu Dawud"
    ),
    "d4" to LocalizedText(
        "Contentment with Allah", "Morning & evening anchor",
        "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad ﷺ as my Prophet.",
        "Raditu billahi rabban, wa bil-islami dinan, wa bi-Muhammadin ﷺ nabiyyan", "Ahmad, Abu Dawud"
    ),
    "d5" to LocalizedText(
        "Relief from anxiety and grief", "When the heart feels heavy",
        "O Allah, I seek refuge in You from anxiety and sorrow, from weakness and laziness.",
        "Allahumma inni a'udhu bika mina al-hammi wal-hazan, wal-'ajzi wal-kasal", "Al-Bukhari"
    ),
    "d6" to LocalizedText(
        "Dua for family & home", "From the Holy Quran",
        "Our Lord, grant us from among our spouses and offspring comfort to our eyes and make us an example for the righteous.",
        "Rabbana hab lana min azwajina wa dhurriyyatina qurrata a'yun", "Quran, Surah Al-Furqan 25:74"
    ),
    "d7" to LocalizedText(
        "Dua for pause & tired days", "Recitable without wudu",
        "O Ever-Living, O Sustainer! In Your mercy I seek relief. Set right all my affairs and do not leave me to myself even for the blink of an eye.",
        "Ya Hayyu ya Qayyum bi-rahmatika astaghith, aslih li sha'ni kullah", "An-Nasa'i, Al-Hakim"
    ),
    "d8" to LocalizedText(
        "Ease & clarity", "Before study or important conversations",
        "My Lord, expand for me my chest and ease for me my task.",
        "Rabbi-shrah li sadri wa yassir li amri", "Quran, Surah Ta-Ha 20:25–28"
    ),
    "a1" to LocalizedText(
        "Morning rhythm after Fajr", "Simple steps for an unhurried dawn",
        "The first half hour after Fajr sets the emotional tone for your day. Keep your phone aside for at least 20 minutes.\n\nStart with warm water, brief morning adhkar, fresh air, and pick just three priorities that truly matter today.",
        source = "Noor Editorial · Lifestyle",
        takeaway = "Try leaving your phone untouched for the first 15 minutes after Fajr tomorrow."
    ),
    "a2" to LocalizedText(
        "Building a timeless modest capsule wardrobe", "Effortless outfits in breathable fabrics",
        "True modest style rests on fabric quality, graceful proportions, and calm natural tones.\n\nBuild a base of 7–9 versatile pieces in sage, ecru, caramel, dusty rose, or charcoal so mornings feel serene and simple.",
        source = "Noor Editorial · Modest Fashion",
        takeaway = "Notice which 3 pieces in your closet already anchor most of your outfits."
    ),
    "a3" to LocalizedText(
        "Hair and scalp care under hijab", "Gentle daily habits that work",
        "Choose breathable cotton or bamboo undercaps, avoid tight buns, and give your hair time to rest at home. A weekly light oil massage and a silk pillowcase protect shine and comfort.",
        source = "Noor Editorial · Modest Fashion",
        takeaway = "Swap a tight synthetic undercap for breathable cotton or bamboo."
    ),
    "a4" to LocalizedText(
        "Building habits without guilt", "Gentle discipline through prophetic wisdom",
        "Skip overwhelming checklists. Start with micro-habits: one verse reflected upon, 33 istighfar before sleep, or a short evening walk.\n\nIn Noor, prayers on period days are automatically credited — because your natural rhythm is not a broken streak.",
        source = "Noor Editorial · Growth",
        takeaway = "Pick one small habit for the next 7 days that feels effortless to keep."
    ),
    "a5" to LocalizedText(
        "Spiritual life during haid: rest is worship too", "Staying connected without feeling distant",
        "Pausing prayer during menstruation is itself obedience to Allah.\n\nFill these days with dhikr, istighfar, brief duas at prayer times, listening to Quran recitation, and small acts of kindness.",
        source = "Noor Editorial · Lifestyle",
        takeaway = "Pause for two minutes at each adhan for a quiet heartfelt dua."
    ),
    "a6" to LocalizedText(
        "Digital hygiene and inner peace", "Protecting your heart from noise & comparison",
        "Endless curated feeds quietly chip away at contentment. Silence non-urgent alerts and trade late-night scrolling for a book or a gratitude journal.",
        source = "Noor Editorial · Growth",
        takeaway = "Write down 3 simple things you sincerely said Alhamdulillah for today."
    ),
    "a7" to LocalizedText(
        "Choosing hijab shades for your undertone", "A simple color harmony guide",
        "Warm undertones glow in caramel, olive, cream, and terracotta; cool undertones shine in dusty rose, sage, and pearl gray; neutral undertones suit emerald and cocoa.",
        source = "Noor Editorial · Modest Fashion",
        takeaway = "Keep your two most refreshing scarf colors within easy reach."
    ),
    "a8" to LocalizedText(
        "Creating a home filled with sakinah", "Warmth over perfection",
        "Peace at home comes from acceptance, not spotless counters. Warm lighting, mint tea, and a quiet prayer corner invite calm for everyone.",
        source = "Noor Editorial · Lifestyle",
        takeaway = "Refresh one small serene corner where you love to pray and make dua."
    )
) + additionalEnLibrary + enHadithsWomen + enDuasAllAreas + enArticlesWomen

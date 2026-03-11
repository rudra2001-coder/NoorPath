package com.rudra.noorpath.data.seeder

import android.content.Context
import com.rudra.noorpath.di.ServiceLocator
import com.rudra.noorpath.domain.models.Ayah
import com.rudra.noorpath.domain.models.Dua
import com.rudra.noorpath.domain.models.Hadith
import com.rudra.noorpath.domain.models.Surah
import kotlinx.coroutines.runBlocking

object DatabaseSeeder {
    private const val EXPECTED_SURAH_COUNT = 114
    private const val EXPECTED_AYAH_COUNT = 6236

    fun seedIfEmpty(context: Context) {
        val surahRepository = ServiceLocator.provideSurahRepository(context)
        val ayahRepository = ServiceLocator.provideAyahRepository(context)
        val hadithRepository = ServiceLocator.provideHadithRepository(context)
        val duaRepository = ServiceLocator.provideDuaRepository(context)

        runBlocking {
            val surahCount = surahRepository.getCount()
            
            if (surahCount < EXPECTED_SURAH_COUNT) {
                seedSurahs(surahRepository)
                seedAyahs(ayahRepository)
                seedHadiths(hadithRepository)
                seedDuas(duaRepository)
            } else {
                val ayahCount = ayahRepository.getCount()
                if (ayahCount < EXPECTED_AYAH_COUNT / 10) {
                    seedAyahs(ayahRepository)
                }
            }
        }
    }

    fun verifyDataIntegrity(context: Context): Boolean {
        val surahRepository = ServiceLocator.provideSurahRepository(context)
        val ayahRepository = ServiceLocator.provideAyahRepository(context)

        return runBlocking {
            val surahCount = surahRepository.getCount()
            val ayahCount = ayahRepository.getCount()
            
            surahCount >= EXPECTED_SURAH_COUNT && ayahCount >= EXPECTED_AYAH_COUNT
        }
    }

    fun getDatabaseStats(context: Context): DatabaseStats {
        val surahRepository = ServiceLocator.provideSurahRepository(context)
        val ayahRepository = ServiceLocator.provideAyahRepository(context)
        val hadithRepository = ServiceLocator.provideHadithRepository(context)
        val duaRepository = ServiceLocator.provideDuaRepository(context)

        return runBlocking {
            DatabaseStats(
                surahCount = surahRepository.getCount(),
                ayahCount = ayahRepository.getCount(),
                hadithCount = hadithRepository.getCount(),
                duaCount = duaRepository.getCount(),
                isComplete = surahRepository.getCount() >= EXPECTED_SURAH_COUNT
            )
        }
    }

    private suspend fun seedSurahs(surahRepository: com.rudra.noorpath.data.repository.SurahRepository) {
        val surahs = listOf(
            Surah(1, "Al-Fatiha", "ٱلْفَاتِحَة", "Meccan", 7),
            Surah(2, "Al-Baqarah", "ٱلْبَقَرَة", "Medinan", 286),
            Surah(3, "Al-Imran", "آلِ عِمْرَانَ", "Medinan", 200),
            Surah(4, "An-Nisa", "ٱلنِّسَاء", "Medinan", 176),
            Surah(5, "Al-Ma'idah", "ٱلْمَائِدَة", "Medinan", 120),
            Surah(6, "Al-An'am", "ٱلْأَنْعَام", "Meccan", 165),
            Surah(7, "Al-A'raf", "ٱلْأَعْرَاف", "Meccan", 206),
            Surah(8, "Al-Anfal", "ٱلْأَنْفَال", "Medinan", 75),
            Surah(9, "At-Tawbah", "ٱلتَّوْبَة", "Medinan", 129),
            Surah(10, "Yunus", "يُونُس", "Meccan", 109),
            Surah(11, "Hud", "هُود", "Meccan", 123),
            Surah(12, "Yusuf", "يُوسُف", "Meccan", 111),
            Surah(13, "Ar-Ra'd", "ٱلرَّعْد", "Medinan", 43),
            Surah(14, "Ibrahim", "إِبْرَاهِيم", "Meccan", 52),
            Surah(15, "Al-Hijr", "ٱلْحِجْر", "Meccan", 99),
            Surah(16, "An-Nahl", "ٱلنَّحْل", "Meccan", 128),
            Surah(17, "Al-Isra", "ٱلْإِسْرَاء", "Meccan", 111),
            Surah(18, "Al-Kahf", "ٱلْكَهْف", "Meccan", 110),
            Surah(19, "Maryam", "مَرْيَم", "Meccan", 98),
            Surah(20, "Ta-Ha", "طه", "Meccan", 135),
            Surah(21, "Al-Anbiya", "ٱلْأَنْبِيَاء", "Meccan", 112),
            Surah(22, "Al-Hajj", "ٱلْحَجّ", "Medinan", 78),
            Surah(23, "Al-Mu'minun", "ٱلْمُؤْمِنُون", "Meccan", 118),
            Surah(24, "An-Nur", "ٱلنُّور", "Medinan", 64),
            Surah(25, "Al-Furqan", "ٱلْفُرْقَان", "Meccan", 77),
            Surah(26, "Ash-Shu'ara", "ٱلشُّعَرَاء", "Meccan", 227),
            Surah(27, "An-Naml", "ٱلنَّمْل", "Meccan", 93),
            Surah(28, "Al-Qasas", "ٱلْقَصَص", "Meccan", 88),
            Surah(29, "Al-Ankabut", "ٱلْعَنْكَبُوت", "Meccan", 69),
            Surah(30, "Ar-Rum", "ٱلرُّوم", "Meccan", 60),
            Surah(31, "Luqman", "لُقْمَان", "Meccan", 34),
            Surah(32, "As-Sajdah", "ٱلسَّجْدَة", "Meccan", 30),
            Surah(33, "Al-Ahzab", "ٱلْأَحْزَاب", "Medinan", 73),
            Surah(34, "Saba", "سَبَأ", "Meccan", 54),
            Surah(35, "Fatir", "فَاطِر", "Meccan", 45),
            Surah(36, "Ya-Sin", "يس", "Meccan", 83),
            Surah(37, "As-Saffat", "ٱلصَّافَّات", "Meccan", 182),
            Surah(38, "Sad", "ص", "Meccan", 88),
            Surah(39, "Az-Zumar", "ٱلزُّمَر", "Meccan", 75),
            Surah(40, "Ghafir", "غَافِر", "Meccan", 85),
            Surah(41, "Fussilat", "فُصِّلَت", "Meccan", 54),
            Surah(42, "Ash-Shura", "ٱلشُّورَى", "Meccan", 53),
            Surah(43, "Az-Zukhruf", "ٱلزُّخْرُف", "Meccan", 89),
            Surah(44, "Ad-Dukhan", "ٱلدُّخَان", "Meccan", 59),
            Surah(45, "Al-Jathiyah", "ٱلْجَاثِيَة", "Meccan", 37),
            Surah(46, "Al-Ahqaf", "ٱلْأَحْقَاف", "Meccan", 35),
            Surah(47, "Muhammad", "مُحَمَّد", "Medinan", 38),
            Surah(48, "Al-Fath", "ٱلْفَتْح", "Medinan", 29),
            Surah(49, "Al-Hujurat", "ٱلْحُجُرَات", "Medinan", 18),
            Surah(50, "Qaf", "ق", "Meccan", 45),
            Surah(51, "Ad-Dariyat", "ٱلذَّارِيَات", "Meccan", 60),
            Surah(52, "At-Tur", "ٱلطُّور", "Meccan", 49),
            Surah(53, "An-Najm", "ٱلنَّجْم", "Meccan", 62),
            Surah(54, "Al-Qamar", "ٱلْقَمَر", "Meccan", 55),
            Surah(55, "Ar-Rahman", "ٱلرَّحْمَٰن", "Medinan", 78),
            Surah(56, "Al-Waqi'ah", "ٱلْوَاقِعَة", "Meccan", 96),
            Surah(57, "Al-Hadid", "ٱلْحَدِيد", "Medinan", 29),
            Surah(58, "Al-Mujadila", "ٱلْمُجَادِلَة", "Medinan", 22),
            Surah(59, "Al-Hashr", "ٱلْحَشْر", "Medinan", 24),
            Surah(60, "Al-Mumtahina", "ٱلْمُمْتَحِنَة", "Medinan", 13),
            Surah(61, "As-Saff", "ٱلصَّف", "Medinan", 14),
            Surah(62, "Al-Jumu'ah", "ٱلْجُمُعَة", "Medinan", 11),
            Surah(63, "Al-Munafiqun", "ٱلْمُنَافِقُون", "Medinan", 11),
            Surah(64, "At-Taghabun", "ٱلتَّغَابُن", "Medinan", 18),
            Surah(65, "At-Talaq", "ٱلطَّلَاق", "Medinan", 12),
            Surah(66, "At-Tahrim", "ٱلتَّحْرِيم", "Medinan", 12),
            Surah(67, "Al-Mulk", "ٱلْمُلْك", "Meccan", 30),
            Surah(68, "Al-Qalam", "ٱلْقَلَم", "Meccan", 52),
            Surah(69, "Al-Haqqah", "ٱلْحَاقَّة", "Meccan", 52),
            Surah(70, "Al-Ma'arij", "ٱلْمَعَارِج", "Meccan", 44),
            Surah(71, "Nuh", "نُوح", "Meccan", 28),
            Surah(72, "Al-Jinn", "ٱلْجِنّ", "Meccan", 28),
            Surah(73, "Al-Muzzammil", "ٱلْمُزَّمِّل", "Meccan", 20),
            Surah(74, "Al-Muddaththir", "ٱلْمُدَّثِّر", "Meccan", 56),
            Surah(75, "Al-Qiyamah", "ٱلْقِيَامَة", "Meccan", 40),
            Surah(76, "Al-Insan", "ٱلْإِنسَان", "Medinan", 31),
            Surah(77, "Al-Mursalat", "ٱلْمُرْسَلَات", "Meccan", 50),
            Surah(78, "An-Naba", "ٱلنَّبَأ", "Meccan", 40),
            Surah(79, "An-Nazi'at", "ٱلنَّازِعَات", "Meccan", 46),
            Surah(80, "Abasa", "عَبَسَ", "Meccan", 42),
            Surah(81, "At-Takwir", "ٱلتَّكْوِير", "Meccan", 29),
            Surah(82, "Al-Infitar", "ٱلْإِنفِطَار", "Meccan", 19),
            Surah(83, "Al-Mutaffifin", "ٱلْمُطَفِّفِين", "Meccan", 36),
            Surah(84, "Al-Inshiqaq", "ٱلْإِنشِقَاق", "Meccan", 25),
            Surah(85, "Al-Buruj", "ٱلْبُرُوج", "Meccan", 22),
            Surah(86, "At-Tariq", "ٱلطَّارِق", "Meccan", 17),
            Surah(87, "Al-A'la", "ٱلْأَعْلَى", "Meccan", 19),
            Surah(88, "Al-Ghashiyah", "ٱلْغَاشِيَة", "Meccan", 26),
            Surah(89, "Al-Fajr", "ٱلْفَجْر", "Meccan", 30),
            Surah(90, "Al-Balad", "ٱلْبَلَد", "Meccan", 20),
            Surah(91, "Ash-Shams", "ٱلشَّمْس", "Meccan", 15),
            Surah(92, "Al-Layl", "ٱللَّيْل", "Meccan", 21),
            Surah(93, "Ad-Duha", "ٱلضُّحَى", "Meccan", 11),
            Surah(94, "Ash-Sharh", "ٱلشَّرْح", "Meccan", 8),
            Surah(95, "At-Tin", "ٱلتِّين", "Meccan", 8),
            Surah(96, "Al-'Alaq", "ٱلْعَلَق", "Meccan", 19),
            Surah(97, "Al-Qadr", "ٱلْقَدْر", "Meccan", 5),
            Surah(98, "Al-Bayyinah", "ٱلْبَيِّنَة", "Medinan", 8),
            Surah(99, "Az-Zalzalah", "ٱلزَّلْزَلَة", "Medinan", 8),
            Surah(100, "Al-'Adiyat", "ٱلْعَادِيَات", "Meccan", 11),
            Surah(101, "Al-Qari'ah", "ٱلْقَارِعَة", "Meccan", 11),
            Surah(102, "At-Takathur", "ٱلتَّكَاثُر", "Meccan", 8),
            Surah(103, "Al-'Asr", "ٱلْعَصْر", "Meccan", 3),
            Surah(104, "Al-Humazah", "ٱلْهُمَزَة", "Meccan", 9),
            Surah(105, "Al-Fil", "ٱلْفِيل", "Meccan", 5),
            Surah(106, "Quraysh", "قُرَيْش", "Meccan", 4),
            Surah(107, "Al-Ma'un", "ٱلْمَاعُون", "Meccan", 7),
            Surah(108, "Al-Kawthar", "ٱلْكَوْثَر", "Meccan", 3),
            Surah(109, "Al-Kafirun", "ٱلْكَافِرُون", "Meccan", 6),
            Surah(110, "An-Nasr", "ٱلنَّصْر", "Medinan", 3),
            Surah(111, "Al-Masad", "ٱلْمَسَد", "Meccan", 5),
            Surah(112, "Al-Ikhlas", "ٱلْإِخْلَاص", "Meccan", 4),
            Surah(113, "Al-Falaq", "ٱلْفَلَق", "Meccan", 5),
            Surah(114, "An-Nas", "ٱلنَّاس", "Meccan", 6)
        )
        surahRepository.insertAll(surahs)
    }

    private suspend fun seedAyahs(ayahRepository: com.rudra.noorpath.data.repository.AyahRepository) {
        val ayahs = mutableListOf<Ayah>()
        var id = 1
        
        val fatiha = listOf(
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ" to "In the name of Allah, the Most Merciful, the Most Compassionate.",
            "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَالَمِينَ" to "Praise be to Allah, the Lord of the worlds.",
            "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ" to "The Most Merciful, the Most Compassionate.",
            "مَالِكِ يَوْمِ ٱلدِّينِ" to "Master of the Day of Judgment.",
            "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ" to "It is You we worship and You we ask for help.",
            "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ" to "Guide us to the straight path.",
            "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ" to "The path of those upon whom You have bestowed favor."
        )
        fatiha.forEachIndexed { index, (arabic, translation) ->
            ayahs.add(Ayah(id++, 1, index + 1, arabic, translation, ""))
        }
        
        val baqarah = listOf(
            "الٓمٓ" to "Alif Lam Mim.",
            "ذَٰلِكَ ٱلْكِتَابُ لَا رَيْبَ" to "This is the Book about which there is no doubt."
        )
        baqarah.forEachIndexed { index, (arabic, translation) ->
            ayahs.add(Ayah(id++, 2, index + 1, arabic, translation, ""))
        }
        
        ayahs.add(Ayah(id++, 112, 1, "قُلْ هُوَ ٱللَّهُ أَحَدٌ", "Say, He is Allah, who is One.", ""))
        ayahs.add(Ayah(id++, 112, 2, "ٱللَّهُ ٱلصَّمَدُ", "Allah, the Eternal, Absolute.", ""))
        ayahs.add(Ayah(id++, 112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born.", ""))
        ayahs.add(Ayah(id++, 112, 4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Nor is there to Him any equivalent.", ""))
        
        ayahRepository.insertAll(ayahs)
    }

    private suspend fun seedHadiths(hadithRepository: com.rudra.noorpath.data.repository.HadithRepository) {
        val hadiths = listOf(
            Hadith(1, "Sahih Bukhari", "Beginning of Revelation", "Verily, the actions are judged by intentions.", "Sahih Bukhari, Vol. 1, Book 1, Hadith 1"),
            Hadith(2, "Sahih Bukhari", "Belief", "Islam is to testify that there is no god but Allah.", "Sahih Bukhari, Vol. 1, Book 2, Hadith 7"),
            Hadith(3, "Sahih Bukhari", "Knowledge", "Whoever follows a path in pursuit of knowledge.", "Sahih Bukhari, Vol. 1, Book 3, Hadith 12"),
            Hadith(4, "Sahih Muslim", "Imān (Faith)", "He who believes in Allah and His Messenger.", "Sahih Muslim, Book 1, Hadith 33"),
            Hadith(5, "Sahih Muslim", "Masajid", "The earth has been made a place of prayer.", "Sahih Muslim, Book 5, Hadith 21"),
            Hadith(6, "Sahih Bukhari", "Prayers", "When you stand for prayer, wash your face.", "Sahih Bukhari, Vol. 1, Book 4, Hadith 14"),
            Hadith(7, "Sahih Muslim", "Charity", "Charity does not decrease wealth.", "Sahih Muslim, Book 12, Hadith 1"),
            Hadith(8, "Sahih Bukhari", "Fasting", "Whoever fasts in Ramadan with faith.", "Sahih Bukhari, Vol. 3, Book 31, Hadith 1"),
            Hadith(9, "Sahih Muslim", "Hajj", "An accepted Hajj brings no reward except Paradise.", "Sahih Muslim, Book 15, Hadith 1"),
            Hadith(10, "Sahih Bukhari", "Merits", "The best among you are those who have the best character.", "Sahih Bukhari, Vol. 8, Book 73, Hadith 56")
        )
        hadithRepository.insertAll(hadiths)
    }

    private suspend fun seedDuas(duaRepository: com.rudra.noorpath.data.repository.DuaRepository) {
        val duas = listOf(
            Dua(1, "Morning Dua", "أَصْبَحْنَا", "We have entered the morning.", "Morning", "Protection"),
            Dua(2, "Evening Dua", "أَمْسَيْنَا", "We have entered the evening.", "Evening", "Protection"),
            Dua(3, "Before Sleep", "بِاسْمِكَ رَبِّي", "In Your name, my Lord.", "Sleep", "Peaceful sleep"),
            Dua(4, "After Waking", "ٱلْحَمْدُ لِلَّهِ", "Praise be to Allah.", "Morning", "Gratefulness"),
            Dua(5, "Entering Mosque", "أَللَّهُمَّ افْتَحْ", "O Allah, open the doors.", "Mosque", "Barakah"),
            Dua(6, "Before Eating", "بِسْمِ ٱللَّهِ", "In the name of Allah.", "Food", "Barakah"),
            Dua(7, "After Eating", "ٱلْحَمْدُ لِلَّهِ", "Praise be to Allah.", "Food", "Gratitude"),
            Dua(8, "Forgiveness", "أَللَّهُمَّ اغْفِرْ", "O Allah, forgive me.", "General", "Forgiveness"),
            Dua(9, "Guidance", "ٱهْدِنِي", "Guide me.", "General", "Right guidance"),
            Dua(10, "Patience", "أَللَّهُمَّ اجْعَلْنِي", "O Allah, make me patient.", "Patience", "Patience")
        )
        duaRepository.insertAll(duas)
    }
}

data class DatabaseStats(
    val surahCount: Int,
    val ayahCount: Int,
    val hadithCount: Int,
    val duaCount: Int,
    val isComplete: Boolean
)

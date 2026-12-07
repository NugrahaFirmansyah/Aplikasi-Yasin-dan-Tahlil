package com.example.data

object TahlilDataPart1 {
    val items: List<TahlilItem> = listOf(
        TahlilItem(
            id = "tahlil_1",
            stepNumber = 1,
            title = "Pengantar Tawasul & Hadiah Fatihah",
            subtitle = "Ditujukan kepada Nabi Muhammad SAW, para sahabat, ulama, dan ahli kubur",
            sectionType = TahlilSectionType.PEMBUKA,
            arabic = "إِلَى حَضْرَةِ النَّبِيِّ الْمُصْطَفَى مُحَمَّدٍ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ وَعَلَى آلِهِ وَأَصْحَابِهِ وَأَزْوَاجِهِ وَذُرِّيَّاتِهِ وَأَهْلِ بَيْتِهِ، شَيْءٌ لِلّٰهِ لَهُمُ الْفَاتِحَةُ...",
            latin = "Ilā ḥaḍratin-nabiyyil-muṣṭafā Muḥammadin ṣallallāhu 'alaihi wa sallama wa 'alā ālihī wa aṣḥābihī wa azwājihī wa żurriyyātihī wa ahli baitihī, syai'un lillāhi lahumul-fātiḥah...",
            instruction = "Dilanjutkan dengan membaca Surah Al-Fatihah (1x), serta diniatkan hadiah pahala bacaan bagi almarhum/almarhumah yang didoakan.",
            translation = "Kehadiran baginda Nabi Muhammad SAW yang terpilih beserta keluarga, para sahabat, istri-istri, dan keturunan beliau, segala sesuatu hanya karena Allah, untuk mereka kita haturkan bacaan Al-Fatihah."
        ),
        TahlilItem(
            id = "tahlil_2",
            stepNumber = 2,
            title = "Surah Al-Fatihah",
            subtitle = "Pembuka bacaan Al-Qur'an",
            sectionType = TahlilSectionType.PEMBUKA,
            arabic = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ ۝ اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ ۝ الرَّحْمٰنِ الرَّحِيْمِ ۝ مَالِكِ يَوْمِ الدِّيْنِ ۝ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِيْنُ ۝ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيْمَ ۝ صِرَاطَ الَّذِيْنَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوْبِ عَلَيْهِمْ وَلَا الضَّآلِّيْنَ ۝",
            latin = "Bismillāhir-raḥmānir-raḥīm. Al-ḥamdu lillāhi rabbil-'ālamīn. Ar-raḥmānir-raḥīm. Māliki yaumid-dīn. Iyyāka na'budu wa iyyāka nasta'īn. Ihdinaṣ-ṣirāṭal-mustaqīm. Ṣirāṭal-lażīna an'amta 'alaihim gairil-magḍūbi 'alaihim wa laḍ-ḍāllīn.",
            translation = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah, Tuhan seluruh alam, Yang Maha Pengasih, Maha Penyayang, Pemilik hari pembalasan. Hanya kepada-Mu kami menyembah dan hanya kepada-Mu kami memohon pertolongan. Tunjukilah kami jalan yang lurus, yaitu jalan orang-orang yang telah Engkau beri nikmat, bukan jalan mereka yang dimurkai dan bukan pula mereka yang sesat."
        ),
        TahlilItem(
            id = "tahlil_3",
            stepNumber = 3,
            title = "Surah Al-Ikhlas",
            subtitle = "Dibaca 3 kali",
            sectionType = TahlilSectionType.SURAH_PENDEK,
            arabic = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ ۝ قُلْ هُوَ اللّٰهُ أَحَدٌ ۝ اَللّٰهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُوْلَدْ ۝ وَلَمْ يَكُنْ لَّهُ كُفُوًا أَحَدٌ ۝",
            latin = "Bismillāhir-raḥmānir-raḥīm. Qul huwallāhu aḥad. Allāhuṣ-ṣamad. Lam yalid wa lam yūlad. Wa lam yakul lahū kufuwan aḥad.",
            translation = "Katakanlah: Dialah Allah Yang Maha Esa. Allah adalah tempat bergantung segala sesuatu. Dia tidak beranak dan tidak pula diperanakkan, serta tiada seorang pun yang setara dengan-Nya.",
            repeatCount = 3,
            instruction = "Diikuti dengan tahlil singkat: Lā ilāha illallāhu wallāhu akbar wa lillāhil-ḥamd."
        ),
        TahlilItem(
            id = "tahlil_4",
            stepNumber = 4,
            title = "Surah Al-Falaq",
            subtitle = "Memohon perlindungan kepada Allah",
            sectionType = TahlilSectionType.SURAH_PENDEK,
            arabic = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ ۝ قُلْ أَعُوْذُ بِرَبِّ الْفَلَقِ ۝ مِنْ شَرِّ مَا خَلَقَ ۝ وَمِنْ شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِنْ شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِنْ شَرِّ حَاسِدٍ إِذَا حَسَدَ ۝",
            latin = "Bismillāhir-raḥmānir-raḥīm. Qul a'ūżu birabbil-falaq. Min syarri mā khalaq. Wa min syarri gāsiqin iżā waqab. Wa min syarrin-naffāṡāti fil-'uqad. Wa min syarri ḥāsidin iżā ḥasad.",
            translation = "Katakanlah: Aku berlindung kepada Tuhan yang menguasai waktu subuh, dari kejahatan makhluk-Nya, dari kejahatan malam apabila gelap gulita, dari kejahatan tukang sihir yang meniup buhul-buhul, dan dari kejahatan orang dengki saat ia mendengki.",
            instruction = "Diikuti dengan bacaan: Lā ilāha illallāhu wallāhu akbar wa lillāhil-ḥamd."
        ),
        TahlilItem(
            id = "tahlil_5",
            stepNumber = 5,
            title = "Surah An-Nas",
            subtitle = "Perlindungan dari bisikan jahat",
            sectionType = TahlilSectionType.SURAH_PENDEK,
            arabic = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ ۝ قُلْ أَعُوْذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلٰهِ النَّاسِ ۝ مِنْ شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِيْ يُوَسْوِسُ فِيْ صُدُوْرِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ ۝",
            latin = "Bismillāhir-raḥmānir-raḥīm. Qul a'ūżu birabbin-nās. Malikin-nās. Ilāhin-nās. Min syarril-waswāsil-khannās. Allażī yuwaswisu fī ṣudūrin-nās. Minal-jinnati wan-nās.",
            translation = "Katakanlah: Aku berlindung kepada Tuhan manusia, Raja manusia, Sembahan manusia, dari keburukan bisikan setan yang bersembunyi, yang membisikkan kejahatan ke dalam dada manusia, dari golongan jin dan manusia.",
            instruction = "Diikuti dengan bacaan: Lā ilāha illallāhu wallāhu akbar wa lillāhil-ḥamd."
        ),
        TahlilItem(
            id = "tahlil_6",
            stepNumber = 6,
            title = "Surah Al-Baqarah Ayat 1–5",
            subtitle = "Sifat orang-orang yang bertakwa",
            sectionType = TahlilSectionType.AYAT_ALQURAN,
            arabic = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ ۝ الٓمّٓ ۝ ذٰلِكَ الْكِتَابُ لَا رَيْبَ فِيْهِ هُدًى لِّلْمُتَّقِيْنَ ۝ الَّذِيْنَ يُؤْمِنُوْنَ بِالْغَيْبِ وَيُقِيْمُوْنَ الصَّلَاةَ وَمِمَّا رَزَقْنَاهُمْ يُنْفِقُوْنَ ۝ وَالَّذِيْنَ يُؤْمِنُوْنَ بِمَآ أُنْزِلَ إِلَيْكَ وَمَآ أُنْزِلَ مِنْ قَبْلِكَ وَبِالْآخِرَةِ هُمْ يُوْقِنُوْنَ ۝ أُولٰئِكَ عَلٰى هُدًى مِّنْ رَّبِّهِمْ وَأُولٰئِكَ هُمُ الْمُفْلِحُوْنَ ۝",
            latin = "Alif lām mīm. Żālikal-kitābu lā raiba fīhi hudal lil-muttaqīn. Allażīna yu'minūna bil-gaibi wa yuqīmūnaṣ-ṣalāta wa mimmā razaqnāhum yunfiqūn. Wallażīna yu'minūna bimā unzila ilaika wa mā unzila min qablika wa bil-ākhirati hum yūqinūn. Ulā'ika 'alā hudam mir rabbihim wa ulā'ika humul-mufliḥūn.",
            translation = "Alif Lam Mim. Kitab Al-Qur'an ini tiada keraguan di dalamnya sebagai petunjuk bagi orang-orang bertakwa; yaitu mereka yang beriman kepada yang gaib, mendirikan shalat, dan menginfakkan sebagian rezeki yang Kami berikan. Mereka juga beriman kepada wahyu yang diturunkan kepadamu dan kitab-kitab sebelum kamu, serta yakin akan adanya akhirat. Merekalah yang mendapat petunjuk dari Tuhan mereka dan menjadi orang-orang yang beruntung."
        ),
        TahlilItem(
            id = "tahlil_7",
            stepNumber = 7,
            title = "Surah Al-Baqarah Ayat 163",
            subtitle = "Keesaan dan kasih sayang Allah",
            sectionType = TahlilSectionType.AYAT_ALQURAN,
            arabic = "وَإِلٰهُكُمْ إِلٰهٌ وَاحِدٌ لَآ إِلٰهَ إِلَّا هُوَ الرَّحْمٰنُ الرَّحِيْمُ",
            latin = "Wa ilāhukum ilāhuw wāḥidun lā ilāha illā huwar-raḥmānur-raḥīm.",
            translation = "Tuhan kalian adalah Tuhan Yang Maha Esa; tiada Tuhan yang berhak disembah selain Dia, Yang Maha Pengasih lagi Maha Penyayang."
        ),
        TahlilItem(
            id = "tahlil_8",
            stepNumber = 8,
            title = "Ayat Kursi (Al-Baqarah: 255)",
            subtitle = "Ayat keagungan kekuasaan Allah",
            sectionType = TahlilSectionType.AYAT_ALQURAN,
            arabic = "اَللّٰهُ لَآ إِلٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّوْمُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۗ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِيْ يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۗ يَعْلَمُ مَا بَيْنَ أَيْدِيْهِمْ وَمَا خَلْفَهُمْ ۚ وَلَا يُحِيْطُوْنَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَآءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۚ وَلَا يَؤُوْدُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيْمُ",
            latin = "Allāhu lā ilāha illā huwal-ḥayyul-qayyūm, lā ta'khużuhū sinatuw wa lā naum, lahū mā fis-samāwāti wa mā fil-arḍ, man żal-lażī yasyfa'u 'indahū illā bi'iżnih, ya'lamu mā baina aidīhim wa mā khalfahum, wa lā yuḥīṭūna bisyai'im min 'ilmihī illā bimā syā', wasi'a kursiyyuhus-samāwāti wal-arḍ, wa lā ya'ūduhū ḥifẓuhumā, wa huwal-'aliyyul-'aẓīm.",
            translation = "Allah, tiada Tuhan selain Dia Yang Mahahidup lagi terus-menerus mengurus makhluk-Nya. Dia tidak mengantuk dan tidak tidur. Milik-Nya segala yang ada di langit dan di bumi. Tiada yang dapat memberi syafaat di sisi-Nya tanpa izin-Nya. Dia mengetahui apa yang di hadapan dan di belakang mereka, sementara mereka tidak mengetahui sedikit pun dari ilmu-Nya kecuali yang Dia kehendaki. Kursi-Nya meliputi langit dan bumi, dan Dia tidak merasa berat memelihara keduanya. Dialah Yang Mahatinggi lagi Mahaagung."
        ),
        TahlilItem(
            id = "tahlil_9",
            stepNumber = 9,
            title = "Surah Al-Baqarah Ayat 284–286",
            subtitle = "Penutup Surah Al-Baqarah dan doa ampunan",
            sectionType = TahlilSectionType.AYAT_ALQURAN,
            arabic = "لِلّٰهِ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ وَإِنْ تُبْدُوْا مَا فِيْٓ أَنْفُسِكُمْ أَوْ تُخْفُوْهُ يُحَاسِبْكُمْ بِهِ اللّٰهُ ۗ فَيَغْفِرُ لِمَنْ يَشَآءُ وَيُعَذِّبُ مَنْ يَشَآءُ ۗ وَاللّٰهُ عَلٰى كُلِّ شَيْءٍ قَدِيْرٌ ۝ آمَنَ الرَّسُوْلُ بِمَآ أُنْزِلَ إِلَيْهِ مِنْ رَّبِّهِ وَالْمُؤْمِنُوْنَ ۗ كُلٌّ آمَنَ بِاللّٰهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ ۗ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّنْ رُّسُلِهِ ۚ وَقَالُوْا سَمِعْنَا وَأَطَعْنَا غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيْرُ ۝ لَا يُكَلِّفُ اللّٰهُ نَفْسًا إِلَّا وُسْعَهَا ۗ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَآ إِنْ نَّسِيْنَآ أَوْ أَخْطَأْنَا ۗ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَآ إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِيْنَ مِنْ قَبْلِنَا ۗ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۗ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا ۚ أَنْتَ مَوْلَانَا فَانْصُرْنَا عَلَى الْقَوْمِ الْكَافِرِيْنَ",
            latin = "Lillāhi mā fis-samāwāti wa mā fil-arḍ, wa in tubdū mā fī anfusikum au tukhfūhu yuḥāsibkum bihillāh, fayagfiru limay yasyā'u wa yu'ażżibu may yasyā', wallāhu 'alā kulli syai'in qadīr. Āmanar-rasūlu bimā unzila ilaihi mir rabbihī wal-mu'minūn, kullun āmana billāhi wa malā'ikatihī wa kutubihī wa rusulih, lā nufarriqu baina aḥadim mir rusulih, wa qālū sami'nā wa aṭa'nā gufrānaka rabbanā wa ilaikal-maṣīr. Lā yukallifullāhu nafsan illā wus'ahā, lahā mā kasabat wa 'alaihā maktasabat, rabbanā lā tu'ākhiżnā in nasīnā au akhṭa'nā, rabbanā wa lā taḥmil 'alainā iṣran kamā ḥamaltahū 'alal-lażīna min qablinā, rabbanā wa lā tuḥammilnā mā lā ṭāqata lanā bih, wa'fu 'annā wagfir lanā warḥamnā, anta maulānā fanṣurnā 'alal-qaumil-kāfirīn.",
            translation = "Milik Allah segala isi langit dan bumi; apa pun yang kalian nyatakan atau sembunyikan di dalam hati akan dihitung oleh Allah. Rasul dan orang beriman telah meyakini apa yang diturunkan dari Tuhan mereka: beriman kepada Allah, malaikat, kitab-kitab, dan rasul-rasul-Nya seraya berkata, 'Kami mendengar dan kami taat, ampunilah kami ya Tuhan kami.' Allah tidak membebani seseorang melainkan sesuai kesanggupannya. Ya Tuhan kami, janganlah Engkau hukum kami bila kami lupa atau bersalah, maafkanlah kami, ampunilah kami, dan rahmatilah kami."
        )
    )
}

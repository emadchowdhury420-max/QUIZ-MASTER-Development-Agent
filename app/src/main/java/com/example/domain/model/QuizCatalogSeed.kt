package com.example.domain.model

data class SeedQuestionBundle(
    val id: String,
    val question: Question,
    val answerKey: QuestionAnswerKey
)

object QuizCatalogSeed {

    fun defaultModes(adminId: String = "system_seed"): List<QuizModeConfig> = listOf(
        QuizModeConfig(
            id = "quick",
            modeKey = "quick",
            title = "Quick Quiz",
            titleBn = "দ্রুত কুইজ",
            description = "5 focused questions for rapid knowledge checks.",
            questionCount = 5,
            timePerQuestionSeconds = 20,
            xpPerCorrect = 10,
            revealAnswersDuringQuiz = false,
            competitive = true,
            sortOrder = 1,
            active = true,
            updatedByAdminId = adminId
        ),
        QuizModeConfig(
            id = "daily",
            modeKey = "daily",
            title = "Daily Quiz",
            titleBn = "দৈনিক কুইজ",
            description = "10 questions counting toward Daily BDT Rewards & leaderboard.",
            questionCount = 10,
            timePerQuestionSeconds = 22,
            xpPerCorrect = 12,
            revealAnswersDuringQuiz = false,
            competitive = true,
            sortOrder = 2,
            active = true,
            updatedByAdminId = adminId
        ),
        QuizModeConfig(
            id = "challenge",
            modeKey = "challenge",
            title = "Challenge Quiz",
            titleBn = "চ্যালেঞ্জ কুইজ",
            description = "20 deeper questions across history, constitution, and science.",
            questionCount = 20,
            timePerQuestionSeconds = 25,
            xpPerCorrect = 15,
            revealAnswersDuringQuiz = false,
            competitive = true,
            sortOrder = 3,
            active = true,
            updatedByAdminId = adminId
        ),
        QuizModeConfig(
            id = "premium",
            modeKey = "premium",
            title = "Premium Quiz",
            titleBn = "প্রিমিয়াম কুইজ",
            description = "30 curated analytical questions for serious learners.",
            questionCount = 30,
            timePerQuestionSeconds = 25,
            xpPerCorrect = 18,
            revealAnswersDuringQuiz = false,
            competitive = true,
            sortOrder = 4,
            active = true,
            updatedByAdminId = adminId
        ),
        QuizModeConfig(
            id = "special_championship",
            modeKey = "special_championship",
            title = "Special Championship",
            titleBn = "বিশেষ চ্যাম্পিয়নশিপ",
            description = "40 comprehensive championship questions for Friday Top-3 honors.",
            questionCount = 40,
            timePerQuestionSeconds = 30,
            xpPerCorrect = 25,
            revealAnswersDuringQuiz = false,
            competitive = true,
            sortOrder = 5,
            active = true,
            updatedByAdminId = adminId
        )
    )

    val defaultCategories: List<QuizCategory> = listOf(
        QuizCategory("cat_bd_history", "bd_history", "History of Bangladesh", "বাংলাদেশের ইতিহাস", "প্রাচীন যুগ থেকে আধুনিক বাংলাদেশ পর্যন্ত প্রামাণ্য ইতিহাস।", "history_edu", "#1A2D68", 1, true, 4),
        QuizCategory("cat_ancient_medieval", "ancient_medieval_bengal", "Ancient & Medieval Bengal", "প্রাচীন বাংলা ও মধ্যযুগ", "পাল, সেন, সুলতানি ও মুঘল বাংলার সমাজ ও সংস্কৃতি।", "account_balance", "#2E3F7F", 2, true, 3),
        QuizCategory("cat_1947_1971", "pakistan_era_1947_1971", "1947-1971: Pakistan Era", "১৯৪৭–১৯৭১: পাকিস্তান আমল", "ভাষা আন্দোলন, ছয় দফা, গণ-অভ্যুত্থান ও অধিকার সংগ্রাম।", "menu_book", "#7C2D12", 3, true, 3),
        QuizCategory("cat_liberation_war", "liberation_war_1971", "Liberation War & Independence", "বাংলাদেশের মুক্তিযুদ্ধ ও স্বাধীনতা", "১৯৭১-এর মুক্তিযুদ্ধ, মুজিবনগর সরকার, সেক্টর ও বীর মুক্তিযোদ্ধা।", "flag", "#9B1C28", 4, true, 4),
        QuizCategory("cat_constitution_law", "constitution_and_law", "Constitution & Law", "বাংলাদেশের সংবিধান ও আইন", "মৌলিক অধিকার, সাংবিধানিক প্রতিষ্ঠান ও নাগরিক আইন।", "gavel", "#047857", 5, true, 3),
        QuizCategory("cat_bengal_muslim", "bengal_muslim_history", "Bengal & Muslim History", "বাংলা ও মুসলিম ইতিহাস", "বাংলায় মুসলিম শাসন, সুফি সাধক ও সংস্কার আন্দোলন।", "mosque", "#0F766E", 6, true, 3),
        QuizCategory("cat_islam_civilization", "islam_and_civilization", "Islam & Islamic Civilization", "ইসলাম ও ইসলামী সভ্যতা", "ইসলামী ইতিহাস, জ্ঞান-বিজ্ঞান ও সাংস্কৃতিক অবদান।", "auto_stories", "#065F46", 7, true, 2),
        QuizCategory("cat_world_religions", "world_religions_civilizations", "Other Religions & Civilizations", "অন্যান্য ধর্ম ও বিশ্বসভ্যতা", "বিশ্বের প্রধান ধর্মমত ও তুলনামূলক সভ্যতার ইতিহাস।", "public", "#4338CA", 8, true, 2),
        QuizCategory("cat_world_history", "world_history", "World History", "বিশ্ব ইতিহাস", "প্রাচীন সভ্যতা, শিল্পবিপ্লব ও আধুনিক বিশ্ব ঘটনাবলি।", "timeline", "#3730A3", 9, true, 2),
        QuizCategory("cat_intl_relations", "international_relations", "International Relations & Politics", "আন্তর্জাতিক সম্পর্ক ও রাজনীতি", "জাতিসংঘ, কূটনীতি, আঞ্চলিক জোট ও বৈশ্বিক রাজনীতি।", "handshake", "#1D4ED8", 10, true, 2),
        QuizCategory("cat_geography_env", "geography_environment", "Geography & Environment", "ভূগোল ও পরিবেশ", "বাংলাদেশের নদ-নদী, জলবায়ু পরিবর্তন ও বিশ্ব ভূগোল।", "terrain", "#15803D", 11, true, 2),
        QuizCategory("cat_science_tech", "science_and_technology", "Science & Technology", "বিজ্ঞান ও প্রযুক্তি", "পদার্থবিজ্ঞান, রসায়ন, উদ্ভাবন ও দৈনন্দিন বিজ্ঞান।", "science", "#0369A1", 12, true, 2),
        QuizCategory("cat_ai_space", "ai_and_space", "Artificial Intelligence & Space", "কৃত্রিম বুদ্ধিমত্তা ও মহাকাশ", "মেশিন লার্নিং, রোবটিক্স, বঙ্গবন্ধু স্যাটেলাইট ও মহাকাশ গবেষণা।", "rocket_launch", "#6D28D9", 13, true, 2),
        QuizCategory("cat_bangla_lit", "bangla_literature", "Bangla Literature & Culture", "বাংলা সাহিত্য ও সংস্কৃতি", "কবি-সাহিত্যিক, লোকসংস্কৃতি, ভাষা ও নাট্য ইতিহাস।", "edit_note", "#9333EA", 14, true, 3),
        QuizCategory("cat_english", "english_language", "English Language", "ইংরেজি ভাষা", "ব্যাকরণ, শব্দভাণ্ডার, বাক্যগঠন ও প্রয়োগ দক্ষতা।", "translate", "#0284C7", 15, true, 2),
        QuizCategory("cat_mathematics", "mathematics", "Mathematics", "গণিত", "পাটিগণিত, বীজগণিত, জ্যামিতি ও যুক্তিবিজ্ঞান।", "calculate", "#B45309", 16, true, 2),
        QuizCategory("cat_biology", "biology", "Biology", "জীববিজ্ঞান", "কোষবিদ্যা, মানবদেহ, জিনতত্ত্ব ও উদ্ভিদবিজ্ঞান।", "biotech", "#166534", 17, true, 2),
        QuizCategory("cat_sports", "sports", "Sports", "খেলাধুলা", "ক্রিকেট, ফুটবল, অলিম্পিক ও জাতীয় ক্রীড়া অর্জন।", "sports_cricket", "#C2410C", 18, true, 2),
        QuizCategory("cat_general_knowledge", "general_knowledge", "General Knowledge", "সাধারণ জ্ঞান", "জাতীয় প্রতীক, প্রতিষ্ঠান, বই-পুরস্কার ও মৌলিক তথ্য।", "lightbulb", "#B91C1C", 19, true, 2),
        QuizCategory("cat_current_affairs", "current_affairs", "Contemporary Affairs", "সমসাময়িক ঘটনা", "সাম্প্রতিক জাতীয় ও আন্তর্জাতিক প্রামাণ্য ঘটনাবলি।", "newspaper", "#334155", 20, true, 2)
    )

    val defaultSubcategories: List<QuizSubcategory> = listOf(
        QuizSubcategory("sub_bd_liberation", "cat_liberation_war", "1971 Sectors & Mujibnagar", "মুক্তিযুদ্ধের সেক্টর ও মুজিবনগর সরকার", "১৯৭১ সালের প্রশাসনিক ও সামরিক কাঠামো।", 1, true),
        QuizSubcategory("sub_bengal_sufi", "cat_bengal_muslim", "Sufis & Reformers", "সুফি সাধক ও সংস্কার আন্দোলন", "বাংলায় আধ্যাত্মিক ও সামাজিক সংস্কার ধারা।", 1, true),
        QuizSubcategory("sub_pak_movement", "cat_1947_1971", "Language & Autonomy Movements", "ভাষা ও স্বাধিকার আন্দোলন", "১৯৪৮ থেকে ১৯৭০ পর্যন্ত রাজনৈতিক ও ভাষাগত সংগ্রাম।", 1, true),
        QuizSubcategory("sub_const_rights", "cat_constitution_law", "Fundamental Rights & Charter", "মৌলিক অধিকার ও সংবিধানের মূলনীতি", "১৯৭২ সালের সংবিধান ও সংশোধনী।", 1, true),
        QuizSubcategory("sub_modern_thinkers", "cat_current_affairs", "Contemporary Public Discourse", "সমসাময়িক চিন্তা ও জনমত", "সামাজিক, অর্থনৈতিক ও নাগরিক আলোচনা।", 1, true),
        QuizSubcategory("sub_lit_pioneers", "cat_bangla_lit", "Poets, Writers & Scholars", "কবি, সাহিত্যিক ও ভাষাবিদ", "বাংলা ভাষা ও সাহিত্যের পথিকৃৎ।", 1, true),
        QuizSubcategory("sub_science_pioneers", "cat_science_tech", "Bangladeshi Scientists", "বাংলাদেশি বিজ্ঞানী ও গবেষণা", "বৈজ্ঞানিক প্রতিষ্ঠান ও গবেষণা।", 1, true),
        QuizSubcategory("sub_general_culture", "cat_bd_history", "Renaissance & Political Figures", "বাংলার জাগরণ ও রাজনৈতিক ব্যক্তিত্ব", "১৯শ ও ২০শ শতকের গুরুত্বপূর্ণ ব্যক্তিত্ব।", 1, true)
    )

    val defaultPersonalities: List<HistoricalPersonality> = listOf(
        HistoricalPersonality("pers_01", "হযরত শাহ জালাল (রহ.)", "Hazrat Shah Jalal (R.)", "cat_bengal_muslim", "sub_bengal_sufi", "১৪শ শতক (সিলেট বিজয় ১৩০৩ খ্রি.)", "সিলেট অঞ্চলে ইসলাম প্রচারক প্রখ্যাত সুফি সাধক।", "১৩০৩ খ্রিস্টাব্দে গৌড় গোবিন্দের পরাজয়ের পর সিলেট অঞ্চলে ধর্মীয় ও সামাজিক সংস্কৃতি বিকাশে হযরত শাহ জালাল (রহ.)-এর গুরুত্বপূর্ণ ভূমিকা ঐতিহাসিকভাবে স্বীকৃত।", "তাঁর জন্মস্থান ও জীবনবৃত্তান্ত সম্পর্কে পরবর্তী হ্যাজিওগ্রাফিক গ্রন্থগুলোতে বিভিন্ন বর্ণনা প্রচলিত আছে।", "Banglapedia — Shah Jalal (R.)", 1, true),
        HistoricalPersonality("pers_02", "ফকির লালন শাহ", "Fakir Lalon Shah", "cat_bangla_lit", "sub_lit_pioneers", " আনুমানিক ১৭৭৪–১৮৯০", "বাউল দর্শনের প্রবক্তা, মরমী কবি ও সমাজচিন্তক।", "কুষ্টিয়ার ছেঁউড়িয়ায় আখড়া স্থাপন করে অসংখ্য বাউল গান রচনা করেন, যা মানবতাবাদ ও অসাম্প্রদায়িক চেতনার প্রতীক হিসেবে স্বীকৃত।", "তাঁর জন্মপরিচয় ও সম্প্রদায়গত উৎস নিয়ে গবেষকদের মধ্যে ভিন্নমত রয়েছে।", "Banglapedia & UNESCO Intangible Heritage", 2, true),
        HistoricalPersonality("pers_03", "হাজী শরীয়তউল্লাহ", "Haji Shariatullah", "cat_bengal_muslim", "sub_bengal_sufi", "১৭৮১–১৮৪০", "ফরায়েজি আন্দোলনের প্রতিষ্ঠাতা ও সমাজ সংস্কারক।", "মক্কা থেকে ফিরে পূর্ববাংলায় ধর্মীয় শুদ্ধতা ও নীলকর-জমিদারদের শোষণের বিরুদ্ধে কৃষক সচেতনতা গড়ে তোলেন।", null, "Banglapedia — Faraizi Movement", 3, true),
        HistoricalPersonality("pers_04", "তিতুমীর (মীর নিসার আলী)", "Titumir (Mir Nisar Ali)", "cat_bd_history", "sub_general_culture", "১৭৮২–১৮৩১", "বাঁশের কেল্লা খ্যাত উপনিবেশবিরোধী কৃষক বিদ্রোহের নেতা।", "ব্রিটিশ শাসন ও জমিদারি করের বিরুদ্ধে চব্বিশ পরগনার নারিকেলবেড়িয়ায় প্রতিরোধ গড়ে তোলেন এবং ১৮৩১ সালে সম্মুখ যুদ্ধে নিহত হন।", null, "Banglapedia — Titumir", 4, true),
        HistoricalPersonality("pers_05", "নবাব সলিমুল্লাহ", "Nawab Sir Salimullah", "cat_bd_history", "sub_general_culture", "১৮৭১–১৯১৫", "ঢাকার নবাব, নিখিল ভারত মুসলিম লীগের অন্যতম উদ্যোক্তা ও শিক্ষানুরাগী।", "১৯০৬ সালে ঢাকায় মুসলিম লীগ গঠনে নেতৃত্ব দেন এবং ঢাকা বিশ্ববিদ্যালয় প্রতিষ্ঠার আন্দোলনে জমি ও অর্থ সহায়তা প্রদান করেন।", "১৯০৫ সালের বঙ্গভঙ্গ নিয়ে সমকালীন রাজনীতিতে ভিন্ন ভিন্ন দৃষ্টিভঙ্গি ছিল।", "Banglapedia — Salimullah, Khwaja", 5, true),
        HistoricalPersonality("pers_06", "বেগম রোকেয়া সাখাওয়াত হোসেন", "Begum Rokeya Sakhawat Hossain", "cat_bangla_lit", "sub_lit_pioneers", "১৮৮০–১৯৩২", "নারীশিক্ষা আন্দোলনের অগ্রদূত ও সাহিত্যিক।", "সাখাওয়াত মেমোরিয়াল গার্লস স্কুল প্রতিষ্ঠা করেন এবং 'সুলতানার স্বপ্ন' ও 'অবরোধবাসিনী' রচনার মাধ্যমে নারী মুক্তির বার্তা প্রচার করেন।", null, "Banglapedia — Begum Rokeya", 6, true),
        HistoricalPersonality("pers_07", "শেরেবাংলা এ কে ফজলুল হক", "Sher-e-Bangla A. K. Fazlul Huq", "cat_bd_history", "sub_general_culture", "১৮৭৩–১৯৬২", "অবিভক্ত বাংলার প্রথম প্রধানমন্ত্রী ও ১৯৪০ সালের লাহোর প্রস্তাবের উপস্থাপক।", "ঋণ সালিশি বোর্ড গঠন ও জমিদারি প্রথা সংস্কারে ভূমিকা রাখেন এবং কৃষক প্রজা পার্টির নেতৃত্ব দেন।", null, "Banglapedia — Huq, AK Fazlul", 7, true),
        HistoricalPersonality("pers_08", "মওলানা আবদুল হামিদ খান ভাসানী", "Maulana Abdul Hamid Khan Bhashani", "cat_1947_1971", "sub_pak_movement", "১৮৮০–১৯৭৬", "কৃষক-শ্রমিক অধিকার ও ঔপনিবেশিকতাবিরোধী আন্দোলনের প্রবীণ নেতা।", "আসাম ও পূর্ব বাংলায় কৃষক আন্দোলন, আওয়ামী মুসলিম লীগ প্রতিষ্ঠা (১৯৪৯), ন্যাপ গঠন ও ১৯৫৭ সালের কাগমারী সম্মেলনে ঐতিহাসিক ভূমিকা রাখেন।", "তাঁর রাজনৈতিক অবস্থান ও কৌশল নিয়ে সমকালীন ও পরবর্তী বিশ্লেষকদের মধ্যে বিভিন্ন মূল্যায়ন রয়েছে।", "Banglapedia — Bhashani", 8, true),
        HistoricalPersonality("pers_09", "হোসেন শহীদ সোহরাওয়ার্দী", "Huseyn Shaheed Suhrawardy", "cat_1947_1971", "sub_pak_movement", "১৮৯২–১৯৬৩", "অবিভক্ত বাংলার শেষ প্রধানমন্ত্রী ও পাকিস্তানের পঞ্চম প্রধানমন্ত্রী।", "সংসদীয় গণতন্ত্র ও আওয়ামী লীগের সাংগঠনিক বিকাশে গুরুত্বপূর্ণ ভূমিকা পালন করেন।", "১৯৪৬ সালের কলকাতা দাঙ্গা ও সমকালীন প্রশাসন নিয়ে ইতিহাসবিদদের মধ্যে বিতর্কিত বিশ্লেষণ বিদ্যমান।", "Banglapedia — Suhrawardy", 9, true),
        HistoricalPersonality("pers_10", "কাজী নজরুল ইসলাম", "Kazi Nazrul Islam", "cat_bangla_lit", "sub_lit_pioneers", "১৮৯৯–১৯৭৬", "বাংলাদেশের জাতীয় কবি, বিদ্রোহী কবি ও সংগীতজ্ঞ।", "সাম্য, অসাম্প্রদায়িকতা ও উপনিবেশবিরোধী চেতনায় 'বিদ্রোহী', 'অগ্নিবীণা' ও হাজারো নজরুলসংগীত রচনা করেন; ১৯৭২ সালে ঢাকায় আগমন করেন।", null, "Banglapedia & Nazrul Institute", 10, true),
        HistoricalPersonality("pers_11", "রবীন্দ্রনাথ ঠাকুর", "Rabindranath Tagore", "cat_bangla_lit", "sub_lit_pioneers", "১৮৬১–১৯৪১", "নোবেল বিজয়ী বিশ্বকবি ও বাংলাদেশের জাতীয় সংগীতের রচয়িতা।", "১৯১৩ সালে 'গীতাঞ্জলি' কাব্যের জন্য সাহিত্যে নোবেল পুরস্কার লাভ করেন; তাঁর রচিত 'আমার সোনার বাংলা' বাংলাদেশের জাতীয় সংগীত।", null, "Nobel Foundation & Banglapedia", 11, true),
        HistoricalPersonality("pers_12", "শেখ মুজিবুর রহমান", "Sheikh Mujibur Rahman", "cat_1947_1971", "sub_pak_movement", "১৯২০–১৯৭৫", "ছয় দফা আন্দোলনের প্রণেতা, স্বাধীনতা সংগ্রামের প্রধান রাজনৈতিক নেতা ও প্রথম রাষ্ট্রপতি (মুজিবনগর)।", "১৯৬৬ সালের ছয় দফা, ১৯৭০-এর নির্বাচন ও ৭ই মার্চের ঐতিহাসিক ভাষণের মাধ্যমে স্বাধীনতার সংগ্রামকে সংগঠিত করেন এবং ১৯৭১ সালে মুজিবনগর সরকারের রাষ্ট্রপতি ঘোষিত হন।", "১৯৭২–১৯৭৫ শাসনামল ও বাকশাল গঠন নিয়ে রাজনৈতিক ইতিহাসবিদদের মধ্যে বহুবিধ বিশ্লেষণ রয়েছে।", "Banglapedia & Bangladesh Constitution Records", 12, true),
        HistoricalPersonality("pers_13", "তাজউদ্দীন আহমদ", "Tajuddin Ahmad", "cat_liberation_war", "sub_bd_liberation", "১৯২৫–১৯৭৫", "মুজিবনগর সরকারের প্রথম প্রধানমন্ত্রী ও মুক্তিযুদ্ধের অন্যতম সংগঠক।", "১৯৭১ সালে প্রবাসী গণপ্রজাতন্ত্রী বাংলাদেশ সরকার গঠন, সেক্টর বিন্যাস এবং আন্তর্জাতিক কূটনীতি সমন্বয়ে কেন্দ্রীয় নেতৃত্ব দেন।", null, "Banglapedia — Ahmad, Tajuddin", 13, true),
        HistoricalPersonality("pers_14", "জিয়াউর রহমান (বীর উত্তম)", "Ziaur Rahman (Bir Uttam)", "cat_liberation_war", "sub_bd_liberation", "১৯৩৬–১৯৮১", "মুক্তিযুদ্ধের সেক্টর কমান্ডার (সেক্টর ১ ও ১১), জেড ফোর্স অধিনায়ক ও বাংলাদেশের সপ্তম রাষ্ট্রপতি।", "১৯৭১ সালের ২৭ মার্চ চট্টগ্রামের কালুরঘাট বেতার কেন্দ্র থেকে স্বাধীনতার ঘোষণাপত্র পাঠ করেন এবং বীর উত্তম খেতাবে ভূষিত হন; পরবর্তীতে সার্ক ধারণা উত্থাপনে ভূমিকা রাখেন।", "১৯৭৫-পরবর্তী সামরিক শাসন ও রাজনৈতিক সিদ্ধান্ত নিয়ে ইতিহাসবিদদের মধ্যে ভিন্ন মত রয়েছে।", "Banglapedia & Liberation War Museum Archives", 14, true),
        HistoricalPersonality("pers_15", "জেনারেল এম এ জি ওসমানী", "General M. A. G. Osmani", "cat_liberation_war", "sub_bd_liberation", "১৯১৮–১৯৮৪", "১৯৭১ সালের মুক্তিযুদ্ধে মুক্তিবাহিনীর সর্বাধিনায়ক।", "১১টি সেক্টরে বাংলাদেশ বাহিনী পুনর্গঠন করে নিয়মিত ও গণবাহিনী সমন্বয়ে মুক্তিযুদ্ধ পরিচালনা করেন।", null, "Banglapedia — Osmani, M A G", 15, true),
        HistoricalPersonality("pers_16", "শহীদ ধীরেন্দ্রনাথ দত্ত", "Shaheed Dhirendranath Datta", "cat_1947_1971", "sub_pak_movement", "১৮৮৬–১৯৭১", "আইনজীবী ও পাকিস্তান গণপরিষদে বাংলা ভাষাকে অন্যতম রাষ্ট্রভাষা করার প্রথম প্রস্তাবক।", "১৯৪৮ সালের ২৩ ফেব্রুয়ারি গণপরিষদে বাংলাকে অন্যতম রাষ্ট্রভাষা করার দাবি উত্থাপন করেন এবং ১৯৭১ সালে পাকিস্তানি সেনাবাহিনীর হাতে শহীদ হন।", null, "Banglapedia — Datta, Dhirendranath", 16, true),
        HistoricalPersonality("pers_17", "জাহানারা ইমাম", "Jahanara Imam", "cat_liberation_war", "sub_bd_liberation", "১৯২৯–১৯৯৪", "'একাত্তরের দিনগুলি' গ্রন্থের লেখিকা ও ঘাতক দালাল নির্মূল আন্দোলনের নেত্রী।", "মুক্তিযুদ্ধের ব্যক্তিগত দিনলিপি সাহিত্য রচনা করেন এবং যুদ্ধাপরাধ বিচারের দাবিতে নাগরিক আন্দোলন সংগঠিত করেন।", null, "Banglapedia — Imam, Jahanara", 17, true),
        HistoricalPersonality("pers_18", "ড. মুহম্মদ শহীদুল্লাহ", "Dr. Muhammad Shahidullah", "cat_bangla_lit", "sub_lit_pioneers", "১৮৮৫–১৯৬৯", "বহুভাষাবিদ, ভাষাবিজ্ঞানী ও বাংলা একাডেমির অভিধান প্রকল্পের সম্পাদক।", "বাংলা ভাষার প্রাচীন ইতিহাস, চর্যাপদ ও ব্যাকরণ গবেষণায় মৌলিক অবদান রাখেন এবং ১৯৪৮-৫২ বাংলা ভাষার পক্ষে অবস্থান নেন।", null, "Banglapedia — Shahidullah", 18, true),
        HistoricalPersonality("pers_19", "ড. কুদরাত-এ-খুদা", "Dr. Qudrat-i-Khuda", "cat_science_tech", "sub_science_pioneers", "১৯০০–১৯৭৭", "রসায়নবিদ ও স্বাধীন বাংলাদেশের প্রথম শিক্ষা কমিশনের সভাপতি।", "প্রাকৃতিক জৈব রসায়ন গবেষণা, বিসিএসআইআর-এর পূর্বসূরি গবেষণাগার প্রতিষ্ঠা ও ১৯৭৪ সালের কুদরাত-এ-খুদা শিক্ষা কমিশন প্রতিবেদন প্রণয়ন করেন।", null, "Banglapedia — Qudrat-i-Khuda", 19, true),
        HistoricalPersonality("pers_20", "ড. মুহাম্মদ ইউনূস", "Prof. Muhammad Yunus", "cat_current_affairs", "sub_modern_thinkers", "জন্ম: ১৯৪০", "নোবেল শান্তি পুরস্কার বিজয়ী অর্থনীতিবিদ, গ্রামীণ ব্যাংকের প্রতিষ্ঠাতা ও অন্তর্বর্তী সরকারের প্রধান উপদেষ্টা।", "ক্ষুদ্রঋণ ও সামাজিক ব্যবসা মডেলের জন্য ২০০৬ সালে গ্রামীণ ব্যাংকের সঙ্গে যৌথভাবে শান্তিতে নোবেল পুরস্কার পান এবং ২০২৪ সালের আগস্টে অন্তর্বর্তী সরকারের প্রধান উপদেষ্টা নিযুক্ত হন।", "ক্ষুদ্রঋণের আর্থসামাজিক প্রভাব ও পরবর্তী আইনি মামলাসমূহ নিয়ে নীতি-বিশ্লেষকদের মধ্যে বহুমুখী আলোচনা রয়েছে।", "Nobel Foundation & Official Government Records", 20, true),
        HistoricalPersonality("pers_21", "পিনাকী ভট্টাচার্য", "Pinaki Bhattacharya", "cat_current_affairs", "sub_modern_thinkers", "জন্ম: ১৯৬৭", "বাংলাদেশি চিকিৎসক, লেখক ও সমসাময়িক অনলাইন রাজনৈতিক ভাষ্যকার।", "বগুড়ায় জন্মগ্রহণকারী চিকিৎসক ও লেখক, যিনি বাংলাদেশের মুক্তিযুদ্ধের ইতিহাস ও সমসাময়িক রাজনীতি বিষয়ে অনলাইনে নিয়মিত বিশ্লেষণ প্রকাশ করেন।", "তাঁর রাজনৈতিক মন্তব্য ও ঐতিহাসিক ব্যাখ্যাগুলো সমসাময়িক জনপরিসরে ব্যাপক বিতর্ক ও ভিন্নমতের বিষয়।", "Published Books & Public Media Profiles", 21, true)
    )

    fun defaultQuestionBank(adminId: String = "system_seed"): List<SeedQuestionBundle> {
        fun q(
            id: String,
            catId: String,
            subId: String?,
            persId: String?,
            prompt: String,
            options: List<String>,
            correctIndex: Int,
            explanation: String,
            difficulty: String,
            period: String,
            source: String,
            xp: Int = 10
        ): SeedQuestionBundle {
            return SeedQuestionBundle(
                id = id,
                question = Question(
                    id = id,
                    categoryId = catId,
                    subcategoryId = subId,
                    personalityId = persId,
                    promptBn = prompt,
                    optionsBn = options,
                    difficulty = difficulty,
                    historicalPeriod = period,
                    sourceReference = source,
                    status = "published",
                    xpReward = xp,
                    timeLimitSeconds = 20,
                    active = true,
                    createdByAdminId = adminId,
                    approvedByAdminId = adminId
                ),
                answerKey = QuestionAnswerKey(
                    id = id,
                    questionId = id,
                    correctOptionIndex = correctIndex,
                    explanationBn = explanation,
                    sourceReference = source
                )
            )
        }

        return listOf(
            q("q_01", "cat_bd_history", "sub_general_culture", null, "১৯৫২ সালের ২১শে ফেব্রুয়ারি বাংলার রাষ্ট্রভাষা আন্দোলনের স্মরণে কোন আন্তর্জাতিক দিবস পালিত হয়?", listOf("আন্তর্জাতিক মাতৃভাষা দিবস", "বিশ্ব শিক্ষা দিবস", "আন্তর্জাতিক সংস্কৃতি দিবস", "বিশ্ব গণতন্ত্র দিবস"), 0, "১৯৯৯ সালে ইউনেস্কো ২১শে ফেব্রুয়ারিকে আন্তর্জাতিক মাতৃভাষা দিবস হিসেবে স্বীকৃতি দেয়।", "easy", "১৯৫২", "UNESCO Official Records", 10),
            q("q_02", "cat_bd_history", "sub_general_culture", "pers_04", "তিতুমীরের ঐতিহাসিক 'বাঁশের কেল্লা' কোন স্থানে নির্মিত হয়েছিল?", listOf("সোনারগাঁও", "নারিকেলবেড়িয়া", "গৌড়", "পাহাড়পুর"), 1, "চব্বিশ পরগনার নারিকেলবেড়িয়া গ্রামে ১৮৩১ সালে তিতুমীর বাঁশের কেল্লা নির্মাণ করেন।", "easy", "১৮৩১", "Banglapedia", 10),
            q("q_03", "cat_bd_history", "sub_general_culture", "pers_05", "১৯০৬ সালে নিখিল ভারত মুসলিম লীগ কোন শহরে প্রতিষ্ঠিত হয়েছিল?", listOf("কলকাতা", "ঢাকা", "লাহোর", "আলীগড়"), 1, "১৯০৬ সালের ৩০ ডিসেম্বর ঢাকার শাহবাগে নবাব সলিমুল্লাহর উদ্যোগে মুসলিম লীগ প্রতিষ্ঠিত হয়।", "easy", "১৯০৬", "Banglapedia", 10),
            q("q_04", "cat_bd_history", "sub_general_culture", "pers_07", "ঋণ সালিশি বোর্ড গঠনে অবিভক্ত বাংলার কোন মুখ্যমন্ত্রী প্রধান ভূমিকা রাখেন?", listOf("হোসেন শহীদ সোহরাওয়ার্দী", "এ কে ফজলুল হক", "খাজা নাজিমুদ্দিন", "আবুল হাসিম"), 1, "শেরেবাংলা এ কে ফজলুল হক বাংলার দরিদ্র কৃষকদের ঋণমুক্ত করতে ঋণ সালিশি বোর্ড গঠন করেন।", "medium", "১৯৩৮", "Banglapedia", 12),

            q("q_05", "cat_ancient_medieval", null, null, "নওগাঁ জেলার পাহাড়পুরে অবস্থিত সোমপুর মহাবিহার কোন রাজবংশের আমলে নির্মিত?", listOf("সেন বংশ", "পাল বংশ", "মৌর্য বংশ", "গুপ্ত বংশ"), 1, "পাল সম্রাট ধর্মপালের শাসনামলে ৮ম শতকের শেষ দিকে সোমপুর মহাবিহার নির্মিত হয়।", "easy", "৮ম শতক", "UNESCO World Heritage List", 10),
            q("q_06", "cat_ancient_medieval", null, null, "বাংলায় স্বাধীন সুলতানি শাসনের সূচনা করেন কে?", listOf("ফখরুদ্দিন মুবারক শাহ", "ইখতিয়ারউদ্দিন মুহাম্মদ বখতিয়ার খলজি", "ইলিয়াস শাহ", "আলাউদ্দিন হুসেন শাহ"), 0, "১৩৩৮ খ্রিস্টাব্দে ফখরুদ্দিন মুবারক শাহ সোনারগাঁওয়ে স্বাধীন সুলতানি শাসন প্রতিষ্ঠা করেন।", "medium", "১৩৩৮ খ্রি.", "Banglapedia", 12),
            q("q_07", "cat_ancient_medieval", null, null, "ঢাকায় মুঘল সুবাহর রাজধানী 'জাহাঙ্গীরনগর' কে স্থানান্তর করেন?", listOf("শায়েস্তা খান", "ইসলাম খান চিশতী", "মীর জুমলা", "মুর্শিদকুলি খান"), 1, "সুবাহদার ইসলাম খান চিশতী ১৬১০ খ্রিস্টাব্দে রাজমহল থেকে ঢাকায় রাজধানী স্থানান্তর করেন।", "medium", "১৬১০ খ্রি.", "Banglapedia", 12),

            q("q_08", "cat_1947_1971", "sub_pak_movement", "pers_16", "১৯৪৮ সালের ২৩ ফেব্রুয়ারি পাকিস্তান গণপরিষদে বাংলাকে রাষ্ট্রভাষা করার দাবি প্রথম কে তোলেন?", listOf("ধীরেন্দ্রনাথ দত্ত", "শামসুল হক", "তমিজউদ্দিন খান", "আবুল কাশেম"), 0, "কুমিল্লার আইনজীবী ও গণপরিষদ সদস্য ধীরেন্দ্রনাথ দত্ত প্রথম বাংলা ভাষাকে গণপরিষদের অন্যতম ভাষা করার প্রস্তাব দেন।", "easy", "১৯৪৮", "Constituent Assembly Records", 10),
            q("q_09", "cat_1947_1971", "sub_pak_movement", "pers_12", "ঐতিহাসিক ছয় দফা কর্মসূচি ১৯৬৬ সালে কোন শহরে আনুষ্ঠানিকভাবে ঘোষণা করা হয়?", listOf("ঢাকা", "লাহোর", "করাচি", "চট্টগ্রাম"), 1, "১৯৬৬ সালের ৫-৬ ফেব্রুয়ারি লাহোরে বিরোধী দলগুলোর সম্মেলনে শেখ মুজিবুর রহমান ছয় দফা উত্থাপন করেন।", "medium", "১৯৬৬", "Banglapedia", 12),
            q("q_10", "cat_1947_1971", "sub_pak_movement", "pers_08", "১৯৫৭ সালের ঐতিহাসিক কাগমারী সম্মেলন কোন জেলার সন্তোষে অনুষ্ঠিত হয়েছিল?", listOf("ময়মনসিংহ", "টাঙ্গাইল", "বগুড়া", "পাবনা"), 1, "মওলানা ভাসানীর নেতৃত্বে ১৯৫৭ সালের ফেব্রুয়ারিতে টাঙ্গাইলের সন্তোষের কাগমারীতে এই সম্মেলন অনুষ্ঠিত হয়।", "medium", "১৯৫৭", "Banglapedia", 12),

            q("q_11", "cat_liberation_war", "sub_bd_liberation", "pers_13", "১৯৭১ সালের মুজিবনগর সরকারের শপথ গ্রহণ অনুষ্ঠান কোন তারিখে অনুষ্ঠিত হয়?", listOf("১০ এপ্রিল ১৯৭১", "১৭ এপ্রিল ১৯৭১", "২৬ মার্চ ১৯৭১", "১৪ এপ্রিল ১৯৭১"), 1, "১০ এপ্রিল সরকার গঠিত হয় এবং ১৭ এপ্রিল ১৯৭১ মেহেরপুরের বৈদ্যনাথতলায় শপথ গ্রহণ অনুষ্ঠিত হয়।", "easy", "১৯৭১", "Liberation War Museum", 10),
            q("q_12", "cat_liberation_war", "sub_bd_liberation", "pers_15", "১৯৭১ সালের মুক্তিযুদ্ধে মুক্তিবাহিনীর সর্বাধিনায়ক কে ছিলেন?", listOf("জেনারেল এম এ জি ওসমানী", "মেজর খালেদ মোশাররফ", "মেজর কে এম সফিউল্লাহ", "ক্যাপ্টেন রফিকুল ইসলাম"), 0, "জেনারেল মুহাম্মদ আতাউল গণি ওসমানী মুক্তিযুদ্ধের সর্বাধিনায়ক হিসেবে ১১টি সেক্টর সমন্বয় করেন।", "easy", "১৯৭১", "Banglapedia", 10),
            q("q_13", "cat_liberation_war", "sub_bd_liberation", "pers_14", "১৯৭১ সালের ২৭ মার্চ কালুরঘাট বেতার কেন্দ্র থেকে স্বাধীনতার ঘোষণাপত্র পাঠ করেন কোন সামরিক কর্মকর্তা?", listOf("মেজর জিয়াউর রহমান", "মেজর আবু তাহের", "মেজর শফিউল্লাহ", "ফ্লাইট লে. মতিউর রহমান"), 0, "২৭ মার্চ ১৯৭১ মেজর জিয়াউর রহমান চট্টগ্রামের কালুরঘাট বেতার কেন্দ্র থেকে স্বাধীনতার ঘোষণা পাঠ করেন।", "easy", "১৯৭১", "Liberation War Archives", 10),
            q("q_14", "cat_liberation_war", "sub_bd_liberation", "pers_17", "মুক্তিযুদ্ধভিত্তিক প্রখ্যাত দিনলিপি গ্রন্থ 'একাত্তরের দিনগুলি'-এর রচয়িতা কে?", listOf("সেলিনা হোসেন", "জাহানারা ইমাম", "সুফিয়া কামাল", "নীলিমা ইব্রাহিম"), 1, "শহীদ জননী জাহানারা ইমাম ১৯৭১ সালের যুদ্ধকালীন বাস্তব অভিজ্ঞতা নিয়ে 'একাত্তরের দিনগুলি' রচনা করেন।", "easy", "১৯৭১", "Bangla Academy Records", 10),

            q("q_15", "cat_constitution_law", "sub_const_rights", null, "গণপ্রজাতন্ত্রী বাংলাদেশের সংবিধান গণপরিষদে কোন তারিখে গৃহীত হয়?", listOf("১৬ ডিসেম্বর ১৯৭২", "৪ নভেম্বর ১৯৭২", "২৬ মার্চ ১৯৭২", "১০ এপ্রিল ১৯৭২"), 1, "১৯৭২ সালের ৪ নভেম্বর সংবিধান গৃহীত হয় এবং ১৬ ডিসেম্বর ১৯৭২ থেকে কার্যকর হয়।", "medium", "১৯৭২", "Constitution of Bangladesh", 12),
            q("q_16", "cat_constitution_law", "sub_const_rights", null, "বাংলাদেশের সংবিধানের কত নম্বর অনুচ্ছেদে মৌলিক অধিকারের পরিপন্থী আইন বাতিল হওয়ার কথা বলা হয়েছে?", listOf("অনুচ্ছেদ ২৬", "অনুচ্ছেদ ২৭", "অনুচ্ছেদ ৩১", "অনুচ্ছেদ ৪৪"), 0, "সংবিধানের ২৬ নম্বর অনুচ্ছেদে মৌলিক অধিকারের সঙ্গে অসামঞ্জস্য আইন বাতিল বলে উল্লেখ রয়েছে।", "hard", "১৯৭২", "Constitution of Bangladesh Art. 26", 15),
            q("q_17", "cat_constitution_law", null, null, "বাংলাদেশের সর্বোচ্চ আইন কোনটি?", listOf("সংসদীয় আইন", "বাংলাদেশের সংবিধান", "ফৌজদারি কার্যবিধি", "সুপ্রিম কোর্ট রুলস"), 1, "সংবিধানের অনুচ্ছেদ ৭(২) অনুসারে সংবিধান প্রজাতন্ত্রের সর্বোচ্চ আইন।", "easy", "১৯৭২", "Constitution of Bangladesh Art. 7", 10),

            q("q_18", "cat_bengal_muslim", "sub_bengal_sufi", "pers_01", "হযরত শাহ জালাল (রহ.) কোন অঞ্চলে ইসলাম প্রচারের জন্য বিশেষভাবে খ্যাত?", listOf("রাজশাহী", "সিলেট", "খুলনা", "দিনাজপুর"), 1, "১৩০৩ খ্রিস্টাব্দে সিলেট বিজয়ের পর হযরত শাহ জালাল (রহ.) সেখানে স্থায়ীভাবে ইসলাম প্রচার করেন।", "easy", "১৪শ শতক", "Banglapedia", 10),
            q("q_19", "cat_bengal_muslim", "sub_bengal_sufi", "pers_03", "ফরায়েজি আন্দোলনের প্রতিষ্ঠাতা কে ছিলেন?", listOf("দুদু মিয়া", "হাজী শরীয়তউল্লাহ", "সৈয়দ আহমদ", "শাহ ওলিউল্লাহ"), 1, "হাজী শরীয়তউল্লাহ ১৮১৮ সালের পর পূর্ববাংলায় ফরায়েজি আন্দোলন শুরু করেন।", "easy", "১৯শ শতক", "Banglapedia", 10),
            q("q_20", "cat_bengal_muslim", null, null, "ষাট গম্বুজ মসজিদ বাংলাদেশের কোন জেলায় অবস্থিত?", listOf("রাজশাহী", "বাগেরহাট", "কুমিল্লা", "চাঁপাইনবাবগঞ্জ"), 1, "খান জাহান আলী ১৫শ শতকে বাগেরহাটে ষাট গম্বুজ মসজিদ নির্মাণ করেন, যা ইউনেস্কো বিশ্ব ঐতিহ্য।", "easy", "১৫শ শতক", "UNESCO World Heritage", 10),

            q("q_21", "cat_islam_civilization", null, null, "বাগদাদে আব্বাসীয় আমলে প্রতিষ্ঠিত প্রখ্যাত জ্ঞান-বিজ্ঞান কেন্দ্রের নাম কী ছিল?", listOf("বায়তুল হিকমাহ", "আল-আজহার", "দারুল উলুম", "নিজামিয়া মাদ্রাসা"), 0, "খলিফা আল-মামুনের আমলে বাগদাদে বায়তুল হিকমাহ অনুবাদ ও গবেষণার প্রধান কেন্দ্র ছিল।", "medium", "৯ম শতক", "Britannica — House of Wisdom", 12),
            q("q_22", "cat_islam_civilization", null, null, "'আল-কানুন ফিত-তিব্ব' (চিকিৎসাবিজ্ঞানের কানুন) গ্রন্থের রচয়িতা কে?", listOf("আল-বেরুনী", "ইবনে সিনা", "আল-খোয়ারিজমি", "ইবনে বতুতা"), 1, "চিকিৎসাবিজ্ঞানী ও দার্শনিক ইবনে সিনা 'আল-কানুন ফিত-তিব্ব' রচনা করেন।", "easy", "১১শ শতক", "Britannica — Avicenna", 10),

            q("q_23", "cat_world_religions", null, null, "বৌদ্ধধর্মের প্রাচীনতম পালি ধর্মগ্রন্থ সংকলন 'ত্রিপিটক'-এর তিনটি ভাগ কী কী?", listOf("বিনয়, সুত্ত ও অভিধম্ম পিটক", "ঋগ, সাম ও যজুঃ", "তোরা, নেভিইম ও কেতুভিম", "আগমা, সূরা ও বেদ"), 0, "পালি ত্রিপিটক বিনয় পিটক, সুত্ত পিটক এবং অভিধম্ম পিটক—এই তিন ভাগে বিভক্ত।", "medium", "প্রাচীন যুগ", "Britannica — Tipitaka", 12),
            q("q_24", "cat_world_religions", null, null, "প্রাচীন মেসোপটেমিয়ার কোন সভ্যতা 'কিউনিফর্ম' লিপি উদ্ভাবন করেছিল?", listOf("মিশরীয় সভ্যতা", "সুমেরীয় সভ্যতা", "সিন্ধু সভ্যতা", "মায়া সভ্যতা"), 1, "সুমেরীয়রা খ্রিস্টপূর্ব প্রায় ৩২০০ অব্দে কাদামাটির ফলকে কিউনিফর্ম লিপি উদ্ভাবন করে।", "medium", "প্রাচীন যুগ", "Britannica", 12),

            q("q_25", "cat_world_history", null, null, "ইংল্যান্ডে রাজার ক্ষমতা সীমিতকারী ঐতিহাসিক 'ম্যাগনা কার্টা' কোন সালে স্বাক্ষরিত হয়?", listOf("১২১৫ খ্রি.", "১৪৯২ খ্রি.", "১৬৮৮ খ্রি.", "১৭৮৯ খ্রি."), 0, "১২১৫ সালের ১৫ জুন রাজা জন ম্যাগনা কার্টায় সিলমোহর দেন।", "easy", "১২১৫", "UK Parliament Archives", 10),
            q("q_26", "cat_world_history", null, null, "প্রথম বিশ্বযুদ্ধের অবসান ঘটে কোন সালে?", listOf("১৯১৭", "১৯১৮", "১৯১৯", "১৯২০"), 1, "১৯১৮ সালের ১১ নভেম্বর যুদ্ধবিরতির (আর্মিস্টিস) মাধ্যমে প্রথম বিশ্বযুদ্ধের অবসান হয়।", "easy", "১৯১৮", "Britannica", 10),

            q("q_27", "cat_intl_relations", null, null, "বাংলাদেশ কোন সালে জাতিসংঘের পূর্ণ সদস্যপদ লাভ করে?", listOf("১৯৭২", "১৯৭৩", "১৯৭৪", "১৯৭৫"), 2, "১৯৭৪ সালের ১৭ সেপ্টেম্বর বাংলাদেশ জাতিসংঘের ১৩৬তম সদস্য রাষ্ট্র হিসেবে অন্তর্ভুক্ত হয়।", "easy", "১৯৭৪", "United Nations Records", 10),
            q("q_28", "cat_intl_relations", null, null, "সার্ক (SAARC)-এর প্রথম শীর্ষ সম্মেলন ১৯৮৫ সালে কোন শহরে অনুষ্ঠিত হয়?", listOf("কাঠমান্ডু", "নয়াদিল্লি", "ঢাকা", "ইসলামাবাদ"), 2, "১৯৮৫ সালের ৭-৮ ডিসেম্বর ঢাকায় সার্কের প্রথম শীর্ষ সম্মেলন অনুষ্ঠিত হয়।", "easy", "১৯৮৫", "SAARC Secretariat", 10),

            q("q_29", "cat_geography_env", null, null, "বাংলাদেশের বৃহত্তম ম্যানগ্রোভ বনাঞ্চল সুন্দরবন কোন ধরনের বন?", listOf("চিরহরিৎ পাহাড়ি বন", "জোয়ার-ভাটার লবণাক্ত ম্যানগ্রোভ বন", "পর্ণমোচী শালবন", "তৃণভূমি"), 1, "সুন্দরবন বিশ্বের বৃহত্তম জোয়ার-ভাটার ম্যানগ্রোভ বনাঞ্চল এবং ইউনেস্কো বিশ্ব ঐতিহ্য।", "easy", "আধুনিক", "UNESCO & Bangladesh Forest Dept.", 10),
            q("q_30", "cat_geography_env", null, null, "ব্রহ্মপুত্র নদ বাংলাদেশে প্রবেশের পর প্রধান প্রবাহ কী নামে পরিচিত?", listOf("মেঘনা", "যমুনা", "করতোয়া", "সুরমা"), 1, "দেওয়ানগঞ্জের পর ব্রহ্মপুত্রের মূল প্রবাহ যমুনা নামে প্রবাহিত হয়ে গোয়ালন্দে পদ্মার সাথে মিলিত হয়।", "easy", "আধুনিক", "Banglapedia", 10),

            q("q_31", "cat_science_tech", "sub_science_pioneers", "pers_19", "১৯৭৪ সালের স্বাধীন বাংলাদেশের প্রথম জাতীয় শিক্ষা কমিশনের সভাপতি কে ছিলেন?", listOf("ড. মুহম্মদ শহীদুল্লাহ", "ড. কুদরাত-এ-খুদা", "অধ্যাপক আবদুর রাজ্জাক", "ড. জহুরুল হক"), 1, "বিশিষ্ট রসায়নবিদ ড. মুহাম্মদ কুদরাত-এ-খুদার নেতৃত্বে বাংলাদেশের প্রথম শিক্ষা কমিশন প্রতিবেদন প্রণীত হয়।", "medium", "১৯৭৪", "Banglapedia", 12),
            q("q_32", "cat_science_tech", null, null, "বৈদ্যুতিক রোধের (Resistance) আন্তর্জাতিক একক (SI) কী?", listOf("ভোল্ট", "অ্যাম্পিয়ার", "ওহম", "ওয়াট"), 2, "জার্মান পদার্থবিদ জর্জ ওহমের নামানুসারে রোধের এসআই একক 'ওহম' (Ω)।", "easy", "আধুনিক", "NIST / SI Brochure", 10),

            q("q_33", "cat_ai_space", null, null, "বাংলাদেশের প্রথম যোগাযোগ উপগ্রহ 'বঙ্গবন্ধু স্যাটেলাইট-১' কোন তারিখে উৎক্ষেপণ করা হয়?", listOf("১১ মে ২০১৮", "১৬ ডিসেম্বর ২০১৮", "২৬ মার্চ ২০১৮", "১ জানুয়ারি ২০১৯"), 0, "যুক্তরাষ্ট্রের কেনেডি স্পেস সেন্টার থেকে ফ্যালকন-৯ রকেটে ১১ মে ২০১৮ (বাংলাদেশ সময় ১২ মে) উৎক্ষেপণ হয়।", "medium", "২০১৮", "SpaceX / BTRC Records", 12),
            q("q_34", "cat_ai_space", null, null, "কৃত্রিম বুদ্ধিমত্তায় 'Transformer' স্থাপত্যের ভিত্তিস্থাপনকারী ২০১৭ সালের প্রবন্ধটির শিরোনাম কী?", listOf("Deep Residual Learning", "Attention Is All You Need", "ImageNet Classification", "Playing Atari with Deep RL"), 1, "ভাসওয়ানি ও সহলেখকদের ২০১৭ সালের 'Attention Is All You Need' প্রবন্ধ আধুনিক LLM-এর ভিত্তি স্থাপন করে।", "hard", "২০১৭", "NeurIPS 2017 Proceedings", 15),

            q("q_35", "cat_bangla_lit", "sub_lit_pioneers", "pers_06", "'সুলতানার স্বপ্ন' (Sultana's Dream) গ্রন্থটি কে রচনা করেন?", listOf("কামিনী রায়", "বেগম রোকেয়া সাখাওয়াত হোসেন", "সুফিয়া কামাল", "নূরজাহান বেগম"), 1, "বেগম রোকেয়া ১৯০৫ সালে নারীবাদী কল্পকাহিনী 'Sultana's Dream' ইংরেজিতে রচনা করেন।", "easy", "১৯০৫", "Banglapedia", 10),
            q("q_36", "cat_bangla_lit", "sub_lit_pioneers", "pers_10", "কাজী নজরুল ইসলামের 'বিদ্রোহী' কবিতা প্রথম কোন পত্রিকায় প্রকাশিত হয়?", listOf("সওগাত", "বিজলী", "সবুজপত্র", "কল্লোল"), 1, "১৯২২ সালের জানুয়ারি মাসে সাপ্তাহিক 'বিজলী' পত্রিকায় 'বিদ্রোহী' কবিতা প্রথম প্রকাশিত হয়।", "medium", "১৯২২", "Nazrul Institute", 12),
            q("q_37", "cat_bangla_lit", "sub_lit_pioneers", "pers_18", "বাংলা ভাষার প্রাচীনতম নিদর্শন কোনটি হিসেবে স্বীকৃত?", listOf("শ্রীকৃষ্ণকীর্তন", "চর্যাপদ", "মঙ্গলকাব্য", "বৈষ্ণব পদাবলি"), 1, "ড. হরপ্রসাদ শাস্ত্রী আবিষ্কৃত ও ড. মুহম্মদ শহীদুল্লাহ প্রমুখ কর্তৃক বিশ্লেষিত চর্যাপদ বাংলা ভাষার প্রাচীনতম নিদর্শন।", "easy", "৮ম–১২শ শতক", "Banglapedia", 10),

            q("q_38", "cat_english", null, null, "Choose the grammatically correct sentence in English:", listOf("Neither the students nor the teacher were present.", "Neither the students nor the teacher was present.", "Neither the students or the teacher was present.", "Neither the students nor the teacher are be present."), 1, "With 'neither ... nor', the verb agrees with the closer subject ('the teacher' -> singular 'was').", "medium", "Modern Grammar", "Oxford Learner's Grammar", 12),
            q("q_39", "cat_english", null, null, "What is the closest synonym of the word 'Ephemeral'?", listOf("Permanent", "Short-lived", "Ancient", "Abundant"), 1, "'Ephemeral' means lasting for a very short time ('short-lived').", "medium", "Vocabulary", "Merriam-Webster", 12),

            q("q_40", "cat_mathematics", null, null, "একটি সমকোণী ত্রিভুজের দুইটি বাহু ৩ সেমি ও ৪ সেমি হলে অতিভুজের দৈর্ঘ্য কত?", listOf("৫ সেমি", "৬ সেমি", "৭ সেমি", "১২ সেমি"), 0, "পিথাগোরাসের উপপাদ্য অনুসারে √(৩² + ৪²) = √২৫ = ৫ সেমি।", "easy", "জ্যামিতি", "Euclidean Geometry", 10),
            q("q_41", "cat_mathematics", null, null, "যদি ২x + ৬ = ২০ হয়, তবে x-এর মান কত?", listOf("৫", "৬", "৭", "৮"), 2, "২x = ২০ - ৬ = ১৪, সুতরাং x = ১৪ / ২ = ৭।", "easy", "বীজগণিত", "Elementary Algebra", 10),

            q("q_42", "cat_biology", null, null, "মানবদেহের কোষের কোন অঙ্গাণুকে 'কোষের শক্তিঘর' (Powerhouse) বলা হয়?", listOf("রাইবোজোম", "মাইটোকন্ড্রিয়া", "গলগি বডি", "লাইসোজোম"), 1, "মাইটোকন্ড্রিয়া শ্বসনের মাধ্যমে এটিপি (ATP) শক্তি উৎপাদন করে।", "easy", "কোষবিদ্যা", "Campbell Biology", 10),
            q("q_43", "cat_biology", null, null, "রক্তের কোন কণিকা শরীরে রোগজীবাণুর বিরুদ্ধে প্রতিরক্ষা গড়ে তোলে?", listOf("লোহিত রক্তকণিকা", "শ্বেত রক্তকণিকা", "অণুচক্রিকা", "প্লাজমা"), 1, "শ্বেত রক্তকণিকা (Leukocytes) শরীরের রোগ প্রতিরোধ ব্যবস্থায় মূল ভূমিকা পালন করে।", "easy", "মানবদেহ", "WHO / Hematology Basics", 10),

            q("q_44", "cat_sports", null, null, "বাংলাদেশ জাতীয় ক্রিকেট দল কোন সালে টেস্ট ক্রিকেটের মর্যাদা (Test Status) লাভ করে?", listOf("১৯৯৯", "২০০০", "২০০১", "২০০৩"), 1, "২০০০ সালের ২৬ জুন আইসিসি বাংলাদেশকে দশম টেস্ট খেলুড়ে দেশের মর্যাদা দেয়।", "easy", "২০০০", "ICC Official Records", 10),
            q("q_45", "cat_sports", null, null, "২০২২ ও ২০২৪ সালে টানা দুইবার সাফ (SAFF) নারী ফুটবল চ্যাম্পিয়নশিপের শিরোপা জেতে কোন দেশ?", listOf("ভারত", "বাংলাদেশ", "নেপাল", "ভুটান"), 1, "বাংলাদেশ নারী ফুটবল দল ২০২২ এবং ২০২৪ সালে পরপর দুইবার সাফ চ্যাম্পিয়নশিপ জয় করে।", "easy", "২০২২–২০২৪", "SAFF Official Records", 10),

            q("q_46", "cat_general_knowledge", null, "pers_11", "বাংলাদেশের জাতীয় সংগীত 'আমার সোনার বাংলা'-র প্রথম কত চরণ আনুষ্ঠানিকভাবে পরিবেশিত হয়?", listOf("প্রথম ৪ চরণ", "প্রথম ১০ চরণ", "প্রথম ১২ চরণ", "প্রথম ৮ চরণ"), 1, "রবীন্দ্রনাথ ঠাকুরের রচিত গানটির প্রথম দশ চরণ বাংলাদেশের জাতীয় সংগীত হিসেবে গৃহীত।", "easy", "১৯৭১–আধুনিক", "Bangladesh National Anthem Rules 1978", 10),
            q("q_47", "cat_general_knowledge", null, null, "বাংলাদেশের জাতীয় প্রতীকে শাপলা ফুলের দুই পাশে কী রয়েছে?", listOf("ধানের শীষ ও পাট পাতা", "পদ্ম ও গোলাপ", "শাল ও সেগুন পাতা", "আম ও কাঁঠাল পাতা"), 0, "জাতীয় প্রতীকের কেন্দ্রে পানিতে ভাসমান শাপলা, দুই পাশে ধানের শীষ এবং উপরে তিনটি পাট পাতা ও চারটি তারকা রয়েছে।", "easy", "১৯৭২", "Constitution of Bangladesh Art. 4", 10),

            q("q_48", "cat_current_affairs", "sub_modern_thinkers", "pers_20", "২০০৬ সালে ক্ষুদ্রঋণ ও সামাজিক ব্যবসার মাধ্যমে শান্তিতে নোবেল পুরস্কার লাভ করেন কে?", listOf("ড. অমর্ত্য সেন", "ড. মুহাম্মদ ইউনূস", "স্যার ফজলে হাসান আবেদ", "ড. রেহমান সোবহান"), 1, "অধ্যাপক ড. মুহাম্মদ ইউনূস ও গ্রামীণ ব্যাংক ২০০৬ সালে যৌথভাবে শান্তিতে নোবেল পুরস্কার লাভ করেন।", "easy", "২০০৬", "Nobel Prize Foundation", 10),
            q("q_49", "cat_current_affairs", "sub_modern_thinkers", "pers_21", "সমসাময়িক বাংলাদেশি লেখক ও অনলাইন বিশ্লেষক পিনাকী ভট্টাচার্য পেশাগতভাবে মূলত কোন ক্ষেত্রের স্নাতক?", listOf("প্রকৌশল", "চিকিৎসাবিজ্ঞান", "স্থাপত্য", "রসায়ন"), 1, "পিনাকী ভট্টাচার্য চিকিৎসা শাস্ত্রে স্নাতক সম্পন্ন করার পর লেখালেখি ও সমসাময়িক রাজনৈতিক বিশ্লেষণে পরিচিতি পান।", "medium", "সমসাময়িক", "Published Author Biography", 12)
        )
    }
}

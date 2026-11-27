package com.example.data

import com.example.model.*

// STAMBH CLASSES डिफ़ॉल्ट संस्था डेटा, 80+ क्विज़ प्रश्न (कक्षा 7-12), शिक्षक, NCERT लिंक व अध्ययन सामग्री
object DefaultSeedData {

    val defaultNavTabs = listOf(
        NavTabConfig("home", "होम", "Home", "HOME", true, 0L),
        NavTabConfig("books", "किताबें", "Books", "BOOK", true, 1L),
        NavTabConfig("quiz", "क्विज़", "Quiz", "QUIZ", true, 2L),
        NavTabConfig("notices", "सूचना", "Notices", "NOTICES", true, 3L),
        NavTabConfig("profile", "प्रोफ़ाइल", "Profile", "PROFILE", true, 4L)
    )

    val defaultHomeBlocks = listOf(
        HomeBlockConfig("BANNER", "स्वागत व नया बैच बैनर", "Hero & New Batch Banner", true, 0L),
        HomeBlockConfig("CAROUSEL", "बैनर स्लाइड कैरोसेल", "Banner Carousel", true, 1L),
        HomeBlockConfig("QUOTE_COUNTDOWN", "आज का विचार व परीक्षा काउंटडाउन", "Thought & Countdown", true, 2L),
        HomeBlockConfig("GOALS", "आज के पढ़ाई-लक्ष्य", "Today's Study Goals", true, 3L),
        HomeBlockConfig("CALCULATOR", "प्रतिशत कैलकुलेटर", "Percentage Calculator", true, 4L),
        HomeBlockConfig("NOTICES", "ताज़ा सूचनाएँ", "Latest Notices", true, 5L),
        HomeBlockConfig("QUICK_TOOLS", "त्वरित अकादमिक टूल्स", "Quick Academic Tools", true, 6L),
        HomeBlockConfig("CUSTOM_CARDS", "कस्टम बटन / कार्ड", "Custom Action Cards", true, 7L),
        HomeBlockConfig("TEACHERS", "अनुभवी शिक्षक", "Our Teachers", false, 8L),
        HomeBlockConfig("TOPPERS", "हमारे टॉपर", "Toppers Showcase", false, 9L),
        HomeBlockConfig("FAQ", "अक्सर पूछे जाने वाले प्रश्न", "FAQ Preview", false, 10L)
    )

    val defaultBatches = listOf(
        BatchInfo("b1", "पहला बैच (प्रातःकालीन)", "Batch 1 (Morning)", "07:00 AM – 11:00 AM", "09/03/2026", "फीस की जानकारी के लिए संपर्क करें"),
        BatchInfo("b2", "दूसरा बैच", "Batch 2", "10:00 AM से (समाप्ति का समय संस्था से पूछें)", "09/03/2026", "फीस की जानकारी के लिए संपर्क करें")
    )

    val defaultContacts = listOf(
        ContactPerson("c1", "Dinkar Sir", "Director / Head", "+91 92102 11249", true, true),
        ContactPerson("c2", "Sujeet Sir", "Senior Coordinator", "+91 88094 58111", true, true),
        ContactPerson("c3", "STAMBH Helpline", "Office Desk", "+91 96937 68226", true, true)
    )

    val defaultFaqItems = listOf(
        FaqItem("f1", "STAMBH CLASSES में किन कक्षाओं की पढ़ाई होती है?", "Which classes and boards are taught at STAMBH CLASSES?",
            "कक्षा 7 से 12 तक BSEB (बिहार बोर्ड) और CBSE दोनों बोर्ड की पूरी तैयारी कराई जाती है।",
            "Classes 7 to 12 for both BSEB (Bihar Board) and CBSE boards.", 1L),
        FaqItem("f2", "नया बैच कब शुरू हो रहा है और समय क्या है?", "When does the new batch start and what are the timings?",
            "नया बैच 09/03/2026 से शुरू है। पहला बैच 07:00 AM–11:00 AM तथा दूसरा बैच 10:00 AM से है।",
            "New batch starts 09/03/2026. Batch 1: 07:00 AM–11:00 AM; Batch 2: from 10:00 AM.", 2L),
        FaqItem("f3", "क्या STAMBH CLASSES की कोई और शाखा है?", "Does STAMBH CLASSES have any other branch?",
            "नहीं। STAMBH CLASSES के नाम से कोई दूसरी शाखा नहीं है। केवल Block Colony Road, New Area, Goh centre हमारा है।",
            "No. Only Block Colony Road, New Area, Goh centre is ours.", 3L)
    )

    val defaultHolidays = listOf(
        HolidayItem("h1", "09/03/2026", "नया बैच शुभारंभ कार्यक्रम", "New Batch Inauguration", "EVENT"),
        HolidayItem("h2", "रविवार (Every Sunday)", "साप्ताहिक टेस्ट एवं रिवीजन", "Weekly Assessment & Revision", "EXAM")
    )

    val defaultConfig = InstituteConfig(
        navTabs = defaultNavTabs,
        homeBlocks = defaultHomeBlocks,
        batches = defaultBatches,
        contacts = defaultContacts,
        faqs = defaultFaqItems,
        holidays = defaultHolidays
    )

    val defaultNcertLinks = listOf(
        NcertOfficialLink("ncert_7_math", "stambh_goh", 7L, "Mathematics", "कक्षा 7 गणित — आधिकारिक NCERT पोर्टल", "Class 7 Maths — Official NCERT Textbook", "https://ncert.nic.in/textbook.php?gemh1=0-13", 1L),
        NcertOfficialLink("ncert_8_sci", "stambh_goh", 8L, "Science", "कक्षा 8 विज्ञान — आधिकारिक NCERT पोर्टल", "Class 8 Science — Official NCERT Textbook", "https://ncert.nic.in/textbook.php?hesc1=0-13", 2L),
        NcertOfficialLink("ncert_9_sci", "stambh_goh", 9L, "Science", "कक्षा 9 विज्ञान — आधिकारिक NCERT पोर्टल", "Class 9 Science — Official NCERT Textbook", "https://ncert.nic.in/textbook.php?iesc1=0-12", 3L),
        NcertOfficialLink("ncert_10_math", "stambh_goh", 10L, "Mathematics", "कक्षा 10 गणित — आधिकारिक NCERT पोर्टल", "Class 10 Maths — Official NCERT Textbook", "https://ncert.nic.in/textbook.php?jemh1=0-14", 4L),
        NcertOfficialLink("ncert_11_phy", "stambh_goh", 11L, "Physics", "कक्षा 11 भौतिकी — आधिकारिक NCERT पोर्टल", "Class 11 Physics — Official NCERT Textbook", "https://ncert.nic.in/textbook.php?keph1=0-7", 5L),
        NcertOfficialLink("ncert_12_chem", "stambh_goh", 12L, "Chemistry", "कक्षा 12 रसायन — आधिकारिक NCERT पोर्टल", "Class 12 Chemistry — Official NCERT Textbook", "https://ncert.nic.in/textbook.php?lech1=0-5", 6L)
    )

    val defaultTeachers = listOf(
        Teacher(
            id = "teacher_dinkar",
            name = "Dinkar Sir",
            roleHi = "निदेशक / प्रमुख (Director / Head)",
            roleEn = "Director / Head of Institute",
            subjectsHi = "शैक्षणिक मार्गदर्शन एवं विज्ञान",
            subjectsEn = "Academic Direction & Guidance",
            phone = "+91 92102 11249",
            orderIndex = 1L
        ),
        Teacher(
            id = "teacher_sanjeev",
            name = "Sanjeev Sir",
            roleHi = "वरिष्ठ गणित शिक्षक",
            roleEn = "Senior Mathematics Faculty",
            subjectsHi = "गणित (कक्षा 7 से 12 - BSEB & CBSE)",
            subjectsEn = "Mathematics (Classes 7 to 12 - BSEB & CBSE)",
            phone = "+91 88094 58111",
            orderIndex = 2L
        ),
        Teacher(
            id = "teacher_raushan",
            name = "Raushan Sir",
            roleHi = "जीव विज्ञान एवं भौतिकी शिक्षक",
            roleEn = "Biology & Physics Faculty",
            subjectsHi = "जीव विज्ञान (Biology) / भौतिकी (Physics)",
            subjectsEn = "Biology / Physics",
            phone = "+91 96937 68226",
            orderIndex = 3L
        ),
        Teacher(
            id = "teacher_amit",
            name = "Amit Sir",
            roleHi = "रसायन विज्ञान शिक्षक",
            roleEn = "Chemistry Faculty",
            subjectsHi = "रसायन विज्ञान (Chemistry - BSEB & CBSE)",
            subjectsEn = "Chemistry (BSEB & CBSE)",
            phone = "+91 92102 11249",
            orderIndex = 4L
        )
    )

    val defaultQuotes = listOf(
        QuoteItem(
            id = "quote_1",
            textHi = "रटें नहीं—समझें, आगे बढ़ें। जो विषय समझ में आ जाए, वही जीवन भर साथ रहता है।",
            textEn = "Learn with understanding, move forward with confidence. Concepts understood stay for life.",
            author = "STAMBH CLASSES (Estd-2017)"
        ),
        QuoteItem(
            id = "quote_2",
            textHi = "रोज़ का छोटा प्रयास एक दिन बड़ी सफलता में बदल जाता है।",
            textEn = "Small daily improvements over time lead to extraordinary board results.",
            author = "Dinkar Sir"
        ),
        QuoteItem(
            id = "quote_3",
            textHi = "सफलता का कोई शॉर्टकट नहीं होता—नियमित अभ्यास और सही मार्गदर्शन ही कुंजी है।",
            textEn = "There is no shortcut to success—consistent practice and right mentorship are the keys.",
            author = "STAMBH Faculty"
        )
    )

    val defaultNotices = listOf(
        Notice(
            id = "notice_new_batch",
            titleHi = "नया बैच 09/03/2026 से प्रारंभ!",
            titleEn = "New Batch Starting from 09/03/2026!",
            bodyHi = "कक्षा 7 से 12 (BSEB और CBSE) के नए बैच 09/03/2026 से शुरू हो रहे हैं। पहला बैच: 07:00 AM–11:00 AM, दूसरा बैच: 10:00 AM से। प्रवेश व फीस जानकारी के लिए New Area, Goh केंद्र पर संपर्क करें।",
            bodyEn = "New batches for Classes 7–12 (BSEB & CBSE) start 09/03/2026. Batch 1: 07:00 AM–11:00 AM; Batch 2: from 10:00 AM. Contact New Area, Goh centre for admission & fee details.",
            category = "ADMISSION",
            pinned = true,
            expiresAtMillis = 0L
        ),
        Notice(
            id = "notice_authenticity",
            titleHi = "महत्वपूर्ण सूचना: केवल एक ही केंद्र",
            titleEn = "Important Notice: Only One Centre",
            bodyHi = "STAMBH CLASSES के नाम से कोई दूसरी शाखा नहीं है। केवल Block Colony Road, New Area, Goh (Bihar 824203) केंद्र ही हमारा आधिकारिक संस्थान है।",
            bodyEn = "There is no other branch of STAMBH CLASSES. Only Block Colony Road, New Area, Goh (Bihar 824203) is our official centre.",
            category = "IMPORTANT",
            pinned = true,
            expiresAtMillis = 0L
        ),
        Notice(
            id = "notice_weekly_test",
            titleHi = "साप्ताहिक टेस्ट एवं डेली क्विज़ अभ्यास",
            titleEn = "Weekly Test & Daily Quiz Practice",
            bodyHi = "सभी विद्यार्थी ऐप के क्विज़ सेक्शन में रोज़ कम से कम 1 टेस्ट अवश्य दें और किताबें सेक्शन से महत्वपूर्ण सूत्र नोट्स पढ़ें।",
            bodyEn = "All students should attempt at least 1 quiz daily in the Quiz tab and revise formula sheets from the Books section.",
            category = "EXAM",
            pinned = false,
            expiresAtMillis = 0L
        )
    )

    val defaultToppers = listOf(
        Topper(
            id = "topper_1",
            studentName = "अंकित कुमार (Ankit Kumar)",
            studentClass = 10L,
            board = "BSEB",
            percentage = "94.6% (473/500)",
            year = "2026",
            rankTitleHi = "जिला टॉपर सूची - कक्षा 10",
            rankTitleEn = "District Merit List - Class 10"
        ),
        Topper(
            id = "topper_2",
            studentName = "प्रिया कुमारी (Priya Kumari)",
            studentClass = 12L,
            board = "BSEB",
            percentage = "92.2% (Science)",
            year = "2026",
            rankTitleHi = "प्रखंड प्रथम स्थान - विज्ञान संकाय",
            rankTitleEn = "Block Rank 1 - Science Stream"
        ),
        Topper(
            id = "topper_3",
            studentName = "रोहित शर्मा (Rohit Sharma)",
            studentClass = 10L,
            board = "CBSE",
            percentage = "95.4%",
            year = "2026",
            rankTitleHi = "गणित व विज्ञान में 98 अंक",
            rankTitleEn = "98 Marks in Maths & Science"
        )
    )

    val defaultGallery = listOf(
        GalleryItem(
            id = "gal_1",
            titleHi = "नया बैच ओरिएंटेशन - New Area, Goh",
            titleEn = "New Batch Orientation - New Area, Goh",
            category = "Campus",
            imageUrl = "https://images.unsplash.com/photo-1523050854058-8df90110c9f1?w=800"
        ),
        GalleryItem(
            id = "gal_2",
            titleHi = "विज्ञान प्रयोग एवं अवधारणा कक्षा",
            titleEn = "Science Concept & Doubt Session",
            category = "Classroom",
            imageUrl = "https://images.unsplash.com/photo-1509062522246-3755977927d7?w=800"
        ),
        GalleryItem(
            id = "gal_3",
            titleHi = "टॉपर सम्मान समारोह",
            titleEn = "Toppers Felicitation Ceremony",
            category = "Awards",
            imageUrl = "https://images.unsplash.com/photo-1541339907198-e08756dedf3f?w=800"
        )
    )

    val defaultBooks = listOf(
        BookItem(
            id = "book_math_10_notes",
            titleHi = "कक्षा 10 गणित - द्विघात समीकरण एवं त्रिकोणमिति नोट्स",
            titleEn = "Class 10 Maths - Quadratic & Trigonometry Notes",
            studentClass = 10L,
            subject = "Mathematics",
            bookType = "NOTES",
            board = "BSEB & CBSE",
            pdfUrl = "https://ncert.nic.in/textbook/pdf/jemh104.pdf",
            descriptionHi = "संपूर्ण अवधारणा, हल उदाहरण और बोर्ड परीक्षा प्रश्न।",
            descriptionEn = "Complete concepts, solved examples, and board exam problems.",
            allowDownload = true,
            pinned = true,
            linkedQuizId = "quiz_math_10",
            fileSizeLabel = "NCERT / Notes"
        ),
        BookItem(
            id = "book_sci_10_ncert",
            titleHi = "कक्षा 10 विज्ञान - रासायनिक अभिक्रियाएँ एवं प्रकाश",
            titleEn = "Class 10 Science - Chemical Reactions & Light",
            studentClass = 10L,
            subject = "Science",
            bookType = "NCERT",
            board = "BSEB & CBSE",
            pdfUrl = "https://ncert.nic.in/textbook/pdf/jesc101.pdf",
            descriptionHi = "आधिकारिक NCERT अध्याय PDF (ncert.nic.in से)।",
            descriptionEn = "Official NCERT chapter PDF from ncert.nic.in.",
            allowDownload = true,
            pinned = true,
            linkedQuizId = "quiz_science_10",
            fileSizeLabel = "NCERT Official"
        ),
        BookItem(
            id = "book_phy_12_qb",
            titleHi = "कक्षा 12 भौतिकी - स्थिरवैद्युतिकी एवं धारा प्रश्न बैंक",
            titleEn = "Class 12 Physics - Electrostatics & Current Q-Bank",
            studentClass = 12L,
            subject = "Physics",
            bookType = "QUESTION_BANK",
            board = "BSEB & CBSE",
            pdfUrl = "https://ncert.nic.in/textbook/pdf/leph101.pdf",
            descriptionHi = "महत्वपूर्ण वस्तुनिष्ठ व दीर्घ उत्तरीय प्रश्न संग्रह।",
            descriptionEn = "Important objective and long-answer question collection.",
            allowDownload = true,
            pinned = false,
            linkedQuizId = "quiz_physics_12",
            fileSizeLabel = "Question Bank"
        ),
        BookItem(
            id = "book_chem_12_pyq",
            titleHi = "कक्षा 12 रसायन विज्ञान - पिछले वर्ष के प्रश्न-पत्र",
            titleEn = "Class 12 Chemistry - Previous Year Papers",
            studentClass = 12L,
            subject = "Chemistry",
            bookType = "PREVIOUS_YEAR",
            board = "BSEB & CBSE",
            pdfUrl = "https://ncert.nic.in/textbook/pdf/lech101.pdf",
            descriptionHi = "बोर्ड परीक्षा के लिए विगत वर्षों के हल प्रश्न-पत्र।",
            descriptionEn = "Previous years solved board question papers.",
            allowDownload = true,
            pinned = false,
            linkedQuizId = "quiz_chemistry_12",
            fileSizeLabel = "PYQ Set"
        )
    )

    val defaultStudyMaterials = listOf(
        StudyMaterial(
            id = "mat_formula_math",
            titleHi = "कक्षा 10 व 12 गणित — महत्वपूर्ण सूत्र पत्रक",
            titleEn = "Class 10 & 12 Maths — Key Formula Sheet",
            materialType = "FORMULA_SHEET",
            studentClass = 10L,
            subject = "Mathematics",
            contentHi = "• (a+b)² = a² + 2ab + b²\n• द्विघात सूत्र: x = (-b ± √(b² - 4ac)) / 2a\n• sin²θ + cos²θ = 1\n• 1 + tan²θ = sec²θ\n• समांतर श्रेढ़ी n-वाँ पद: aₙ = a + (n-1)d\n• वृत्त का क्षेत्रफल = πr², परिधि = 2πr\n• गोले का आयतन = (4/3)πr³",
            contentEn = "• (a+b)² = a² + 2ab + b²\n• Quadratic Formula: x = (-b ± √(b² - 4ac)) / 2a\n• sin²θ + cos²θ = 1\n• 1 + tan²θ = sec²θ\n• AP nth term: aₙ = a + (n-1)d\n• Circle Area = πr², Circumference = 2πr\n• Sphere Volume = (4/3)πr³"
        ),
        StudyMaterial(
            id = "mat_formula_physics",
            titleHi = "भौतिकी — प्रमुख सूत्र (Physics Formulas)",
            titleEn = "Physics — Essential Formulas",
            materialType = "FORMULA_SHEET",
            studentClass = 12L,
            subject = "Physics",
            contentHi = "• ओम का नियम: V = I × R\n• कूलॉम का नियम: F = k(q₁q₂)/r²\n• दर्पण सूत्र: 1/f = 1/v + 1/u\n• लेंस सूत्र: 1/f = 1/v - 1/u\n• गति का समीकरण: v = u + at, s = ut + ½at²\n• शक्ति: P = V × I = I²R",
            contentEn = "• Ohm's Law: V = I × R\n• Coulomb's Law: F = k(q₁q₂)/r²\n• Mirror Formula: 1/f = 1/v + 1/u\n• Lens Formula: 1/f = 1/v - 1/u\n• Motion: v = u + at, s = ut + ½at²\n• Electric Power: P = V × I = I²R"
        ),
        StudyMaterial(
            id = "mat_timetable",
            titleHi = "दैनिक बैच समय-सारिणी (Goh Centre)",
            titleEn = "Daily Batch Timetable (Goh Centre)",
            materialType = "TIMETABLE",
            studentClass = 10L,
            subject = "All Subjects",
            contentHi = "• पहला बैच: सुबह 07:00 AM से 11:00 AM (कक्षा 7–12 नियमित कक्षाएँ)\n• दूसरा बैच: सुबह 10:00 AM से (समाप्ति समय हेतु कार्यालय से संपर्क करें)\n• सोमवार-बुधवार: गणित व भौतिकी\n• गुरुवार-शुक्रवार: रसायन व जीव विज्ञान\n• शनिवार: हिंदी, अंग्रेज़ी, सामाजिक विज्ञान व साप्ताहिक टेस्ट",
            contentEn = "• Batch 1: 07:00 AM – 11:00 AM (Regular Classes 7–12)\n• Batch 2: From 10:00 AM (Ask centre for closing time)\n• Mon–Wed: Maths & Physics\n• Thu–Fri: Chemistry & Biology\n• Saturday: Hindi, English, Social Science & Weekly Test"
        ),
        StudyMaterial(
            id = "mat_homework",
            titleHi = "इस सप्ताह का होमवर्क / असाइनमेंट",
            titleEn = "This Week's Homework / Assignment",
            materialType = "HOMEWORK",
            studentClass = 10L,
            subject = "Mathematics",
            contentHi = "1. NCERT अध्याय 4 (द्विघात समीकरण) के प्रश्नावली 4.2 व 4.3 के सभी प्रश्न कॉपी में हल करें।\n2. विज्ञान के 10 रासायनिक समीकरण संतुलित करें।\n3. ऐप में 'गणित' व 'विज्ञान' क्विज़ पूरा करें।",
            contentEn = "1. Solve all exercises 4.2 & 4.3 from NCERT Chapter 4 (Quadratic Equations).\n2. Balance 10 chemical equations from Chapter 1.\n3. Complete the Maths & Science quizzes in the app.",
            dueDateLabel = "Saturday Test"
        ),
        StudyMaterial(
            id = "mat_pyq_summary",
            titleHi = "BSEB & CBSE मॉडल व पिछले वर्ष प्रश्न-पत्र गाइड",
            titleEn = "BSEB & CBSE Model & Previous Year Papers Guide",
            materialType = "PREVIOUS_PAPER",
            studentClass = 12L,
            subject = "All Subjects",
            contentHi = "• BSEB 10वीं/12वीं: 50% वस्तुनिष्ठ (OMR) + 50% लघु/दीर्घ उत्तरीय अभ्यास करें।\n• CBSE: केस-स्टडी व NCERT उदाहरण प्रश्न अनिवार्य रूप से हल करें।",
            contentEn = "• BSEB 10th/12th: Practice 50% Objective (OMR) + 50% Subjective.\n• CBSE: Focus on Case-Study & NCERT Exemplar questions."
        )
    )

    val faqs = listOf(
        Pair(
            "क्या STAMBH CLASSES की कोई दूसरी शाखा है?" to "Is there any other branch of STAMBH CLASSES?",
            "नहीं। STAMBH CLASSES के नाम से कोई दूसरी शाखा नहीं है। केवल Block Colony Road, New Area, Goh (Bihar 824203) केंद्र हमारा है।" to
                "No. There is no other branch of STAMBH CLASSES. Only Block Colony Road, New Area, Goh (Bihar 824203) is our centre."
        ),
        Pair(
            "नया बैच कब शुरू हो रहा है और समय क्या है?" to "When does the new batch start and what are the timings?",
            "नया बैच 09/03/2026 से शुरू हो रहा है। पहला बैच 07:00 AM – 11:00 AM और दूसरा बैच 10:00 AM से चलता है।" to
                "New batch starts from 09/03/2026. First batch runs 07:00 AM – 11:00 AM and second batch starts from 10:00 AM."
        ),
        Pair(
            "कौन-कौन से बोर्ड और कक्षाएँ पढ़ाई जाती हैं?" to "Which boards and classes are taught?",
            "यहाँ कक्षा 7 से कक्षा 12 तक BSEB (बिहार बोर्ड) और CBSE दोनों बोर्ड की तैयारी कराई जाती है।" to
                "We teach Classes 7 to 12 for both BSEB (Bihar Board) and CBSE."
        ),
        Pair(
            "फीस की जानकारी कैसे मिलेगी?" to "How can I know the fee structure?",
            "फीस की जानकारी के लिए कृपया +91 92102 11249 (Dinkar Sir) या +91 88094 58111 (Sujeet Sir) पर कॉल या WhatsApp करें।" to
                "Please call or WhatsApp +91 92102 11249 (Dinkar Sir) or +91 88094 58111 (Sujeet Sir) for fee details."
        )
    )

    val ncertClassLinks = listOf(
        7 to "https://ncert.nic.in/textbook.php?hemh1=0-13",
        8 to "https://ncert.nic.in/textbook.php?hemh1=0-13",
        9 to "https://ncert.nic.in/textbook.php?iemh1=0-12",
        10 to "https://ncert.nic.in/textbook.php?jemh1=0-14",
        11 to "https://ncert.nic.in/textbook.php?kemh1=0-14",
        12 to "https://ncert.nic.in/textbook.php?lemh1=0-6"
    )

    // 8 Pre-loaded Quizzes (10 Questions each = 80 Questions across Maths, Science, Physics, Chemistry, Biology, Social Science, Hindi, English!)
    val defaultQuizzes: List<QuizItem> by lazy {
        listOf(
            QuizItem(
                id = "quiz_math_10",
                titleHi = "गणित मास्टर क्विज़ (कक्षा 7–10)",
                titleEn = "Mathematics Mastery Quiz (Class 7–10)",
                studentClass = 10L,
                subject = "Mathematics",
                difficulty = "MEDIUM",
                durationMinutes = 10L,
                linkedBookId = "book_math_10_notes",
                dailyChallenge = true,
                questions = mathQuestions()
            ),
            QuizItem(
                id = "quiz_science_10",
                titleHi = "विज्ञान मूल अवधारणा क्विज़ (कक्षा 7–10)",
                titleEn = "Science Core Concepts Quiz (Class 7–10)",
                studentClass = 10L,
                subject = "Science",
                difficulty = "EASY",
                durationMinutes = 10L,
                linkedBookId = "book_sci_10_ncert",
                dailyChallenge = false,
                questions = scienceQuestions()
            ),
            QuizItem(
                id = "quiz_physics_12",
                titleHi = "भौतिकी (Physics) बोर्ड क्विज़ (कक्षा 11–12)",
                titleEn = "Physics Board Prep Quiz (Class 11–12)",
                studentClass = 12L,
                subject = "Physics",
                difficulty = "HARD",
                durationMinutes = 12L,
                linkedBookId = "book_phy_12_qb",
                dailyChallenge = false,
                questions = physicsQuestions()
            ),
            QuizItem(
                id = "quiz_chemistry_12",
                titleHi = "रसायन विज्ञान (Chemistry) क्विज़ (कक्षा 11–12)",
                titleEn = "Chemistry Concepts Quiz (Class 11–12)",
                studentClass = 12L,
                subject = "Chemistry",
                difficulty = "MEDIUM",
                durationMinutes = 10L,
                linkedBookId = "book_chem_12_pyq",
                dailyChallenge = false,
                questions = chemistryQuestions()
            ),
            QuizItem(
                id = "quiz_biology_11",
                titleHi = "जीव विज्ञान (Biology) क्विज़ (कक्षा 9–12)",
                titleEn = "Biology Foundation Quiz (Class 9–12)",
                studentClass = 11L,
                subject = "Biology",
                difficulty = "MEDIUM",
                durationMinutes = 10L,
                dailyChallenge = false,
                questions = biologyQuestions()
            ),
            QuizItem(
                id = "quiz_social_9",
                titleHi = "सामाजिक विज्ञान (Social Science) क्विज़",
                titleEn = "Social Science Quiz (History & Civics)",
                studentClass = 9L,
                subject = "Social Science",
                difficulty = "EASY",
                durationMinutes = 10L,
                dailyChallenge = false,
                questions = socialScienceQuestions()
            ),
            QuizItem(
                id = "quiz_hindi_8",
                titleHi = "हिंदी व्याकरण एवं साहित्य क्विज़",
                titleEn = "Hindi Grammar & Literature Quiz",
                studentClass = 8L,
                subject = "Hindi",
                difficulty = "EASY",
                durationMinutes = 8L,
                dailyChallenge = false,
                questions = hindiQuestions()
            ),
            QuizItem(
                id = "quiz_english_7",
                titleHi = "English Grammar & Vocabulary Quiz",
                titleEn = "English Grammar & Vocabulary Quiz",
                studentClass = 7L,
                subject = "English",
                difficulty = "EASY",
                durationMinutes = 8L,
                dailyChallenge = false,
                questions = englishQuestions()
            )
        )
    }

    private fun q(
        hi: String, en: String,
        oHi: List<String>, oEn: List<String>,
        ans: Long, expHi: String, expEn: String
    ) = QuizQuestion(
        questionHi = hi,
        questionEn = en,
        optionsHi = oHi,
        optionsEn = oEn,
        correctIndex = ans,
        explanationHi = expHi,
        explanationEn = expEn
    )

    private fun mathQuestions() = listOf(
        q("sin²30° + cos²30° का मान क्या है?", "What is the value of sin²30° + cos²30°?",
            listOf("0", "1", "1/2", "2"), listOf("0", "1", "1/2", "2"), 1L,
            "किसी भी कोण θ के लिए sin²θ + cos²θ = 1 होता है।", "For any angle θ, sin²θ + cos²θ = 1."),
        q("द्विघात समीकरण x² - 5x + 6 = 0 के मूल क्या हैं?", "What are the roots of x² - 5x + 6 = 0?",
            listOf("2, 3", "-2, -3", "1, 6", "-1, 6"), listOf("2, 3", "-2, -3", "1, 6", "-1, 6"), 0L,
            "(x - 2)(x - 3) = 0 से x = 2 और x = 3 प्राप्त होता है।", "Factoring gives (x - 2)(x - 3) = 0, so roots are 2 and 3."),
        q("7 सेमी त्रिज्या वाले वृत्त का क्षेत्रफल (π = 22/7) कितना होगा?", "Area of a circle of radius 7 cm (π = 22/7)?",
            listOf("44 वर्ग सेमी", "154 वर्ग सेमी", "77 वर्ग सेमी", "308 वर्ग सेमी"),
            listOf("44 cm²", "154 cm²", "77 cm²", "308 cm²"), 1L,
            "क्षेत्रफल = πr² = (22/7) × 7 × 7 = 154 वर्ग सेमी।", "Area = πr² = (22/7) × 7 × 7 = 154 cm²."),
        q("समांतर श्रेढ़ी 3, 7, 11, 15... का 10वाँ पद क्या है?", "Find the 10th term of AP: 3, 7, 11, 15...",
            listOf("35", "39", "43", "31"), listOf("35", "39", "43", "31"), 1L,
            "a₁₀ = a + 9d = 3 + 9×4 = 39।", "a₁₀ = a + 9d = 3 + 9×4 = 39."),
        q("π (पाई) किस प्रकार की संख्या है?", "What type of number is π (Pi)?",
            listOf("परिमेय", "अपरिमेय", "पूर्णांक", "प्राकृत"), listOf("Rational", "Irrational", "Integer", "Natural"), 1L,
            "π का दशमलव प्रसार अनवसानी अनावर्ती होता है, अतः यह अपरिमेय है।", "π has a non-terminating non-repeating decimal expansion, so it is irrational."),
        q("त्रिभुज के तीनों कोणों का योग कितना होता है?", "Sum of all three interior angles of a triangle?",
            listOf("90°", "180°", "270°", "360°"), listOf("90°", "180°", "270°", "360°"), 1L,
            "त्रिभुज के कोण योग गुणधर्म के अनुसार योग 180° होता है।", "By angle sum property, interior angles sum to 180°."),
        q("बिंदु (3, 4) की मूल बिंदु (0, 0) से दूरी कितनी है?", "Distance of point (3, 4) from origin (0, 0)?",
            listOf("5", "7", "1", "25"), listOf("5", "7", "1", "25"), 0L,
            "√(3² + 4²) = √(9 + 16) = √25 = 5।", "√(3² + 4²) = √25 = 5."),
        q("एक पासे को फेंकने पर सम संख्या आने की प्रायिकता क्या है?", "Probability of getting an even number on rolling a die?",
            listOf("1/6", "1/3", "1/2", "2/3"), listOf("1/6", "1/3", "1/2", "2/3"), 2L,
            "सम संख्याएँ {2, 4, 6} कुल 3 हैं; प्रायिकता = 3/6 = 1/2।", "Even outcomes {2, 4, 6} = 3 out of 6, so P = 3/6 = 1/2."),
        q("tan 45° का मान क्या होता है?", "What is the value of tan 45°?",
            listOf("0", "1/√3", "1", "√3"), listOf("0", "1/√3", "1", "√3"), 2L,
            "sin 45° = cos 45° = 1/√2, इसलिए tan 45° = 1।", "Since sin 45° = cos 45°, tan 45° = 1."),
        q("यदि किसी घन की भुजा 4 सेमी है, तो उसका आयतन क्या होगा?", "Volume of a cube with side 4 cm?",
            listOf("16 सेमी³", "64 सेमी³", "96 सेमी³", "48 सेमी³"),
            listOf("16 cm³", "64 cm³", "96 cm³", "48 cm³"), 1L,
            "घन का आयतन = भुजा³ = 4³ = 64 सेमी³।", "Volume = side³ = 4³ = 64 cm³.")
    )

    private fun scienceQuestions() = listOf(
        q("जल का रासायनिक सूत्र क्या है?", "What is the chemical formula of water?",
            listOf("HO₂", "H₂O", "H₂O₂", "OH"), listOf("HO₂", "H₂O", "H₂O₂", "OH"), 1L,
            "जल में 2 हाइड्रोजन और 1 ऑक्सीजन परमाणु होते हैं (H₂O)।", "Water consists of 2 hydrogen atoms and 1 oxygen atom (H₂O)."),
        q("प्रकाश संश्लेषण के लिए कौन-सी गैस आवश्यक है?", "Which gas is essential for photosynthesis?",
            listOf("ऑक्सीजन", "नाइट्रोजन", "कार्बन डाइऑक्साइड", "हाइड्रोजन"),
            listOf("Oxygen", "Nitrogen", "Carbon Dioxide", "Hydrogen"), 2L,
            "पौधे सूर्य के प्रकाश में CO₂ और जल से भोजन बनाते हैं।", "Plants use CO₂ and water in sunlight to synthesize food."),
        q("शुद्ध जल का pH मान कितना होता है?", "What is the pH value of pure water?",
            listOf("0", "5", "7", "14"), listOf("0", "5", "7", "14"), 2L,
            "शुद्ध जल उदासीन होता है, जिसका pH मान 7 है।", "Pure water is neutral with pH = 7."),
        q("मानव शरीर की सबसे बड़ी ग्रंथि कौन-सी है?", "Which is the largest gland in the human body?",
            listOf("अग्न्याशय", "यकृत (Liver)", "पीयूष ग्रंथि", "थायरॉइड"),
            listOf("Pancreas", "Liver", "Pituitary", "Thyroid"), 1L,
            "यकृत (Liver) मानव शरीर की सबसे बड़ी ग्रंथि है।", "The liver is the largest gland in the human body."),
        q("विद्युत धारा का SI मात्रक क्या है?", "What is the SI unit of electric current?",
            listOf("वोल्ट", "ओम", "एम्पियर", "वाट"), listOf("Volt", "Ohm", "Ampere", "Watt"), 2L,
            "विद्युत धारा का SI मात्रक एम्पियर (A) है।", "The SI unit of electric current is Ampere (A)."),
        q("पृथ्वी पर ऊर्जा का मुख्य स्रोत क्या है?", "What is the main source of energy on Earth?",
            listOf("चंद्रमा", "सूर्य", "कोयला", "पवन"), listOf("Moon", "Sun", "Coal", "Wind"), 1L,
            "सूर्य पृथ्वी के अधिकांश ऊर्जा स्रोतों का मूल है।", "The Sun is the ultimate source of energy on Earth."),
        q("कौन-सी धातु कमरे के तापमान पर द्रव अवस्था में रहती है?", "Which metal is liquid at room temperature?",
            listOf("सोडियम", "पारा (Mercury)", "लोहा", "ताँबा"),
            listOf("Sodium", "Mercury", "Iron", "Copper"), 1L,
            "पारा (Hg) एकमात्र धातु है जो सामान्य ताप पर द्रव है।", "Mercury (Hg) is the only metal that is liquid at room temperature."),
        q("रक्त में ऑक्सीजन का परिवहन कौन करता है?", "What carries oxygen in human blood?",
            listOf("प्लेटलेट्स", "हीमोग्लोबिन", "प्लाज्मा", "श्वेत रक्त कण"),
            listOf("Platelets", "Haemoglobin", "Plasma", "WBC"), 1L,
            "लाल रक्त कणिकाओं में उपस्थित हीमोग्लोबिन ऑक्सीजन ले जाता है।", "Haemoglobin inside RBCs binds and transports oxygen."),
        q("स्वस्थ मानव नेत्र के लिए स्पष्ट दृष्टि की न्यूनतम दूरी कितनी है?", "Least distance of distinct vision for a normal eye?",
            listOf("10 सेमी", "25 सेमी", "50 सेमी", "अनंत"), listOf("10 cm", "25 cm", "50 cm", "Infinity"), 1L,
            "सामान्य आँख के लिए निकट बिंदु 25 सेमी होता है।", "For a young adult with normal vision, the near point is 25 cm."),
        q("ध्वनि किस माध्यम में यात्रा नहीं कर सकती?", "Sound cannot travel through which medium?",
            listOf("ठोस", "द्रव", "गैस", "निर्वात (Vacuum)"), listOf("Solid", "Liquid", "Gas", "Vacuum"), 3L,
            "ध्वनि एक यांत्रिक तरंग है, अतः निर्वात में नहीं चल सकती।", "Sound requires a material medium and cannot travel in vacuum.")
    )

    private fun physicsQuestions() = listOf(
        q("विद्युत आवेश का SI मात्रक क्या है?", "SI unit of electric charge?",
            listOf("एम्पियर", "कूलॉम", "जूल", "टेस्ला"), listOf("Ampere", "Coulomb", "Joule", "Tesla"), 1L,
            "आवेश का SI मात्रक कूलॉम (C) है।", "SI unit of electric charge is Coulomb (C)."),
        q("निर्वात में प्रकाश की चाल कितनी होती है?", "Speed of light in vacuum?",
            listOf("3 × 10⁶ m/s", "3 × 10⁸ m/s", "3 × 10¹⁰ m/s", "1.5 × 10⁸ m/s"),
            listOf("3 × 10⁶ m/s", "3 × 10⁸ m/s", "3 × 10¹⁰ m/s", "1.5 × 10⁸ m/s"), 1L,
            "प्रकाश की चाल c ≈ 3 × 10⁸ मीटर/सेकंड होती है।", "Speed of light in vacuum is c ≈ 3 × 10⁸ m/s."),
        q("लेंस की क्षमता का SI मात्रक क्या है?", "SI unit of power of a lens?",
            listOf("मीटर", "डायोप्टर (Dioptre)", "वाट", "रेडियन"), listOf("Metre", "Dioptre", "Watt", "Radian"), 1L,
            "लेंस क्षमता P = 1/f (मीटर में), मात्रक डायोप्टर (D) है।", "Power of lens P = 1/f(m), measured in Dioptre (D)."),
        q("किरचॉफ का प्रथम नियम किस संरक्षण पर आधारित है?", "Kirchhoff's first law is based on conservation of?",
            listOf("ऊर्जा", "आवेश", "संवेग", "द्रव्यमान"), listOf("Energy", "Charge", "Momentum", "Mass"), 1L,
            "संधि नियम (KCL) आवेश संरक्षण पर आधारित है।", "Kirchhoff's junction rule follows conservation of charge."),
        q("चुंबकीय फ्लक्स का SI मात्रक क्या है?", "SI unit of magnetic flux?",
            listOf("वेबर (Weber)", "टेस्ला", "हेनरी", "गॉस"), listOf("Weber", "Tesla", "Henry", "Gauss"), 0L,
            "चुंबकीय फ्लक्स का मात्रक वेबर (Wb) होता है।", "SI unit of magnetic flux is Weber (Wb)."),
        q("ट्रांसफार्मर किस सिद्धांत पर कार्य करता है?", "Transformer works on the principle of?",
            listOf("स्व-प्रेरण", "अन्योन्य प्रेरण", "ओम का नियम", "फोटोइलेक्ट्रिक प्रभाव"),
            listOf("Self induction", "Mutual induction", "Ohm's law", "Photoelectric effect"), 1L,
            "ट्रांसफार्मर अन्योन्य प्रेरण (Mutual Induction) पर कार्य करता है।", "Transformers operate on mutual electromagnetic induction."),
        q("ओम का नियम किसके लिए मान्य है?", "Ohm's law is valid when temperature is?",
            listOf("बदलता रहे", "नियत रहे", "शून्य हो", "अत्यधिक हो"), listOf("Varying", "Constant", "Zero", "Very high"), 1L,
            "नियत ताप और भौतिक अवस्थाओं में V ∝ I होता है।", "At constant temperature and physical conditions, V ∝ I."),
        q("प्रतिरोधों को श्रेणीक्रम में जोड़ने पर समतुल्य प्रतिरोध?", "Equivalent resistance in series combination?",
            listOf("कम होता है", "योग के बराबर बढ़ता है", "शून्य हो जाता है", "आधा होता है"),
            listOf("Decreases", "Equals sum (increases)", "Becomes zero", "Halves"), 1L,
            "श्रेणीक्रम में R = R₁ + R₂ + ... होता है।", "In series, R_eq = R₁ + R₂ + ..."),
        q("फोटॉन की ऊर्जा E किसके बराबर होती है?", "Energy E of a photon is given by?",
            listOf("hν", "h/ν", "mc", "mv²"), listOf("hν", "h/ν", "mc", "mv²"), 0L,
            "प्लांक के अनुसार फोटॉन ऊर्जा E = hν होती है।", "By Planck's relation, photon energy E = hν."),
        q("अर्धचालक का ताप बढ़ाने पर उसकी चालकता?", "Conductivity of a semiconductor with increase in temperature?",
            listOf("घटती है", "बढ़ती है", "समान रहती है", "शून्य होती है"),
            listOf("Decreases", "Increases", "Remains same", "Becomes zero"), 1L,
            "ताप बढ़ने पर सहसंयोजक बंध टूटते हैं जिससे चालकता बढ़ती है।", "More charge carriers are generated, increasing conductivity.")
    )

    private fun chemistryQuestions() = listOf(
        q("आवर्त सारणी में कुल कितने वर्ग (Groups) होते हैं?", "Total groups in the modern periodic table?",
            listOf("7", "18", "14", "8"), listOf("7", "18", "14", "8"), 1L,
            "आधुनिक आवर्त सारणी में 18 वर्ग और 7 आवर्त होते हैं।", "The modern periodic table has 18 vertical groups and 7 periods."),
        q("अम्ल का स्वाद कैसा होता है?", "How do acids generally taste?",
            listOf("मीठा", "खट्टा", "कड़वा", "नमकीन"), listOf("Sweet", "Sour", "Bitter", "Salty"), 1L,
            "अम्ल स्वाद में खट्टे होते हैं और नीले लिटमस को लाल करते हैं।", "Acids taste sour and turn blue litmus red."),
        q("एल्केन का सामान्य सूत्र क्या है?", "General formula of Alkanes?",
            listOf("CₙH₂ₙ", "CₙH₂ₙ₊₂", "CₙH₂ₙ₋₂", "CₙHₙ"), listOf("CₙH₂ₙ", "CₙH₂ₙ₊₂", "CₙH₂ₙ₋₂", "CₙHₙ"), 1L,
            "संतृप्त हाइड्रोकार्बन एल्केन का सूत्र CₙH₂ₙ₊₂ है।", "Saturated alkanes follow the general formula CₙH₂ₙ₊₂."),
        q("खाने के सोडा (Baking Soda) का रासायनिक नाम क्या है?", "Chemical name of Baking Soda?",
            listOf("सोडियम कार्बोनेट", "सोडियम बाइकार्बोनेट", "कैल्शियम ऑक्साइड", "सोडियम क्लोराइड"),
            listOf("Sodium carbonate", "Sodium bicarbonate", "Calcium oxide", "Sodium chloride"), 1L,
            "बेकिंग सोडा का सूत्र NaHCO₃ (सोडियम बाइकार्बोनेट) है।", "Baking soda is NaHCO₃ (Sodium bicarbonate / hydrogen carbonate)."),
        q("अवोगाद्रो संख्या (Nₐ) का मान कितना है?", "Value of Avogadro's number?",
            listOf("6.022 × 10²³", "6.022 × 10²⁰", "3.14 × 10²³", "1.6 × 10⁻¹⁹"),
            listOf("6.022 × 10²³", "6.022 × 10²⁰", "3.14 × 10²³", "1.6 × 10⁻¹⁹"), 0L,
            "1 मोल में 6.022 × 10²³ कण होते हैं।", "One mole contains 6.022 × 10²³ particles."),
        q("सबसे हल्का तत्व कौन-सा है?", "Which is the lightest element?",
            listOf("हीलियम", "हाइड्रोजन", "लिथियम", "नाइट्रोजन"), listOf("Helium", "Hydrogen", "Lithium", "Nitrogen"), 1L,
            "हाइड्रोजन (परमाणु क्रमांक 1) सबसे हल्का तत्व है।", "Hydrogen (atomic number 1) is the lightest element."),
        q("हीरा किस तत्व का अपरूप है?", "Diamond is an allotrope of which element?",
            listOf("सिलिकॉन", "कार्बन", "सल्फर", "फॉस्फोरस"), listOf("Silicon", "Carbon", "Sulfur", "Phosphorus"), 1L,
            "हीरा और ग्रेफाइट कार्बन के क्रिस्टलीय अपरूप हैं।", "Diamond and graphite are crystalline allotropes of carbon."),
        q("उत्प्रेरक (Catalyst) अभिक्रिया की दर को क्या करता है?", "What does a positive catalyst do to reaction rate?",
            listOf("बदलता नहीं", "बढ़ाता है", "रोकता है", "द्रव्यमान बढ़ाता है"),
            listOf("No change", "Increases it", "Stops it", "Increases mass"), 1L,
            "उत्प्रेरक सक्रियण ऊर्जा घटाकर अभिक्रिया की गति बढ़ाता है।", "A catalyst lowers activation energy and speeds up the reaction."),
        q("वायुमंडल में सर्वाधिक पाई जाने वाली गैस?", "Most abundant gas in Earth's atmosphere?",
            listOf("ऑक्सीजन", "नाइट्रोजन", "आर्गन", "CO₂"), listOf("Oxygen", "Nitrogen", "Argon", "CO₂"), 1L,
            "वायुमंडल में लगभग 78% नाइट्रोजन गैस है।", "Nitrogen makes up ~78% of Earth's atmosphere."),
        q("लोहे में जंग लगना कैसी अभिक्रिया है?", "Rusting of iron is an example of?",
            listOf("अपचयन", "ऑक्सीकरण (संक्षारण)", "उदासीनीकरण", "वियोजन"),
            listOf("Reduction", "Oxidation (Corrosion)", "Neutralization", "Decomposition"), 1L,
            "नमी व ऑक्सीजन की उपस्थिति में लोहे का ऑक्सीकरण होता है।", "Iron oxidizes in moist air forming hydrated iron oxide.")
    )

    private fun biologyQuestions() = listOf(
        q("कोशिका का 'पावरहाउस' किसे कहा जाता है?", "Which organelle is called the powerhouse of the cell?",
            listOf("राइबोसोम", "माइटोकॉन्ड्रिया", "लाइसोसोम", "केंद्रक"),
            listOf("Ribosome", "Mitochondria", "Lysosome", "Nucleus"), 1L,
            "माइटोकॉन्ड्रिया में ATP के रूप में ऊर्जा उत्पन्न होती है।", "Mitochondria generate ATP energy through cellular respiration."),
        q("DNA का पूरा नाम क्या है?", "Full form of DNA?",
            listOf("Deoxyribonucleic Acid", "Ribonucleic Acid", "Dynamic Acid", "None"),
            listOf("Deoxyribonucleic Acid", "Ribonucleic Acid", "Dynamic Acid", "None"), 0L,
            "DNA = डीऑक्सीराइबोन्यूक्लिक अम्ल, जो आनुवंशिक पदार्थ है।", "DNA stands for Deoxyribonucleic Acid."),
        q("मनुष्य के हृदय में कितने कक्ष (Chambers) होते हैं?", "How many chambers does a human heart have?",
            listOf("2", "3", "4", "5"), listOf("2", "3", "4", "5"), 2L,
            "मानव हृदय में 2 अलिंद और 2 निलय कुल 4 कक्ष होते हैं।", "Humans have a 4-chambered heart (2 atria, 2 ventricles)."),
        q("पौधों में जल का परिवहन किस ऊतक द्वारा होता है?", "Which tissue transports water in plants?",
            listOf("फ्लोएम", "जाइलम (Xylem)", "कॉर्टेक्स", "रंध्र"), listOf("Phloem", "Xylem", "Cortex", "Stomata"), 1L,
            "जाइलम जड़ों से पत्तियों तक जल व खनिज ले जाता है।", "Xylem conducts water and minerals from roots to leaves."),
        q("विटामिन C की कमी से कौन-सा रोग होता है?", "Deficiency of Vitamin C causes?",
            listOf("रतौंधी", "बेरी-बेरी", "स्कर्वी (Scurvy)", "रिकेट्स"),
            listOf("Night blindness", "Beriberi", "Scurvy", "Rickets"), 2L,
            "विटामिन C की कमी से मसूड़ों में खून आने वाला रोग स्कर्वी होता है।", "Vitamin C deficiency leads to Scurvy."),
        q("मनुष्य की एक सामान्य कोशिका में कितने गुणसूत्र होते हैं?", "Number of chromosomes in a normal human cell?",
            listOf("23", "44", "46", "48"), listOf("23", "44", "46", "48"), 2L,
            "मनुष्य में 23 जोड़े अर्थात् कुल 46 गुणसूत्र होते हैं।", "Human somatic cells have 23 pairs = 46 chromosomes."),
        q("इंसुलिन हार्मोन कहाँ से स्रावित होता है?", "Insulin is secreted by?",
            listOf("यकृत", "अग्न्याशय (Pancreas)", "वृक्क", "मस्तिष्क"),
            listOf("Liver", "Pancreas", "Kidney", "Brain"), 1L,
            "अग्न्याशय की बीटा कोशिकाएँ इंसुलिन स्रावित करती हैं।", "Beta cells of Islets of Langerhans in the pancreas secrete insulin."),
        q("रक्त का थक्का जमाने में कौन-सा विटामिन सहायक है?", "Which vitamin helps in blood clotting?",
            listOf("विटामिन A", "विटामिन D", "विटामिन K", "विटामिन E"),
            listOf("Vitamin A", "Vitamin D", "Vitamin K", "Vitamin E"), 2L,
            "विटामिन K रक्त का थक्का जमाने वाले प्रोटीन बनाने में मदद करता है।", "Vitamin K is essential for clotting factor synthesis."),
        q("प्रकाश संश्लेषण कहाँ होता है?", "Where does photosynthesis take place?",
            listOf("माइटोकॉन्ड्रिया", "हरितलवक (Chloroplast)", "राइबोसोम", "गॉल्जीकाय"),
            listOf("Mitochondria", "Chloroplast", "Ribosome", "Golgi body"), 1L,
            "हरितलवक में क्लोरोफिल होता है जहाँ प्रकाश संश्लेषण होता है।", "Chloroplasts contain chlorophyll where photosynthesis occurs."),
        q("मस्तिष्क का सबसे बड़ा भाग कौन-सा है?", "Largest part of the human brain?",
            listOf("सेरिबैलम", "प्रमस्तिष्क (Cerebrum)", "मेडुला", "पॉन्स"),
            listOf("Cerebellum", "Cerebrum", "Medulla", "Pons"), 1L,
            "प्रमस्तिष्क (Cerebrum) सोचने-समझने का केंद्र और सबसे बड़ा भाग है।", "The cerebrum is the largest part of the human brain.")
    )

    private fun socialScienceQuestions() = listOf(
        q("भारत का संविधान कब लागू हुआ?", "When did the Constitution of India come into force?",
            listOf("15 अगस्त 1947", "26 जनवरी 1950", "26 नवंबर 1949", "2 अक्टूबर 1948"),
            listOf("15 Aug 1947", "26 Jan 1950", "26 Nov 1949", "2 Oct 1948"), 1L,
            "26 जनवरी 1950 को भारत गणतंत्र बना और संविधान लागू हुआ।", "India's Constitution came into force on 26 January 1950."),
        q("चंपारण सत्याग्रह कब हुआ था?", "When did the Champaran Satyagraha take place?",
            listOf("1915", "1917", "1920", "1930"), listOf("1915", "1917", "1920", "1930"), 1L,
            "बिहार के चंपारण में 1917 में महात्मा गांधी ने पहला सत्याग्रह किया।", "Gandhiji led his first Satyagraha in Champaran, Bihar in 1917."),
        q("बिहार की राजधानी कौन-सी है?", "What is the capital of Bihar?",
            listOf("गया", "औरंगाबाद", "पटना", "भागलपुर"), listOf("Gaya", "Aurangabad", "Patna", "Bhagalpur"), 2L,
            "पटना बिहार राज्य की राजधानी है।", "Patna is the capital city of Bihar."),
        q("संसद के दो सदन कौन-से हैं?", "What are the two houses of the Indian Parliament?",
            listOf("लोकसभा व विधानसभा", "लोकसभा व राज्यसभा", "राज्यसभा व पंचायत", "इनमें से कोई नहीं"),
            listOf("Lok Sabha & Vidhan Sabha", "Lok Sabha & Rajya Sabha", "Rajya Sabha & Panchayat", "None"), 1L,
            "भारतीय संसद में लोकसभा (निम्न सदन) और राज्यसभा (उच्च सदन) हैं।", "Parliament comprises the Lok Sabha and the Rajya Sabha."),
        q("भारत में हरित क्रांति के जनक कौन माने जाते हैं?", "Who is known as the Father of Green Revolution in India?",
            listOf("डॉ. ए.पी.जे. कलाम", "डॉ. एम.एस. स्वामीनाथन", "वर्गीज कुरियन", "सी.वी. रमन"),
            listOf("Dr. A.P.J. Kalam", "Dr. M.S. Swaminathan", "Verghese Kurien", "C.V. Raman"), 1L,
            "एम.एस. स्वामीनाथन ने भारत में उच्च उपज वाले बीजों से हरित क्रांति चलाई।", "M.S. Swaminathan pioneered the Green Revolution in India."),
        q("संयुक्त राष्ट्र संघ (UN) की स्थापना कब हुई?", "When was the United Nations (UN) founded?",
            listOf("1942", "1945", "1950", "1919"), listOf("1942", "1945", "1950", "1919"), 1L,
            "24 अक्टूबर 1945 को संयुक्त राष्ट्र संघ की स्थापना हुई।", "The UN was founded on 24 October 1945."),
        q("विश्व की सबसे लंबी नदी कौन-सी है?", "Which is the longest river in the world?",
            listOf("गंगा", "नील नदी", "अमेज़न", "ब्रह्मपुत्र"), listOf("Ganga", "Nile", "Amazon", "Brahmaputra"), 1L,
            "नील नदी (लगभग 6,650 किमी) विश्व की सबसे लंबी नदी मानी जाती है।", "The Nile River (~6,650 km) is traditionally recognized as the longest."),
        q("भारत में मतदान करने की न्यूनतम आयु क्या है?", "Minimum voting age in India?",
            listOf("16 वर्ष", "18 वर्ष", "21 वर्ष", "25 वर्ष"), listOf("16 years", "18 years", "21 years", "25 years"), 1L,
            "61वें संविधान संशोधन के बाद मतदान आयु 18 वर्ष है।", "Every Indian citizen aged 18 years or above has the right to vote."),
        q("असहयोग आंदोलन किस वर्ष शुरू हुआ?", "In which year did the Non-Cooperation Movement start?",
            listOf("1919", "1920", "1930", "1942"), listOf("1919", "1920", "1930", "1942"), 1L,
            "1920 में महात्मा गांधी के नेतृत्व में असहयोग आंदोलन शुरू हुआ।", "Launched by Mahatma Gandhi in 1920."),
        q("काली मिट्टी किस फसल के लिए सबसे उपयुक्त है?", "Black soil is best suited for which crop?",
            listOf("धान", "कपास", "चाय", "जूट"), listOf("Rice", "Cotton", "Tea", "Jute"), 1L,
            "रेगुर या काली मिट्टी कपास की खेती के लिए सर्वोत्तम है।", "Black (Regur) soil retains moisture and is ideal for cotton.")
    )

    private fun hindiQuestions() = listOf(
        q("'हिमालय' शब्द का सही संधि-विच्छेद क्या है?", "Correct Sandhi-Vicched of 'हिमालय'?",
            listOf("हिम + आलय", "हिमा + लय", "हि + मालय", "हम + आलय"),
            listOf("हिम + आलय", "हिमा + लय", "हि + मालय", "हम + आलय"), 0L,
            "दीर्घ स्वर संधि: हिम + आलय = हिमालय।", "अ + आ = आ (Dirgha Sandhi): हिम + आलय।"),
        q("'कमल' का पर्यायवाची शब्द कौन-सा है?", "Which is a synonym of 'कमल'?",
            listOf("पंकज", "पवन", "सूर्य", "मेघ"), listOf("पंकज", "पवन", "सूर्य", "मेघ"), 0L,
            "पंकज, नीरज, जलज आदि कमल के पर्यायवाची हैं।", "पंकज (born in mud) means lotus."),
        q("'अंधकार' का विलोम शब्द क्या है?", "Antonym of 'अंधकार'?",
            listOf("अंधेरा", "प्रकाश", "रात्रि", "छाया"), listOf("अंधेरा", "प्रकाश", "रात्रि", "छाया"), 1L,
            "अंधकार का विलोम शब्द प्रकाश है।", "प्रकाश (light) is the opposite of अंधकार (darkness)."),
        q("'चौराहा' में कौन-सा समास है?", "Which Samas is in 'चौराहा'?",
            listOf("द्वंद्व", "द्विगु", "तत्पुरुष", "कर्मधारय"), listOf("द्वंद्व", "द्विगु", "तत्पुरुष", "कर्मधारय"), 1L,
            "प्रथम पद संख्यावाची ('चौ' = चार) होने से द्विगु समास है।", "First word denotes a number (4), so it is Dvigu Samas."),
        q("'गोदान' उपन्यास के लेखक कौन हैं?", "Who wrote the famous Hindi novel 'गोदान'?",
            listOf("जयशंकर प्रसाद", "मुंशी प्रेमचंद", "रामधारी सिंह दिनकर", "महादेवी वर्मा"),
            listOf("Jaishankar Prasad", "Munshi Premchand", "Ramdhari Singh Dinkar", "Mahadevi Verma"), 1L,
            "गोदान मुंशी प्रेमचंद का प्रसिद्ध उपन्यास है।", "Munshi Premchand authored Godaan."),
        q("हिंदी भाषा की लिपि क्या है?", "What is the script of Hindi language?",
            listOf("ब्राह्मी", "देवनागरी", "रोमन", "गुरुमुखी"), listOf("Brahmi", "Devanagari", "Roman", "Gurmukhi"), 1L,
            "हिंदी की मानक लिपि देवनागरी है।", "Hindi is written in the Devanagari script."),
        q("'ईद का चाँद होना' मुहावरे का अर्थ?", "Meaning of idiom 'ईद का चाँद होना'?",
            listOf("बहुत सुंदर होना", "बहुत दिनों बाद दिखाई देना", "खुश होना", "गुस्सा होना"),
            listOf("Very pretty", "Seen after a long time", "Happy", "Angry"), 1L,
            "ईद का चाँद होना अर्थात् बहुत समय बाद मिलना।", "It refers to someone appearing rarely or after a long time."),
        q("संज्ञा के कितने प्रमुख भेद होते हैं?", "How many main kinds of Noun (संज्ञा) in Hindi?",
            listOf("2", "3", "5", "6"), listOf("2", "3", "5", "6"), 2L,
            "संज्ञा के 5 भेद: व्यक्तिवाचक, जातिवाचक, भाववाचक, समूहवाचक, द्रव्यवाचक।", "5 types: Proper, Common, Abstract, Collective, Material."),
        q("'वीर रस' का स्थायी भाव क्या है?", "Permanent emotion (स्थायी भाव) of Veer Ras?",
            listOf("शोक", "उत्साह", "हास", "रति"), listOf("शोक", "उत्साह", "हास", "रति"), 1L,
            "वीर रस का स्थायी भाव उत्साह होता है।", "उत्साह (enthusiasm/valour) is the Sthayi Bhav of Veer Ras."),
        q("बिहार के किस कवि को 'राष्ट्रकवि' कहा जाता है?", "Which poet from Bihar is honoured as 'Rashtrakavi'?",
            listOf("विद्यापति", "रामधारी सिंह 'दिनकर'", "फणीश्वरनाथ रेणु", "नागार्जुन"),
            listOf("Vidyapati", "Ramdhari Singh 'Dinkar'", "Phanishwar Nath Renu", "Nagarjun"), 1L,
            "राष्ट्रकवि रामधारी सिंह 'दिनकर' बिहार के गौरव हैं।", "Ramdhari Singh 'Dinkar' is celebrated as Rashtrakavi.")
    )

    private fun englishQuestions() = listOf(
        q("Choose the correct passive voice: 'She writes a letter.'", "Choose the correct passive voice: 'She writes a letter.'",
            listOf("A letter is written by her.", "A letter was written by her.", "A letter is write by her.", "A letter wrote by her."),
            listOf("A letter is written by her.", "A letter was written by her.", "A letter is write by her.", "A letter wrote by her."), 0L,
            "Present simple active का passive: Object + is/am/are + V3 + by + Subject।", "Present simple passive uses is/am/are + past participle (written)."),
        q("Synonym of 'Courage' is:", "Synonym of 'Courage' is:",
            listOf("Fear", "Bravery", "Weakness", "Anger"), listOf("Fear", "Bravery", "Weakness", "Anger"), 1L,
            "Courage (साहस) का समानार्थी Bravery है।", "Bravery means courage or valour."),
        q("Fill in the blank: 'He ____ to school daily.'", "Fill in the blank: 'He ____ to school daily.'",
            listOf("go", "goes", "going", "gone"), listOf("go", "goes", "going", "gone"), 1L,
            "He (एकवचन कर्ता) के साथ Present Simple में 'goes' लगता है।", "Third-person singular subject 'He' takes 'goes' in present simple."),
        q("Antonym of 'Ancient' is:", "Antonym of 'Ancient' is:",
            listOf("Old", "Modern", "Historic", "Past"), listOf("Old", "Modern", "Historic", "Past"), 1L,
            "Ancient (प्राचीन) का विलोम Modern (आधुनिक) है।", "Modern is the opposite of Ancient."),
        q("Choose the correct article: '____ honest man is respected.'", "Choose the correct article: '____ honest man is respected.'",
            listOf("A", "An", "The", "No article"), listOf("A", "An", "The", "No article"), 1L,
            "'honest' में 'h' मूक (silent) है और स्वर ध्वनि से शुरू होता है, इसलिए 'An' लगेगा।", "'honest' starts with a vowel sound (/ɒ/), so 'An' is used."),
        q("Identify the noun in: 'Wisdom is better than wealth.'", "Identify the abstract noun in: 'Wisdom is better than wealth.'",
            listOf("is", "better", "Wisdom", "than"), listOf("is", "better", "Wisdom", "than"), 2L,
            "Wisdom एक भाववाचक संज्ञा (Abstract Noun) है।", "'Wisdom' is an abstract noun."),
        q("Plural form of 'Child' is:", "Plural form of 'Child' is:",
            listOf("Childs", "Childes", "Children", "Childrens"), listOf("Childs", "Childes", "Children", "Childrens"), 2L,
            "Child का बहुवचन Children होता है।", "'Children' is the irregular plural of 'child'."),
        q("Past tense of 'Teach' is:", "Past tense of 'Teach' is:",
            listOf("Teached", "Taught", "Teach", "Teaching"), listOf("Teached", "Taught", "Teach", "Teaching"), 1L,
            "Teach का V2/V3 रूप Taught होता है।", "'Taught' is the past tense and past participle of 'teach'."),
        q("Find the correctly spelled word:", "Find the correctly spelled word:",
            listOf("Accomodation", "Accommodation", "Acommodation", "Acomodation"),
            listOf("Accomodation", "Accommodation", "Acommodation", "Acomodation"), 1L,
            "सही वर्तनी 'Accommodation' (दो c, दो m) है।", "Correct spelling has double 'c' and double 'm': Accommodation."),
        q("Preposition check: 'The book is ____ the table.'", "Preposition check: 'The book is ____ the table.'",
            listOf("on", "at", "between", "into"), listOf("on", "at", "between", "into"), 0L,
            "सतह के ऊपर होने के लिए 'on' का प्रयोग होता है।", "'On' indicates resting on a surface.")
    )
}

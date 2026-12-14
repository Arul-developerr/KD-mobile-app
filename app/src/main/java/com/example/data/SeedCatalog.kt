package com.example.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Verified public reference catalogue for Thulir (Nagapattinam & Tamil Nadu).
 * All public schemes, PIB discovery topics, TNAU rice seasons/varieties, and
 * ICAR KVK Sikkal / Agriculture Office records come directly from the field data pack.
 *
 * Private user data (marketplace listings, community posts/answers, reviews, expenses,
 * tasks, notifications) is NEVER seeded with fake records — it comes live from Firestore.
 */
object SeedCatalog {
    // Nagapattinam district coordinates (default reference point)
    const val FARMER_LAT = 10.7672
    const val FARMER_LNG = 79.8449

    /**
     * Possible document checklist items listed on the Nagapattinam District Horticulture
     * directory (Source R3). Always start at 0 checked — store user readiness flags only;
     * never assume "2 of 3" or "3 of 3".
     */
    val districtChecklistEn: List<String> = listOf(
        "Application form",
        "Chitta",
        "Adangal",
        "Field sketch",
        "ID proof",
        "Lease proof (if relevant)",
        "Soil and water reports",
        "Passport photos",
        "Ration card",
        "Bank details"
    )

    val districtChecklistTa: List<String> = listOf(
        "விண்ணப்பப் படிவம்",
        "சிட்டா",
        "அடங்கல்",
        "புல வரைபடம் (Field sketch)",
        "அடையாளச் சான்று",
        "குத்தகை சான்று (பொருந்தினால்)",
        "மண் மற்றும் நீர் பரிசோதனை அறிக்கைகள்",
        "புகைப்படங்கள்",
        "குடும்ப அட்டை (Ration card)",
        "வங்கி கணக்கு விவரங்கள்"
    )

    /**
     * Verified District Horticulture & Central Scheme Discovery Catalogue (Sources R3 & R5).
     * No closing dates or personal approvals are fabricated — every entry directs farmers to
     * "Check current notice" with official source links.
     */
    val schemes: List<GovernmentScheme> = listOf(
        GovernmentScheme(
            id = "micro_irrigation_support",
            titleEn = "Micro-irrigation",
            titleTa = "நுண்ணீர் பாசனம்",
            level = "State",
            category = "Subsidy",
            shortBenefitEn = "100% assistance for small/marginal farmers; 75% for others (5 ha ceiling).",
            shortBenefitTa = "சிறு/குறு விவசாயிகளுக்கு 100%, மற்றவர்களுக்கு 75% உதவி (5 ஹெக்டேர் வரம்பு).",
            fullBenefitEn = "The Nagapattinam district horticulture page describes 100% assistance for small and marginal farmers and 75% for others, with an area ceiling of 5 ha. It mentions lateral replacement after seven years. Verify current unit costs and sanction rules before quoting any amount.",
            fullBenefitTa = "நாகப்பட்டினம் மாவட்ட தோட்டக்கலைப் பக்கத்தின்படி சிறு மற்றும் குறு விவசாயிகளுக்கு 100% உதவியும், மற்றவர்களுக்கு 75% உதவியும் (5 ஹெக்டேர் வரம்பு) வழங்கப்படுகிறது. 7 ஆண்டுகளுக்குப் பிறகு பக்கவாட்டு குழாய் மாற்றம் குறிப்பிடப்பட்டுள்ளது. தற்போதைய அலகு செலவு மற்றும் அனுமதி விதிகளை உள்ளூரில் சரிபார்க்கவும்.",
            subsidyHighlightEn = "100% small/marginal · 75% others · 5 ha ceiling",
            subsidyHighlightTa = "சிறு/குறு 100% · மற்றவர் 75% · 5 ஹெ. வரம்பு",
            daysLeft = 0,
            noticeStatusEn = "Check current notice",
            noticeStatusTa = "தற்போதைய அறிவிப்பைச் சரிபார்க்கவும்",
            imageKey = "weather_hills",
            eligibleDistricts = listOf("Nagapattinam", "Mayiladuthurai", "Thanjavur", "Tiruvarur", "Cuddalore", "Another district"),
            eligibleCrops = listOf("Banana", "Vegetables", "Sugarcane", "Paddy", "Other crop"),
            maxAcres = 12.35, // 5 ha ceiling
            eligibleTenures = listOf("I own it", "I lease it", "Both owned and leased"),
            requiredDocs = listOf(
                "Application form",
                "Chitta",
                "Adangal",
                "Field sketch",
                "ID proof",
                "Lease proof (if relevant)",
                "Soil and water reports",
                "Passport photos",
                "Ration card",
                "Bank details"
            ),
            requiredDocsTa = districtChecklistTa,
            howToApplyEn = "1. Confirm current unit costs, open allocation, and exact document list with the Nagapattinam Horticulture office or TN Horticulture portal. 2. Submit application with land and soil/water records. 3. Wait for field inspection before installation.",
            howToApplyTa = "1. நாகப்பட்டினம் தோட்டக்கலை அலுவலகம் அல்லது இணையதளத்தில் தற்போதைய அலகு செலவு, நிதி ஒதுக்கீடு மற்றும் ஆவணப் பட்டியலை உறுதிப்படுத்தவும். 2. நில மற்றும் மண்/நீர் அறிக்கைகளுடன் விண்ணப்பிக்கவும். 3. கள ஆய்விற்குப் பிறகு நிறுவவும்.",
            applyUrl = MandiFieldData.sourceUrl("R3"),
            portalNameEn = "Nagapattinam Horticulture Directory (R3)",
            portalNameTa = "நாகப்பட்டினம் தோட்டக்கலை இணையதளம் (R3)",
            sourceCode = "R3",
            sourceUrl = MandiFieldData.sourceUrl("R3"),
            caveatEn = "Verify current unit costs and sanction rules before quoting any amount. Lateral replacement applies after 7 years.",
            caveatTa = "தொகையை உறுதிப்படுத்தும் முன் தற்போதைய அலகு செலவு மற்றும் அனுமதி விதிகளை சரிபார்க்கவும். 7 ஆண்டுகளுக்குப் பின் பக்கவாட்டு குழாய் மாற்றம்.",
            lastVerifiedLabel = "District directory · Source R3"
        ),
        GovernmentScheme(
            id = "integrated_horticulture",
            titleEn = "Integrated horticulture",
            titleTa = "ஒருங்கிணைந்த தோட்டக்கலை வளர்ச்சி",
            level = "State",
            category = "Crop",
            shortBenefitEn = "Area expansion for fruit, vegetable, spice, flower, and plantation crops.",
            shortBenefitTa = "பழம், காய்கறி, மசாலா, மலர் மற்றும் தோட்டப் பயிர்களின் பரப்பு விரிவாக்கம்.",
            fullBenefitEn = "The Nagapattinam district horticulture page lists area expansion for fruit, vegetable, spice, flower, and plantation crops (aligning with MIDH). Ask the local horticulture office which components are funded this season.",
            fullBenefitTa = "பழம், காய்கறி, வாசனைப் பயிர், மலர் மற்றும் தோட்டப் பயிர்களின் பரப்பு விரிவாக்கத் திட்டங்கள் மாவட்ட தோட்டக்கலைப் பக்கத்தில் பட்டியலிடப்பட்டுள்ளன. இந்தப் பருவத்தில் எந்தப் பிரிவுகளுக்கு நிதி ஒதுக்கப்பட்டுள்ளது என்பதை உள்ளூரில் கேளுங்கள்.",
            subsidyHighlightEn = "Area expansion · Ask funded components",
            subsidyHighlightTa = "பரப்பு விரிவாக்கம் · நிதி விபரம் சரிபார்க்கவும்",
            daysLeft = 0,
            noticeStatusEn = "Check current notice",
            noticeStatusTa = "தற்போதைய அறிவிப்பைச் சரிபார்க்கவும்",
            imageKey = "welcome_schemes",
            eligibleDistricts = listOf("Nagapattinam", "Mayiladuthurai", "Thanjavur", "Tiruvarur", "Cuddalore", "Another district"),
            eligibleCrops = listOf("Banana", "Vegetables", "Other crop"),
            maxAcres = 12.35,
            eligibleTenures = listOf("I own it", "I lease it", "Both owned and leased"),
            requiredDocs = listOf("Application form", "Chitta", "Adangal", "ID proof", "Passport photos", "Bank details"),
            requiredDocsTa = listOf("விண்ணப்பப் படிவம்", "சிட்டா", "அடங்கல்", "அடையாளச் சான்று", "புகைப்படங்கள்", "வங்கி கணக்கு விவரங்கள்"),
            howToApplyEn = "1. Check which fruit, vegetable, spice, flower, or plantation components are funded this season at the district horticulture office. 2. Confirm exact local document list before applying.",
            howToApplyTa = "1. இந்தப் பருவத்தில் எந்த தோட்டக்கலைப் பயிர் பிரிவுகளுக்கு நிதி உள்ளது என்பதை மாவட்ட தோட்டக்கலை அலுவலகத்தில் உறுதிப்படுத்தவும். 2. உள்ளூர் ஆவணப் பட்டியலைச் சரிபார்த்து விண்ணப்பிக்கவும்.",
            applyUrl = MandiFieldData.sourceUrl("R3"),
            portalNameEn = "Nagapattinam Horticulture Directory (R3)",
            portalNameTa = "நாகப்பட்டினம் தோட்டக்கலை இணையதளம் (R3)",
            sourceCode = "R3",
            sourceUrl = MandiFieldData.sourceUrl("R3"),
            caveatEn = "Ask which components are funded this season before preparing expenses.",
            caveatTa = "செலவு செய்வதற்கு முன் இந்தப் பருவத்தில் நிதி ஒதுக்கப்பட்ட பிரிவுகளைக் கேட்டு உறுதிப்படுத்தவும்.",
            lastVerifiedLabel = "District directory · Source R3"
        ),
        GovernmentScheme(
            id = "agricultural_development",
            titleEn = "Agricultural development",
            titleTa = "வேளாண் வளர்ச்சித் திட்டங்கள்",
            level = "State",
            category = "Subsidy",
            shortBenefitEn = "Onion development, fruit & vegetable expansion, and protected cultivation.",
            shortBenefitTa = "வெங்காய வளர்ச்சி, பழம் & காய்கறி விரிவாக்கம், பாதுகாக்கப்பட்ட சாகுபடி.",
            fullBenefitEn = "The district page describes onion development, fruit and vegetable expansion, and protected cultivation. These are programme categories, not proof of an open application window.",
            fullBenefitTa = "வெங்காய வளர்ச்சி, பழம் மற்றும் காய்கறி விரிவாக்கம் மற்றும் பாதுகாக்கப்பட்ட சாகுபடி ஆகியவை மாவட்டப் பக்கத்தில் விவரிக்கப்பட்டுள்ளன. இவை திட்டப் பிரிவுகள் மட்டுமே; விண்ணப்பம் திறந்துள்ளதா என்பதை உள்ளூரில் உறுதிப்படுத்தவும்.",
            subsidyHighlightEn = "Programme categories · Verify open window",
            subsidyHighlightTa = "திட்டப் பிரிவுகள் · விண்ணப்ப நிலை சரிபார்க்கவும்",
            daysLeft = 0,
            noticeStatusEn = "Check current notice",
            noticeStatusTa = "தற்போதைய அறிவிப்பைச் சரிபார்க்கவும்",
            imageKey = "paddy_field",
            eligibleDistricts = listOf("Nagapattinam", "Mayiladuthurai", "Thanjavur", "Tiruvarur", "Cuddalore", "Another district"),
            eligibleCrops = listOf("Vegetables", "Banana", "Other crop"),
            maxAcres = 10.0,
            eligibleTenures = listOf("I own it", "Both owned and leased"),
            requiredDocs = listOf("Application form", "Chitta", "Adangal", "Field sketch", "ID proof", "Bank details"),
            requiredDocsTa = listOf("விண்ணப்பப் படிவம்", "சிட்டா", "அடங்கல்", "புல வரைபடம் (Field sketch)", "அடையாளச் சான்று", "வங்கி கணக்கு விவரங்கள்"),
            howToApplyEn = "1. Verify whether applications are currently open at the Nagapattinam Horticulture or Agriculture office. 2. Confirm exact checklist and component budget locally.",
            howToApplyTa = "1. நாகப்பட்டினம் தோட்டக்கலை அல்லது வேளாண் அலுவலகத்தில் விண்ணப்பம் தற்போது திறந்துள்ளதா என்பதை சரிபார்க்கவும். 2. ஆவணப் பட்டியலை உள்ளூரில் உறுதிப்படுத்தவும்.",
            applyUrl = MandiFieldData.sourceUrl("R3"),
            portalNameEn = "Nagapattinam Horticulture Directory (R3)",
            portalNameTa = "நாகப்பட்டினம் தோட்டக்கலை இணையதளம் (R3)",
            sourceCode = "R3",
            sourceUrl = MandiFieldData.sourceUrl("R3"),
            caveatEn = "Programme categories only — not proof of an open application window.",
            caveatTa = "திட்டப் பிரிவுகள் மட்டுமே — திறந்த விண்ணப்பத்திற்கான ஆதாரம் அல்ல.",
            lastVerifiedLabel = "District directory · Source R3"
        ),
        GovernmentScheme(
            id = "rainfed_area_development",
            titleEn = "Rainfed area development",
            titleTa = "மானாவாரி பகுதி மேம்பாடு (RAD)",
            level = "State",
            category = "Crop",
            shortBenefitEn = "Integrated rainfed farming in selected clusters of at least 100 ha.",
            shortBenefitTa = "குறைந்தது 100 ஹெக்டேர் கொண்ட தேர்ந்தெடுக்கப்பட்ட தொகுப்புகளில் ஒருங்கிணைந்த மானாவாரி விவசாயம்.",
            fullBenefitEn = "The local description refers to selected clusters of at least 100 ha for integrated rainfed farming. Important: 100 ha is a cluster threshold, NOT a minimum land holding required for each individual farmer.",
            fullBenefitTa = "உள்ளூர் விளக்கம் குறைந்தது 100 ஹெக்டேர் கொண்ட தேர்ந்தெடுக்கப்பட்ட தொகுப்புகளைக் குறிக்கிறது. முக்கியம்: 100 ஹெக்டேர் என்பது தொகுப்பு வரம்பு மட்டுமே, ஒரு தனி விவசாயிக்கான குறைந்தபட்ச நில அளவு அல்ல.",
            subsidyHighlightEn = "100 ha cluster threshold (not per farmer)",
            subsidyHighlightTa = "100 ஹெ. தொகுப்பு வரம்பு (தனி நபருக்கு அல்ல)",
            daysLeft = 0,
            noticeStatusEn = "Check current notice",
            noticeStatusTa = "தற்போதைய அறிவிப்பைச் சரிபார்க்கவும்",
            imageKey = "farm_banner",
            eligibleDistricts = listOf("Nagapattinam", "Mayiladuthurai", "Thanjavur", "Tiruvarur", "Cuddalore", "Another district"),
            eligibleCrops = listOf("Paddy", "Banana", "Vegetables", "Other crop"),
            maxAcres = 100.0,
            eligibleTenures = listOf("I own it", "I lease it", "Both owned and leased"),
            requiredDocs = listOf("Application form", "Chitta", "Adangal", "ID proof", "Ration card", "Bank details"),
            requiredDocsTa = listOf("விண்ணப்பப் படிவம்", "சிட்டா", "அடங்கல்", "அடையாளச் சான்று", "குடும்ப அட்டை (Ration card)", "வங்கி கணக்கு விவரங்கள்"),
            howToApplyEn = "1. Ask the Joint Director of Agriculture office (Nagapattinam 611003) whether your village is part of a notified 100 ha rainfed cluster this season. 2. Confirm exact documents locally.",
            howToApplyTa = "1. நாகப்பட்டினம் வேளாண் இணை இயக்குநர் அலுவலகத்தில் (611003) உங்கள் கிராமம் 100 ஹெ. தொகுப்பில் உள்ளதா எனக் கேளுங்கள். 2. ஆவணங்களை உள்ளூரில் உறுதிப்படுத்தவும்.",
            applyUrl = MandiFieldData.sourceUrl("R3"),
            portalNameEn = "Nagapattinam Horticulture & Agri Directory (R3)",
            portalNameTa = "நாகப்பட்டினம் தோட்டக்கலை & வேளாண் பக்கம் (R3)",
            sourceCode = "R3",
            sourceUrl = MandiFieldData.sourceUrl("R3"),
            caveatEn = "100 ha is a cluster threshold, not a minimum holding for each farmer.",
            caveatTa = "100 ஹெக்டேர் என்பது தொகுப்பு வரம்பு மட்டுமே, தனி விவசாயி நில அளவு அல்ல.",
            lastVerifiedLabel = "District directory · Source R3"
        ),
        GovernmentScheme(
            id = "pmfby_crop_insurance",
            titleEn = "Crop insurance (PMFBY / RWBCIS)",
            titleTa = "பயிர் காப்பீடு (PMFBY / RWBCIS)",
            level = "Central",
            category = "Insurance",
            shortBenefitEn = "Crop loss & weather insurance — verify current notified village, crop & insurer.",
            shortBenefitTa = "பயிர் இழப்பு மற்றும் வானிலை காப்பீடு — தற்போதைய அறிவிக்கப்பட்ட கிராமம், பயிர் & காப்பீட்டு நிறுவனத்தைச் சரிபார்க்கவும்.",
            fullBenefitEn = "Mango appears on the Nagapattinam district horticulture page. For paddy and other crops, check the current state notification for your notified village, crop, season, and designated insurer. Never inherit a previous season's deadline.",
            fullBenefitTa = "மாவட்ட தோட்டக்கலைப் பக்கத்தில் மாம்பழம் குறிப்பிடப்பட்டுள்ளது. நெல் மற்றும் பிற பயிர்களுக்கு, தற்போதைய அறிவிக்கப்பட்ட கிராமம், பயிர், பருவம் மற்றும் காப்பீட்டு நிறுவனத்தைச் சரிபார்க்கவும். முந்தைய பருவத்தின் கடைசித் தேதியை நம்ப வேண்டாம்.",
            subsidyHighlightEn = "Check notified village, crop & insurer",
            subsidyHighlightTa = "அறிவிக்கப்பட்ட கிராமம், பயிர் சரிபார்க்கவும்",
            daysLeft = 0,
            noticeStatusEn = "Check current notice",
            noticeStatusTa = "தற்போதைய அறிவிப்பைச் சரிபார்க்கவும்",
            imageKey = "farm_banner",
            eligibleDistricts = listOf("Nagapattinam", "Mayiladuthurai", "Thanjavur", "Tiruvarur", "Cuddalore", "Another district"),
            eligibleCrops = listOf("Paddy", "Banana", "Vegetables", "Sugarcane", "Other crop"),
            maxAcres = 100.0,
            eligibleTenures = listOf("I own it", "I lease it", "Both owned and leased"),
            requiredDocs = listOf("Application form", "Chitta", "Adangal", "ID proof", "Lease proof (if relevant)", "Bank details"),
            requiredDocsTa = listOf("விண்ணப்பப் படிவம்", "சிட்டா", "அடங்கல்", "அடையாளச் சான்று", "குத்தகை சான்று (பொருந்தினால்)", "வங்கி கணக்கு விவரங்கள்"),
            howToApplyEn = "1. Check current season's notified village, crop, cutoff date, and insurer on pmfby.gov.in or at your local CSC / PACCS. 2. Keep policy receipt after enrolment.",
            howToApplyTa = "1. pmfby.gov.in அல்லது உள்ளூர் இ-சேவை மையம் / கூட்டுறவு வங்கியில் தற்போதைய பருவத்தின் அறிவிக்கப்பட்ட கிராமம், பயிர் மற்றும் கடைசித் தேதியைச் சரிபார்க்கவும். 2. ரசீதைப் பாதுகாக்கவும்.",
            applyUrl = "https://pmfby.gov.in/",
            portalNameEn = "PMFBY Portal & District Notice (R3/R5)",
            portalNameTa = "PMFBY இணையதளம் & மாவட்ட அறிவிப்பு (R3/R5)",
            sourceCode = "R3",
            sourceUrl = MandiFieldData.sourceUrl("R3"),
            caveatEn = "Mango appears on the district page. For paddy, verify current notified village, crop, season, and insurer; do not inherit the previous season's deadline.",
            caveatTa = "மாவட்டப் பக்கத்தில் மா உள்ளது. நெல்லுக்கு தற்போதைய அறிவிக்கப்பட்ட கிராமம், பயிர், பருவம் மற்றும் காப்பீட்டு நிறுவனத்தை சரிபார்க்கவும்.",
            helplineNumber = "14447",
            lastVerifiedLabel = "District & PIB catalogue · R3/R5"
        ),
        GovernmentScheme(
            id = "pm_kisan_samman",
            titleEn = "PM-KISAN",
            titleTa = "பிஎம்-கிசான் (PM-KISAN)",
            level = "Central",
            category = "Crop",
            shortBenefitEn = "Farmer income support programme (PIB Central inventory).",
            shortBenefitTa = "விவசாயி வருமான உதவித் திட்டம் (மத்திய அரசு பட்டியல்).",
            fullBenefitEn = "Central farmer income support programme listed in the PIB 17 Dec 2024 central schemes inventory. Check current eligibility rules, land seeding, and Aadhaar e-KYC status on the official portal.",
            fullBenefitTa = "டிசம்பர் 17, 2024 PIB மத்திய திட்டப் பட்டியலில் இடம்பெற்றுள்ள விவசாயி வருமான உதவித் திட்டம். தற்போதைய தகுதி விதிகள் மற்றும் e-KYC நிலையை அதிகாரப்பூர்வ தளத்தில் சரிபார்க்கவும்.",
            subsidyHighlightEn = "Farmer income support · Verify eligibility",
            subsidyHighlightTa = "வருமான உதவி · தகுதியைச் சரிபார்க்கவும்",
            daysLeft = 0,
            noticeStatusEn = "Check current notice",
            noticeStatusTa = "தற்போதைய அறிவிப்பைச் சரிபார்க்கவும்",
            imageKey = "welcome_schemes",
            eligibleDistricts = listOf("Nagapattinam", "Mayiladuthurai", "Thanjavur", "Tiruvarur", "Cuddalore", "Another district"),
            eligibleCrops = listOf("Paddy", "Banana", "Vegetables", "Sugarcane", "Other crop"),
            maxAcres = 100.0,
            eligibleTenures = listOf("I own it", "Both owned and leased"),
            requiredDocs = listOf("ID proof", "Chitta", "Adangal", "Bank details"),
            requiredDocsTa = listOf("அடையாளச் சான்று", "சிட்டா", "அடங்கல்", "வங்கி கணக்கு விவரங்கள்"),
            howToApplyEn = "1. Check current registration rules on pmkisan.gov.in or your VAO / CSC office. 2. Confirm land seeding and bank Aadhaar linkage.",
            howToApplyTa = "1. pmkisan.gov.in அல்லது கிராம நிர்வாக அலுவலர் / இ-சேவை மையத்தில் தற்போதைய பதிவு விதிகளைச் சரிபார்க்கவும். 2. நிலப் பதிவு மற்றும் வங்கி ஆதார் இணைப்பை உறுதிப்படுத்தவும்.",
            applyUrl = "https://pmkisan.gov.in/",
            portalNameEn = "PM-KISAN Official Portal (R5)",
            portalNameTa = "பிஎம்-கிசான் அதிகாரப்பூர்வ தளம் (R5)",
            sourceCode = "R5",
            sourceUrl = MandiFieldData.sourceUrl("R5"),
            caveatEn = "Discovery topic from PIB inventory (17 Dec 2024) — check current state notification and land conditions.",
            caveatTa = "PIB பட்டியலிலிருந்து (17 டிச 2024) தகவல் — தற்போதைய மாநில அறிவிப்பைச் சரிபார்க்கவும்.",
            helplineNumber = "155261",
            lastVerifiedLabel = "PIB inventory 17 Dec 2024 · R5"
        ),
        GovernmentScheme(
            id = "smam_farm_machinery",
            titleEn = "SMAM · Farm machinery",
            titleTa = "வேளாண் இயந்திரமயமாக்கல் (SMAM)",
            level = "Central",
            category = "Subsidy",
            shortBenefitEn = "Sub-Mission on Agricultural Mechanization (discovery topic).",
            shortBenefitTa = "வேளாண் இயந்திரமயமாக்கல் துணை இயக்கம் (தகவல் தலைப்பு).",
            fullBenefitEn = "Central farm machinery discovery topic from the PIB 17 Dec 2024 inventory. Verify current Tamil Nadu Agricultural Engineering Department notifications, subsidy slabs, and open application windows locally.",
            fullBenefitTa = "PIB 17 டிச 2024 பட்டியலில் உள்ள வேளாண் இயந்திர உதவித் தலைப்பு. தமிழ்நாடு வேளாண் பொறியியல் துறையின் தற்போதைய அறிவிப்பு மற்றும் மானிய விதிகளை உள்ளூரில் சரிபார்க்கவும்.",
            subsidyHighlightEn = "Farm machinery · Verify current notice",
            subsidyHighlightTa = "வேளாண் இயந்திரம் · அறிவிப்பைச் சரிபார்க்கவும்",
            daysLeft = 0,
            noticeStatusEn = "Check current notice",
            noticeStatusTa = "தற்போதைய அறிவிப்பைச் சரிபார்க்கவும்",
            imageKey = "tractor",
            eligibleDistricts = listOf("Nagapattinam", "Mayiladuthurai", "Thanjavur", "Tiruvarur", "Cuddalore", "Another district"),
            eligibleCrops = listOf("Paddy", "Banana", "Vegetables", "Sugarcane", "Other crop"),
            maxAcres = 25.0,
            eligibleTenures = listOf("I own it", "Both owned and leased"),
            requiredDocs = listOf("Application form", "ID proof", "Chitta", "Adangal", "Ration card", "Bank details"),
            requiredDocsTa = listOf("விண்ணப்பப் படிவம்", "அடையாளச் சான்று", "சிட்டா", "அடங்கல்", "குடும்ப அட்டை (Ration card)", "வங்கி கணக்கு விவரங்கள்"),
            howToApplyEn = "1. Check current state allocation and open window at the Agricultural Engineering Department or agrimachinery.nic.in. 2. Confirm exact documents locally.",
            howToApplyTa = "1. வேளாண் பொறியியல் துறை அல்லது agrimachinery.nic.in தளத்தில் தற்போதைய நிதி ஒதுக்கீடு மற்றும் விண்ணப்ப நிலையைச் சரிபார்க்கவும்.",
            applyUrl = "https://agrimachinery.nic.in/",
            portalNameEn = "SMAM & PIB Inventory (R5)",
            portalNameTa = "SMAM & PIB பட்டியல் (R5)",
            sourceCode = "R5",
            sourceUrl = MandiFieldData.sourceUrl("R5"),
            caveatEn = "Historical programme name — verify current state notification, district, and land conditions before applying.",
            caveatTa = "திட்டப் பெயர் மட்டுமே — விண்ணப்பிப்பதற்கு முன் தற்போதைய மாநில அறிவிப்பைச் சரிபார்க்கவும்.",
            lastVerifiedLabel = "PIB inventory 17 Dec 2024 · R5"
        ),
        GovernmentScheme(
            id = "smsp_seed_material",
            titleEn = "SMSP · Seed & planting material",
            titleTa = "விதை & நடவுப் பொருள் திட்டம் (SMSP)",
            level = "Central",
            category = "Subsidy",
            shortBenefitEn = "Seed & planting material topic — NOT proof of a local paddy seed subsidy.",
            shortBenefitTa = "விதை மற்றும் நடவுப் பொருள் தலைப்பு — உள்ளூர் நெல் விதை மானியத்திற்கு சான்று அல்ல.",
            fullBenefitEn = "Sub-Mission on Seed and Planting Material (SMSP) appears in the PIB 17 Dec 2024 central inventory. Important: SMSP is a historical programme topic and is NOT proof of an open local paddy seed subsidy. Always verify current state notifications with the Joint Director of Agriculture, Nagapattinam.",
            fullBenefitTa = "SMSP என்பது 17 டிச 2024 PIB மத்திய பட்டியலில் உள்ள திட்டப் பெயர். முக்கியம்: இது உள்ளூரில் நெல் விதை மானியம் திறந்துள்ளதற்கான ஆதாரம் அல்ல. நாகப்பட்டினம் வேளாண் இணை இயக்குநர் அலுவலகத்தில் தற்போதைய அறிவிப்பை சரிபார்க்கவும்.",
            subsidyHighlightEn = "Discovery topic · Verify local paddy notice",
            subsidyHighlightTa = "தகவல் தலைப்பு · உள்ளூர் அறிவிப்பைச் சரிபார்க்கவும்",
            daysLeft = 0,
            noticeStatusEn = "Check current notice",
            noticeStatusTa = "தற்போதைய அறிவிப்பைச் சரிபார்க்கவும்",
            imageKey = "paddy_seeds",
            eligibleDistricts = listOf("Nagapattinam", "Mayiladuthurai", "Thanjavur", "Tiruvarur", "Cuddalore", "Another district"),
            eligibleCrops = listOf("Paddy", "Vegetables", "Other crop"),
            maxAcres = 10.0,
            eligibleTenures = listOf("I own it", "I lease it", "Both owned and leased"),
            requiredDocs = listOf("Application form", "Chitta", "Adangal", "ID proof", "Bank details"),
            requiredDocsTa = listOf("விண்ணப்பப் படிவம்", "சிட்டா", "அடங்கல்", "அடையாளச் சான்று", "வங்கி கணக்கு விவரங்கள்"),
            howToApplyEn = "1. Verify current seed distribution or subsidy notifications at the Joint Director of Agriculture office, Nagapattinam 611003. 2. Do not rely on assumed subsidy amounts.",
            howToApplyTa = "1. நாகப்பட்டினம் 611003 வேளாண் இணை இயக்குநர் அலுவலகத்தில் தற்போதைய விதை விநியோக அறிவிப்பை உறுதிப்படுத்தவும்.",
            applyUrl = MandiFieldData.sourceUrl("R4"),
            portalNameEn = "Nagapattinam Agriculture Office (R4)",
            portalNameTa = "நாகப்பட்டினம் வேளாண் அலுவலகம் (R4)",
            sourceCode = "R5",
            sourceUrl = MandiFieldData.sourceUrl("R5"),
            caveatEn = "SMSP is not proof of a local paddy seed subsidy. Check current state notification, district, crop, and season.",
            caveatTa = "SMSP என்பது உள்ளூர் நெல் விதை மானியத்திற்கான சான்று அல்ல. தற்போதைய மாநில அறிவிப்பை சரிபார்க்கவும்.",
            lastVerifiedLabel = "PIB inventory 17 Dec 2024 · R5"
        )
    )

    /**
     * Complete PIB Central Programmes Discovery Inventory (17 Dec 2024, Source R5, Page 3).
     * 26 Tamil Nadu-applicable topics + 1 explicitly excluded North East regional entry.
     * Note: Historical programme names, NOT 27 open grants.
     */
    val pibCentralProgrammes: List<PibProgrammeTopic> = listOf(
        PibProgrammeTopic("PM-KISAN", "Farmer income support", "விவசாயி வருமான உதவி"),
        PibProgrammeTopic("PM-KMY", "Farmer pension", "விவசாயி ஓய்வூதியம்"),
        PibProgrammeTopic("PMFBY / RWBCIS", "Crop loss and weather insurance", "பயிர் இழப்பு மற்றும் வானிலை காப்பீடு"),
        PibProgrammeTopic("MISS", "Interest support on eligible credit", "தகுதியுள்ள கடனுக்கான வட்டி உதவி"),
        PibProgrammeTopic("Agriculture Infrastructure Fund", "Farm infrastructure finance", "வேளாண் உள்கட்டமைப்பு நிதி"),
        PibProgrammeTopic("10,000 FPOs", "Producer organisations", "உழவர் உற்பத்தியாளர் அமைப்புகள்"),
        PibProgrammeTopic("PM-AASHA", "Price support mechanisms", "விலை ஆதரவு அமைப்புகள்"),
        PibProgrammeTopic("AgriSURE", "Rural enterprise investment", "கிராமப்புற தொழில் முதலீடு"),
        PibProgrammeTopic("Per Drop More Crop", "Water efficiency", "நுண்ணீர் பாசன செயல்திறன்"),
        PibProgrammeTopic("SMAE", "Extension and farmer education", "வேளாண் விரிவாக்கம் & கல்வி"),
        PibProgrammeTopic("SMAM", "Farm machinery", "வேளாண் இயந்திரங்கள்"),
        PibProgrammeTopic(
            "SMSP",
            "Seed and planting material",
            "விதை மற்றும் நடவுப் பொருள்",
            noteEn = "SMSP is not proof of a local paddy seed subsidy.",
            noteTa = "SMSP என்பது உள்ளூர் நெல் விதை மானியத்திற்கான சான்று அல்ல."
        ),
        PibProgrammeTopic("PKVY", "Organic cultivation", "இயற்கை வேளாண்மை"),
        PibProgrammeTopic("NFSNM", "Food and nutrition crops", "உணவு மற்றும் ஊட்டச்சத்து பயிர்கள்"),
        PibProgrammeTopic("Digital Agriculture Mission", "Digital farm information", "டிஜிட்டல் வேளாண் தகவல்"),
        PibProgrammeTopic("ISAM / e-NAM", "Online agricultural trading", "இணைய வேளாண் வர்த்தகம்"),
        PibProgrammeTopic("ISAM / other components", "Market infrastructure and services", "சந்தை உள்கட்டமைப்பு மற்றும் சேவைகள்"),
        PibProgrammeTopic("MIDH", "Horticulture", "தோட்டக்கலை"),
        PibProgrammeTopic("Soil Health Card", "Soil testing and nutrient information", "மண் பரிசோதனை மற்றும் ஊட்டச்சத்து தகவல்"),
        PibProgrammeTopic("Rainfed Area Development", "Integrated rainfed farming", "ஒருங்கிணைந்த மானாவாரி விவசாயம்"),
        PibProgrammeTopic("NMEO / Oil Palm", "Oil palm cultivation", "எண்ணெய் பனை சாகுபடி"),
        PibProgrammeTopic("NMEO / Oilseeds", "Oilseed production", "எண்ணெய் வித்து உற்பத்தி"),
        PibProgrammeTopic("National Beekeeping & Honey Mission", "Bees and honey", "தேனீ வளர்ப்பு மற்றும் தேன்"),
        PibProgrammeTopic(
            "Organic value chains / North East",
            "Regional only: exclude from TN matches",
            "வடகிழக்கு பிராந்தியத்திற்கு மட்டும்: தமிழ்நாடு பொருத்தங்களில் சேர்க்கப்படாது",
            excludedFromTn = true,
            noteEn = "Excluded from Tamil Nadu discovery matches.",
            noteTa = "தமிழ்நாடு பொருத்தங்களிலிருந்து விலக்கப்பட்டுள்ளது."
        ),
        PibProgrammeTopic("Agroforestry", "Trees on farms", "வேளாண் காடுகள்"),
        PibProgrammeTopic("Crop Diversification Programme", "Alternative crop systems", "மாற்றுப் பயிர் முறைகள்"),
        PibProgrammeTopic("National Bamboo Mission", "Bamboo production", "மூங்கில் உற்பத்தி")
    )

    val tnApplicablePibProgrammes: List<PibProgrammeTopic>
        get() = pibCentralProgrammes.filterNot { it.excludedFromTn }

    /**
     * TNAU Rice Calendar & Seed Catalogue for Nagapattinam & Mayiladuthurai (Page 5, Sources T4 & R6).
     * Never hard-code 135 days for Samba or claim variety entries represent local stock/prices.
     */
    private val kuruvaiAndNavaraiVarieties = listOf(
        "ADT36", "ADT37", "ADT43", "ADT(R)45", "ADT53", "ADT55", "ADT56", "ADT57",
        "CO51", "CO54", "CO55", "TPS5", "MDU6", "ASD16", "ASD21", "TRY5"
    )

    val tnauRiceSeasons: List<RiceSeasonCatalog> = listOf(
        RiceSeasonCatalog(
            id = "kuruvai",
            nameEn = "Kuruvai",
            nameTa = "குறுவை",
            sowingWindowEn = "July",
            sowingWindowTa = "ஜூலை",
            durationNoteEn = "Short-duration group, generally under 120 days (district list uses July rather than June–July).",
            durationNoteTa = "குறுகிய கால ரகம், பொதுவாக 120 நாட்களுக்குக் கீழ் (மாவட்ட பட்டியல் ஜூலை மாதத்தைக் குறிக்கிறது).",
            varieties = kuruvaiAndNavaraiVarieties,
            sourceCode = "T4",
            caveatEn = "Confirm seed availability & water locally. Variety entry is not a stock or price claim.",
            caveatTa = "விதை இருப்பு மற்றும் நீர் வசதியை உள்ளூரில் உறுதிப்படுத்தவும்."
        ),
        RiceSeasonCatalog(
            id = "samba",
            nameEn = "Samba",
            nameTa = "சம்பா",
            sowingWindowEn = "August (Normal sowing)",
            sowingWindowTa = "ஆகஸ்ட் (வழக்கமான விதைப்பு)",
            durationNoteEn = "TNAU groups Samba as longer than 145 days. Do not hard-code 135 days for Samba.",
            durationNoteTa = "TNAU சம்பா ரகங்களை 145 நாட்களுக்கு மேல் என வகைப்படுத்துகிறது. 135 நாட்கள் என தவறாகக் கணக்கிட வேண்டாம்.",
            varieties = listOf("ADT51", "ADT52", "CR1009 Sub1"),
            sourceCode = "T4",
            caveatEn = "Long-duration (>145 days). Confirm actual variety duration before estimating harvest.",
            caveatTa = "நீண்ட கால ரகம் (>145 நாட்கள்). அறுவடையை மதிப்பிடும் முன் ரகத்தின் கால அளவை உறுதிப்படுத்தவும்."
        ),
        RiceSeasonCatalog(
            id = "late_samba_thaladi",
            nameEn = "Late Samba / Thaladi",
            nameTa = "பின் சம்பா / தாளடி",
            sowingWindowEn = "September (Delayed sowing)",
            sowingWindowTa = "செப்டம்பர் (தாமத விதைப்பு)",
            durationNoteEn = "Delayed sowing varieties recommended for Nagapattinam & Mayiladuthurai.",
            durationNoteTa = "நாகப்பட்டினம் மற்றும் மயிலாடுதுறைக்கான தாமத விதைப்பு ரகங்கள்.",
            varieties = listOf(
                "ADT38", "ADT39", "ADT46", "ADT54", "ADT58", "CO43", "CO43 Sub1",
                "CO50", "CO52", "CO56", "CO57", "Improved White Ponni", "TKM13",
                "TRY3", "IR20", "TRY4", "CORH4"
            ),
            sourceCode = "T4",
            caveatEn = "Confirm variety duration and seed availability locally.",
            caveatTa = "ரகத்தின் கால அளவு மற்றும் விதை இருப்பை உள்ளூரில் சரிபார்க்கவும்."
        ),
        RiceSeasonCatalog(
            id = "navarai",
            nameEn = "Navarai",
            nameTa = "நவரை",
            sowingWindowEn = "December to January",
            sowingWindowTa = "டிசம்பர் முதல் ஜனவரி",
            durationNoteEn = "TNAU lists Nagapattinam in the under-120-day group (16 varieties).",
            durationNoteTa = "நாகப்பட்டினத்திற்கு 120 நாட்களுக்குக் கீழ் உள்ள ரகங்கள் (16 ரகங்கள்).",
            varieties = kuruvaiAndNavaraiVarieties,
            sourceCode = "R6",
            caveatEn = "Confirm variety and water availability locally. A variety entry is not a stock or price claim.",
            caveatTa = "ரகம் மற்றும் நீர் வசதியை உள்ளூரில் உறுதிப்படுத்தவும். இது கடை இருப்பு அல்லது விலை அல்ல."
        )
    )

    /**
     * Calendar rule (Page 5): Count actual sowing date as Day 1.
     * Returns null if sowingDateIso is invalid or in the future relative to [today].
     */
    fun calculateCropDay(sowingDateIso: String, today: LocalDate = LocalDate.now()): Int? {
        if (sowingDateIso.isBlank()) return null
        val sowing = runCatching { LocalDate.parse(sowingDateIso.trim()) }.getOrNull() ?: return null
        val diff = ChronoUnit.DAYS.between(sowing, today).toInt()
        return if (diff >= 0) diff + 1 else null
    }

    /**
     * ICAR Krishi Vigyan Kendra, Sikkal (Source T3) & Agriculture Office (Source R4) — Page 6.
     */
    val kvkSikkalContact = DistrictAgriContact(
        id = "kvk_sikkal",
        nameEn = "ICAR Krishi Vigyan Kendra, Sikkal",
        nameTa = "ICAR வேளாண் அறிவியல் மையம் (KVK), சிக்கல்",
        roleEn = "Programme Coordinator · TNJFU, Sikkal",
        roleTa = "திட்ட ஒருங்கிணைப்பாளர் · TNJFU, சிக்கல்",
        address = "Tamil Nadu Dr J. Jayalalithaa Fisheries University, Sikkal 611108, Nagapattinam",
        phone = "04365-299806",
        email = "kvksikkal@tnfu.ac.in",
        noteEn = "Confirm training dates before visiting.",
        noteTa = "நேரில் செல்வதற்கு முன் பயிற்சித் தேதிகளை உறுதிப்படுத்தவும்.",
        sourceCode = "T3",
        sourceUrl = MandiFieldData.sourceUrl("T3")
    )

    val nagapattinamAgriOffice = DistrictAgriContact(
        id = "jda_nagapattinam",
        nameEn = "Joint Director of Agriculture, Nagapattinam",
        nameTa = "வேளாண்மை இணை இயக்குநர் அலுவலகம், நாகப்பட்டினம்",
        roleEn = "District Agriculture Department Office",
        roleTa = "மாவட்ட வேளாண்மைத் துறை அலுவலகம்",
        address = "Joint Director of Agriculture, Nagapattinam 611003",
        phone = null,
        email = null,
        noteEn = "Verify current office hours and seasonal scheme notices on the public department page.",
        noteTa = "அலுவலக நேரம் மற்றும் பருவகால திட்ட அறிவிப்புகளை துறை இணையதளத்தில் சரிபார்க்கவும்.",
        sourceCode = "R4",
        sourceUrl = MandiFieldData.sourceUrl("R4")
    )

    val districtContacts: List<DistrictAgriContact> = listOf(kvkSikkalContact, nagapattinamAgriOffice)

    /**
     * Five past district training programme records at ICAR KVK Sikkal (Page 6, Source T3).
     * These are historical district programme records — NOT upcoming events or app membership counts.
     */
    val kvkPastTrainings: List<KvkTrainingRecord> = listOf(
        KvkTrainingRecord("kvk_organic", "Organic farming for rural youth", "கிராமப்புற இளைஞர்களுக்கான இயற்கை வேளாண்மை", "SAMETI", 25),
        KvkTrainingRecord("kvk_mushroom", "Mushroom production", "காளான் உற்பத்தி", "NABARD", 30),
        KvkTrainingRecord("kvk_goat", "Goat farming", "ஆடு வளர்ப்பு", "NABARD-FSPF", 50),
        KvkTrainingRecord("kvk_poultry", "Poultry training for women", "பெண்களுக்கான கோழி வளர்ப்புப் பயிற்சி", "NABARD", 150),
        KvkTrainingRecord("kvk_dry_fish", "Dry fish and fish products", "கருவாடு மற்றும் மீன் மதிப்புக்கூட்டுப் பொருட்கள்", "CIFT, Kochi", 20)
    )

    // --- Strictly empty lists: Private & real-time user data must NEVER be fabricated ---
    val shops: List<AgroShop> = emptyList()
    val mentors: List<FarmerMentor> = emptyList()
    val seedListings: List<MarketplaceListing> = emptyList()
    val seedQuestions: List<CommunityQuestion> = emptyList()
    val seedAnswers: Map<String, List<QuestionAnswer>> = emptyMap()
    val seedReviews: List<SellerReview> = emptyList()
    val farmServices: List<FarmServiceItem> = emptyList()
    val defaultCropTasks: List<CropTask> = emptyList()
    val defaultExpenses: List<ExpenseEntry> = emptyList()
    val defaultNotifications: List<NotificationRecord> = emptyList()

    fun evaluateEligibility(scheme: GovernmentScheme, input: EligibilityInput): EligibilityMatch {
        val districtOk = input.district == "Another district" || scheme.eligibleDistricts.contains(input.district)
        val cropOk = input.crop == "Other crop" || scheme.eligibleCrops.contains(input.crop)
        val acres = when (input.landBracket) {
            "Under 1 acre" -> 0.8
            "1 to 2.5 acres" -> 2.0
            "Over 2.5 to 5 acres" -> 4.0
            else -> 7.0
        }
        val landOk = acres <= scheme.maxAcres
        val tenureOk = input.tenure == "Other arrangement" || scheme.eligibleTenures.contains(input.tenure)
        return if (districtOk && cropOk && landOk && tenureOk) EligibilityMatch.ELIGIBLE else EligibilityMatch.CHECK_DETAILS
    }
}

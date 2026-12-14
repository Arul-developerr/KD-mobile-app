package com.example.data

object SeedCatalog {
    // Kandiyur, Thanjavur coordinates for Haversine ranking
    const val FARMER_LAT = 10.8588
    const val FARMER_LNG = 79.1085

    val schemes: List<GovernmentScheme> = listOf(
        GovernmentScheme(
            id = "paddy_seed_support",
            titleEn = "Paddy seed support",
            titleTa = "நெல் விதை மானியம்",
            level = "State",
            category = "Subsidy",
            shortBenefitEn = "Help with certified seed costs.",
            shortBenefitTa = "சான்றளிக்கப்பட்ட விதைச் செலவிற்கு உதவி.",
            fullBenefitEn = "Support towards the cost of certified paddy seed up to ₹1,200 per acre for Delta growers under the Tamil Nadu Agriculture Department.",
            fullBenefitTa = "தமிழ்நாடு வேளாண்மைத் துறையின் கீழ் டெல்டா விவசாயிகளுக்கு ஏக்கருக்கு ₹1,200 வரை சான்றளிக்கப்பட்ட நெல் விதை மானியம்.",
            subsidyHighlightEn = "Up to ₹1,200 / acre",
            subsidyHighlightTa = "ஏக்கருக்கு ₹1,200 வரை",
            daysLeft = 3,
            imageKey = "paddy_field",
            eligibleDistricts = listOf("Thanjavur", "Tiruvarur", "Nagapattinam"),
            eligibleCrops = listOf("Paddy"),
            maxAcres = 5.0,
            eligibleTenures = listOf("I own it", "Both owned and leased"),
            requiredDocs = listOf("Identity proof", "Land record", "Bank passbook"),
            requiredDocsTa = listOf("அடையாளச் சான்று (ஆதார்)", "நில ஆவணம் (சிட்டா / அடங்கல்)", "வங்கி கணக்குப் புத்தகம்"),
            howToApplyEn = "1. Gather your documents. 2. Register online on TN AGRISNET or visit your block agriculture extension centre. 3. Keep the application receipt.",
            howToApplyTa = "1. ஆவணங்களைத் தயார் செய்யவும். 2. TN AGRISNET இணையதளத்தில் பதிவு செய்யவும் அல்லது வட்டார வேளாண் விரிவாக்க மையத்தை அணுகவும். 3. ரசீதைப் பாதுகாக்கவும்.",
            applyUrl = "https://www.tnagrisnet.tn.gov.in/",
            portalNameEn = "TN AGRISNET Official Portal",
            portalNameTa = "தமிழ்நாடு வேளாண்மை இணையதளம் (AGRISNET)"
        ),
        GovernmentScheme(
            id = "pmfby_crop_insurance",
            titleEn = "Crop insurance (PMFBY)",
            titleTa = "பயிர் காப்பீட்டுத் திட்டம் (PMFBY)",
            level = "Central",
            category = "Insurance",
            shortBenefitEn = "Cover for seasonal crop loss.",
            shortBenefitTa = "பருவகால பயிர் இழப்பிற்கு காப்பீடு.",
            fullBenefitEn = "Pradhan Mantri Fasal Bima Yojana protects paddy, banana, and sugarcane farmers against unseasonal rain, cyclone, and pest loss at just 1.5% farmer premium.",
            fullBenefitTa = "பிரதம மந்திரி பயிர் காப்பீட்டுத் திட்டம் பருவம் தவறிய மழை, புயல் மற்றும் பூச்சி பாதிப்பிலிருந்து 1.5% பிரீமியத்தில் பாதுகாப்பு அளிக்கிறது.",
            subsidyHighlightEn = "1.5% farmer premium",
            subsidyHighlightTa = "1.5% காப்பீட்டு பிரீமியம்",
            daysLeft = 9,
            imageKey = "farm_banner",
            eligibleDistricts = listOf("Thanjavur", "Tiruvarur", "Nagapattinam", "Another district"),
            eligibleCrops = listOf("Paddy", "Banana", "Sugarcane", "Other crop"),
            maxAcres = 100.0,
            eligibleTenures = listOf("I own it", "I lease it", "Both owned and leased"),
            requiredDocs = listOf("Identity proof", "Land record", "Sowing certificate", "Bank passbook"),
            requiredDocsTa = listOf("அடையாளச் சான்று (ஆதார்)", "நில ஆவணம் (பட்டா / அடங்கல்)", "விதைப்புச் சான்றிதழ்", "வங்கி கணக்குப் புத்தகம்"),
            howToApplyEn = "1. Apply directly on pmfby.gov.in or at your village CSC / cooperative bank. 2. Upload sowing proof before cutoff. 3. Save policy receipt.",
            howToApplyTa = "1. pmfby.gov.in தளத்தில் அல்லது இ-சேவை மையம் / கூட்டுறவு வங்கியில் பதிவு செய்யவும். 2. விதைப்புச் சான்றிதழை சமர்ப்பிக்கவும். 3. காப்பீட்டு ரசீதைப் பாதுகாக்கவும்.",
            applyUrl = "https://pmfby.gov.in/",
            portalNameEn = "PMFBY Official Portal",
            portalNameTa = "பிரதம மந்திரி பயிர் காப்பீட்டு தளம்",
            helplineNumber = "14447"
        ),
        GovernmentScheme(
            id = "micro_irrigation_support",
            titleEn = "Micro-irrigation support",
            titleTa = "நுண்ணீர் பாசன மானியம்",
            level = "State",
            category = "Subsidy",
            shortBenefitEn = "Up to 100% subsidy for small farmers on drip kits.",
            shortBenefitTa = "சிறு விவசாயிகளுக்கு சொட்டுநீர் பாசனத்திற்கு 100% வரை மானியம்.",
            fullBenefitEn = "Up to 100% subsidy for small and marginal farmers (75% for others) installing drip or sprinkler irrigation for banana, sugarcane, coconut, and vegetable plots.",
            fullBenefitTa = "சிறு மற்றும் குறு விவசாயிகளுக்கு வாழை, கரும்பு, தென்னை மற்றும் காய்கறி சாகுபடிக்கு சொட்டுநீர் அல்லது தெளிப்புநீர் பாசனம் அமைக்க 100% வரை மானியம்.",
            subsidyHighlightEn = "Up to 100% subsidy",
            subsidyHighlightTa = "100% வரை மானியம்",
            daysLeft = 14,
            imageKey = "weather_hills",
            eligibleDistricts = listOf("Thanjavur", "Tiruvarur", "Nagapattinam", "Another district"),
            eligibleCrops = listOf("Banana", "Sugarcane", "Other crop"),
            maxAcres = 5.0,
            eligibleTenures = listOf("I own it", "Both owned and leased"),
            requiredDocs = listOf("Identity proof", "Land record", "Chitta / Adangal", "Bank passbook"),
            requiredDocsTa = listOf("அடையாளச் சான்று (ஆதார்)", "நில உரிமை ஆவணம்", "சிட்டா / அடங்கல்", "வங்கி கணக்குப் புத்தகம்"),
            howToApplyEn = "1. Apply online on TN Horticulture portal (MIMIS) or block office. 2. Complete field inspection by officer. 3. Approved vendor installs drip system.",
            howToApplyTa = "1. தமிழ்நாடு தோட்டக்கலை இணையதளத்தில் அல்லது வட்டார அலுவலகத்தில் விண்ணப்பிக்கவும். 2. அலுவலர் கள ஆய்வு செய்வார். 3. அங்கீகரிக்கப்பட்ட நிறுவனம் நிறுவும்.",
            applyUrl = "https://tnhorticulture.tn.gov.in/",
            portalNameEn = "TN Horticulture Portal",
            portalNameTa = "தமிழ்நாடு தோட்டக்கலை இணையதளம்"
        ),
        GovernmentScheme(
            id = "pm_kisan_samman",
            titleEn = "PM-KISAN income support",
            titleTa = "பிஎம்-கிசான் நிதி உதவி",
            level = "Central",
            category = "Crop",
            shortBenefitEn = "₹6,000 yearly direct bank transfer in 3 instalments.",
            shortBenefitTa = "ஆண்டுக்கு ₹6,000 நேரடி வங்கி வரவு (3 தவணைகள்).",
            fullBenefitEn = "Direct income support of ₹2,000 every four months (₹6,000/year) transferred directly into the bank accounts of eligible landholding farmer families.",
            fullBenefitTa = "நிலம் வைத்திருக்கும் தகுதியுள்ள விவசாய குடும்பங்களுக்கு நான்கு மாதங்களுக்கு ஒருமுறை ₹2,000 (ஆண்டுக்கு ₹6,000) நேரடி வங்கி வரவு.",
            subsidyHighlightEn = "₹6,000 / year DBT",
            subsidyHighlightTa = "ஆண்டுக்கு ₹6,000",
            daysLeft = 21,
            imageKey = "welcome_schemes",
            eligibleDistricts = listOf("Thanjavur", "Tiruvarur", "Nagapattinam", "Another district"),
            eligibleCrops = listOf("Paddy", "Banana", "Sugarcane", "Other crop"),
            maxAcres = 50.0,
            eligibleTenures = listOf("I own it", "Both owned and leased"),
            requiredDocs = listOf("Identity proof", "Land record", "Bank passbook"),
            requiredDocsTa = listOf("ஆதார் அட்டை (e-KYC)", "நில உரிமைப் பட்டா", "ஆதார் இணைக்கப்பட்ட வங்கி கணக்கு"),
            howToApplyEn = "1. Open pmkisan.gov.in and tap New Farmer Registration. 2. Complete Aadhaar e-KYC. 3. Verify land seeding with your VAO.",
            howToApplyTa = "1. pmkisan.gov.in தளத்தில் புதிய விவசாயி பதிவு செய்யவும். 2. ஆதார் e-KYC முடிக்கவும். 3. கிராம நிர்வாக அலுவலரிடம் நிலப் பதிவைச் சரிபார்க்கவும்.",
            applyUrl = "https://pmkisan.gov.in/",
            portalNameEn = "PM-KISAN Official Portal",
            portalNameTa = "பிஎம்-கிசான் அரசு இணையதளம்",
            helplineNumber = "155261"
        ),
        GovernmentScheme(
            id = "farm_mechanization_subsidy",
            titleEn = "Farm machinery subsidy",
            titleTa = "வேளாண் இயந்திர மானியம்",
            level = "State",
            category = "Subsidy",
            shortBenefitEn = "40–50% subsidy on power tillers, sprayers & weeders.",
            shortBenefitTa = "பவர் டில்லர், தெளிப்பான் மற்றும் களை எடுக்கும் கருவிக்கு 40–50% மானியம்.",
            fullBenefitEn = "Financial assistance under SMAM & TN Agricultural Engineering Department for purchasing tractors, power weeders, rotavators, and battery sprayers.",
            fullBenefitTa = "வேளாண் பொறியியல் துறையின் கீழ் டிராக்டர், ரோட்டாவேட்டர், களை எடுக்கும் இயந்திரம் மற்றும் தெளிப்பான் வாங்க 40 முதல் 50% வரை மானியம்.",
            subsidyHighlightEn = "40–50% equipment subsidy",
            subsidyHighlightTa = "40–50% இயந்திர மானியம்",
            daysLeft = 18,
            imageKey = "tractor",
            eligibleDistricts = listOf("Thanjavur", "Tiruvarur", "Nagapattinam", "Another district"),
            eligibleCrops = listOf("Paddy", "Banana", "Sugarcane", "Other crop"),
            maxAcres = 10.0,
            eligibleTenures = listOf("I own it", "Both owned and leased"),
            requiredDocs = listOf("Identity proof", "Land record", "Small farmer certificate", "Bank passbook"),
            requiredDocsTa = listOf("ஆதார் அட்டை", "சிட்டா / அடங்கல்", "சிறு விவசாயி சான்றிதழ்", "வங்கி கணக்குப் புத்தகம்"),
            howToApplyEn = "1. Register on the SMAM portal or Uzhavan app. 2. Select approved machinery dealer. 3. Receive subsidy directly after verification.",
            howToApplyTa = "1. SMAM இணையதளம் அல்லது உழவன் செயலியில் பதிவு செய்யவும். 2. அங்கீகரிக்கப்பட்ட இயந்திர நிறுவனத்தைத் தேர்ந்தெடுக்கவும். 3. சரிபார்ப்பிற்குப் பிறகு மானியம் வரவாகும்.",
            applyUrl = "https://agrimachinery.nic.in/",
            portalNameEn = "SMAM Agri Machinery Portal",
            portalNameTa = "வேளாண் இயந்திரமயமாக்கல் இணையதளம்"
        ),
        GovernmentScheme(
            id = "kisan_credit_card",
            titleEn = "Kisan Credit Card (KCC)",
            titleTa = "கிசான் கடன் அட்டை (KCC)",
            level = "Central",
            category = "Crop",
            shortBenefitEn = "Low-interest crop loan at 4% effective rate.",
            shortBenefitTa = "4% குறைந்த வட்டியில் பயிர் கடன் வசதி.",
            fullBenefitEn = "Short-term working capital credit for seeds, fertilizers, labour, and post-harvest expenses with 3% interest subvention on timely repayment.",
            fullBenefitTa = "விதை, உரம், கூலி மற்றும் அறுவடை செலவுகளுக்கான குறுகிய கால பயிர் கடன்; உரிய நேரத்தில் திருப்பிச் செலுத்தினால் 4% மட்டுமே வட்டி.",
            subsidyHighlightEn = "4% effective interest",
            subsidyHighlightTa = "4% குறைந்த வட்டி",
            daysLeft = 30,
            imageKey = "paddy_seeds",
            eligibleDistricts = listOf("Thanjavur", "Tiruvarur", "Nagapattinam", "Another district"),
            eligibleCrops = listOf("Paddy", "Banana", "Sugarcane", "Other crop"),
            maxAcres = 100.0,
            eligibleTenures = listOf("I own it", "I lease it", "Both owned and leased"),
            requiredDocs = listOf("Identity proof", "Land record", "Passport photo", "Bank passbook"),
            requiredDocsTa = listOf("அடையாளச் சான்று (ஆதார்)", "நில ஆவணம் / குத்தகை சான்று", "பாஸ்போர்ட் அளவு புகைப்படம்", "வங்கி கணக்குப் புத்தகம்"),
            howToApplyEn = "1. View KCC eligibility on myScheme portal or visit your nearest cooperative / rural bank. 2. Submit land & crop details. 3. Collect your KCC card.",
            howToApplyTa = "1. myScheme இணையதளத்தில் விவரங்களைப் பார்த்து அருகிலுள்ள கூட்டுறவு அல்லது கிராமிய வங்கியில் விண்ணப்பிக்கவும். 2. நில மற்றும் பயிர் விவரங்களைச் சமர்ப்பிக்கவும். 3. கிசான் கடன் அட்டையைப் பெறவும்.",
            applyUrl = "https://www.myscheme.gov.in/schemes/kcc",
            portalNameEn = "myScheme Government Portal",
            portalNameTa = "மைஸ்கீம் அரசு இணையதளம்"
        )
    )

    val shops: List<AgroShop> = listOf(
        AgroShop(
            id = "cauvery_agro",
            name = "Cauvery Agro",
            village = "Kandiyur",
            lat = 10.8670,
            lng = 79.1160,
            rating = 4.8,
            reviewCount = 62,
            verified = true,
            phone = "+91 98421 44210",
            updatedLabel = "Updated today",
            products = listOf(
                ShopProductPrice("p1", "ADT 43 paddy seed", "Seeds", "5 kg pack", 480, "Updated today"),
                ShopProductPrice("p2", "Tomato seed", "Seeds", "10 g pack", 90, "Updated today"),
                ShopProductPrice("p3", "Neem oil", "Pesticides", "500 ml", 180, "Updated today"),
                ShopProductPrice("p4", "Chlorpyrifos 20%", "Pesticides", "1 litre", 420, "Updated today")
            )
        ),
        AgroShop(
            id = "green_field_seeds",
            name = "Green Field Seeds",
            village = "Thiruvaiyaru Rd",
            lat = 10.8648,
            lng = 79.1030,
            rating = 4.8,
            reviewCount = 41,
            verified = true,
            phone = "+91 98422 31904",
            updatedLabel = "Updated today",
            products = listOf(
                ShopProductPrice("p5", "ADT 43 paddy seed", "Seeds", "5 kg pack", 510, "Updated today"),
                ShopProductPrice("p6", "Tomato seed", "Seeds", "10 g pack", 95, "Updated today"),
                ShopProductPrice("p7", "Neem oil", "Pesticides", "500 ml", 175, "Updated today"),
                ShopProductPrice("p8", "Chlorpyrifos 20%", "Pesticides", "1 litre", 445, "Updated 2 days ago")
            )
        ),
        AgroShop(
            id = "delta_farm_store",
            name = "Delta Farm Store",
            village = "Thanjavur Main",
            lat = 10.8400,
            lng = 79.1190,
            rating = 4.8,
            reviewCount = 29,
            verified = true,
            phone = "+91 98420 88512",
            updatedLabel = "Updated today",
            products = listOf(
                ShopProductPrice("p9", "ADT 43 paddy seed", "Seeds", "5 kg pack", 525, "Updated today"),
                ShopProductPrice("p10", "Tomato seed", "Seeds", "10 g pack", 88, "Updated 5 days ago", outdated = true),
                ShopProductPrice("p11", "Neem oil", "Pesticides", "500 ml", 195, "Updated today"),
                ShopProductPrice("p12", "Chlorpyrifos 20%", "Pesticides", "1 litre", 410, "Updated today")
            )
        )
    )

    val mentors: List<FarmerMentor> = listOf(
        FarmerMentor("mentor_ravi", "Ravi M", "Paddy", "Thanjavur", 25, 4.9, "avatar_ravi", "+91 98421 11220"),
        FarmerMentor("mentor_arul", "Arulselvan R", "Paddy, banana", "Kandiyur", 14, 4.8, "avatar_arulselvan", "+91 98421 55210"),
        FarmerMentor("mentor_kumar", "Kumar S", "Coconut", "Kumbakonam", 18, 4.7, "avatar_kumar", "+91 98421 77340")
    )

    val seedListings: List<MarketplaceListing> = listOf(
        MarketplaceListing(
            id = "seed_tomatoes",
            sellerId = "seed_seller_kumar",
            sellerName = "Kumar S",
            sellerRating = 4.8,
            sellerVerified = true,
            category = "PRODUCE",
            title = "Fresh tomatoes",
            priceDisplay = "₹28/kg",
            priceAmount = 28.0,
            quantity = "120 kg",
            quality = "Grade A",
            location = "Kandiyur",
            distanceKm = 1.2,
            description = "Picked this morning. Farm pickup available directly from Kandiyur field.",
            imageKey = "tomatoes",
            status = "ACTIVE",
            visibility = "PUBLIC",
            viewsCount = 24,
            enquiriesCount = 3
        ),
        MarketplaceListing(
            id = "seed_samba_paddy",
            sellerId = "seed_seller_arul",
            sellerName = "Arulselvan R",
            sellerRating = 4.9,
            sellerVerified = true,
            category = "PRODUCE",
            title = "Samba paddy",
            priceDisplay = "₹2,350/q",
            priceAmount = 2350.0,
            quantity = "15 quintals",
            quality = "Grade A",
            location = "Thanjavur",
            distanceKm = 3.5,
            description = "Sun-dried clean Samba paddy with 14% moisture. Ready for weighbridge.",
            imageKey = "paddy_field",
            status = "ACTIVE",
            visibility = "PUBLIC",
            viewsCount = 31,
            enquiriesCount = 4
        ),
        MarketplaceListing(
            id = "seed_adt43",
            sellerId = "seed_seller_ravi",
            sellerName = "Ravi M",
            sellerRating = 4.9,
            sellerVerified = true,
            category = "SEEDS",
            title = "Paddy seed · ADT 43",
            priceDisplay = "₹480 / 5 kg",
            priceAmount = 480.0,
            quantity = "18 packs",
            quality = "110 days · 2.1 t/acre",
            location = "Kandiyur",
            distanceKm = 1.2,
            description = "Certified ADT 43 short-duration variety with 92% germination rate.",
            imageKey = "paddy_seeds",
            status = "ACTIVE",
            visibility = "PUBLIC",
            viewsCount = 16,
            enquiriesCount = 2
        ),
        MarketplaceListing(
            id = "seed_dairy_cow",
            sellerId = "seed_seller_arul",
            sellerName = "Arulselvan R",
            sellerRating = 4.8,
            sellerVerified = true,
            category = "CATTLE",
            title = "Dairy cow",
            priceDisplay = "₹48,000",
            priceAmount = 48000.0,
            quantity = "HF cross · 4 years",
            quality = "12 litres/day",
            location = "Kandiyur",
            distanceKm = 1.2,
            description = "Healthy HF cross dairy cow yielding 12 litres per day. Vaccination updated 12 Jun with vet report.",
            imageKey = "dairy_cow",
            status = "ACTIVE",
            visibility = "PUBLIC",
            viewsCount = 42,
            enquiriesCount = 5
        ),
        MarketplaceListing(
            id = "seed_tractor_listing",
            sellerId = "seed_seller_ravi",
            sellerName = "Ravi M",
            sellerRating = 4.9,
            sellerVerified = true,
            category = "EQUIPMENT",
            title = "Tractor · 45 HP",
            priceDisplay = "₹850/hr",
            priceAmount = 850.0,
            quantity = "With driver",
            quality = "Rotavator ready",
            location = "Kandiyur",
            distanceKm = 1.5,
            description = "45 HP tractor available with rotavator and experienced driver for Samba ploughing.",
            imageKey = "tractor",
            status = "ACTIVE",
            visibility = "PUBLIC",
            viewsCount = 19,
            enquiriesCount = 2
        )
    )

    val seedQuestions: List<CommunityQuestion> = listOf(
        CommunityQuestion(
            id = "q_paddy_pale",
            authorId = "seed_seller_kumar",
            authorName = "Kumar S",
            cropGroup = "Paddy",
            question = "Why are my paddy leaves turning pale?",
            imageKey = "paddy_field",
            answersCount = 2,
            visibility = "PUBLIC"
        ),
        CommunityQuestion(
            id = "q_banana_drip",
            authorId = "seed_seller_arul",
            authorName = "Arulselvan R",
            cropGroup = "Banana",
            question = "Best spacing for Poovan banana with drip irrigation in Delta clay soil?",
            imageKey = "banana",
            answersCount = 1,
            visibility = "PUBLIC"
        )
    )

    val seedAnswers: Map<String, List<QuestionAnswer>> = mapOf(
        "q_paddy_pale" to listOf(
            QuestionAnswer(
                id = "a_1",
                questionId = "q_paddy_pale",
                authorId = "mentor_ravi",
                authorName = "Ravi M",
                authorSubtitle = "25 years growing paddy",
                mentorBadge = true,
                text = "Is it just one patch or the whole field? Pale lower leaves 30 days after transplanting usually indicate nitrogen deficiency—apply urea top-dressing after draining standing water.",
                helpfulCount = 12,
                visibility = "PUBLIC"
            ),
            QuestionAnswer(
                id = "a_2",
                questionId = "q_paddy_pale",
                authorId = "seed_seller_arul",
                authorName = "Arulselvan R",
                authorSubtitle = "Kandiyur",
                mentorBadge = false,
                text = "When did you first see the change? Check the underside of leaves for leaf folder too.",
                helpfulCount = 4,
                visibility = "PUBLIC"
            )
        ),
        "q_banana_drip" to listOf(
            QuestionAnswer(
                id = "a_3",
                questionId = "q_banana_drip",
                authorId = "mentor_ravi",
                authorName = "Ravi M",
                authorSubtitle = "25 years growing paddy",
                mentorBadge = true,
                text = "Keep 6 ft x 6 ft spacing with raised beds so monsoon rainwater drains cleanly.",
                helpfulCount = 7,
                visibility = "PUBLIC"
            )
        )
    )

    val seedReviews: List<SellerReview> = listOf(
        SellerReview(
            id = "rev_1",
            fromUserId = "seed_seller_kumar",
            fromUserName = "Kumar S",
            targetSellerId = "mentor_ravi",
            targetSellerName = "Ravi M",
            itemLabel = "Paddy seed · ADT 43",
            rating = 5,
            comment = "The paddy seed was packed well. Ravi had it ready when I arrived.",
            helpfulCount = 6,
            visibility = "PUBLIC"
        ),
        SellerReview(
            id = "rev_2",
            fromUserId = "seed_seller_arul",
            fromUserName = "Arulselvan R",
            targetSellerId = "mentor_ravi",
            targetSellerName = "Ravi M",
            itemLabel = "Paddy seed · ADT 43",
            rating = 4,
            comment = "Good quality seed. Call ahead to check when the shop opens.",
            helpfulCount = 3,
            visibility = "PUBLIC"
        )
    )

    val farmServices: List<FarmServiceItem> = listOf(
        FarmServiceItem("eq_1", "EQUIPMENT", "Tractor · 45 HP", "With driver", "₹850 / hour", 1.5, "Today", "Tractor", 4.9, "tractor", "+91 98421 22101"),
        FarmServiceItem("eq_2", "EQUIPMENT", "Harvester", "Operator included", "₹2,100 / hour", 4.0, "Tomorrow", "Harvester", 4.8, "paddy_field", "+91 98421 33402"),
        FarmServiceItem("eq_3", "EQUIPMENT", "Power sprayer", "Pickup only", "₹450 / day", 2.0, "Today", "Sprayer", 4.7, "farm_banner", "+91 98421 44503"),
        FarmServiceItem("lb_1", "LABOUR", "Ravi's harvest crew", "6 workers", "₹600 / person / day", 2.0, "Today", "Harvest", 4.9, "avatar_ravi", "+91 98421 55604"),
        FarmServiceItem("lb_2", "LABOUR", "Kumar's field team", "4 workers", "₹550 / person / day", 3.5, "Tomorrow", "Weeding", 4.7, "avatar_kumar", "+91 98421 66705"),
        FarmServiceItem("lb_3", "LABOUR", "Kandiyur planting group", "8 workers", "₹580 / person / day", 1.8, "Today", "Planting", 4.8, "avatar_arulselvan", "+91 98421 77806")
    )

    val weather5Day: List<WeatherDay> = listOf(
        WeatherDay("Today", 28, "RAIN"),
        WeatherDay("Tue", 27, "DRIZZLE"),
        WeatherDay("Wed", 29, "PARTLY_CLOUDY"),
        WeatherDay("Thu", 31, "SUNNY"),
        WeatherDay("Fri", 30, "PARTLY_CLOUDY")
    )

    val mandiCommodities: List<MandiCommodity> = listOf(
        MandiCommodity("Paddy", "Common", "₹2,350 / quintal", "↑ ₹50 today", listOf(2240f, 2280f, 2265f, 2315f, 2295f, 2320f, 2350f), "q"),
        MandiCommodity("Tomato", "Local Grade A", "₹28 / kg", "↑ ₹2 today", listOf(22f, 24f, 25f, 24f, 26f, 27f, 28f), "kg"),
        MandiCommodity("Banana", "Poovan", "₹32 / kg", "→ Stable", listOf(30f, 31f, 32f, 31f, 32f, 32f, 32f), "kg")
    )

    val defaultCropTasks: List<CropTask> = listOf(
        CropTask("t1", "", "Paddy", "Sowing", "Prepare nursery beds", "01 Aug", 1, completed = true, remindEnabled = false),
        CropTask("t2", "", "Paddy", "Transplanting", "Move seedlings to field", "25 Aug", 2, completed = true, remindEnabled = false),
        CropTask("t3", "", "Paddy", "Field check", "Inspect leaves and soil", "14 Sep · Today", 3, completed = false, remindEnabled = true),
        CropTask("t4", "", "Paddy", "Flowering", "Record crop progress", "19 Oct", 4, completed = false, remindEnabled = false),
        CropTask("t5", "", "Paddy", "Harvest", "Arrange labour", "14 Dec", 5, completed = false, remindEnabled = false)
    )

    val defaultExpenses: List<ExpenseEntry> = listOf(
        ExpenseEntry("e_inc_1", "", "INCOME", "Harvest sale", "Paddy", 62000.0, "05 Sep", "Advance Samba sale", "Samba paddy · Aug – Dec"),
        ExpenseEntry("e_exp_1", "", "EXPENSE", "Labour", "Paddy", 12000.0, "26 Aug", "Transplanting crew", "Samba paddy · Aug – Dec"),
        ExpenseEntry("e_exp_2", "", "EXPENSE", "Seeds", "Paddy", 8400.0, "02 Aug", "ADT 43 certified seeds", "Samba paddy · Aug – Dec"),
        ExpenseEntry("e_exp_3", "", "EXPENSE", "Irrigation", "Paddy", 7000.0, "18 Aug", "Pump & channel maintenance", "Samba paddy · Aug – Dec")
    )

    val defaultNotifications: List<NotificationRecord> = listOf(
        NotificationRecord("n1", "", "SCHEMES", "Seed support closes soon", "Complete your checklist in 3 days.", "8:15", false),
        NotificationRecord("n2", "", "WEATHER", "Rain this afternoon", "Kandiyur · Likely after 4 pm.", "7:40", false),
        NotificationRecord("n3", "", "MARKET", "Paddy price rose ₹50", "Thanjavur · ₹2,350 per quintal.", "7:20", false),
        NotificationRecord("n4", "", "CHAT", "Ravi sent a voice note", "Paddy growers · 0:12", "Tue", true),
        NotificationRecord("n5", "", "SCHEMES", "New scheme saved", "Micro-irrigation support", "Mon", true)
    )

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

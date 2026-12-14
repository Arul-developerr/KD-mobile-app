package com.example.data

object Bilingual {
    fun pick(lang: String, en: String, ta: String): String = if (lang == "ta") ta else en

    fun tabHome(lang: String) = pick(lang, "Home", "முகப்பு")
    fun tabSchemes(lang: String) = pick(lang, "Schemes", "திட்டங்கள்")
    fun tabMarket(lang: String) = pick(lang, "Market", "சந்தை")
    fun tabCommunity(lang: String) = pick(lang, "Community", "சமூகம்")
    fun tabFarm(lang: String) = pick(lang, "Farm", "பண்ணை")

    fun greeting(lang: String, firstName: String?): String {
        val clean = firstName?.trim().orEmpty()
        return if (clean.isBlank()) "வணக்கம்!" else "வணக்கம், $clean!"
    }

    fun listen(lang: String) = pick(lang, "Listen", "கேள்")
    fun speak(lang: String) = pick(lang, "Speak", "பேசு")
    fun save(lang: String) = pick(lang, "Save", "சேமி")
    fun saved(lang: String) = pick(lang, "Saved", "சேமித்தது")
    fun continueText(lang: String) = pick(lang, "Continue", "தொடரவும்")
    fun getStarted(lang: String) = pick(lang, "Get started", "தொடங்குக")
    fun skip(lang: String) = pick(lang, "Skip", "தவிர்")
    fun call(lang: String) = pick(lang, "Call", "அழை")
    fun chat(lang: String) = pick(lang, "Chat", "அரட்டை")
    fun verified(lang: String) = pick(lang, "Verified", "சரிபார்க்கப்பட்டது")
    fun mentor(lang: String) = pick(lang, "Mentor", "வழிகாட்டி")
    fun offlineBanner(lang: String) = pick(lang, "Offline · Showing saved data", "இணையம் இல்லை · சேமித்த தரவு")
    fun retry(lang: String) = pick(lang, "Retry", "மீண்டும்")
}

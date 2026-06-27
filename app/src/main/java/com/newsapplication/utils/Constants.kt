package com.newsapplication.utils

object Constants {

    const val API_KEY = "b23c5578511a4c0e9dcbb893f2af03a0" // 👈 Put your newsapi.org key here
    const val BASE_URL = "https://newsapi.org/v2/"
    const val DEFAULT_COUNTRY = "us"
    const val DEFAULT_LANGUAGE = "en"
    const val PAGE_SIZE = 20

    const val PREF_NAME = "news_prefs"
    const val PREF_COUNTRY = "pref_country"
    const val PREF_LANGUAGE = "pref_language"
    const val PREF_DARK_MODE = "pref_dark_mode"

    const val EXTRA_ARTICLE = "extra_article"
    const val EXTRA_URL = "extra_url"

    val CATEGORIES = listOf(
        "general",
        "technology",
        "sports",
        "business",
        "entertainment",
        "health",
        "science"
    )

    val TRENDING_TAGS = listOf(
        "AI", "Bitcoin", "Climate",
        "NASA", "Football", "Election",
        "Stock Market", "Apple", "Tesla"
    )

    val COUNTRIES = mapOf(
        "us" to "United States",
        "in" to "India",
        "gb" to "United Kingdom",
        "au" to "Australia",
        "ca" to "Canada",
        "de" to "Germany",
        "fr" to "France",
        "jp" to "Japan",
        "cn" to "China",
        "br" to "Brazil"
    )

    val LANGUAGES = mapOf(
        "en" to "English",
        "hi" to "Hindi",
        "de" to "German",
        "fr" to "French",
        "es" to "Spanish",
        "it" to "Italian",
        "pt" to "Portuguese",
        "ar" to "Arabic"
    )
}
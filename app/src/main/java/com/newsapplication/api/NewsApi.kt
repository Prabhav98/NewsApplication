package com.newsapplication.api

import com.newsapplication.model.NewsResponse
import com.newsapplication.utils.Constants
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {

    // ✅ Original — for breaking news only
    @GET("top-headlines")
    suspend fun getTopHeadlines(
        @Query("category") category: String,
        @Query("country") country: String = Constants.DEFAULT_COUNTRY,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = Constants.PAGE_SIZE,
        @Query("apiKey") apiKey: String = Constants.API_KEY
    ): Response<NewsResponse>

    // ✅ NEW — for category news (more reliable)
    @GET("everything")
    suspend fun getCategoryNews(
        @Query("q") category: String,
        @Query("language") language: String = Constants.DEFAULT_LANGUAGE,
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = Constants.PAGE_SIZE,
        @Query("apiKey") apiKey: String = Constants.API_KEY
    ): Response<NewsResponse>

    @GET("everything")
    suspend fun searchNews(
        @Query("q") query: String,
        @Query("language") language: String = Constants.DEFAULT_LANGUAGE,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = Constants.PAGE_SIZE,
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("apiKey") apiKey: String = Constants.API_KEY
    ): Response<NewsResponse>

    @GET("top-headlines")
    suspend fun getBreakingNews(
        @Query("country") country: String = Constants.DEFAULT_COUNTRY,
        @Query("pageSize") pageSize: Int = 5,
        @Query("apiKey") apiKey: String = Constants.API_KEY
    ): Response<NewsResponse>

    @GET("everything")
    suspend fun getNewsByTag(
        @Query("q") tag: String,
        @Query("language") language: String = Constants.DEFAULT_LANGUAGE,
        @Query("pageSize") pageSize: Int = Constants.PAGE_SIZE,
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("apiKey") apiKey: String = Constants.API_KEY
    ): Response<NewsResponse>
}
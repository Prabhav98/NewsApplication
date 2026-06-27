package com.newsapplication.repository

import com.newsapplication.api.ApiClient
import com.newsapplication.model.NewsResponse
import com.newsapplication.utils.Resource
import retrofit2.Response

class NewsRepository {

    private val api = ApiClient.newsApi

    // ✅ Updated — use everything endpoint for reliability
    suspend fun getTopHeadlines(
        category: String,
        country: String,
        language: String
    ): Resource<NewsResponse> {
        return handleResponse {
            api.getCategoryNews(category = category, language = language)
        }
    }

    suspend fun searchNews(
        query: String,
        language: String
    ): Resource<NewsResponse> {
        return handleResponse {
            api.searchNews(query = query, language = language)
        }
    }

    suspend fun getBreakingNews(country: String): Resource<NewsResponse> {
        return handleResponse {
            api.getBreakingNews(country = country)
        }
    }

    suspend fun getNewsByTag(tag: String, language: String): Resource<NewsResponse> {
        return handleResponse {
            api.getNewsByTag(tag = tag, language = language)
        }
    }

    private suspend fun <T> handleResponse(
        call: suspend () -> Response<T>
    ): Resource<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                response.body()?.let {
                    Resource.Success(it)
                } ?: Resource.Error("Empty response body")
            } else {
                Resource.Error("Error: ${response.code()} - ${response.message()}")
            }
        } catch (e: Exception) {
            Resource.Error("Network Error: ${e.localizedMessage}")
        }
    }
}
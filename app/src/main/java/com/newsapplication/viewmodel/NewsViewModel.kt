package com.newsapplication.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsapplication.model.NewsResponse
import com.newsapplication.repository.NewsRepository
import com.newsapplication.utils.Resource
import kotlinx.coroutines.launch

class NewsViewModel(
    private val repository: NewsRepository,
    private var country: String,
    private var language: String
) : ViewModel() {

    private val _headlines = MutableLiveData<Resource<NewsResponse>>()
    val headlines: LiveData<Resource<NewsResponse>> = _headlines

    private val _searchResults = MutableLiveData<Resource<NewsResponse>>()
    val searchResults: LiveData<Resource<NewsResponse>> = _searchResults

    private val _breakingNews = MutableLiveData<Resource<NewsResponse>>()
    val breakingNews: LiveData<Resource<NewsResponse>> = _breakingNews

    private val _tagNews = MutableLiveData<Resource<NewsResponse>>()
    val tagNews: LiveData<Resource<NewsResponse>> = _tagNews

    fun getTopHeadlines(category: String) {
        _headlines.postValue(Resource.Loading())
        viewModelScope.launch {
            // ✅ Now passes language too
            val result = repository.getTopHeadlines(category, country, language)
            _headlines.postValue(result)
        }
    }

    fun searchNews(query: String) {
        _searchResults.postValue(Resource.Loading())
        viewModelScope.launch {
            val result = repository.searchNews(query, language)
            _searchResults.postValue(result)
        }
    }

    fun getBreakingNews() {
        _breakingNews.postValue(Resource.Loading())
        viewModelScope.launch {
            val result = repository.getBreakingNews(country)
            _breakingNews.postValue(result)
        }
    }

    fun getNewsByTag(tag: String) {
        _tagNews.postValue(Resource.Loading())
        viewModelScope.launch {
            val result = repository.getNewsByTag(tag, language)
            _tagNews.postValue(result)
        }
    }

    fun updateCountry(newCountry: String) {
        country = newCountry
    }

    fun updateLanguage(newLanguage: String) {
        language = newLanguage
    }
}
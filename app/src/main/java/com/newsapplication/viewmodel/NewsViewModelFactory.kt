package com.newsapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.newsapplication.repository.NewsRepository


class NewsViewModelFactory(
    private val repository: NewsRepository,
    private val country: String,
    private val language: String
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NewsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NewsViewModel(repository, country, language) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
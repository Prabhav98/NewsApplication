package com.newsapplication.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.newsapplication.adapters.NewsAdapter
import com.newsapplication.databinding.FragmentSearchBinding
import com.newsapplication.model.Article
import com.newsapplication.repository.NewsRepository
import com.newsapplication.ui.ArticleDetailActivity
import com.newsapplication.ui.NewsApplication
import com.newsapplication.utils.Constants
import com.newsapplication.utils.NetworkUtils
import com.newsapplication.utils.Resource
import com.newsapplication.viewmodel.NewsViewModel
import com.newsapplication.viewmodel.NewsViewModelFactory

class SearchFragment : Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: NewsViewModel
    private lateinit var searchAdapter: NewsAdapter
    private var initialQuery: String? = null

    companion object {
        private const val ARG_QUERY = "query"
        fun newInstance(query: String = ""): SearchFragment {
            return SearchFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_QUERY, query)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initialQuery = arguments?.getString(ARG_QUERY)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewModel()
        setupRecyclerView()
        setupSearchView()
        observeResults()

        if (!initialQuery.isNullOrEmpty()) {
            binding.searchView.post {
                _binding?.searchView?.setQuery(initialQuery, false)
                _binding?.searchView?.clearFocus()
                performSearch(initialQuery!!)
            }
        }

    }

    private fun setupViewModel() {
        val prefs = (requireActivity().application as NewsApplication).prefsManager
        val factory = NewsViewModelFactory(
            NewsRepository(),
            prefs.country,
            prefs.language
        )
        viewModel = ViewModelProvider(this, factory)[NewsViewModel::class.java]
    }

    private fun setupRecyclerView() {
        searchAdapter = NewsAdapter(
            onArticleClick = { article -> openArticle(article) },
            onShareClick = { article -> shareArticle(article) }
        )
        binding.rvSearchResults.adapter = searchAdapter
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrEmpty()) {
                    performSearch(query)
                    binding.searchView.clearFocus()
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    showInitialState()
                }
                return true
            }
        })

        binding.searchView.setOnCloseListener {
            showInitialState()
            false
        }
    }

    private fun performSearch(query: String) {
        if (!NetworkUtils.isInternetAvailable(requireContext())) {
            showError()
            return
        }
        viewModel.searchNews(query)
    }

    private fun observeResults() {
        viewModel.searchResults.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> showShimmer()
                is Resource.Success -> {
                    val articles = result.data?.articles?.filter {
                        it.title != null && it.title != "[Removed]"
                    }
                    if (articles.isNullOrEmpty()) {
                        showEmpty()
                    } else {
                        showResults(articles)
                    }
                }
                is Resource.Error -> showError()
            }
        }
    }

    private fun showInitialState() {
        hideAll()
        binding.layoutInitial.visibility = View.VISIBLE
        binding.lottieInitial.playAnimation()
    }

    private fun showShimmer() {
        hideAll()
        binding.shimmerLayout.visibility = View.VISIBLE
        binding.shimmerLayout.startShimmer()
    }

    private fun showResults(articles: List<Article>) {
        hideAll()
        binding.rvSearchResults.visibility = View.VISIBLE
        searchAdapter.submitList(articles)
    }

    private fun showEmpty() {
        hideAll()
        binding.layoutEmpty.visibility = View.VISIBLE
        binding.lottieEmpty.playAnimation()
    }

    private fun showError() {
        hideAll()
        binding.layoutError.visibility = View.VISIBLE
        binding.lottieSearchError.playAnimation()
    }

    private fun hideAll() {
        binding.layoutInitial.visibility = View.GONE
        binding.layoutEmpty.visibility = View.GONE
        binding.layoutError.visibility = View.GONE
        binding.shimmerLayout.visibility = View.GONE
        binding.rvSearchResults.visibility = View.GONE

        binding.lottieInitial.pauseAnimation()
        binding.lottieEmpty.pauseAnimation()
        binding.lottieSearchError.pauseAnimation()
        binding.shimmerLayout.stopShimmer()
    }

    private fun openArticle(article: Article) {
        val intent = Intent(requireContext(), ArticleDetailActivity::class.java).apply {
            putExtra(Constants.EXTRA_ARTICLE, article)
        }
        startActivity(intent)
    }

    private fun shareArticle(article: Article) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, article.title)
            putExtra(Intent.EXTRA_TEXT, "${article.title}\n\n${article.url}")
        }
        startActivity(Intent.createChooser(shareIntent, "Share via"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
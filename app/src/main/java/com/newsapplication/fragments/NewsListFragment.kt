package com.newsapplication.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.newsapplication.ui.NewsApplication
import com.newsapplication.ui.ArticleDetailActivity
import com.newsapplication.R
import com.newsapplication.adapters.NewsAdapter
import com.newsapplication.databinding.FragmentNewsListBinding
import com.newsapplication.model.Article
import com.newsapplication.repository.NewsRepository
import com.newsapplication.utils.Constants
import com.newsapplication.utils.NetworkUtils
import com.newsapplication.utils.Resource
import com.newsapplication.viewmodel.NewsViewModel
import com.newsapplication.viewmodel.NewsViewModelFactory

class NewsListFragment : Fragment() {
    private var _binding: FragmentNewsListBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: NewsViewModel
    private lateinit var newsAdapter: NewsAdapter
    private var category: String = "general"

    companion object {
        private const val ARG_CATEGORY = "category"

        fun newInstance(category: String): NewsListFragment {
            return NewsListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CATEGORY, category)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        category = arguments?.getString(ARG_CATEGORY) ?: "general"
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNewsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewModel()
        setupRecyclerView()
        setupSwipeRefresh()
        loadNews()

    }

    private fun setupViewModel() {
        val prefs = (requireActivity().application as NewsApplication).prefsManager
        val factory = NewsViewModelFactory(NewsRepository(), prefs.country, prefs.language)
        viewModel = ViewModelProvider(this, factory)[NewsViewModel::class.java]
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter(
            onArticleClick = { article -> openArticle(article) },
            onShareClick = { article -> shareArticle(article) }
        )

        binding.rvNews.apply {
            adapter = newsAdapter
            layoutManager = LinearLayoutManager(requireContext())

            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val firstVisible = layoutManager.findFirstVisibleItemPosition()

                    val parentFragment = parentFragment
                    if (parentFragment is NewsFragment) {
                        if (firstVisible > 3) {
                            parentFragment.showFab()
                        } else {
                            parentFragment.hideFab()
                        }
                    }
                }
            })
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(
            R.color.primary,
            R.color.accent
        )
        binding.swipeRefresh.setOnRefreshListener {
            loadNews()
        }
    }

    private fun loadNews() {
        if (!NetworkUtils.isInternetAvailable(requireContext())) {
            showError(
                getString(R.string.no_internet_title),
                getString(R.string.no_internet_message),
                isNetworkError = true
            )
            binding.swipeRefresh.isRefreshing = false
            return
        }

        showShimmer()

        viewModel.getTopHeadlines(category)
        viewModel.headlines.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            when (result) {
                is Resource.Loading -> showShimmer()
                is Resource.Success -> {
                    val articles = result.data?.articles?.filter {
                        it.title != null && it.title != "[Removed]"
                    }
                    if (articles.isNullOrEmpty()) {
                        showEmpty()
                    } else {
                        showArticles(articles)
                    }
                }
                is Resource.Error -> {
                    showError(
                        getString(R.string.error_loading),
                        result.message ?: "",
                        isNetworkError = false
                    )
                }
            }
        }
    }

    private fun showShimmer() {
        binding.shimmerLayout.visibility = View.VISIBLE
        binding.shimmerLayout.startShimmer()
        binding.rvNews.visibility = View.GONE
        binding.layoutError.visibility = View.GONE
        binding.layoutEmpty.visibility = View.GONE
    }

    private fun showArticles(articles: List<Article>) {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.visibility = View.GONE
        binding.rvNews.visibility = View.VISIBLE
        binding.layoutError.visibility = View.GONE
        binding.layoutEmpty.visibility = View.GONE
        newsAdapter.submitList(articles)
    }

    private fun showEmpty() {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.visibility = View.GONE
        binding.rvNews.visibility = View.GONE
        binding.layoutError.visibility = View.GONE
        binding.layoutEmpty.visibility = View.VISIBLE
    }

    private fun showError(title: String, message: String, isNetworkError: Boolean) {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.visibility = View.GONE
        binding.rvNews.visibility = View.GONE
        binding.layoutEmpty.visibility = View.GONE
        binding.layoutError.visibility = View.VISIBLE
        binding.tvErrorTitle.text = title
        binding.tvErrorMessage.text = message

        if (isNetworkError) {
            binding.lottieError.setAnimation(R.raw.no_internet)
        } else {
            binding.lottieError.setAnimation(R.raw.error)
        }
        binding.lottieError.playAnimation()

        binding.btnRetry.setOnClickListener { loadNews() }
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

    fun scrollToTop() {
        binding.rvNews.smoothScrollToPosition(0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
package com.newsapplication.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.newsapplication.ui.NewsApplication
import com.newsapplication.R
import com.newsapplication.adapters.TrendingAdapter
import com.newsapplication.adapters.ViewPagerAdapter
import com.newsapplication.databinding.FragmentNewsBinding
import com.newsapplication.repository.NewsRepository
import com.newsapplication.utils.Constants
import com.newsapplication.utils.NetworkUtils
import com.newsapplication.utils.Resource
import com.newsapplication.viewmodel.NewsViewModel
import com.newsapplication.viewmodel.NewsViewModelFactory
import com.google.android.material.tabs.TabLayoutMediator

class NewsFragment : Fragment() {
    private var _binding: FragmentNewsBinding? = null
    internal val binding get() = _binding!!

    private lateinit var viewModel: NewsViewModel
    private lateinit var trendingAdapter: TrendingAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewModel()
        setupViewPager()
        setupTrendingTags()
        setupBreakingNews()
        setupFab()
    }

    private fun setupViewModel() {
        val prefs = (requireActivity().application as NewsApplication).prefsManager
        val factory = NewsViewModelFactory(
            NewsRepository(),
            prefs.country,
            prefs.language
        )
        viewModel = ViewModelProvider(requireActivity(), factory)[NewsViewModel::class.java]
    }

    private fun setupViewPager() {
        val categories = Constants.CATEGORIES
        val viewPagerAdapter = ViewPagerAdapter(
            childFragmentManager,
            lifecycle,
            categories
        )

        binding.viewPager.adapter = viewPagerAdapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = categories[position].replaceFirstChar { it.uppercase() }
        }.attach()
    }

    private fun setupTrendingTags() {
        trendingAdapter = TrendingAdapter(Constants.TRENDING_TAGS) { tag ->
            // ✅ Simple: just load SearchFragment with query
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, SearchFragment.newInstance(tag))
                .addToBackStack(null)
                .commit()

            // ✅ Just visually highlight Search icon (no listener trigger)
            requireActivity()
                .findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(
                    R.id.bottomNavigation
                )?.menu?.findItem(R.id.nav_search)?.isChecked = true
        }

        binding.rvTrendingTags.apply {
            adapter = trendingAdapter
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
        }
    }

    private fun setupBreakingNews() {
        if (!NetworkUtils.isInternetAvailable(requireContext())) return

        viewModel.getBreakingNews()
        viewModel.breakingNews.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Success -> {
                    val headlines = result.data?.articles
                    if (!headlines.isNullOrEmpty()) {
                        val ticker = headlines
                            .mapNotNull { it.title }
                            .joinToString("  •  ")
                        binding.layoutBreakingNews.visibility = View.VISIBLE
                        binding.tvBreakingNews.text = ticker
                        binding.tvBreakingNews.isSelected = true
                    }
                }
                else -> {}
            }
        }
    }

    private fun setupFab() {
        binding.fabScrollTop.visibility = View.GONE

        binding.fabScrollTop.setOnClickListener {
            val currentFragment = childFragmentManager
                .findFragmentByTag("f${binding.viewPager.currentItem}")
            if (currentFragment is NewsListFragment) {
                currentFragment.scrollToTop()
            }
            hideFab()
        }
    }

    fun showFab() {
        _binding?.fabScrollTop?.visibility = View.VISIBLE
    }

    fun hideFab() {
        _binding?.fabScrollTop?.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}
package com.newsapplication.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.newsapplication.R
import com.newsapplication.databinding.ActivityMainBinding
import com.newsapplication.fragments.NewsFragment
import com.newsapplication.fragments.SearchFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val settingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            refreshCurrentFragment()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(true)
            title = getString(R.string.app_name)
        }

        if (savedInstanceState == null) {
            loadFragment(NewsFragment())
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(NewsFragment())
                    supportActionBar?.title = getString(R.string.app_name)
                    true
                }
                R.id.nav_search -> {
                    loadFragment(SearchFragment())
                    supportActionBar?.title = getString(R.string.search)
                    true
                }
                R.id.nav_settings -> {
                    settingsLauncher.launch(Intent(this, SettingsActivity::class.java))
                    false
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun refreshCurrentFragment() {
        // ✅ Always go back to Home after settings change
        loadFragment(NewsFragment())
        supportActionBar?.title = getString(R.string.app_name)
        binding.bottomNavigation.selectedItemId = R.id.nav_home
    }

}
package com.newsapplication.ui

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.newsapplication.R
import com.newsapplication.databinding.ActivitySettingsBinding
import com.newsapplication.utils.Constants
import com.newsapplication.utils.SharedPrefsManager

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefsManager: SharedPrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefsManager = (application as NewsApplication).prefsManager

        setupToolbar()
        loadCurrentSettings()
        setupListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun loadCurrentSettings() {
        binding.switchDarkMode.isChecked = prefsManager.isDarkMode

        val countryCode = prefsManager.country
        binding.tvSelectedCountry.text = Constants.COUNTRIES[countryCode] ?: "United States"

        val langCode = prefsManager.language
        binding.tvSelectedLanguage.text = Constants.LANGUAGES[langCode] ?: "English"
    }

    private fun setupListeners() {
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefsManager.isDarkMode = isChecked
            (application as NewsApplication).applyTheme()

            recreate()
        }

        binding.layoutCountry.setOnClickListener {
            showCountryDialog()
        }

        binding.layoutLanguage.setOnClickListener {
            showLanguageDialog()
        }
    }

    private fun showCountryDialog() {
        val countries = Constants.COUNTRIES.values.toTypedArray()
        val countryCodes = Constants.COUNTRIES.keys.toTypedArray()
        val currentIndex = countryCodes.indexOf(prefsManager.country)

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.select_country))
            .setSingleChoiceItems(countries, currentIndex) { dialog, which ->
                val selectedCode = countryCodes[which]
                prefsManager.country = selectedCode
                binding.tvSelectedCountry.text = countries[which]

                setResult(RESULT_OK)

                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showLanguageDialog() {
        val languages = Constants.LANGUAGES.values.toTypedArray()
        val languageCodes = Constants.LANGUAGES.keys.toTypedArray()
        val currentIndex = languageCodes.indexOf(prefsManager.language)

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.select_language))
            .setSingleChoiceItems(languages, currentIndex) { dialog, which ->
                val selectedCode = languageCodes[which]
                prefsManager.language = selectedCode
                binding.tvSelectedLanguage.text = languages[which]

                setResult(RESULT_OK)

                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

}
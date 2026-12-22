package com.peerless.hisabeunnoti

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applySettings(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val switchNight = findViewById<SwitchMaterial>(R.id.switchNightMode)
        val rgLang = findViewById<RadioGroup>(R.id.rgLanguage)
        val tvVersion = findViewById<TextView>(R.id.tvAppVersion)

        tvVersion.text = "${getString(R.string.app_version)}: ${BuildConfig.VERSION_NAME}"
        switchNight.isChecked = LocaleHelper.isNightMode(this)
        switchNight.setOnCheckedChangeListener { _, isChecked ->
            LocaleHelper.setNightMode(this, isChecked)
        }

        when (LocaleHelper.getLanguage(this)) {
            "en" -> rgLang.check(R.id.rbEnglish)
            "ar" -> rgLang.check(R.id.rbArabic)
            else -> rgLang.check(R.id.rbBangla)
        }

        rgLang.setOnCheckedChangeListener { _, checkedId ->
            val lang = when (checkedId) {
                R.id.rbEnglish -> "en"
                R.id.rbArabic -> "ar"
                else -> "bn"
            }
            LocaleHelper.setLanguage(this, lang)
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}

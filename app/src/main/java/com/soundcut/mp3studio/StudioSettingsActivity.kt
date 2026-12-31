package com.soundcut.mp3studio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.snackbar.Snackbar
import com.soundcut.mp3studio.databinding.FragmentStudioSettingsBinding

class StudioSettingsActivity : AppCompatActivity() {

    private lateinit var binding: FragmentStudioSettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentStudioSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.switchThemeMode.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.switchExportAlerts.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.btnShareApp.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "SoundCut MP3 Studio — Smooth, fast aur offline Kotlin Android app jo Media3 engine ke saath high-precision MP3 cutting, lossless merging, crossfade editing aur ringtone export provide karta hai.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share SoundCut MP3 Studio"))
        }
    }}

package com.soundcut.mp3studio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.soundcut.mp3studio.databinding.FragmentSavedExportsBinding
import com.soundcut.mp3studio.storage.LocalHistoryStore
import com.soundcut.mp3studio.storage.SafStorageManager
import com.soundcut.mp3studio.ui.RecordAdapter
import com.soundcut.mp3studio.ui.UiRecord

class SavedExportsActivity : AppCompatActivity() {

    private lateinit var binding: FragmentSavedExportsBinding
    private var adapter: RecordAdapter? = null

    private val openSingleAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            SafStorageManager.persistReadPermission(this, uri)
            MainActivity.lastSelectedFileUri = uri
            MainActivity.lastOriginalAudioUri = uri
            val info = SafStorageManager.readFileInfo(this, uri)
            val meta = "${info.mimeType} · ${SafStorageManager.formatFileSize(info.sizeBytes)}"
            if (MainActivity.selectedAudioQueue.none { it.uri == uri }) {
                MainActivity.selectedAudioQueue.add(SelectedQueueItem(uri, info.displayName, meta))
            }
            adapter?.addItem(info.displayName, meta, uri.toString())
            Snackbar.make(binding.root, "Loaded audio: ${info.displayName}", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentSavedExportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                if (item.uriString.isNotEmpty()) {
                    val uri = Uri.parse(item.uriString)
                    MainActivity.lastSelectedFileUri = uri
                    Snackbar.make(binding.root, "Selected export: ${item.title}", Snackbar.LENGTH_SHORT).show()
                } else {
                    Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
                }
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.listSavedExports.layoutManager = LinearLayoutManager(this)
        binding.listSavedExports.adapter = adapter

        refreshExportHistory()

        binding.inputSearchExports.doOnTextChanged { text, _, _, _ ->
            adapter?.filter(text?.toString().orEmpty())
        }

        binding.tabsExportCategories.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                val label = tab?.text?.toString().orEmpty()
                adapter?.filter(if (label.equals("All", true)) "" else label)
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })

        binding.btnPlaySelectedExport.setOnClickListener { openSingleAudioLauncher.launch(arrayOf("audio/*")) }

        binding.btnShareSelectedExport.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "SoundCut MP3 Studio — Smooth, fast aur offline Kotlin Android app jo Media3 engine ke saath high-precision MP3 cutting, lossless merging, crossfade editing aur ringtone export provide karta hai.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share SoundCut MP3 Studio"))
        }
    }
    private fun refreshExportHistory() {
        val rows = LocalHistoryStore.getAll(this)
            .filter { !it.operation.startsWith("Effect") }
            .map { h -> UiRecord(h.id, h.title, h.operation, h.uriString) }
        adapter?.submitList(rows)
    }
    override fun onResume() {
        super.onResume()
        refreshExportHistory()
    }
}

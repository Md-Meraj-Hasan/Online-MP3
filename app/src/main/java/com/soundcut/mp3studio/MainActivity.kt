package com.soundcut.mp3studio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.soundcut.mp3studio.databinding.FragmentHomeDashboardBinding
import com.soundcut.mp3studio.permissions.PermissionHelper
import com.soundcut.mp3studio.storage.LocalHistoryStore
import com.soundcut.mp3studio.storage.SafStorageManager
import com.soundcut.mp3studio.storage.TempAttachmentManager
import com.soundcut.mp3studio.ui.RecordAdapter
import com.soundcut.mp3studio.ui.UiRecord

data class SelectedQueueItem(val uri: Uri, val name: String, val meta: String)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: FragmentHomeDashboardBinding
    private var adapter: RecordAdapter? = null
    private var activeTempSessionId: String? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val denied = results.values.any { !it }
        if (denied) {
            Snackbar.make(binding.root, "Permission denied. You can still pick audio via SAF.", Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentHomeDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        TempAttachmentManager.sweepExpiredSessions(this)
        activeTempSessionId = TempAttachmentManager.createSessionId("app")

        adapter = RecordAdapter(
            onClick = { item ->
                if (item.uriString.isNotEmpty()) {
                    val uri = Uri.parse(item.uriString)
                    lastSelectedFileUri = uri
                    Snackbar.make(binding.root, "Selected export: ${item.title}", Snackbar.LENGTH_SHORT).show()
                } else {
                    Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
                }
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.listRecentAudio.layoutManager = LinearLayoutManager(this)
        binding.listRecentAudio.adapter = adapter

        refreshExportHistory()

        binding.inputSearchAudio.doOnTextChanged { text, _, _, _ ->
            adapter?.filter(text?.toString().orEmpty())
        }

        binding.cardQuickCutter.setOnClickListener {
            startActivity(Intent(this, AudioTrimmerActivity::class.java))
        }

        binding.cardQuickMerger.setOnClickListener {
            startActivity(Intent(this, AudioMergerActivity::class.java))
        }

        binding.fabNewAudioEdit.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("New Edit")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val title = input.text?.toString()?.trim().orEmpty()
                    if (title.isNotEmpty()) {
                        adapter?.addItem(title, "Added locally")
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        val missing = PermissionHelper.missingPermissions(this, arrayOf(*PermissionHelper.audioReadPermissions(), *PermissionHelper.notificationPermissionOrEmpty()))
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing)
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

    override fun onDestroy() {
        activeTempSessionId?.let { TempAttachmentManager.markSessionForCleanup(this, it) }
        super.onDestroy()
    }

    companion object {
        var lastSelectedFileUri: Uri? = null
        var lastOriginalAudioUri: Uri? = null
        var lastExportedAudioUri: Uri? = null
        var lastSelectedFolderUri: Uri? = null
        val selectedAudioQueue = mutableListOf<SelectedQueueItem>()
    }
}

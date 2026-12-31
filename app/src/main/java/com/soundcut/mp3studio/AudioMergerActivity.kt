package com.soundcut.mp3studio

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.soundcut.mp3studio.databinding.FragmentAudioMergerBinding
import com.soundcut.mp3studio.media.Mp3FrameProcessor
import com.soundcut.mp3studio.storage.LocalHistoryStore
import com.soundcut.mp3studio.storage.SafStorageManager
import com.soundcut.mp3studio.ui.RecordAdapter
import com.soundcut.mp3studio.ui.UiRecord
import java.util.concurrent.Executors

class AudioMergerActivity : AppCompatActivity() {

    private lateinit var binding: FragmentAudioMergerBinding
    private var adapter: RecordAdapter? = null
    private val workerExecutor = Executors.newSingleThreadExecutor()

    private val openMultipleAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            SafStorageManager.persistReadPermission(this, uri)
            MainActivity.lastSelectedFileUri = uri
            val info = SafStorageManager.readFileInfo(this, uri)
            val meta = SafStorageManager.formatFileSize(info.sizeBytes)
            if (MainActivity.selectedAudioQueue.none { it.uri == uri }) {
                MainActivity.selectedAudioQueue.add(SelectedQueueItem(uri, info.displayName, meta))
            }
        }
        refreshJoinQueue()
        if (uris.isNotEmpty()) {
            Snackbar.make(binding.root, "Added ${uris.size} audio file(s) to queue.", Snackbar.LENGTH_SHORT).show()
        }
    }

    private val createJoinMp3Launcher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("audio/mpeg")
    ) { targetUri ->
        if (targetUri == null) return@registerForActivityResult
        val sources = MainActivity.selectedAudioQueue.map { it.uri }
        if (sources.size < 2) {
            Snackbar.make(binding.root, "Add at least 2 MP3 files to join.", Snackbar.LENGTH_SHORT).show()
            return@registerForActivityResult
        }
        Snackbar.make(binding.root, "Joining ${sources.size} MP3 files in background...", Snackbar.LENGTH_SHORT).show()
        workerExecutor.execute {
            val result = Mp3FrameProcessor.joinMp3Uris(this, sources, targetUri)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                result.onSuccess { merged ->
                    val outInfo = SafStorageManager.readFileInfo(this, targetUri)
                    if (outInfo.sizeBytes <= 0L) {
                        Snackbar.make(binding.root, "Join verification failed: exported file is empty.", Snackbar.LENGTH_LONG).show()
                        return@onSuccess
                    }
                    MainActivity.lastSelectedFileUri = targetUri
                    MainActivity.lastExportedAudioUri = targetUri
                    LocalHistoryStore.record(
                        this,
                        outInfo.displayName,
                        "Joined ${merged.filesMerged} files · ${SafStorageManager.formatFileSize(merged.bytesWritten)}",
                        targetUri.toString(),
                        merged.bytesWritten
                    )
                    adapter?.addItem(outInfo.displayName, "Joined · ${SafStorageManager.formatFileSize(merged.bytesWritten)}", targetUri.toString())
                    Snackbar.make(
                        binding.root,
                        "Verified join: ${merged.filesMerged} files (${SafStorageManager.formatFileSize(merged.bytesWritten)})",
                        Snackbar.LENGTH_LONG
                    ).show()
                }.onFailure { err ->
                    Snackbar.make(binding.root, "Join failed: ${err.message}", Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentAudioMergerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                if (item.uriString.isNotEmpty()) {
                    MainActivity.selectedAudioQueue.removeAll { it.uri.toString() == item.uriString }
                    adapter?.removeItem(item)
                    Snackbar.make(binding.root, "Removed: ${item.title}", Snackbar.LENGTH_SHORT).show()
                }
            }
        )
        binding.listMergeQueue.layoutManager = LinearLayoutManager(this)
        binding.listMergeQueue.adapter = adapter

        refreshJoinQueue()

        binding.cardMergeGuide.setOnClickListener { openMultipleAudioLauncher.launch(arrayOf("audio/*")) }

        binding.btnAddMergeTrack.setOnClickListener { openMultipleAudioLauncher.launch(arrayOf("audio/*")) }

        binding.btnStartMerge.setOnClickListener {
            if (MainActivity.selectedAudioQueue.size < 2) {
                Snackbar.make(binding.root, "Add at least 2 MP3 files to join.", Snackbar.LENGTH_LONG).show()
            } else {
                createJoinMp3Launcher.launch("joined_output.mp3")
            }
        }
    }
    private fun refreshJoinQueue() {
        val rows = MainActivity.selectedAudioQueue.mapIndexed { idx, item ->
            UiRecord(idx.toLong() + 1L, item.name, item.meta, item.uri.toString())
        }
        adapter?.submitList(rows)
    }
    override fun onResume() {
        super.onResume()
        refreshJoinQueue()
    }

    override fun onDestroy() {
        workerExecutor.shutdownNow()
        super.onDestroy()
    }
}

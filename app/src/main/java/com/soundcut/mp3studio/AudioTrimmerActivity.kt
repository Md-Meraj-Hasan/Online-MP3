package com.soundcut.mp3studio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.soundcut.mp3studio.databinding.FragmentAudioTrimmerBinding
import com.soundcut.mp3studio.media.AudioPlaybackHelper
import com.soundcut.mp3studio.media.Mp3FrameProcessor
import com.soundcut.mp3studio.storage.LocalHistoryStore
import com.soundcut.mp3studio.storage.SafStorageManager
import java.util.concurrent.Executors

class AudioTrimmerActivity : AppCompatActivity() {

    private lateinit var binding: FragmentAudioTrimmerBinding
    private var audioHelper: AudioPlaybackHelper? = null
    private val workerExecutor = Executors.newSingleThreadExecutor()

    private val createCutMp3Launcher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("audio/mpeg")
    ) { targetUri ->
        val sourceUri = MainActivity.lastSelectedFileUri
        if (targetUri == null || sourceUri == null) return@registerForActivityResult
        val startMs = AudioPlaybackHelper.parseTimeMs(binding.inputTrimStart.text?.toString().orEmpty()) ?: 0L
        val endMs = AudioPlaybackHelper.parseTimeMs(binding.inputTrimEnd.text?.toString().orEmpty()) ?: 0L
        if (endMs > 0L && !AudioPlaybackHelper.isValidRange(startMs, endMs)) {
            Snackbar.make(binding.root, "End time must be greater than start time.", Snackbar.LENGTH_SHORT).show()
            return@registerForActivityResult
        }
        Snackbar.make(binding.root, "Cutting MP3 frames in background...", Snackbar.LENGTH_SHORT).show()
        workerExecutor.execute {
            val result = Mp3FrameProcessor.trimMp3Uri(this, sourceUri, targetUri, startMs, endMs)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                result.onSuccess { trimmed ->
                    val outInfo = SafStorageManager.readFileInfo(this, targetUri)
                    if (outInfo.sizeBytes <= 0L) {
                        Snackbar.make(binding.root, "Cut verification failed: exported file is empty.", Snackbar.LENGTH_LONG).show()
                        return@onSuccess
                    }
                    MainActivity.lastSelectedFileUri = targetUri
                    MainActivity.lastExportedAudioUri = targetUri
                    LocalHistoryStore.record(
                        this,
                        outInfo.displayName,
                        "Cut · ${trimmed.framesWritten} frames · ${SafStorageManager.formatFileSize(trimmed.bytesWritten)}",
                        targetUri.toString(),
                        trimmed.bytesWritten
                    )
                    Snackbar.make(
                        binding.root,
                        "Verified cut: ${outInfo.displayName} (${SafStorageManager.formatFileSize(trimmed.bytesWritten)})",
                        Snackbar.LENGTH_LONG
                    ).setAction("Play") { audioHelper?.playUri(targetUri) }.show()
                }.onFailure { err ->
                    Snackbar.make(binding.root, "Cut failed: ${err.message}", Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentAudioTrimmerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        audioHelper = AudioPlaybackHelper(this)

        binding.switchSetRingtone.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.cardLoadedTrack.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Loaded Track: Kesariya Ringtone Cut.mp3 (44.1 kHz Stereo MP3 - 4.2 MB ready for smooth trim editing.)")
                .setMessage("SoundCut MP3 Studio — Smooth MP3 cutting studio featuring waveform preview, precise start/end time selection, fade controls, bitrate options, and Media3 live playback.")
                .setPositiveButton("Close", null)
                .setNeutralButton("Share") { _, _ ->
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "SoundCut MP3 Studio: Loaded Track: Kesariya Ringtone Cut.mp3 (44.1 kHz Stereo MP3 - 4.2 MB ready for smooth trim editing.)")
                    }
                    startActivity(Intent.createChooser(shareIntent, "Share Loaded Track: Kesariya Ringtone Cut.mp3 (44.1 kHz Stereo MP3 - 4.2 MB ready for smooth trim editing.)"))
                }
                .show()
        }

        binding.btnPreviewCut.setOnClickListener {
            val uri = MainActivity.lastSelectedFileUri
            if (uri == null) {
                Snackbar.make(binding.root, "Select an audio file first.", Snackbar.LENGTH_LONG).show()
            } else {
                val startMs = AudioPlaybackHelper.parseTimeMs(binding.inputTrimStart.text?.toString().orEmpty()) ?: 0L
                val endMs = AudioPlaybackHelper.parseTimeMs(binding.inputTrimEnd.text?.toString().orEmpty()) ?: 0L
                if (endMs > 0L && !AudioPlaybackHelper.isValidRange(startMs, endMs)) {
                    Snackbar.make(binding.root, "End time must be greater than start time.", Snackbar.LENGTH_SHORT).show()
                } else {
                    audioHelper?.previewRange(uri, startMs, endMs)
                    
                    Snackbar.make(binding.root, "Previewing from ${AudioPlaybackHelper.formatDurationMs(startMs)}", Snackbar.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnExportCut.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "Pick an MP3 file first before cutting.", Snackbar.LENGTH_LONG).show()
            } else {
                val suggested = "cut_output.mp3"
                createCutMp3Launcher.launch(suggested)
            }
        }
    }
    override fun onDestroy() {
        audioHelper?.release()
        audioHelper = null
        workerExecutor.shutdownNow()
        super.onDestroy()
    }
}

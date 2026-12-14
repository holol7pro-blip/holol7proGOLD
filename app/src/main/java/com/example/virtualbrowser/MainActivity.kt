package com.example.virtualbrowser

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var controller: VideoSourceController
    private lateinit var selectedVideo: TextView
    private lateinit var status: TextView

    private val pickVideo = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.data
            if (uri != null) {
                val flags = result.data?.flags ?: 0
                val readFlag = flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
                runCatching {
                    contentResolver.takePersistableUriPermission(uri, readFlag)
                }
                controller.selectVideo(uri)
                updateLabels()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        controller = VideoSourceController(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(28, 36, 28, 28)
        }
        root.addView(TextView(this).apply {
            text = "Android Virtual Browser"
            textSize = 24f
        })
        root.addView(TextView(this).apply {
            text = "Single profile · Portrait · Silent virtual video"
            textSize = 14f
            setPadding(0, 8, 0, 24)
        })

        status = TextView(this).apply { textSize = 16f }
        root.addView(status)

        selectedVideo = TextView(this).apply {
            textSize = 14f
            setPadding(0, 8, 0, 16)
        }
        root.addView(selectedVideo)

        root.addView(makeButton("Choose video") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "video/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            pickVideo.launch(intent)
        })
        root.addView(makeButton("Use Fit mode") {
            controller.setDisplayMode(DisplayMode.FIT)
            updateLabels()
        })
        root.addView(makeButton("Use Crop mode") {
            controller.setDisplayMode(DisplayMode.CROP)
            updateLabels()
        })
        root.addView(makeButton("Enable looping") {
            controller.setLoop(true)
            updateLabels()
        })
        root.addView(makeButton("Disable looping") {
            controller.setLoop(false)
            updateLabels()
        })

        root.addView(TextView(this).apply {
            text = "Output target: 1200 × 1600\\nTarget frame rate: 30 FPS\\nAudio: disabled\\nCamera stream: unavailable until Chromium capture integration is implemented."
            textSize = 14f
            setPadding(0, 24, 0, 0)
        })

        setContentView(root)
        updateLabels()
    }

    private fun makeButton(label: String, action: () -> Unit) =
        Button(this).apply {
            text = label
            setOnClickListener { action() }
        }

    private fun updateLabels() {
        val settings = controller.settings()
        selectedVideo.text = settings.videoUri?.let { "Selected video:\\n$it" }
            ?: "Selected video: none"
        status.text = "Chromium integration pending · ${settings.displayMode} · " +
            "${settings.width}×${settings.height} · ${settings.fps} FPS · " +
            "Loop: ${if (settings.loop) "On" else "Off"}"
    }
}

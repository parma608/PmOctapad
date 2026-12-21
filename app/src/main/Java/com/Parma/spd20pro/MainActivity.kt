package com.parma.spd20pro

import android.app.Activity
import android.content.Intent
import android.media.AudioAttributes
import android.media.SoundPool
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import java.io.File
import java.util.zip.ZipInputStream

class MainActivity : Activity() {
    private lateinit var soundPool: SoundPool
    private val sampleIds = Array(10) { IntArray(4) }
    private val sampleFiles = Array(10) { arrayOfNulls<File>(4) }
    private val loaded = mutableSetOf<Int>()
    private val patchNames = mutableListOf("Factory Patch 001")
    private var patchIndex = 0
    private var pitch = 1.0f
    private var master = 0.85f
    private lateinit var status: TextView
    private lateinit var pitchLabel: TextView
    private lateinit var root: LinearLayout
    private var theme = 0
    private val pads = listOf("KICK", "SNARE", "RIM", "CLAP", "TOM 1", "TOM 2", "HI-HAT", "CRASH", "RIDE", "PERC")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        soundPool = SoundPool.Builder()
            .setMaxStreams(40)
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .build()
        soundPool.setOnLoadCompleteListener { _, id, result -> if (result == 0) loaded.add(id) }
        buildUi()
    }

    private fun buildUi() {
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12, 8, 12, 8); setBackgroundColor(bg()) }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; orientation = LinearLayout.HORIZONTAL }
        top.addView(TextView(this).apply { text = "PARMA  SPD-20Pro"; textSize = 22f; setTextColor(0xFFFF4A42.toInt()); typeface = android.graphics.Typeface.DEFAULT_BOLD }, LinearLayout.LayoutParams(0, -2, 1f))
        status = TextView(this).apply { text = "PATCH 001  •  OFFLINE"; textSize = 14f; setTextColor(0xFFECEFF4.toInt()); gravity = Gravity.CENTER }
        top.addView(status)
        root.addView(top)
        root.addView(space(8))
        val body = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }
        val padGrid = GridLayout(this).apply { columnCount = 5; rowCount = 2; alignmentMode = GridLayout.ALIGN_BOUNDS; useDefaultMargins = true }
        pads.forEachIndexed { index, name ->
            val b = Button(this).apply {
                text = "$name\nPAD ${index + 1}"
                textSize = 13f
                setTextColor(0xFFFFFFFF.toInt())
                setBackgroundColor(if (index % 2 == 0) 0xFF343A45.toInt() else 0xFF4A2024.toInt())
                isAllCaps = false
                setOnClickListener { playPad(index) }
                setOnLongClickListener { showLayerMenu(index); true }
            }
            padGrid.addView(b, GridLayout.LayoutParams().apply { width = 0; height = 0; columnSpec = GridLayout.spec(index % 5, 1f); rowSpec = GridLayout.spec(index / 5, 1f); setMargins(5,5,5,5) })
        }
        body.addView(padGrid, LinearLayout.LayoutParams(0, -1, 3.4f))
        val controls = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(12, 0, 0, 0) }
        val patchDisplay = TextView(this).apply { text = "PATCH\n001"; textSize = 22f; gravity = Gravity.CENTER; setTextColor(0xFF8EFFA0.toInt()); setBackgroundColor(0xFF111820.toInt()); setPadding(16,12,16,12) }
        controls.addView(patchDisplay, LinearLayout.LayoutParams(-1, 0, 1f))
        controls.addView(actionButton("PATCH − / +") { patchIndex = (patchIndex + 1) % patchNames.size; patchDisplay.text = "PATCH\n${(patchIndex+1).toString().padStart(3,'0')}"; status.text = patchNames[patchIndex] })
        controls.addView(actionButton("LOAD ZIP / WAV") { chooseZip() })
        pitchLabel = TextView(this).apply { text = "PITCH  0"; textSize = 16f; gravity = Gravity.CENTER; setTextColor(0xFFFFFFFF.toInt()) }
        controls.addView(pitchLabel)
        val pitchRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        pitchRow.addView(actionButton("−") { pitch = (pitch - 0.05f).coerceAtLeast(0.5f); updatePitch() }, LinearLayout.LayoutParams(0, -2, 1f))
        pitchRow.addView(actionButton("+") { pitch = (pitch + 0.05f).coerceAtMost(2f); updatePitch() }, LinearLayout.LayoutParams(0, -2, 1f))
        controls.addView(pitchRow)
        controls.addView(actionButton("MASTER VOLUME") { showVolume() })
        controls.addView(actionButton("THEME") { theme = (theme + 1) % 3; root.setBackgroundColor(bg()) })
        controls.addView(actionButton("FX / EDIT") { showFxInfo() })
        body.addView(controls, LinearLayout.LayoutParams(0, -1, 1.1f))
        root.addView(body)
        root.addView(TextView(this).apply { text = "TIP: Tap pad to play • Long-press pad to assign up to 4 WAV layers • Headphones supported"; textSize = 11f; setTextColor(0xFFB7C0CC.toInt()); gravity = Gravity.CENTER; setPadding(0,6,0,0) })
        setContentView(root)
    }

    private fun bg() = when(theme) { 1 -> 0xFF101B2B.toInt(); 2 -> 0xFF102019.toInt(); else -> 0xFF090B0F.toInt() }
    private fun space(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1,h) }
    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply { text = label; textSize = 11f; isAllCaps = false; setOnClickListener { action() } }
    private fun updatePitch() { pitchLabel.text = "PITCH  ${"%.2f".format(pitch)}x" }

    private fun playPad(pad: Int) {
        var played = false
        for (layer in 0..3) {
            val id = sampleIds[pad][layer]
            if (id != 0 && loaded.contains(id)) { soundPool.play(id, master, master, 1, 0, pitch); played = true }
        }
        if (!played) Toast.makeText(this, "Pad ${pad+1}: ZIP se WAV layer load karein", Toast.LENGTH_SHORT).show()
    }

    private fun showLayerMenu(pad: Int) {
        val options = arrayOf("Layer 1 WAV", "Layer 2 WAV", "Layer 3 WAV", "Layer 4 WAV")
        AlertDialog.Builder(this).setTitle("PAD ${pad+1} – WAV layer select karein").setItems(options) { _, which -> chooseWav(pad, which) }.setNegativeButton("Cancel", null).show()
    }

    private fun chooseZip() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "application/zip" }
        startActivityForResult(i, 101)
    }
    private fun chooseWav(pad: Int, layer: Int) {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "audio/*" }
        pendingPad = pad; pendingLayer = layer; startActivityForResult(i, 102)
    }
    private var pendingPad = 0
    private var pendingLayer = 0

    @Deprecated("Legacy callback retained for Android 12 compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        if (requestCode == 101) importZip(uri)
        if (requestCode == 102) importSingleWav(uri, pendingPad, pendingLayer)
    }

    private fun importSingleWav(uri: Uri, pad: Int, layer: Int) {
        try {
            val file = File(cacheDir, "pad${pad+1}_layer${layer+1}.wav")
            contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { input.copyTo(it) } }
            loadSample(file, pad, layer)
            status.text = "PAD ${pad+1} LAYER ${layer+1} LOADED"
        } catch (e: Exception) { Toast.makeText(this, "WAV load error: ${e.message}", Toast.LENGTH_LONG).show() }
    }

    private fun importZip(uri: Uri) {
        Thread {
            try {
                val dir = File(filesDir, "patch_${System.currentTimeMillis()}").apply { mkdirs() }
                val wavs = mutableListOf<File>()
                contentResolver.openInputStream(uri).use { raw ->
                    if (raw == null) throw Exception("ZIP open nahi hui")
                    ZipInputStream(raw).use { zip ->
                        var entry = zip.nextEntry
                        while (entry != null) {
                            if (!entry.isDirectory && entry.name.lowercase().endsWith(".wav")) {
                                val safeName = File(entry.name).name
                                val out = File(dir, safeName)
                                out.outputStream().use { zip.copyTo(it) }
                                wavs.add(out)
                            }
                            zip.closeEntry(); entry = zip.nextEntry
                        }
                    }
                }
                runOnUiThread {
                    if (wavs.isEmpty()) { Toast.makeText(this, "ZIP mein WAV file nahi mili", Toast.LENGTH_LONG).show(); return@runOnUiThread }
                    var slot = 0
                    wavs.take(40).forEach { f -> val p = slot / 4; val l = slot % 4; loadSample(f,p,l); slot++ }
                    patchNames.add("Imported ${wavs.size} WAVs")
                    patchIndex = patchNames.lastIndex
                    status.text = "${wavs.size} WAV FILES IMPORTED"
                    Toast.makeText(this, "${wavs.size} WAV mili. Pehli 40 files 10 pads × 4 layers mein assign hui.", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) { runOnUiThread { Toast.makeText(this, "ZIP import error: ${e.message}", Toast.LENGTH_LONG).show() } }
        }.start()
    }

    private fun loadSample(file: File, pad: Int, layer: Int) {
        val id = soundPool.load(file.absolutePath, 1)
        sampleIds[pad][layer] = id
        sampleFiles[pad][layer] = file
    }

    private fun showVolume() {
        val seek = SeekBar(this).apply { max = 100; progress = (master*100).toInt() }
        AlertDialog.Builder(this).setTitle("Master Volume").setView(seek).setPositiveButton("OK") { _, _ -> master = seek.progress / 100f }.setNegativeButton("Cancel", null).show()
    }
    private fun showFxInfo() {
        AlertDialog.Builder(this).setTitle("FX / EDIT").setMessage("Alpha build: 10 pads, 4 WAV layers per pad, ZIP import, pitch, master volume and themes. Dedicated per-pad Pan, Decay, FX Send, Reverb and Delay controls are planned for the next audio-engine stage.").setPositiveButton("OK", null).show()
    }
    override fun onDestroy() { super.onDestroy(); soundPool.release() }
}

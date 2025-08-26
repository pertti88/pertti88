package com.example.myfirstapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class MainActivity : AppCompatActivity() {

    private val speechRecognitionLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (results != null && results.isNotEmpty()) {
                val textToAdd = results[0]
                android.widget.Toast.makeText(this, "Tap on the image to place the note", android.widget.Toast.LENGTH_SHORT).show()
                drawableImageView.onTextNotePlaced = { x, y ->
                    drawableImageView.addTextNote(textToAdd, x, y)
                    drawableImageView.onTextNotePlaced = null
                }
            }
        }
    }

    private var pdfRenderer: android.graphics.pdf.PdfRenderer? = null
    private var currentPage: android.graphics.pdf.PdfRenderer.Page? = null
    private var currentBitmap: android.graphics.Bitmap? = null

    private val openPdfResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.also { uri ->
                openPdf(uri)
            }
        }
    }

    private fun openPdf(uri: Uri) {
        try {
            val parcelFileDescriptor = contentResolver.openFileDescriptor(uri, "r")
            parcelFileDescriptor?.let {
                pdfRenderer = android.graphics.pdf.PdfRenderer(it)
                showPage(0)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private lateinit var drawableImageView: DrawableImageView

    private fun showPage(index: Int) {
        currentPage?.close()
        currentPage = pdfRenderer?.openPage(index)
        currentPage?.let { page ->
            currentBitmap = android.graphics.Bitmap.createBitmap(page.width, page.height, android.graphics.Bitmap.Config.ARGB_8888)
            page.render(currentBitmap!!, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            drawableImageView.setImageBitmap(currentBitmap)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        drawableImageView = findViewById(R.id.drawable_image_view)

        val openPdfButton: Button = findViewById(R.id.open_pdf_button)
        openPdfButton.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/pdf"
            }
            openPdfResultLauncher.launch(intent)
        }

        val saveButton: Button = findViewById(R.id.save_button)
        saveButton.setOnClickListener {
            saveDrawing()
        }

        val addNoteButton: Button = findViewById(R.id.add_note_button)
        addNoteButton.setOnClickListener {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to add a note")
            }
            speechRecognitionLauncher.launch(intent)
        }
    }

    private fun saveDrawing() {
        val bitmap = drawableImageView.getDrawingBitmap()
        val values = android.content.ContentValues().apply {
            put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, "drawing.png")
            put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MyFirstApp")
        }

        val uri = contentResolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        try {
            uri?.let {
                val outputStream = contentResolver.openOutputStream(it)
                outputStream?.let { stream ->
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, stream)
                    stream.close()
                    android.widget.Toast.makeText(this, "Image saved", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(this, "Error saving image", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}

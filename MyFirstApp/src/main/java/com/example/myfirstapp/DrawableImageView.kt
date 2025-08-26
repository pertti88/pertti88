package com.example.myfirstapp

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.appcompat.widget.AppCompatImageView

data class TextNote(val text: String, val x: Float, val y: Float)

class DrawableImageView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {

    private val linePaint = Paint().apply {
        color = Color.RED
        strokeWidth = 10f
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = Paint().apply {
        color = Color.BLUE
        textSize = 40f
        style = Paint.Style.FILL
    }

    private val path = Path()
    private val paths = mutableListOf<Path>()
    private val textNotes = mutableListOf<TextNote>()
    var onTextNotePlaced: ((x: Float, y: Float) -> Unit)? = null


    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (onTextNotePlaced != null) {
            if (event.action == MotionEvent.ACTION_DOWN) {
                onTextNotePlaced?.invoke(event.x, event.y)
            }
            return true // Consume the event in text placement mode
        }

        val x = event.x
        val y = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                path.moveTo(x, y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                path.lineTo(x, y)
            }
            MotionEvent.ACTION_UP -> {
                paths.add(Path(path))
                path.reset()
            }
            else -> return false
        }

        invalidate()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (p in paths) {
            canvas.drawPath(p, linePaint)
        }
        canvas.drawPath(path, linePaint)
        for (note in textNotes) {
            canvas.drawText(note.text, note.x, note.y, textPaint)
        }
    }

    fun addTextNote(text: String, x: Float, y: Float) {
        textNotes.add(TextNote(text, x, y))
        invalidate()
    }

    fun getDrawingBitmap(): Bitmap {
        val resultBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(resultBitmap)
        // Draw the original image first
        drawable?.draw(canvas)
        // Then draw the paths and text
        for (p in paths) {
            canvas.drawPath(p, linePaint)
        }
        for (note in textNotes) {
            canvas.drawText(note.text, note.x, note.y, textPaint)
        }
        return resultBitmap
    }
}

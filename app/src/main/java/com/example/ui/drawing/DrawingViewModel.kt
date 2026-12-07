package com.example.ui.drawing

import android.app.Application
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ShinobiProgressRepository
import com.example.model.CharacterTutorial
import com.example.model.DrawingCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class DrawnStroke(
    val points: List<Offset>, // Normalized 0f..1f
    val color: Color,
    val widthFactor: Float,
    val isEraser: Boolean = false,
)

data class DrawingUiState(
    val selectedCharacter: CharacterTutorial = DrawingCatalog.allCharacters.first(),
    val currentStepIndex: Int = 0,
    val strokes: List<DrawnStroke> = emptyList(),
    val selectedColor: Color = Color(0xFF141824),
    val brushWidthFactor: Float = 0.0085f,
    val isEraser: Boolean = false,
    val showGuides: Boolean = true,
    val guideOpacity: Float = 0.72f,
    val demoAnimationTrigger: Int = 0,
    val completedCharacterIds: Set<String> = emptySet(),
    val actionFeedback: String? = null,
)

class DrawingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ShinobiProgressRepository(application)
    private val localState = MutableStateFlow(DrawingUiState())

    val uiState: StateFlow<DrawingUiState> = combine(
        localState,
        repository.completedDrawingIds,
    ) { state, completed ->
        state.copy(completedCharacterIds = completed)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DrawingUiState(),
    )

    fun selectCharacter(character: CharacterTutorial) {
        localState.update {
            it.copy(
                selectedCharacter = character,
                currentStepIndex = 0,
                strokes = emptyList(),
                demoAnimationTrigger = it.demoAnimationTrigger + 1,
            )
        }
    }

    fun nextStep() {
        localState.update { state ->
            val maxIdx = state.selectedCharacter.steps.lastIndex
            if (state.currentStepIndex < maxIdx) {
                state.copy(
                    currentStepIndex = state.currentStepIndex + 1,
                    demoAnimationTrigger = state.demoAnimationTrigger + 1,
                )
            } else {
                state
            }
        }
    }

    fun previousStep() {
        localState.update { state ->
            if (state.currentStepIndex > 0) {
                state.copy(
                    currentStepIndex = state.currentStepIndex - 1,
                    demoAnimationTrigger = state.demoAnimationTrigger + 1,
                )
            } else {
                state
            }
        }
    }

    fun triggerStepDemo() {
        localState.update { it.copy(demoAnimationTrigger = it.demoAnimationTrigger + 1) }
    }

    fun selectColor(color: Color) {
        localState.update { it.copy(selectedColor = color, isEraser = false) }
    }

    fun toggleEraser() {
        localState.update { it.copy(isEraser = !it.isEraser) }
    }

    fun setBrushWidth(widthFactor: Float) {
        localState.update { it.copy(brushWidthFactor = widthFactor.coerceIn(0.003f, 0.022f)) }
    }

    fun toggleGuides() {
        localState.update { it.copy(showGuides = !it.showGuides) }
    }

    fun addStroke(stroke: DrawnStroke) {
        if (stroke.points.isEmpty()) return
        localState.update { it.copy(strokes = it.strokes + stroke) }
    }

    fun undoStroke() {
        localState.update { state ->
            if (state.strokes.isNotEmpty()) state.copy(strokes = state.strokes.dropLast(1)) else state
        }
    }

    fun clearCanvas() {
        localState.update { it.copy(strokes = emptyList()) }
    }

    fun toggleMarkCompleted() {
        val charId = localState.value.selectedCharacter.id
        viewModelScope.launch {
            repository.toggleDrawingCompleted(charId)
        }
    }

    fun clearFeedback() {
        localState.update { it.copy(actionFeedback = null) }
    }

    fun saveDrawingToGallery() {
        val state = localState.value
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.Default) {
                renderSketchBitmap(state.strokes)
            }
            val saved = withContext(Dispatchers.IO) {
                saveBitmapToPictures(bitmap, state.selectedCharacter.id)
            }
            localState.update {
                it.copy(
                    actionFeedback = if (saved) {
                        "تم حفظ رسمتك في المعرض!"
                    } else {
                        "تعذر الحفظ المباشر — جرب زر المشاركة"
                    }
                )
            }
        }
    }

    fun buildShareDrawingIntent(): Intent {
        val state = localState.value
        val bitmap = renderSketchBitmap(state.strokes)
        val app = getApplication<Application>()
        val dir = File(app.cacheDir, "shared_images").apply { mkdirs() }
        val file = File(dir, "drawing_${state.selectedCharacter.id}_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun renderSketchBitmap(strokes: List<DrawnStroke>): Bitmap {
        val size = 1080
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        canvas.drawColor(AndroidColor.rgb(250, 246, 238)) // ParchmentPaper

        val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            style = AndroidPaint.Style.STROKE
            strokeCap = AndroidPaint.Cap.ROUND
            strokeJoin = AndroidPaint.Join.ROUND
        }

        strokes.forEach { stroke ->
            if (stroke.points.isEmpty()) return@forEach
            paint.color = if (stroke.isEraser) {
                AndroidColor.rgb(250, 246, 238)
            } else {
                stroke.color.toArgb()
            }
            paint.strokeWidth = stroke.widthFactor * size
            if (stroke.points.size == 1) {
                val p = stroke.points.first()
                canvas.drawPoint(p.x * size, p.y * size, paint)
            } else {
                val path = AndroidPath()
                val first = stroke.points.first()
                path.moveTo(first.x * size, first.y * size)
                for (i in 1 until stroke.points.size) {
                    val prev = stroke.points[i - 1]
                    val curr = stroke.points[i]
                    val midX = ((prev.x + curr.x) / 2f) * size
                    val midY = ((prev.y + curr.y) / 2f) * size
                    path.quadTo(prev.x * size, prev.y * size, midX, midY)
                }
                val last = stroke.points.last()
                path.lineTo(last.x * size, last.y * size)
                canvas.drawPath(path, paint)
            }
        }
        return bitmap
    }

    private fun saveBitmapToPictures(bitmap: Bitmap, charId: String): Boolean {
        val app = getApplication<Application>()
        val resolver = app.contentResolver
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "ShinobiArt_${charId}_${System.currentTimeMillis()}.png")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/ShinobiAcademy")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }
}

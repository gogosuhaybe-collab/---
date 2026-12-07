package com.example.ui.eye

import android.app.Application
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.geometry.Offset
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.ui.components.ShurikenEyeStyle
import com.example.ui.components.renderEnchantedBitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class EyeStudioMode {
    PHOTO,
    CAMERA,
}

enum class ActiveEyesOption(val labelAr: String) {
    BOTH("كلتا العينين"),
    LEFT_ONLY("العين اليسرى"),
    RIGHT_ONLY("العين اليمنى"),
}

enum class SamplePortrait(val titleAr: String, val drawableRes: Int) {
    NINJA("نينجا الورقة", R.drawable.img_sample_ninja_portrait),
    KUNOICHI("كونويتشي الظل", R.drawable.img_sample_kunoichi_portrait),
}

data class LiveEyePoint(
    val leftEye: Offset?,
    val rightEye: Offset?,
    val radiusPx: Float,
)

data class EyeStudioUiState(
    val mode: EyeStudioMode = EyeStudioMode.PHOTO,
    val selectedStyle: ShurikenEyeStyle = ShurikenEyeStyle.FOUR_BLADE_SHURIKEN,
    val activeEyes: ActiveEyesOption = ActiveEyesOption.BOTH,
    val spinSpeed: Float = 1.1f,
    val eyeSizeMultiplier: Float = 1.0f,
    val opacity: Float = 0.92f,
    val glowEnabled: Boolean = true,
    val isFrontCamera: Boolean = true,
    val isEnchantmentBurstActive: Boolean = false,
    val selectedSample: SamplePortrait? = SamplePortrait.NINJA,
    val sourceBitmap: Bitmap? = null,
    val leftEyeNorm: Offset = Offset(0.435f, 0.398f),
    val rightEyeNorm: Offset = Offset(0.565f, 0.398f),
    val baseEyeRadiusRatio: Float = 0.025f,
    val liveCameraEyes: LiveEyePoint? = null,
    val detectedStatusMessage: String? = null,
    val actionFeedback: String? = null,
    val isProcessingImage: Boolean = false,
)

class EyeStudioViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(EyeStudioUiState())
    val uiState: StateFlow<EyeStudioUiState> = _uiState.asStateFlow()

    private val photoFaceDetector by lazy {
        val options = FaceDetectorOptions.Builder()
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .build()
        FaceDetection.getClient(options)
    }

    init {
        loadSamplePortrait(SamplePortrait.NINJA)
    }

    fun setMode(mode: EyeStudioMode) {
        _uiState.update { it.copy(mode = mode, actionFeedback = null) }
    }

    fun selectStyle(style: ShurikenEyeStyle) {
        _uiState.update { it.copy(selectedStyle = style) }
    }

    fun setActiveEyes(option: ActiveEyesOption) {
        _uiState.update { it.copy(activeEyes = option) }
    }

    fun setSpinSpeed(speed: Float) {
        _uiState.update { it.copy(spinSpeed = speed.coerceIn(0f, 3f)) }
    }

    fun setEyeSizeMultiplier(multiplier: Float) {
        _uiState.update { it.copy(eyeSizeMultiplier = multiplier.coerceIn(0.4f, 2.4f)) }
    }

    fun setOpacity(opacity: Float) {
        _uiState.update { it.copy(opacity = opacity.coerceIn(0.3f, 1.0f)) }
    }

    fun toggleGlow() {
        _uiState.update { it.copy(glowEnabled = !it.glowEnabled) }
    }

    fun toggleCameraFacing() {
        _uiState.update { it.copy(isFrontCamera = !it.isFrontCamera, liveCameraEyes = null) }
    }

    fun triggerEnchantmentBurst() {
        viewModelScope.launch {
            _uiState.update { it.copy(isEnchantmentBurstActive = true) }
            delay(1100)
            _uiState.update { it.copy(isEnchantmentBurstActive = false) }
        }
    }

    fun updateLiveCameraEyes(eyes: LiveEyePoint?) {
        _uiState.update { it.copy(liveCameraEyes = eyes) }
    }

    fun updatePhotoEyePosition(isLeft: Boolean, normalizedOffset: Offset) {
        val clamped = Offset(
            normalizedOffset.x.coerceIn(0.05f, 0.95f),
            normalizedOffset.y.coerceIn(0.05f, 0.95f),
        )
        _uiState.update { state ->
            if (isLeft) state.copy(leftEyeNorm = clamped) else state.copy(rightEyeNorm = clamped)
        }
    }

    fun loadSamplePortrait(sample: SamplePortrait) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingImage = true, selectedSample = sample, actionFeedback = null) }
            val bitmap = withContext(Dispatchers.IO) {
                BitmapFactory.decodeResource(getApplication<Application>().resources, sample.drawableRes)
            }
            if (bitmap != null) {
                val (fallbackLeft, fallbackRight, fallbackRadius) = when (sample) {
                    SamplePortrait.NINJA -> Triple(Offset(0.432f, 0.398f), Offset(0.562f, 0.398f), 0.025f)
                    SamplePortrait.KUNOICHI -> Triple(Offset(0.443f, 0.351f), Offset(0.553f, 0.351f), 0.022f)
                }
                _uiState.update {
                    it.copy(
                        mode = EyeStudioMode.PHOTO,
                        sourceBitmap = bitmap,
                        leftEyeNorm = fallbackLeft,
                        rightEyeNorm = fallbackRight,
                        baseEyeRadiusRatio = fallbackRadius,
                        eyeSizeMultiplier = 1.0f,
                        isProcessingImage = false,
                        detectedStatusMessage = "تم تثبيت عين الشوريكان — اسحب أي عين لتعديل موقعها",
                    )
                }
            } else {
                _uiState.update { it.copy(isProcessingImage = false) }
            }
        }
    }

    fun loadUserPhoto(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingImage = true, selectedSample = null, actionFeedback = null) }
            val decoded = withContext(Dispatchers.IO) {
                decodeScaledBitmapWithExif(uri)
            }
            if (decoded == null) {
                _uiState.update {
                    it.copy(
                        isProcessingImage = false,
                        actionFeedback = "تعذر فتح الصورة المختارة",
                    )
                }
                return@launch
            }
            _uiState.update {
                it.copy(
                    mode = EyeStudioMode.PHOTO,
                    sourceBitmap = decoded,
                    leftEyeNorm = Offset(0.39f, 0.43f),
                    rightEyeNorm = Offset(0.61f, 0.43f),
                    baseEyeRadiusRatio = 0.032f,
                    eyeSizeMultiplier = 1.0f,
                )
            }
            detectEyesOnPhoto(decoded)
        }
    }

    fun useCapturedCameraBitmap(bitmap: Bitmap) {
        _uiState.update {
            it.copy(
                mode = EyeStudioMode.PHOTO,
                selectedSample = null,
                sourceBitmap = bitmap,
                leftEyeNorm = Offset(0.39f, 0.43f),
                rightEyeNorm = Offset(0.61f, 0.43f),
                baseEyeRadiusRatio = 0.035f,
            )
        }
        detectEyesOnPhoto(bitmap)
    }

    private fun detectEyesOnPhoto(bitmap: Bitmap) {
        val inputImage = InputImage.fromBitmap(bitmap, 0)
        photoFaceDetector.process(inputImage)
            .addOnSuccessListener { faces ->
                val face = faces.firstOrNull()
                if (face != null) {
                    val leftEye = face.getLandmark(FaceLandmark.LEFT_EYE)?.position
                    val rightEye = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position
                    val w = bitmap.width.toFloat().coerceAtLeast(1f)
                    val h = bitmap.height.toFloat().coerceAtLeast(1f)
                    val minDim = minOf(w, h)
                    val estimatedRatio = (face.boundingBox.width() * 0.085f / minDim).coerceIn(0.018f, 0.075f)
                    _uiState.update { state ->
                        state.copy(
                            isProcessingImage = false,
                            leftEyeNorm = if (leftEye != null) Offset(leftEye.x / w, leftEye.y / h) else state.leftEyeNorm,
                            rightEyeNorm = if (rightEye != null) Offset(rightEye.x / w, rightEye.y / h) else state.rightEyeNorm,
                            baseEyeRadiusRatio = estimatedRatio,
                            detectedStatusMessage = "تم رصد العينين تلقائياً! يمكنك السحب للضبط الدقيق",
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isProcessingImage = false,
                            detectedStatusMessage = "اسحب كل عين إلى موضعها واضبط الحجم من الأسفل",
                        )
                    }
                }
            }
            .addOnFailureListener {
                _uiState.update {
                    it.copy(
                        isProcessingImage = false,
                        detectedStatusMessage = "اسحب كل عين إلى موضعها واضبط الحجم من الأسفل",
                    )
                }
            }
    }

    fun saveEnchantedPhoto(rotationDegrees: Float) {
        val state = _uiState.value
        val bitmap = state.sourceBitmap ?: return
        viewModelScope.launch {
            val rendered = withContext(Dispatchers.Default) {
                val left = if (state.activeEyes != ActiveEyesOption.RIGHT_ONLY) state.leftEyeNorm else null
                val right = if (state.activeEyes != ActiveEyesOption.LEFT_ONLY) state.rightEyeNorm else null
                renderEnchantedBitmap(
                    sourceBitmap = bitmap,
                    leftEyeNorm = left,
                    rightEyeNorm = right,
                    eyeRadiusRatio = state.baseEyeRadiusRatio * state.eyeSizeMultiplier,
                    style = state.selectedStyle,
                    rotationDegrees = rotationDegrees,
                    opacity = state.opacity,
                    glowEnabled = state.glowEnabled,
                )
            }
            val saved = withContext(Dispatchers.IO) {
                saveBitmapToPictures(rendered)
            }
            _uiState.update {
                it.copy(
                    actionFeedback = if (saved) {
                        "تم حفظ صورتك المسحورة في المعرض!"
                    } else {
                        "تعذر الحفظ — جرب زر المشاركة"
                    }
                )
            }
        }
    }

    fun buildShareIntent(rotationDegrees: Float): Intent? {
        val state = _uiState.value
        val bitmap = state.sourceBitmap ?: return null
        val left = if (state.activeEyes != ActiveEyesOption.RIGHT_ONLY) state.leftEyeNorm else null
        val right = if (state.activeEyes != ActiveEyesOption.LEFT_ONLY) state.rightEyeNorm else null
        val rendered = renderEnchantedBitmap(
            sourceBitmap = bitmap,
            leftEyeNorm = left,
            rightEyeNorm = right,
            eyeRadiusRatio = state.baseEyeRadiusRatio * state.eyeSizeMultiplier,
            style = state.selectedStyle,
            rotationDegrees = rotationDegrees,
            opacity = state.opacity,
            glowEnabled = state.glowEnabled,
        )
        val app = getApplication<Application>()
        val cacheDir = File(app.cacheDir, "shared_images").apply { mkdirs() }
        val file = File(cacheDir, "shinobi_eye_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            rendered.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(actionFeedback = null) }
    }

    private fun saveBitmapToPictures(bitmap: Bitmap): Boolean {
        val app = getApplication<Application>()
        val resolver = app.contentResolver
        val filename = "ShinobiEye_${System.currentTimeMillis()}.jpg"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/ShinobiAcademy")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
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

    private fun decodeScaledBitmapWithExif(uri: Uri): Bitmap? {
        val resolver = getApplication<Application>().contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val maxSide = 1280
        var sampleSize = 1
        while (boundsOpts.outWidth / sampleSize > maxSide || boundsOpts.outHeight / sampleSize > maxSide) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val raw = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val rotation = resolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f

        if (rotation == 0f) return raw
        val matrix = Matrix().apply { postRotate(rotation) }
        return Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
    }

    override fun onCleared() {
        super.onCleared()
        photoFaceDetector.close()
    }
}

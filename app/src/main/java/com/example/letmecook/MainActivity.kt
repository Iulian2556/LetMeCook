package com.example.letmecook

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.example.letmecook.data.culture.CultureRepositoryImpl
import com.example.letmecook.data.dietaryRestiction.DietaryRestrictionRepositoryImpl
import com.example.letmecook.data.ingredient.IngredientRepositoryImpl
import com.example.letmecook.data.recipe.RecipeRepositoryImpl
import com.example.letmecook.data.review.ReviewRepositoryImpl
import com.example.letmecook.data.tip.TipRepositoryImpl
import com.example.letmecook.data.type.TypeRepositoryImpl
import com.example.letmecook.data.user.UserRepositoryImpl
import com.example.letmecook.navigation.AppNavigation
import com.example.letmecook.ui.theme.LetMeCookTheme
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService

    private val recipeRepository by lazy { RecipeRepositoryImpl() }
    private val ingredientRepository by lazy { IngredientRepositoryImpl() }
    private val userRepository by lazy { UserRepositoryImpl() }
    private val tipsRepository by lazy { TipRepositoryImpl() }
    private val reviewsRepository by lazy { ReviewRepositoryImpl() }
    private val cultureRepository by lazy { CultureRepositoryImpl() }
    private val typeRepository by lazy { TypeRepositoryImpl() }
    private val dietaryRestrictionRepository by lazy { DietaryRestrictionRepositoryImpl() }

    private var galleryCallback: ((Uri) -> Unit)? = null

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        cameraExecutor = Executors.newSingleThreadExecutor()

        // Request camera permissions
        if (!allPermissionsGranted()) {
            requestPermissions()
        }

        enableEdgeToEdge()
        setContent {
            LetMeCookTheme {
                val navController = rememberNavController()

                AppNavigation(
                    navController = navController,
                    recipeRepository = recipeRepository,
                    ingredientRepository = ingredientRepository,
                    userRepository = userRepository,
                    tipsRepository = tipsRepository,
                    reviewsRepository = reviewsRepository,
                    cultureRepository = cultureRepository,
                    typeRepository = typeRepository,
                    dietaryRestrictionRepository = dietaryRestrictionRepository,
                    onStartCamera = { previewView -> startCamera(previewView) },
                    onTakePhoto = { callback -> takePhoto(callback) },
                    onOpenGallery = { callback -> openGallery(callback) }
                )
            }
        }
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data
            val pickedUri = data?.data

            if (pickedUri != null) {
                galleryCallback?.invoke(pickedUri)
            }
        }
    }

    private fun openGallery(onResult: (Uri) -> Unit) {
        galleryCallback = onResult
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        galleryLauncher.launch(intent)
    }

    private fun startCamera(surfaceProvider: PreviewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            // Used to bind the lifecycle of cameras to the lifecycle owner
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            // Preview
            val preview = Preview.Builder()
                .build()
                .also {
                    it.surfaceProvider = surfaceProvider.surfaceProvider
                }

            imageCapture = ImageCapture.Builder().build()

            // Select back camera as a default
            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            try {
                // Unbind use cases before rebinding
                cameraProvider.unbindAll()

                // Bind use cases to camera
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture
                )

            } catch (exc: Exception) {
                Log.e(TAG, "Use case binding failed", exc)
            }

        }, ContextCompat.getMainExecutor(this))

    }

    private fun takePhoto(onPhotoSaved: (Uri) -> Unit) {
        // Get a stable reference of the modifiable image capture use case
        val imageCapture = imageCapture ?: return

        // Create time stamped name and MediaStore entry.
        val name = SimpleDateFormat(FILENAME_FORMAT, Locale.US).format(System.currentTimeMillis())
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CameraX-Image")
        }

        // flip the image horizontally to match the camera preview
        val metadata = ImageCapture.Metadata().apply {
            isReversedHorizontal = true
        }

        // Create output options object which contains file + metadata
        val outputOptions = ImageCapture.OutputFileOptions
            .Builder(
                contentResolver,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )
            .setMetadata(metadata)
            .build()

        // Set up image capture listener, which is triggered after photo has been taken
        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e(TAG, "Photo capture failed: ${exc.message}", exc)
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    output.savedUri?.let { onPhotoSaved(it) }
                }
            }
        )
    }

    private fun requestPermissions() {
        activityResultLauncher.launch(REQUIRED_PERMISSIONS)
    }

    private val activityResultLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            // Handle Permission granted/rejected
            var permissionGranted = true
            permissions.entries.forEach {
                if (it.key in REQUIRED_PERMISSIONS && !it.value)
                    permissionGranted = false
            }
            if (!permissionGranted) {
                Toast.makeText(
                    baseContext,
                    "Permission request denied",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(
            baseContext, it
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }

    companion object {
        private const val TAG = "CameraXApp"
        private const val FILENAME_FORMAT = "yyyy-MM-dd-HH-mm-ss-SSS"
        private val REQUIRED_PERMISSIONS =
            mutableListOf(
                Manifest.permission.CAMERA,
            ).toTypedArray()
    }
}

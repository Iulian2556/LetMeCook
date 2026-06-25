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
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.letmecook.ui.screens.CameraScreen
import com.example.letmecook.ui.screens.EditProfileScreen
import com.example.letmecook.ui.screens.SingleRecipeScreen
import com.example.letmecook.ui.screens.UserProfileScreen
import com.example.letmecook.ui.theme.CustomButton
import com.example.letmecook.ui.theme.LetMeCookTheme
import com.example.letmecook.ui.widgets.UnsavedChangesDialog
import com.example.letmecook.viewmodel.SingleRecipeViewModel
import com.example.letmecook.viewmodel.UserProfileViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

enum class AppScreen {
    HOME,
    OWN_PROFILE,
    EDIT_PROFILE,
    OTHER_PROFILE,
    RECIPE_PROPOSAL,
    CAMERA
}

class MainActivity : ComponentActivity() {
    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService

    private val userProfileVM: UserProfileViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        cameraExecutor = Executors.newSingleThreadExecutor()

        // Request camera permissions
        if (!allPermissionsGranted()) {
            requestPermissions()
        }

        setContent {
            LetMeCookTheme {
                var currentScreen by rememberSaveable { mutableStateOf(AppScreen.HOME) }
                var showUnsavedDialog by remember { mutableStateOf(false) }

                val handleBackFromEdit = {
                    if (userProfileVM.hasUnsavedChanges) {
                        showUnsavedDialog = true
                    } else {
                        userProfileVM.cancelEditing()
                        currentScreen = AppScreen.OWN_PROFILE
                    }
                }

                val saveChanges = {
                    val isSuccess = userProfileVM.isValid()
                    if (isSuccess) {
                        currentScreen = AppScreen.OWN_PROFILE
                    } else {
                        Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT)
                            .show()
                    }
                }

                if (showUnsavedDialog) {
                    UnsavedChangesDialog(
                        onDismiss = { showUnsavedDialog = false },
                        onDiscard = {
                            showUnsavedDialog = false
                            userProfileVM.cancelEditing()
                            currentScreen = AppScreen.OWN_PROFILE
                        },
                        onSave = {
                            showUnsavedDialog = false
                            saveChanges()
                        }
                    )
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        AppTopBar(
                            showEditIcon = currentScreen == AppScreen.OWN_PROFILE,
                            onEditClick = {
                                userProfileVM.startEditing()
                                currentScreen = AppScreen.EDIT_PROFILE
                            },
                            showBackIcon = currentScreen == AppScreen.EDIT_PROFILE,
                            onBackClick = handleBackFromEdit
                        )
                    }
                ) { innerPadding ->
                    when (currentScreen) {
                        AppScreen.HOME -> {
                            NavBar(
                                modifier = Modifier.padding(innerPadding),
                                onGoToOwnProfile = { currentScreen = AppScreen.OWN_PROFILE },
                                onGoToOtherProfile = { currentScreen = AppScreen.OTHER_PROFILE },
                                onGoToRecipe = { currentScreen = AppScreen.RECIPE_PROPOSAL }
                            )
                        }

                        AppScreen.OWN_PROFILE -> {
                            // type = 0 (Own profile)
                            UserProfileScreen(
                                type = 0,
                                modifier = Modifier.padding(innerPadding),
                                viewModel = userProfileVM
                            )
                        }

                        AppScreen.EDIT_PROFILE -> {
                            BackHandler(enabled = true) {
                                handleBackFromEdit()
                            }
                            EditProfileScreen(
                                vm = userProfileVM,
                                onGalleryClick = { openGallery() },
                                onCameraClick = { currentScreen = AppScreen.CAMERA },
                                onSaveChanges = saveChanges,
                                modifier = Modifier.padding(innerPadding),
                            )
                        }

                        AppScreen.CAMERA -> {
                            CameraScreen(
                                onStartCamera = { generatedPreviewView ->
                                    startCamera(generatedPreviewView)
                                },
                                onTakePhoto = {
                                    takePhoto { savedUri ->
                                        userProfileVM.updatePhoto(savedUri.toString())
                                        currentScreen = AppScreen.EDIT_PROFILE
                                    }
                                },
                                onCancel = { currentScreen = AppScreen.EDIT_PROFILE },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        AppScreen.OTHER_PROFILE -> {
                            // type = 1 (Other profile)
                            UserProfileScreen(
                                type = 1,
                                modifier = Modifier.padding(innerPadding),
                                viewModel = userProfileVM
                            )
                        }

                        AppScreen.RECIPE_PROPOSAL -> {
                            // Placeholder per la pagina Recipe
                            SingleRecipeScreen(
                                viewModel = SingleRecipeViewModel(),
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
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
                userProfileVM.updatePhoto(pickedUri.toString())
            }
        }
    }

    private fun openGallery() {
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
                    it.setSurfaceProvider(surfaceProvider.surfaceProvider)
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
                    val msg = "Photo capture succeeded: ${output.savedUri}"
                    Toast.makeText(baseContext, msg, Toast.LENGTH_SHORT).show()
                    Log.d(TAG, msg)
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
        )
        { permissions ->
            // Handle Permission granted/rejected
            var permissionGranted = true
            permissions.entries.forEach {
                if (it.key in REQUIRED_PERMISSIONS && it.value == false)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    showEditIcon: Boolean,
    onEditClick: () -> Unit = {},
    showBackIcon: Boolean = false,
    onBackClick: () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = "LetMeCook",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        },
        navigationIcon = {
            if (showBackIcon) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        },
        actions = {
            if (showEditIcon) {
                IconButton(onClick = onEditClick) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
fun NavBar(
    modifier: Modifier = Modifier,
    onGoToOwnProfile: () -> Unit,
    onGoToOtherProfile: () -> Unit,
    onGoToRecipe: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        CustomButton("GoToOwnProfile", onClick = onGoToOwnProfile)
        CustomButton("GoToOtherProfile", onClick = onGoToOtherProfile)
        CustomButton("ViewRecipeProposal", onClick = onGoToRecipe)
    }
}

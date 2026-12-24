package com.ziademad.in_time.ui.utils.image_picker

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.material.card.MaterialCardView
import com.yalantis.ucrop.UCrop
import com.ziademad.in_time.R
import java.io.File
import java.io.IOException

class ImagePicker(
    private val activity: ComponentActivity,
    private val onImageSelected: (SelectedImage) -> Unit
) {

    private var cameraUri: Uri? = null
    private var croppedFile: File? = null

    // ----------------------------------------------------
    // Setup Dialog
    // ----------------------------------------------------

    fun showImagePickerDialog() {

        val dialogView = activity.layoutInflater.inflate(R.layout.dialog_image_picker, null)

        val dialog = AlertDialog.Builder(activity).setView(dialogView).create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val openCameraButton = dialogView.findViewById<MaterialCardView>(R.id.openCamera)
        val openGalleryButton = dialogView.findViewById<MaterialCardView>(R.id.openGallery)

        openCameraButton.setOnClickListener {
            dialog.dismiss()
            checkCameraPermission()
        }

        openGalleryButton.setOnClickListener {
            dialog.dismiss()
            openGallery()
        }

        dialog.show()
    }

    // ----------------------------------------------------
    // Camera Permission
    // ----------------------------------------------------

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }

            else -> {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private val requestCameraPermissionLauncher = activity
        .registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                openCamera()
            } else {
                showMessage("Permission not Allowed")
            }
        }

    // ----------------------------------------------------
    // Open Camera
    // ----------------------------------------------------

    private fun openCamera() {
        try {
            val file = File.createTempFile("camera_image_", ".jpg", activity.cacheDir)
            cameraUri =
                FileProvider.getUriForFile(activity, "${activity.packageName}.file_provider", file)
            cameraLauncher.launch(cameraUri!!)
        } catch (e: Exception) {
            e.printStackTrace()
            showMessage("Unable to open camera")
        }
    }

    private val cameraLauncher = activity
        .registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->

            if (success) {
                cameraUri?.let { uri ->
                    startCrop(uri)
                }
            } else {
                showMessage("Camera cancelled")
            }
        }

    // ----------------------------------------------------
    // Open Gallery
    // ----------------------------------------------------

    private fun openGallery() {
        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private val galleryLauncher = activity
        .registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->

            uri?.let {
                startCrop(it)
            }
        }

    // ----------------------------------------------------
    // Cropping
    // ----------------------------------------------------

    private fun startCrop(sourceUri: Uri) {
        try {
            val destinationFile = File.createTempFile("cropped_image_", ".jpg", activity.cacheDir)
            croppedFile = destinationFile
            val destinationUri = Uri.fromFile(destinationFile)

            val options = UCrop.Options().apply {
                setCompressionFormat(Bitmap.CompressFormat.JPEG)
                setCompressionQuality(90)
                setShowCropFrame(true)
                setFreeStyleCropEnabled(true)
                setToolbarTitle("Crop Image")
            }

            UCrop.of(sourceUri, destinationUri).withOptions(options).start(activity, cropLauncher)

        } catch (e: Exception) {
            e.printStackTrace()
            showMessage("Unable to crop image")
        }
    }

    private val cropLauncher = activity
        .registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK) {
                val uri = result.data?.let {
                    UCrop.getOutput(it)
                }
                uri?.let {
                    handleCroppedImage(it)
                }
            } else if (result.resultCode == UCrop.RESULT_ERROR) {
                val error = result.data?.let {
                    UCrop.getError(it)
                }
                error?.printStackTrace()
                showMessage("Image cropping failed")
            }
        }

    private fun handleCroppedImage(uri: Uri) {
        try {
            val bitmap = getBitmapFromUri(uri)
            val file = croppedFile ?: throw IOException("Image file not found")
            val selectedImage = SelectedImage(bitmap = bitmap, file = file, uri = uri)
            onImageSelected(selectedImage)
        } catch (e: Exception) {
            e.printStackTrace()
            showMessage("Unable to load image")
        }
    }

    private fun getBitmapFromUri(uri: Uri): Bitmap {
        return activity.contentResolver.openInputStream(uri)?.use { inputStream ->
            BitmapFactory.decodeStream(inputStream)
        } ?: throw IOException("Unable to open image stream")
    }

    // ----------------------------------------------------
    // Delete
    // ----------------------------------------------------

    fun deleteSelectedImage() {
        cameraUri = null
        croppedFile = null
    }

    private fun showMessage(message: String) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
    }
}
package com.ziademad.in_time.ui.utils.image_picker

import android.graphics.Bitmap
import android.net.Uri
import java.io.File

data class SelectedImage(val bitmap: Bitmap, val file: File, val uri: Uri)
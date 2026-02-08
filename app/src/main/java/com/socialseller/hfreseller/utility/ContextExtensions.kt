package com.socialseller.hfreseller.utility


import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.net.toUri
import com.socialseller.hfreseller.R
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

fun Context.isAppInstalled(packageName: String): Boolean {
    return try {
        packageManager.getApplicationInfo(packageName, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}

fun String?.addImageBaseUrl() = this.toString()

fun Context.shareData(msg: String, subject: String, packageName: String) {
    if (NetworkUtils.isNetworkAvailable(context = this)) {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/*"
        intent.putExtra(Intent.EXTRA_TEXT, msg)
        if (subject.isNotEmpty())
            intent.putExtra(Intent.EXTRA_SUBJECT, subject)
        else
            intent.setPackage(packageName)
        if (intent.resolveActivity(
                packageManager
            ) == null
        ) {
            ToastUtil.showWarningToast(this,"Please install whatsapp first.")
            return
        }
        //startActivity(intent)
        startActivity(Intent.createChooser(intent, "Share Via"))
    } else
        ToastUtil.showWarningToast(this,this.getString(R.string.check_network))
}


fun Context.saveBitmapImage(bitmap: Bitmap, filename: String): String? {
    val values = ContentValues()
    values.put(MediaStore.Images.Media.MIME_TYPE, "image/png")

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        try {
            values.put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            values.put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + File.separator + this.getString(R.string.app_name)
            )
            values.put(MediaStore.Images.Media.IS_PENDING, true)
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                val outputStream = contentResolver.openOutputStream(uri)
                if (outputStream != null) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                    outputStream.close()
                }
                values.put(MediaStore.Images.Media.IS_PENDING, false)
                contentResolver.update(uri, values, null, null)
                return uri.toString()
            } else return null
        } catch (e: Exception) {
            return null
        }
    } else {
        try {
            val imageFileFolder = File(
                Environment.getExternalStorageDirectory()
                    .toString() + File.separator + this.getString(R.string.app_name)
            )
            if (!imageFileFolder.exists())
                imageFileFolder.mkdirs()
            val imageFile = File(imageFileFolder, filename)
            val outputStream: OutputStream = FileOutputStream(imageFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            outputStream.close()
            values.put(MediaStore.Images.Media.DATA, imageFile.absolutePath)
            contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            return imageFile.toUri().toString()
        } catch (e: Exception) {
            return null
        }
    }
}

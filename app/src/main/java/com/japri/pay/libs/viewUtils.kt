package com.japri.pay.libs

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.view.View
import androidx.core.animation.doOnEnd
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

fun expand(view: View) {
    view.measure(
        View.MeasureSpec.makeMeasureSpec((view.parent as View).width, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.UNSPECIFIED
    )
    val targetHeight = view.measuredHeight

    view.layoutParams.height = 0
    view.visibility = View.VISIBLE

    val animator = ValueAnimator.ofInt(0, targetHeight)
    animator.addUpdateListener {
        val value = it.animatedValue as Int
        view.layoutParams.height = value
        view.requestLayout()
    }
    animator.duration = 300
    animator.start()
}

fun collapse(view: View) {
    val initialHeight = view.measuredHeight

    val animator = ValueAnimator.ofInt(initialHeight, 0)
    animator.addUpdateListener {
        val value = it.animatedValue as Int
        view.layoutParams.height = value
        view.requestLayout()
    }

    animator.duration = 300
    animator.start()
    animator.doOnEnd {
        view.visibility = View.GONE
    }
}
fun rotateArrow(view: View, fromDegrees: Float, toDegrees: Float) {
    val animator = ObjectAnimator.ofFloat(view, View.ROTATION,
        fromDegrees, toDegrees)
    animator.duration = 300
    animator.start()
}
fun Context.saveBitmapAsPdf(bitmap: Bitmap,name:String): File {
    val pdfDocument = PdfDocument()

    val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1).create()
    val page = pdfDocument.startPage(pageInfo)
    val canvas = page.canvas
    canvas.drawBitmap(bitmap, 0f, 0f, null)
    pdfDocument.finishPage(page)
    val file = File(getExternalFilesDir(null), "${name}.pdf")
    pdfDocument.writeTo(FileOutputStream(file))
    pdfDocument.close()
    return file
}

fun Context.openPdfFile(file: File) {
    val uri = FileProvider.getUriForFile(
        this,
        "${packageName}.provider", // Pastikan cocok dengan AndroidManifest
        file
    )

    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        flags = Intent.FLAG_ACTIVITY_NO_HISTORY or
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
    }

    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        showToast("Tidak ada aplikasi untuk membuka PDF",false)
    }
}
fun getBitmapFromView(view: View): Bitmap {
    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val bgDrawable = view.background
    if (bgDrawable != null) {
        bgDrawable.draw(canvas)
    } else {
        canvas.drawColor(Color.WHITE) // atau transparan
    }
    view.draw(canvas)
    return bitmap
}

fun Context.saveBitmapToCache(bitmap: Bitmap): Uri {
    val cachePath = File(cacheDir, "images")
    cachePath.mkdirs()
    val file = File(cachePath, "shared_image.png")
    val stream = FileOutputStream(file)
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
    stream.close()
    return FileProvider.getUriForFile(this, "$packageName.provider", file)
}

fun Context.shareImage(imageUri: Uri) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, imageUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    startActivity(Intent.createChooser(intent, "Bagikan gambar via"))
}
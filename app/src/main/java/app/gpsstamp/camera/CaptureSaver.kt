package app.gpsstamp.camera

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.core.content.ContextCompat
import app.gpsstamp.stamp.StampData
import app.gpsstamp.stamp.StampRenderer
import java.time.ZoneId

/** Take a photo, rotate it upright, draw the stamp, save to Pictures/GpsStamp. */
object CaptureSaver {

    fun capture(
        context: Context,
        imageCapture: ImageCapture,
        fix: app.gpsstamp.location.Fix?,
        onDone: (Result<Uri>) -> Unit,
    ) {
        imageCapture.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    // Do the heavy work off the main thread.
                    Thread {
                        val result = runCatching {
                            val upright = image.use { upright(it.toBitmap(), it.imageInfo.rotationDegrees) }
                            val now = System.currentTimeMillis()
                            val data = StampData(
                                takenAtUtcMillis = now,
                                zoneId = ZoneId.systemDefault().id,
                                lat = fix?.lat,
                                lng = fix?.lng,
                                accuracyMeters = fix?.accuracyMeters,
                            )
                            val stamped = StampRenderer.render(upright, data)
                            upright.recycle()
                            val uri = save(context, stamped, now)
                            stamped.recycle()
                            uri
                        }
                        ContextCompat.getMainExecutor(context).execute { onDone(result) }
                    }.start()
                }

                override fun onError(e: ImageCaptureException) {
                    onDone(Result.failure(e))
                }
            },
        )
    }

    private fun upright(src: Bitmap, degrees: Int): Bitmap {
        if (degrees == 0) return src
        val m = Matrix().apply { postRotate(degrees.toFloat()) }
        val rotated = Bitmap.createBitmap(src, 0, 0, src.width, src.height, m, true)
        if (rotated !== src) src.recycle()
        return rotated
    }

    private fun save(context: Context, bitmap: Bitmap, takenAtMillis: Long): Uri {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "GPS_$takenAtMillis.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.DATE_TAKEN, takenAtMillis)
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/GpsStamp")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Could not create the image entry")
        try {
            resolver.openOutputStream(uri)!!.use { out ->
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)) { "JPEG write failed" }
            }
            if (Build.VERSION.SDK_INT >= 29) {
                val done = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
                resolver.update(uri, done, null, null)
            }
        } catch (t: Throwable) {
            resolver.delete(uri, null, null)
            throw t
        }
        return uri
    }
}

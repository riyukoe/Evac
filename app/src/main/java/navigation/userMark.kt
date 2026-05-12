package navigation

import android.graphics.Bitmap
import android.graphics.Bitmap.createBitmap
import android.graphics.Canvas
import android.graphics.Paint
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory

fun createUserMarker(): BitmapDescriptor {
    val size = 48
    val bitmap = createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Outer white circle
    val outerPaint = Paint().apply {
        color = android.graphics.Color.WHITE
        isAntiAlias = true
    }
    canvas.drawCircle(size / 2f, size / 2f, size / 2f, outerPaint)

    // Inner blue circle
    val innerPaint = Paint().apply {
        color = android.graphics.Color.rgb(66, 133, 244) // Google Maps blue
        isAntiAlias = true
    }
    canvas.drawCircle(size / 2f, size / 2f, size / 2.8f, innerPaint)

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}
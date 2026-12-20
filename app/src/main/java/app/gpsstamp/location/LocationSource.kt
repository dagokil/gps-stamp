package app.gpsstamp.location

import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class Fix(val lat: Double, val lng: Double, val accuracyMeters: Float, val timeMillis: Long)

/** Fixes older than this are treated as "no fix" (see architecture.md). */
const val MAX_FIX_AGE_MS = 30_000L

class LocationSource(context: Context) {
    private val client = LocationServices.getFusedLocationProviderClient(context)

    /** Emits a Fix, or null while there is no usable fix. Needs location permission granted. */
    @SuppressLint("MissingPermission")
    fun updates(): Flow<Fix?> = callbackFlow {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2_000L)
            .setMinUpdateIntervalMillis(1_000L)
            .build()
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val l = result.lastLocation ?: return
                trySend(Fix(l.latitude, l.longitude, l.accuracy, l.time))
            }
        }
        trySend(null)
        client.requestLocationUpdates(request, callback, Looper.getMainLooper())
        awaitClose { client.removeLocationUpdates(callback) }
    }
}

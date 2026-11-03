package com.poortube.data.clock

import android.content.Context
import com.lyft.kronos.AndroidClockFactory
import com.lyft.kronos.KronosClock
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class RealtimeClockSnapshot(
    val currentTimeMs: Long,
    val timeFormatted: String, // e.g. "20:45:12"
    val dateFormatted: String, // e.g. "Selasa, 3 Nov"
    val currentHour: Int,
    val currentMinute: Int,
    val currentSecond: Int,
    val isNtpSynchronized: Boolean
)

class RealtimeClockManager(context: Context) {
    private val clock: KronosClock = AndroidClockFactory.createKronosClock(context.applicationContext)
    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private val dateFormatter = SimpleDateFormat("EEEE, d MMM", Locale("id", "ID"))

    init {
        // Start background NTP synchronization
        clock.syncInBackground()
    }

    fun getCurrentTimeMs(): Long {
        return clock.getCurrentTimeMs()
    }

    fun isNtpSynchronized(): Boolean {
        return clock.getCurrentNtpTimeMs() != null
    }

    fun getSnapshot(): RealtimeClockSnapshot {
        val timeMs = clock.getCurrentTimeMs()
        val calendar = Calendar.getInstance().apply { timeInMillis = timeMs }
        val date = Date(timeMs)

        return RealtimeClockSnapshot(
            currentTimeMs = timeMs,
            timeFormatted = timeFormatter.format(date),
            dateFormatted = dateFormatter.format(date),
            currentHour = calendar.get(Calendar.HOUR_OF_DAY),
            currentMinute = calendar.get(Calendar.MINUTE),
            currentSecond = calendar.get(Calendar.SECOND),
            isNtpSynchronized = isNtpSynchronized()
        )
    }

    // Ticks every second with high precision
    val liveClockFlow: Flow<RealtimeClockSnapshot> = flow {
        while (currentCoroutineContext().isActive) {
            emit(getSnapshot())
            delay(1000)
        }
    }
}

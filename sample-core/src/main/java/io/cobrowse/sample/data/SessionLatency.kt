package io.cobrowse.sample.data

import android.content.Context
import androidx.annotation.ColorRes
import io.cobrowse.Session
import io.cobrowse.sample.core.R
import java.text.DateFormat

/**
 * How responsive the connection of a Cobrowse.io session is, judging by its latency.
 */
enum class SessionLatency(@param:ColorRes @get:ColorRes val color: Int) {
    Unknown(R.color.sessionLatencyUnknown),
    Low(R.color.sessionLatencyLow),
    Medium(R.color.sessionLatencyMedium),
    High(R.color.sessionLatencyHigh);

    companion object {
        /**
         * Rates the latency of the session. It is unknown until the session is active and
         * the SDK has measured it.
         * @param metrics The latest metrics of the session, see [Session.metrics]
         */
        fun of(session: Session?, metrics: Session.Metrics?): SessionLatency {
            if (session?.isActive != true) return Unknown

            val milliseconds = metrics?.latency() ?: 0f
            return when {
                milliseconds <= 0f -> Unknown
                milliseconds <= 300f -> Low
                milliseconds <= 800f -> Medium
                else -> High
            }
        }
    }
}

/**
 * The round-trip time from the device to the Cobrowse.io server, for example "104 ms".
 */
fun Session.Metrics?.latencyText(context: Context): String {
    val milliseconds = this?.latency() ?: 0f
    return if (milliseconds > 0f) {
        context.getString(R.string.session_metrics_latency_value, milliseconds)
    } else {
        context.getString(R.string.session_metrics_no_value)
    }
}

/**
 * When the SDK last answered a probe of the agent.
 */
fun Session.Metrics?.lastAliveText(context: Context): String {
    val lastAlive = this?.lastAlive()
        ?: return context.getString(R.string.session_metrics_no_value)
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM).format(lastAlive)
}

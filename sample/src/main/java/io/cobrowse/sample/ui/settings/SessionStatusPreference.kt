package io.cobrowse.sample.ui.settings

import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder
import io.cobrowse.Session
import io.cobrowse.sample.R
import io.cobrowse.sample.data.SessionLatency

/**
 * Shows how responsive the current Cobrowse.io session is as a colored indicator, and
 * the session metrics in a popup when clicked.
 */
class SessionStatusPreference(context: Context, attrs: AttributeSet?) : Preference(context, attrs) {

    private val popup = SessionMetricsPopup(context)
    private var indicator: View? = null
    private var latency = SessionLatency.Unknown

    init {
        widgetLayoutResource = R.layout.preference_widget_session_status
    }

    /**
     * Shows the state of the given session.
     * @param metrics The latest metrics of the session, see [Session.metrics]
     */
    fun update(session: Session?, metrics: Session.Metrics?) {
        popup.update(session, metrics)

        val latency = SessionLatency.of(session, metrics)
        if (this.latency != latency) {
            this.latency = latency
            notifyChanged()
        }
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)

        indicator = holder.findViewById(R.id.session_status_indicator)?.also {
            it.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(context, latency.color))
            it.contentDescription = context.getString(latency.description)
        }
    }

    override fun onClick() {
        // A popup can't be anchored to a view of a row that was recycled
        indicator?.takeIf { it.isAttachedToWindow }?.let { popup.show(it) }
    }

    override fun onDetached() {
        popup.dismiss()
        indicator = null
        super.onDetached()
    }
}

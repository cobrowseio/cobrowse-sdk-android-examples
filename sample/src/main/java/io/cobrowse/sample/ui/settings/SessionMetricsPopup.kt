package io.cobrowse.sample.ui.settings

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import io.cobrowse.Session
import io.cobrowse.sample.R
import io.cobrowse.sample.data.lastAliveText
import io.cobrowse.sample.data.latencyText
import io.cobrowse.sample.databinding.PopupSessionMetricsBinding

/**
 * A popup with the network metrics of a Cobrowse.io session.
 */
class SessionMetricsPopup(private val context: Context) {

    private val binding = PopupSessionMetricsBinding.inflate(LayoutInflater.from(context))

    private val window = PopupWindow(
        binding.root,
        context.resources.getDimensionPixelSize(R.dimen.session_metrics_popup_width),
        ViewGroup.LayoutParams.WRAP_CONTENT,
        true
    ).apply {
        setBackgroundDrawable(
            ContextCompat.getDrawable(context, R.drawable.session_metrics_popup_background))
        elevation = 8 * context.resources.displayMetrics.density
    }

    init {
        update(null, null)
    }

    /**
     * Shows the metrics of the given session.
     * @param metrics The latest metrics of the session, see [Session.metrics]
     */
    fun update(session: Session?, metrics: Session.Metrics?) {
        val isActive = session?.isActive == true
        binding.sessionMetricsNoActiveSession.isVisible = !isActive
        binding.sessionMetricsValues.isVisible = isActive
        binding.sessionMetricsLatency.text = metrics.latencyText(context)
        binding.sessionMetricsLastUpdated.text = metrics.lastAliveText(context)
    }

    fun show(anchor: View) {
        window.showAsDropDown(anchor, 0, 0, Gravity.END)
    }

    fun dismiss() {
        window.dismiss()
    }
}

package com.solsticehallelujah.widget

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        WidgetUpdater.updateAll(this)
        WidgetRefreshScheduler.ensureScheduled(this)
        bindCountdown()

        findViewById<Button>(R.id.refresh_widget).setOnClickListener {
            WidgetUpdater.updateAll(this)
            WidgetRefreshScheduler.ensureScheduled(this)
            bindCountdown()
        }

        findViewById<Button>(R.id.open_web).setOnClickListener {
            val url = getString(R.string.web_app_url)
            if (url.startsWith("https://")) {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        bindCountdown()
        WidgetUpdater.updateAll(this)
    }

    private fun bindCountdown() {
        val days = SolsticeMath.daysUntilSolstice()
        val solstice = SolsticeMath.nextWinterSolstice()
        val sun = PescaderoSun.timesFor()
        val dateFmt = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())

        findViewById<TextView>(R.id.days_number).text = days.toString()
        findViewById<TextView>(R.id.days_label).text = when {
            days == 0 -> getString(R.string.solstice_day)
            days == 1 -> getString(R.string.day_left)
            else -> getString(R.string.days_left)
        }
        findViewById<TextView>(R.id.sunrise_time).text =
            sun.sunriseMs?.let(PescaderoSun::formatTime) ?: "—"
        findViewById<TextView>(R.id.sunset_time).text =
            sun.sunsetMs?.let(PescaderoSun::formatTime) ?: "—"
        findViewById<TextView>(R.id.solstice_date).text = dateFmt.format(solstice.time)
        // In-app preview always shows the extra rows (home-screen 2x2 hides them).
        findViewById<View>(R.id.sun_row).visibility = View.VISIBLE
        findViewById<View>(R.id.location_label).visibility = View.VISIBLE
        findViewById<View>(R.id.solstice_date).visibility = View.VISIBLE
    }
}

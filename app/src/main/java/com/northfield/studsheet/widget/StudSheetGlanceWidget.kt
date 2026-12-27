package com.northfield.studsheet.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.studsheet.MainActivity
import com.northfield.studsheet.R
import com.northfield.studsheet.data.local.StudSheetDatabase
import com.northfield.studsheet.data.local.StudSheetPreferences
import com.northfield.studsheet.data.repository.StudSheetRepository
import com.northfield.studsheet.domain.JobTakeoffEngine
import java.util.Locale

data class WidgetTakeoffSnapshot(
    val jobName: String,
    val roomCount: Int,
    val sheets: Int,
    val mudGallons: Double,
    val studs: Int,
)

class StudSheetGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val db = StudSheetDatabase.getInstance(context)
        val prefs = StudSheetPreferences(context)
        val repo = StudSheetRepository(db, prefs)
        val activeJobId = repo.ensureSeededAndGetActiveJobId()
        val job = repo.getAllJobsOnce().firstOrNull { it.id == activeJobId }
        val rooms = repo.getRoomsForJobOnce(activeJobId)
        val summary = JobTakeoffEngine.calculateJob(
            jobId = activeJobId,
            jobName = job?.name ?: "StudSheet Takeoff",
            clientName = job?.clientName.orEmpty(),
            rooms = rooms,
        )
        val snapshot = WidgetTakeoffSnapshot(
            jobName = summary.jobName,
            roomCount = summary.roomResults.size,
            sheets = summary.totalSheets,
            mudGallons = summary.totalMudGallons,
            studs = summary.totalStuds,
        )

        val headerText = context.getString(R.string.widget_header_rooms, snapshot.roomCount)
        val sheetsLbl = context.getString(R.string.metric_sheets)
        val mudLbl = context.getString(R.string.widget_mud_short)
        val studsLbl = context.getString(R.string.metric_studs)

        provideContent {
            GlanceTheme {
                WidgetCardContent(snapshot, headerText, sheetsLbl, mudLbl, studsLbl)
            }
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(StudSheetGlanceWidget::class.java)
                val widget = StudSheetGlanceWidget()
                ids.forEach { glanceId ->
                    widget.update(context, glanceId)
                }
            }
        }
    }
}

@Composable
private fun WidgetCardContent(
    snapshot: WidgetTakeoffSnapshot,
    headerText: String,
    sheetsLbl: String,
    mudLbl: String,
    studsLbl: String,
) {
    val bgColor = ColorProvider(Color(0xFF111821))
    val accentBlue = ColorProvider(Color(0xFF6FA8FF))
    val textPrimary = ColorProvider(Color(0xFFF0F4F8))
    val textSecondary = ColorProvider(Color(0xFFB8C5D6))
    val cellBg = ColorProvider(Color(0xFF1A2431))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgColor)
            .cornerRadius(16.dp)
            .padding(12.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = headerText,
            style = TextStyle(
                color = accentBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(2.dp))
        Text(
            text = snapshot.jobName,
            maxLines = 1,
            style = TextStyle(
                color = textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            WidgetMetricTile(
                label = sheetsLbl,
                value = "${snapshot.sheets}",
                bg = cellBg,
                labelColor = textSecondary,
                valueColor = textPrimary,
                modifier = GlanceModifier.defaultWeight(),
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
            val mudLabel = String.format(Locale.US, "%.1f gal", snapshot.mudGallons)
            WidgetMetricTile(
                label = mudLbl,
                value = mudLabel,
                bg = cellBg,
                labelColor = textSecondary,
                valueColor = textPrimary,
                modifier = GlanceModifier.defaultWeight(),
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
            WidgetMetricTile(
                label = studsLbl,
                value = "${snapshot.studs}",
                bg = cellBg,
                labelColor = textSecondary,
                valueColor = textPrimary,
                modifier = GlanceModifier.defaultWeight(),
            )
        }
    }
}

@Composable
private fun WidgetMetricTile(
    label: String,
    value: String,
    bg: ColorProvider,
    labelColor: ColorProvider,
    valueColor: ColorProvider,
    modifier: GlanceModifier,
) {
    Column(
        modifier = modifier
            .background(bg)
            .cornerRadius(10.dp)
            .padding(vertical = 6.dp, horizontal = 8.dp),
    ) {
        Text(text = label, style = TextStyle(color = labelColor, fontSize = 10.sp))
        Text(
            text = value,
            style = TextStyle(color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Bold),
        )
    }
}

class StudSheetGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StudSheetGlanceWidget()
}

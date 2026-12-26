package rs.kalendar.ponedeljak;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
import java.util.*;

public class TodayWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        refresh(context);
    }

    static void refresh(Context c) {
        AppWidgetManager manager = AppWidgetManager.getInstance(c);
        int[] ids = manager.getAppWidgetIds(new ComponentName(c, TodayWidget.class));
        if (ids.length == 0) return;
        Calendar now = new GregorianCalendar();
        StringBuilder lines = new StringBuilder("Danas · ").append(android.text.format.DateFormat.format("dd.MM.", now));
        String holiday = Holidays.name(now);
        if (!holiday.isEmpty()) lines.append("\n").append(holiday);
        int count = 0;
        for (Entry e : Reminder.entries(c)) {
            if (e.diary() || !e.occurs(now) || e.done) continue;
            if (++count > 4) continue;
            lines.append("\n").append(e.timed() ? Entry.time(e.start) : "•").append(" ")
                    .append(e.title(now.get(Calendar.YEAR)).replace('\n',' '), 0, Math.min(45, e.title(now.get(Calendar.YEAR)).length()));
        }
        if (count == 0) lines.append("\nNema podsetnika");
        if (count > 4) lines.append("\n+ ").append(count-4);
        RemoteViews views = new RemoteViews(c.getPackageName(), R.layout.today);
        views.setTextViewText(R.id.today, lines);
        views.setOnClickPendingIntent(R.id.today, PendingIntent.getActivity(c, 0,
                new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
        manager.updateAppWidget(ids, views);
    }
}

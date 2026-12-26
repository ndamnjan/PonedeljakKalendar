package rs.kalendar.ponedeljak;

import android.app.*;
import android.content.*;
import android.os.Build;
import android.content.pm.PackageManager;
import java.util.*;

public class Reminder extends BroadcastReceiver {
    private static final String CHANNEL = "reminders";

    static SharedPreferences store(Context c) {
        return c.getSharedPreferences("planner", Context.MODE_PRIVATE);
    }

    static void save(Context c, Entry e) {
        String old = store(c).getString(e.id, null);
        if (old != null) schedule(c, Records.read(e.id, old), true);
        store(c).edit().putString(e.id, Records.encode(e)).apply();
        schedule(c, e, false);
    }

    static List<Entry> entries(Context c) {
        List<Entry> list = new ArrayList<>();
        for (Map.Entry<String, ?> row : store(c).getAll().entrySet()) {
            list.add(Records.read(row.getKey(), row.getValue().toString()));
        }
        Collections.sort(list, (a,b) -> Integer.compare(a.start, b.start));
        return list;
    }

    static void schedule(Context c, Entry e, boolean remove) {
        if (!e.timed()) return;
        AlarmManager manager = c.getSystemService(AlarmManager.class);
        for (int minutes : e.alerts) {
            long next = remove ? -1 : e.next(System.currentTimeMillis(), minutes);
            Intent intent = new Intent(c, Reminder.class).setAction(e.id)
                    .putExtra("minutes", minutes).putExtra("when", next + minutes * 60000L);
            PendingIntent pending = PendingIntent.getBroadcast(c, minutes, intent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            if (next < 0) manager.cancel(pending);
            else manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending);
        }
    }

    @Override public void onReceive(Context c, Intent intent) {
        String action = intent.getAction();
        for (Entry e : entries(c)) {
            if (!e.timed()) continue;
            if (e.id.equals(action)) {
                Calendar when = new GregorianCalendar();
                when.setTimeInMillis(intent.getLongExtra("when", System.currentTimeMillis()));
                if (!e.done && e.occurs(when) && e.alerts.contains(intent.getIntExtra("minutes", 0)))
                    notifyUser(c, e, when);
                // Other alarms for this entry may still be waiting for delivery.
                e.alerts.retainAll(Collections.singleton(intent.getIntExtra("minutes", 0)));
            } else if (action == null || !action.startsWith("android.intent.action.")) continue;
            schedule(c, e, false);
        }
        TodayWidget.refresh(c);
    }

    private void notifyUser(Context c, Entry e, Calendar when) {
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) return;
        NotificationManager manager = c.getSystemService(NotificationManager.class);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(new NotificationChannel(CHANNEL, "Podsetnici", NotificationManager.IMPORTANCE_HIGH));
            b = new Notification.Builder(c, CHANNEL);
        } else {
            b = new Notification.Builder(c).setDefaults(Notification.DEFAULT_ALL);
        }
        PendingIntent open = PendingIntent.getActivity(c, Entry.key(when), new Intent(c, MainActivity.class).putExtra("day", when.getTimeInMillis()), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        manager.notify(e.id, 0, b.setSmallIcon(R.drawable.calendar_icon).setContentTitle(e.title(when.get(Calendar.YEAR)))
                .setContentText(android.text.format.DateFormat.format("dd.MM. ", when) + e.range()).setContentIntent(open).setAutoCancel(true).build());
    }
}

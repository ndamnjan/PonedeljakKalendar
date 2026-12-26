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
        String data = e.date + ":" + e.start + ":" + e.end + ":" + e.rule + ":" + e.text;
        store(c).edit().putString(e.id, data).apply();
        schedule(c, e, false);
    }

    static List<Entry> entries(Context c) {
        List<Entry> list = new ArrayList<>();
        for (Map.Entry<String, ?> row : store(c).getAll().entrySet()) {
            String[] p = row.getValue().toString().split(":", 5);
            list.add(new Entry(row.getKey(), p[4], Integer.parseInt(p[0]), Integer.parseInt(p[1]),
                    Integer.parseInt(p[2]), Integer.parseInt(p[3])));
        }
        Collections.sort(list, (a,b) -> Integer.compare(a.start, b.start));
        return list;
    }

    static void schedule(Context c, Entry e, boolean remove) {
        if (e.diary()) return;
        AlarmManager manager = c.getSystemService(AlarmManager.class);
        Intent intent = new Intent(c, Reminder.class).setAction(e.id);
        PendingIntent pending = PendingIntent.getBroadcast(c, 0, intent, PendingIntent.FLAG_IMMUTABLE);
        long next = remove ? -1 : e.next(System.currentTimeMillis());
        if (next < 0) manager.cancel(pending);
        else manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending);
    }

    @Override public void onReceive(Context c, Intent intent) {
        String action = intent.getAction();
        for (Entry e : entries(c)) {
            if (e.diary()) continue;
            if (e.id.equals(action)) notifyUser(c, e);
            else if (action == null || !action.startsWith("android.intent.action.")) continue;
            schedule(c, e, false);
        }
    }

    private void notifyUser(Context c, Entry e) {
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
        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        manager.notify(e.id, 0, b.setSmallIcon(R.drawable.calendar_icon).setContentTitle(e.text)
                .setContentText(e.range()).setContentIntent(open).setAutoCancel(true).build());
    }
}

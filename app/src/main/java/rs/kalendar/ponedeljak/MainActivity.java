package rs.kalendar.ponedeljak;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private final Calendar day = new GregorianCalendar();
    private LinearLayout agenda;
    private TextView summary;
    private static final int NAVY = 0xff19365a;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) day.setTimeInMillis(state.getLong("day"));
        migrate();
        ScrollView page = new ScrollView(this);
        page.setBackgroundColor(0xfff4f7fb);
        page.setFitsSystemWindows(true);
        LinearLayout root = column();
        root.setPadding(dp(14), dp(12), dp(14), dp(24));
        page.addView(root);
        root.addView(label("Kalendar", 28));
        CalendarView calendar = new CalendarView(this);
        calendar.setFirstDayOfWeek(Calendar.MONDAY);
        calendar.setDate(day.getTimeInMillis(), false, true);
        root.addView(calendar, -1, dp(340));
        summary = label("", 18);
        root.addView(summary);
        LinearLayout actions = new LinearLayout(this);
        actions.addView(button("+ Dnevnik", v -> edit(-1)), weight());
        actions.addView(button("+ Podsetnik", v -> edit(9)), weight());
        root.addView(actions);
        agenda = column();
        root.addView(agenda);
        calendar.setOnDateChangeListener((view, y, m, d) -> {
            day.set(y, m, d);
            refresh();
            page.post(() -> page.smoothScrollTo(0, summary.getTop()));
        });
        setContentView(page);
        refresh();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putLong("day", day.getTimeInMillis());
        super.onSaveInstanceState(state);
    }

    private void migrate() {
        SharedPreferences old = getSharedPreferences("events", MODE_PRIVATE);
        for (Map.Entry<String, ?> item : old.getAll().entrySet()) {
            String key = item.getKey();
            if (!key.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) continue;
            int date = Integer.parseInt(key.replace("-", ""));
            int i = 0;
            for (String text : item.getValue().toString().split("\n")) {
                Reminder.save(this, new Entry(key + "-" + i++, text, date, -1, -1, 0));
            }
            old.edit().remove(key).apply();
        }
    }

    private String date() {
        return new SimpleDateFormat("EEEE, d. MMMM yyyy.", Locale.forLanguageTag("sr-Latn-RS")).format(day.getTime());
    }

    private void edit(int hour) {
        boolean diary = hour < 0;
        LinearLayout form = column();
        form.setPadding(dp(20), 0, dp(20), 0);
        EditText input = new EditText(this);
        input.setHint(diary ? "Kako je prošao dan?" : "Naziv podsetnika");
        input.setMinLines(diary ? 4 : 1);
        input.setGravity(Gravity.TOP);
        form.addView(input);
        int[] times = {hour*60, (hour+1)*60};
        Spinner repeat = new Spinner(this);
        if (!diary) {
            LinearLayout row = new LinearLayout(this);
            for (int i=0; i<2; i++) {
                final int index = i;
                String prefix = i == 0 ? "Od " : "Do ";
                Button pick = button(prefix + Entry.time(times[i]), v -> {
                    int t = times[index];
                    new TimePickerDialog(this, (picker, h, m) -> {
                        int minutes = h*60+m;
                        times[index] = index == 1 && minutes == 0 ? 1440 : minutes;
                        ((Button)v).setText(prefix + Entry.time(times[index]));
                    }, t/60%24, t%60, true).show();
                });
                row.addView(pick, weight());
            }
            form.addView(row);
            form.addView(label("Ponavljanje", 15));
            repeat.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, Entry.RULES));
            form.addView(repeat, -1, dp(48));
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(diary ? "Dnevnik" : "Novi podsetnik").setMessage(date())
                .setView(scroll).setNegativeButton("Otkaži", null).setPositiveButton("Sačuvaj", null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) {
                input.setError("Unesite tekst");
                return;
            }
            if (!diary && times[1] <= times[0]) {
                Toast.makeText(this, "Kraj mora biti posle početka. Za 24:00 izaberite 00:00.", Toast.LENGTH_LONG).show();
                return;
            }
            Reminder.save(this, new Entry(UUID.randomUUID().toString(), text, Entry.key(day),
                    diary ? -1 : times[0], diary ? -1 : times[1], diary ? 0 : repeat.getSelectedItemPosition()));
            dialog.dismiss();
            refresh();
            if (!diary && Build.VERSION.SDK_INT >= 33 &&
                    checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        });
    }

    private void refresh() {
        agenda.removeAllViews();
        List<Entry> today = new ArrayList<>();
        for (Entry e : Reminder.entries(this)) {
            if (e.occurs(day)) today.add(e);
        }
        int busy = Entry.busy(today);
        summary.setText(date() + "\nZauzeto " + Entry.time(busy) + " od 24:00");
        for (Entry e : today) if (e.diary()) agenda.addView(card(e));
        agenda.addView(label("Raspored", 20));
        agenda.addView(label("Dodirnite sat za novi termin. Zadržite unos za brisanje.", 13));
        for (int h=0; h<24; h++) {
            int hour = h;
            LinearLayout row = new LinearLayout(this);
            row.setBackgroundColor(0xffffffff);
            row.setMinimumHeight(dp(54));
            row.setOnClickListener(v -> edit(hour));
            TextView time = label(Entry.time(h*60), 14);
            row.addView(time, dp(62), -2);
            row.addView(new HourBar(hour, today), dp(6), -1);
            LinearLayout slots = column();
            row.addView(slots, weight());
            for (Entry e : today) {
                if (e.start < (h+1)*60 && e.end > h*60) {
                    TextView block = card(e);
                    if (e.start < h*60) {
                        block.setText("↳ " + e.text + " · do " + Entry.time(e.end));
                        block.setSingleLine();
                    }
                    block.setOnClickListener(v -> edit(hour));
                    slots.addView(block);
                }
            }
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.topMargin = dp(2);
            agenda.addView(row, params);
        }
        agenda.addView(label("24:00", 14));
    }

    // Each vertical strip represents exactly 60 minutes, including partial hours.
    private class HourBar extends View {
        private final Paint paint = new Paint();
        private final int offset;
        private final List<Entry> entries;

        HourBar(int hour, List<Entry> entries) {
            super(MainActivity.this);
            offset = hour * 60;
            this.entries = entries;
            paint.setColor(0xff275cab);
        }

        @Override protected void onDraw(Canvas canvas) {
            canvas.drawColor(0xffe6edf5);
            float scale = getHeight() / 60f;
            for (Entry e : entries) {
                if (e.end > offset && e.start < offset + 60) {
                    canvas.drawRect(0, Math.max(0, e.start-offset)*scale,
                            getWidth(), Math.min(60, e.end-offset)*scale, paint);
                }
            }
        }
    }

    private TextView card(Entry e) {
        String heading = e.diary() ? "Dnevnik" : e.range() + (e.rule == 0 ? "" : " · " + Entry.RULES[e.rule]);
        TextView view = label(heading + "\n" + e.text, 15);
        view.setBackgroundColor(e.diary() ? 0xffffeddc : 0xffd9e8ff);
        view.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this).setMessage(e.rule == 0 ? "Obrisati ovaj unos?" : "Obrisati celu seriju podsetnika?")
                    .setNegativeButton("Otkaži", null).setPositiveButton("Obriši", (d,w) -> {
                        Reminder.store(this).edit().remove(e.id).apply();
                        Reminder.schedule(this, e, true);
                        refresh();
                    }).show();
            return true;
        });
        return view;
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout.LayoutParams weight() { return new LinearLayout.LayoutParams(0,-2,1); }

    private TextView label(String text, int size) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(size);
        v.setTextColor(NAVY);
        if (size >= 18) v.setTypeface(null, Typeface.BOLD);
        v.setPadding(dp(8), dp(9), dp(8), dp(9));
        return v;
    }

    private Button button(String text, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(text);
        b.setOnClickListener(listener);
        return b;
    }

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
}

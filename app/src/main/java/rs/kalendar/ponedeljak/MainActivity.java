package rs.kalendar.ponedeljak;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private CalendarView calendar;
    private TextView selectedLabel;
    private LinearLayout eventsBox;
    private SharedPreferences prefs;
    private long selectedDate;
    private final SimpleDateFormat keyFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private final SimpleDateFormat displayFormat = new SimpleDateFormat("EEEE, d. MMMM yyyy.", new Locale("sr", "RS"));

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("events", MODE_PRIVATE);
        selectedDate = dateOnly(Calendar.getInstance()).getTimeInMillis();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(12));
        root.setBackgroundColor(Color.rgb(250,250,250));

        TextView title = new TextView(this);
        title.setText("Kalendar");
        title.setTextSize(30);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(35,35,35));
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Nedelja počinje ponedeljkom");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setPadding(0, dp(3), 0, dp(12));
        root.addView(subtitle);

        calendar = new CalendarView(this);
        calendar.setFirstDayOfWeek(Calendar.MONDAY);
        calendar.setDate(selectedDate, false, true);
        root.addView(calendar, new LinearLayout.LayoutParams(-1, dp(330)));

        selectedLabel = new TextView(this);
        selectedLabel.setTextSize(18);
        selectedLabel.setTypeface(null, Typeface.BOLD);
        selectedLabel.setTextColor(Color.rgb(35,35,35));
        selectedLabel.setPadding(0, dp(16), 0, dp(8));
        root.addView(selectedLabel);

        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView eventsTitle = new TextView(this);
        eventsTitle.setText("Događaji");
        eventsTitle.setTextSize(20);
        eventsTitle.setTypeface(null, Typeface.BOLD);
        eventsTitle.setTextColor(Color.rgb(35,35,35));
        heading.addView(eventsTitle, new LinearLayout.LayoutParams(0, -2, 1));
        Button add = new Button(this);
        add.setText("+ Dodaj");
        add.setOnClickListener(v -> addEvent());
        heading.addView(add);
        root.addView(heading);

        ScrollView scroll = new ScrollView(this);
        eventsBox = new LinearLayout(this);
        eventsBox.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(eventsBox);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        calendar.setOnDateChangeListener((view, year, month, day) -> {
            Calendar c = Calendar.getInstance();
            c.set(year, month, day, 0, 0, 0);
            c.set(Calendar.MILLISECOND, 0);
            selectedDate = c.getTimeInMillis();
            refreshEvents();
        });
        setContentView(root);
        refreshEvents();
    }

    private void addEvent() {
        EditText input = new EditText(this);
        input.setHint("Naziv događaja");
        new AlertDialog.Builder(this)
            .setTitle("Novi događaj")
            .setMessage(displayFormat.format(new Date(selectedDate)))
            .setView(input)
            .setNegativeButton("Otkaži", null)
            .setPositiveButton("Sačuvaj", (d, w) -> {
                String name = input.getText().toString().trim();
                if (!name.isEmpty()) {
                    String k = keyFormat.format(new Date(selectedDate));
                    String old = prefs.getString(k, "");
                    prefs.edit().putString(k, old.isEmpty() ? name : old + "\n" + name).apply();
                    refreshEvents();
                }
            }).show();
    }

    private void refreshEvents() {
        selectedLabel.setText(capitalize(displayFormat.format(new Date(selectedDate))));
        eventsBox.removeAllViews();
        String value = prefs.getString(keyFormat.format(new Date(selectedDate)), "");
        if (value.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Nema događaja za ovaj dan.");
            empty.setTextSize(15);
            empty.setTextColor(Color.GRAY);
            empty.setPadding(0, dp(16), 0, dp(16));
            eventsBox.addView(empty);
            return;
        }
        String[] items = value.split("\n");
        for (int i=0; i<items.length; i++) {
            final int index = i;
            TextView item = new TextView(this);
            item.setText("•  " + items[i]);
            item.setTextSize(16);
            item.setTextColor(Color.rgb(45,45,45));
            item.setPadding(dp(12), dp(12), dp(8), dp(12));
            item.setBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(6);
            eventsBox.addView(item, lp);
            item.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this).setMessage("Obrisati ovaj događaj?")
                    .setNegativeButton("Ne", null)
                    .setPositiveButton("Obriši", (dialog, which) -> {
                        ArrayList<String> list = new ArrayList<>(Arrays.asList(items));
                        list.remove(index);
                        String k = keyFormat.format(new Date(selectedDate));
                        SharedPreferences.Editor e = prefs.edit();
                        if (list.isEmpty()) e.remove(k);
                        else e.putString(k, String.join("\n", list));
                        e.apply();
                        refreshEvents();
                    }).show();
                return true;
            });
        }
        TextView hint = new TextView(this);
        hint.setText("Zadrži prst na događaju da ga obrišeš.");
        hint.setTextSize(12);
        hint.setTextColor(Color.GRAY);
        hint.setPadding(0, dp(8), 0, dp(8));
        eventsBox.addView(hint);
    }

    private Calendar dateOnly(Calendar source) {
        Calendar c = (Calendar) source.clone();
        c.set(Calendar.HOUR_OF_DAY,0); c.set(Calendar.MINUTE,0);
        c.set(Calendar.SECOND,0); c.set(Calendar.MILLISECOND,0);
        return c;
    }
    private String capitalize(String s) { return s.substring(0,1).toUpperCase(new Locale("sr","RS")) + s.substring(1); }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
}
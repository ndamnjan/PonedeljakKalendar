package rs.kalendar.ponedeljak;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.provider.ContactsContract;
import android.net.Uri;
import java.io.*;
import org.json.JSONObject;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private final Calendar day = new GregorianCalendar();
    private LinearLayout agenda, monthGrid;
    private final Calendar month = new GregorianCalendar();
    private TextView monthTitle;
    private ScrollView page;
    private TextView summary;
    private int NAVY = 0xff19365a, surface = Color.WHITE;
    private boolean dark;
    private SharedPreferences settings;
    private Runnable afterAuth;
    private Dialog privateDialog;

    private void secure(Dialog dialog) {
        if (!locked()) return;
        privateDialog = dialog;
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
    }

    @Override protected void onStop() {
        if (privateDialog != null) {
            privateDialog.dismiss();
            privateDialog = null;
        }
        super.onStop();
    }

    private Button contactButton;
    private String contact, contactName;
    private float downX, downY;
    private final Handler clock = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        public void run() {
            for (int i=0; i<agenda.getChildCount(); i++) agenda.getChildAt(i).invalidate();
            clock.postDelayed(this, 60000 - System.currentTimeMillis()%60000);
        }
    };

    @Override public void onCreate(Bundle state) {
        settings = getSharedPreferences("options", MODE_PRIVATE);
        dark = settings.getBoolean("dark", false);
        if (dark) {
            setTheme(android.R.style.Theme_Material_NoActionBar);
            NAVY = 0xffe4edff;
            surface = 0xff1c293a;
        }
        super.onCreate(state);
        if (locked()) getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        day.setTimeInMillis(getIntent().getLongExtra("day", System.currentTimeMillis()));
        if (state != null) day.setTimeInMillis(state.getLong("day"));
        day.set(Calendar.HOUR_OF_DAY, 12);
        migrate();
        page = new ScrollView(this);
        page.setBackgroundColor(dark ? 0xff101a26 : 0xfff4f7fb);
        page.setFitsSystemWindows(true);
        LinearLayout root = column();
        root.setPadding(dp(14), dp(12), dp(14), dp(24));
        page.addView(root);
        LinearLayout tools = new LinearLayout(this);
        tools.addView(button("Danas", v -> select(new GregorianCalendar())), weight());
        tools.addView(button("Nedelja", v -> week()), weight());
        tools.addView(button("Meni", v -> menu()), weight());
        root.addView(tools);
        root.addView(button("Crkveni kalendar", v -> churchCalendar()));
        month.setTimeInMillis(day.getTimeInMillis());
        month.set(Calendar.DAY_OF_MONTH, 1);
        LinearLayout navigation = new LinearLayout(this);
        Button prev = button("‹", v -> moveMonth(-1));
        prev.setContentDescription("Prethodni mesec");
        navigation.addView(prev, dp(48), dp(48));
        monthTitle = label("", 18);
        monthTitle.setGravity(Gravity.CENTER);
        navigation.addView(monthTitle, weight());
        Button next = button("›", v -> moveMonth(1));
        next.setContentDescription("Sledeći mesec");
        navigation.addView(next, dp(48), dp(48));
        root.addView(navigation);
        monthGrid = column();
        root.addView(monthGrid);
        root.addView(label("●  Kategorije     ◆  Praznik", 13));
        summary = label("", 18);
        root.addView(summary);
        LinearLayout actions = new LinearLayout(this);
        actions.addView(button("+ Dnevnik", v -> protect(() -> edit(-1))), weight());
        actions.addView(button("+ Podsetnik", v -> edit(-2)), weight());
        root.addView(actions);
        agenda = column();
        root.addView(agenda);
        setContentView(page);
        refresh();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putLong("day", day.getTimeInMillis());
        super.onSaveInstanceState(state);
    }

    private void moveMonth(int delta) {
        month.add(Calendar.MONTH, delta);
        renderMonth(Reminder.entries(this));
    }

    private void renderMonth(List<Entry> entries) {
        monthTitle.setText(new SimpleDateFormat("LLLL yyyy.", Locale.forLanguageTag("sr-Latn-RS"))
                .format(month.getTime()));
        monthGrid.removeAllViews();
        LinearLayout row = new LinearLayout(this);
        monthGrid.addView(row);
        for (String name : new String[]{"Po", "Ut", "Sr", "Če", "Pe", "Su", "Ne"}) {
            TextView header = label(name, 13);
            header.setPadding(0, 0, 0, 0);
            header.setGravity(Gravity.CENTER);
            row.addView(header, weight());
        }
        int offset = (month.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        int count = month.getActualMaximum(Calendar.DAY_OF_MONTH);
        int today = Entry.key(new GregorianCalendar());
        Calendar cursor = (Calendar) month.clone();
        for (int i = 0; i < ((offset + count + 6) / 7) * 7; i++) {
            if (i % 7 == 0) {
                row = new LinearLayout(this);
                monthGrid.addView(row);
            }
            int number = i - offset + 1;
            if (number < 1 || number > count) {
                row.addView(new Space(this), weight());
                continue;
            }
            cursor.set(Calendar.DAY_OF_MONTH, number);
            Set<Integer> colors = new LinkedHashSet<>();
            for (Entry e : entries) if (e.occurs(cursor) && (!e.diary() || !locked())) colors.add(e.type);
            String holiday = Holidays.name(cursor);
            boolean selected = Entry.key(cursor) == Entry.key(day);
            LinearLayout cell = column();
            cell.setGravity(Gravity.CENTER);
            cell.setBackgroundColor(selected ? 0xff19365a : surface);
            TextView digit = label(String.valueOf(number), 16);
            digit.setPadding(0, 0, 0, 0);
            digit.setGravity(Gravity.CENTER);
            if (selected) digit.setTextColor(Color.WHITE);
            if (today == Entry.key(cursor)) digit.setPaintFlags(digit.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
            cell.addView(digit);
            LinearLayout dots = new LinearLayout(this);
            dots.setGravity(Gravity.CENTER);
            for (int type : colors) {
                View dot = new View(this);
                android.graphics.drawable.GradientDrawable circle = new android.graphics.drawable.GradientDrawable();
                circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                circle.setColor(Entry.COLORS[type]);
                if (selected || dark) circle.setStroke(dp(1), Color.WHITE);
                dot.setBackground(circle);
                dots.addView(dot, dp(6), dp(6));
            }
            if (!holiday.isEmpty()) {
                View diamond = new View(this);
                diamond.setRotation(45);
                diamond.setBackgroundColor(0xffdf9330);
                dots.addView(diamond, dp(5), dp(5));
            }
            cell.addView(dots, -1, dp(10));
            cell.setSelected(selected);
            cell.setContentDescription(number + ". " + monthTitle.getText() + " " + holiday
                    + (colors.isEmpty() ? "" : ", ima unose"));
            cell.setOnClickListener(v -> {
                day.setTimeInMillis(month.getTimeInMillis());
                day.set(Calendar.DAY_OF_MONTH, number);
                refresh();
                page.post(() -> page.smoothScrollTo(0, summary.getTop()));
            });
            row.addView(cell, new LinearLayout.LayoutParams(0, dp(48), 1));
        }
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
        editor(hour, null, false, false);
    }

    private void editor(int hour, Entry old, boolean single, boolean task) {
        boolean diary = hour == -1;
        Calendar anchor = old == null || single ? (Calendar) day.clone() : Entry.calendar(old.date);
        Button dateButton = button("", v -> new DatePickerDialog(this, (picker,y,m,d) -> {
            anchor.set(y,m,d);
            ((Button)v).setText(shortDate(anchor));
        }, anchor.get(Calendar.YEAR), anchor.get(Calendar.MONTH), anchor.get(Calendar.DAY_OF_MONTH)).show());
        dateButton.setText(shortDate(anchor));
        LinearLayout form = column();
        form.setPadding(dp(20), 0, dp(20), 0);
        EditText input = new EditText(this);
        input.setHint(diary ? "Kako je prošao dan?" : "Naziv podsetnika");
        input.setMinLines(diary ? 4 : 1);
        input.setGravity(Gravity.TOP);
        form.addView(dateButton);
        form.addView(input);
        if (old != null) input.setText(old.text);
        Spinner category = new Spinner(this);
        EditText born = new EditText(this);
        born.setHint("Godina rođenja (opciono)");
        born.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        EditText alerts = new EditText(this);
        alerts.setHint("Minuti pre termina, npr. 0, 15, 60, 1440");
        alerts.setSingleLine();
        contact = old == null ? "" : old.contact;
        contactName = old == null ? "" : old.name;
        if (old != null && old.born > 0) born.setText(String.valueOf(old.born));
        CheckBox timed = new CheckBox(this);
        timed.setText("Dodaj satnicu");
        timed.setChecked(hour >= 0);
        int start = hour >= 0 ? hour : Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int[] times = {start*60, (start+1)*60};
        if (old != null && old.timed()) {
            times[0] = old.start;
            times[1] = old.end;
        }
        Spinner repeat = new Spinner(this);
        if (!diary) {
            category.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                    Arrays.copyOf(Entry.TYPES, 5)));
            category.setSelection(old != null ? old.type : task ? 4 : hour >= 0 ? 0 : 3);
            form.addView(category, -1, dp(48));
            form.addView(born);
            category.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(AdapterView<?> parent) {}
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    born.setVisibility(pos == 2 ? View.VISIBLE : View.GONE);
                    if (pos == 2 && old == null) repeat.setSelection(4);
                }
            });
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
            form.addView(timed);
            LinearLayout options = column();
            options.addView(row);
            options.addView(label("Obaveštenja u minutima pre termina. Prazno isključuje obaveštenja.", 14));
            alerts.setText(old != null && old.timed() ? android.text.TextUtils.join(", ", old.alerts) : "0");
            options.addView(alerts);
            LinearLayout presets = new LinearLayout(this);
            int[] offsets = {0,15,60,1440};
            String[] captions = {"Start", "15 m", "1 h", "1 dan"};
            for (int j=0; j<4; j++) {
                String n = String.valueOf(offsets[j]);
                presets.addView(button(captions[j], v -> {
                    String values = alerts.getText().toString().trim();
                    alerts.setText(values.isEmpty() ? n : values + ", " + n);
                }), weight());
            }
            options.addView(presets);
            options.setVisibility(timed.isChecked() ? View.VISIBLE : View.GONE);
            timed.setOnCheckedChangeListener((button, checked) ->
                    options.setVisibility(checked ? View.VISIBLE : View.GONE));
            form.addView(options);
            contactButton = button(contact.isEmpty() ? "Poveži kontakt" : contactName, v -> pickContact());
            form.addView(contactButton);
            form.addView(button("Ukloni vezu sa kontaktom", v -> {
                contact = contactName = "";
                contactButton.setText("Poveži kontakt");
            }));
            if (!single) {
                form.addView(label("Ponavljanje", 15));
                repeat.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, Entry.RULES));
                form.addView(repeat, -1, dp(48));
                if (old != null) repeat.setSelection(old.rule);
            }
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(diary ? "Dnevnik" : old == null ? "Novi unos" : "Izmeni unos")
                .setView(scroll).setNegativeButton("Otkaži", null).setPositiveButton("Sačuvaj", null).show();
        if (diary) secure(dialog);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) {
                input.setError("Unesite tekst");
                return;
            }
            if (timed.isChecked() && times[1] <= times[0]) {
                Toast.makeText(this, "Kraj mora biti posle početka. Za 24:00 izaberite 00:00.", Toast.LENGTH_LONG).show();
                return;
            }
            Entry e = new Entry(old == null || single ? UUID.randomUUID().toString() : old.id,
                    text, Entry.key(anchor), timed.isChecked() ? times[0] : diary ? -1 : -2,
                    timed.isChecked() ? times[1] : -1, diary || single ? 0 : repeat.getSelectedItemPosition());
            if (!diary) {
                e.type = category.getSelectedItemPosition();
                e.contact = contact;
                e.name = contactName;
                e.done = old != null && old.done && e.type == 4;
                e.alerts.clear();
                try {
                    if (e.type == 2 && born.length() > 0) {
                        e.born = Integer.parseInt(born.getText().toString());
                        if (e.born < 1 || e.born > anchor.get(Calendar.YEAR)) throw new IllegalArgumentException();
                    }
                    if (e.timed() && alerts.length() > 0)
                        for (String n : alerts.getText().toString().trim().split("[, ]+")) e.alerts.add(Integer.parseInt(n));
                    Records.validate(e);
                } catch (IllegalArgumentException ex) {
                    toast("Proverite godinu i najviše 10 obaveštenja (0–525600 minuta).");
                    return;
                }
            }
            if (single) skip(old);
            else if (old != null) e.skipped.addAll(old.skipped);
            Reminder.save(this, e);
            dialog.dismiss();
            if (old == null || single || old.date != e.date) select(anchor);
            else refresh();
            if (!e.alerts.isEmpty() && Build.VERSION.SDK_INT >= 33 &&
                    checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        });
    }

    private void refresh() {
        agenda.removeAllViews();
        List<Entry> today = new ArrayList<>();
        List<Entry> entries = Reminder.entries(this);
        renderMonth(entries);
        TodayWidget.refresh(this);
        for (Entry e : entries) {
            if (e.occurs(day)) today.add(e);
        }
        int busy = Entry.busy(today);
        summary.setText(date() + "\nZauzeto " + Entry.time(busy) + " od 24:00");
        String holiday = Holidays.name(day);
        if (!holiday.isEmpty()) agenda.addView(label("◆ " + holiday, 16));
        if (locked()) agenda.addView(button("Otvori dnevnik", v -> protect(() -> diaryList(today))));
        for (Entry e : today) if (!e.timed() && (!locked() || !e.diary())) agenda.addView(card(e));
        agenda.addView(button("+ Zadatak", v -> editor(-2, null, false, true)));
        agenda.addView(label("Raspored", 20));
        agenda.addView(label("Dodirnite sat za novi termin. Zadržite unos za opcije.", 13));
        for (int h=0; h<24; h++) {
            int hour = h;
            LinearLayout row = new LinearLayout(this) {
                @Override protected void dispatchDraw(Canvas canvas) {
                    super.dispatchDraw(canvas);
                    Calendar now = new GregorianCalendar();
                    if (Entry.key(day) == Entry.key(now) && hour == now.get(Calendar.HOUR_OF_DAY)) {
                        Paint red = new Paint();
                        red.setColor(0xffef3944);
                        red.setStrokeWidth(dp(2));
                        float y = Math.max(dp(1), getHeight()*now.get(Calendar.MINUTE)/60f);
                        canvas.drawLine(0, y, getWidth(), y, red);
                    }
                }
            };
            row.setBackgroundColor(surface);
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
                    paint.setColor(Entry.COLORS[e.type]);
                    canvas.drawRect(0, Math.max(0, e.start-offset)*scale,
                            getWidth(), Math.min(60, e.end-offset)*scale, paint);
                }
            }
        }
    }

    private TextView card(Entry e) {
        String heading = Entry.TYPES[e.type] + (e.timed() ? " · " + e.range() : "")
                + (e.rule == 0 ? "" : " · " + Entry.RULES[e.rule]);
        TextView view = label(heading + "\n" + (e.type == 4 ? e.done ? "☑ " : "☐ " : "")
                + e.title(day.get(Calendar.YEAR)) + (e.contact.isEmpty() ? "" : "\n↗ " + e.name), 15);
        view.setTextColor(Color.WHITE);
        view.setBackgroundColor(Entry.COLORS[e.type]);
        view.setOnClickListener(v -> actions(e));
        view.setOnLongClickListener(v -> { actions(e); return true; });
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
        b.setTextSize(13);
        b.setPadding(dp(4),0,dp(4),0);
        b.setText(text);
        b.setOnClickListener(listener);
        return b;
    }

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_LONG).show(); }

    private String shortDate(Calendar c) {
        return new SimpleDateFormat("dd.MM.yyyy.", Locale.US).format(c.getTime());
    }

    private void select(Calendar c) {
        day.setTimeInMillis(c.getTimeInMillis());
        month.setTimeInMillis(day.getTimeInMillis());
        month.set(Calendar.DAY_OF_MONTH, 1);
        refresh();
        page.post(() -> page.smoothScrollTo(0, summary.getTop()));
    }

    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            downX = e.getX();
            downY = e.getY();
        } else if (e.getAction() == MotionEvent.ACTION_UP) {
            float dx = e.getX() - downX;
            if (Math.abs(dx) > Math.max(dp(80), 2*Math.abs(e.getY()-downY))) {
                e.setAction(MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(e);
                day.add(Calendar.DATE, dx < 0 ? 1 : -1);
                select(day);
                return true;
            }
        }
        return super.dispatchTouchEvent(e);
    }

    @Override protected void onResume() {
        super.onResume();
        tick.run();
    }

    @Override protected void onPause() {
        clock.removeCallbacks(tick);
        super.onPause();
    }

    private void skip(Entry e) {
        e.skipped.add(Entry.key(day));
        Reminder.save(this, e);
    }

    private void actions(Entry e) {
        ArrayList<String> labels = new ArrayList<>();
        ArrayList<Runnable> choices = new ArrayList<>();
        if (!e.contact.isEmpty()) {
            labels.add("Otvori kontakt · " + e.name);
            choices.add(() -> {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(e.contact))); }
                catch (RuntimeException ex) { toast("Kontakt nije dostupan. Povežite ga ponovo."); }
            });
        }
        if (e.type == 4) {
            labels.add(e.done ? "Vrati među zadatke" : "Označi kao završeno");
            choices.add(() -> {
                Entry item = e;
                if (e.rule != 0) {
                    item = new Entry(UUID.randomUUID().toString(), e.text, Entry.key(day), e.start, e.end, 0);
                    item.type = 4;
                    item.contact = e.contact;
                    item.name = e.name;
                    item.alerts.clear();
                    item.alerts.addAll(e.alerts);
                    skip(e);
                }
                item.done = !e.done;
                Reminder.save(this, item);
                refresh();
            });
        }
        int hour = e.timed() ? e.start / 60 : e.start;
        if (e.rule != 0) {
            labels.add("Izmeni samo ovu pojavu");
            choices.add(() -> editor(hour, e, true, false));
            labels.add("Preskoči samo ovu pojavu");
            choices.add(() -> { skip(e); refresh(); });
        }
        labels.add(e.rule == 0 ? "Izmeni" : "Izmeni celu seriju");
        choices.add(() -> editor(hour, e, false, false));
        labels.add(e.rule == 0 ? "Obriši" : "Obriši celu seriju");
        choices.add(() -> new AlertDialog.Builder(this)
                .setMessage(e.rule == 0 ? "Obrisati unos?" : "Obrisati celu seriju?")
                .setNegativeButton("Otkaži", null).setPositiveButton("Obriši", (dialog,w) -> {
                    Reminder.store(this).edit().remove(e.id).apply();
                    Reminder.schedule(this, e, true);
                    refresh();
                }).show());
        AlertDialog options = new AlertDialog.Builder(this).setTitle(Entry.TYPES[e.type])
                .setItems(labels.toArray(new String[0]), (d,i) -> choices.get(i).run()).show();
        if (e.diary()) secure(options);
    }

    private void pickContact() {
        try { startActivityForResult(new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI), 10); }
        catch (ActivityNotFoundException ex) { toast("Imenik nije dostupan."); }
    }

    private boolean locked() { return settings.getBoolean("lock", false); }

    private void protect(Runnable action) {
        if (locked()) authenticate(action);
        else action.run();
    }

    private void authenticate(Runnable action) {
        if (Build.VERSION.SDK_INT >= 30 && getSystemService(KeyguardManager.class).isDeviceSecure()) {
            authenticateModern(action);
            return;
        }
        Intent prompt = getSystemService(KeyguardManager.class)
                .createConfirmDeviceCredentialIntent("Kalendar", "Potvrdite identitet za pristup dnevniku");
        if (prompt == null) {
            toast("Najpre podesite zaključavanje ekrana telefona.");
            return;
        }
        afterAuth = action;
        startActivityForResult(prompt, 11);
    }

    @android.annotation.TargetApi(30)
    private void authenticateModern(Runnable action) {
        new android.hardware.biometrics.BiometricPrompt.Builder(this)
                .setTitle("Pristup dnevniku")
                .setAllowedAuthenticators(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG
                        | android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                .build().authenticate(new CancellationSignal(), getMainExecutor(),
                        new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                            @Override public void onAuthenticationSucceeded(
                                    android.hardware.biometrics.BiometricPrompt.AuthenticationResult result) {
                                if (!isDestroyed() && !isFinishing()) action.run();
                            }
                        });
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code == 11) {
            Runnable action = afterAuth;
            afterAuth = null;
            if (result == RESULT_OK && action != null) action.run();
            return;
        }
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (code == 10 && contactButton != null) {
            String[] fields = {ContactsContract.Contacts.DISPLAY_NAME, ContactsContract.Contacts._ID,
                    ContactsContract.Contacts.LOOKUP_KEY};
            try (android.database.Cursor cursor = getContentResolver().query(uri, fields, null, null, null)) {
                if (cursor == null || !cursor.moveToFirst()) throw new IllegalArgumentException();
                Uri lookup = ContactsContract.Contacts.getLookupUri(cursor.getLong(1), cursor.getString(2));
                contact = (lookup == null ? uri : lookup).toString();
                contactName = cursor.isNull(0) ? "Kontakt" : cursor.getString(0);
                contactButton.setText(contactName);
            } catch (RuntimeException ex) { toast("Kontakt nije dostupan."); }
        } else if (code == 12 || code == 13) {
            protect(() -> transfer(uri, code == 12));
        }
    }

    private void menu() {
        String[] items = {"Pretraži sve unose", "Zadaci", "Statistika", dark ? "Svetli režim" : "Tamni režim",
                locked() ? "Isključi zaštitu dnevnika" : "Zaključaj dnevnik", "Sačuvaj kopiju", "Vrati iz kopije"};
        new AlertDialog.Builder(this).setItems(items, (d,i) -> {
            switch (i) {
                case 0: protect(() -> search(false)); break;
                case 1: search(true); break;
                case 2: stats(); break;
                case 3: settings.edit().putBoolean("dark", !dark).apply(); recreate(); break;
                case 4: authenticate(() -> {
                    settings.edit().putBoolean("lock", !locked()).apply();
                    recreate();
                }); break;
                case 5:
                    new AlertDialog.Builder(this).setMessage("Kopija sadrži i dnevnik i veze sa kontaktima. Fajl nije šifrovan. Sačuvajte ga na sigurnom mestu.")
                            .setNegativeButton("Otkaži", null).setPositiveButton("Nastavi", (dialog,w) ->
                                startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT)
                                    .setType("application/json").putExtra(Intent.EXTRA_TITLE, "Kalendar.json")
                                    .addCategory(Intent.CATEGORY_OPENABLE),12)).show();
                    break;
                case 6:
                    startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*")
                            .addCategory(Intent.CATEGORY_OPENABLE),13);
                    break;
            }
        }).show();
    }

    private void transfer(Uri uri, boolean export) {
        try {
            if (export) {
                JSONObject data = new JSONObject();
                for (Entry e : Reminder.entries(this)) data.put(e.id, Records.encode(e));
                JSONObject backup = new JSONObject().put("kalendar", 1).put("entries", data);
                try (OutputStream stream = getContentResolver().openOutputStream(uri, "wt")) {
                    stream.write(backup.toString().getBytes("UTF-8"));
                }
                toast("Kopija je sačuvana.");
                return;
            }
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) {
                    bytes.write(buffer, 0, count);
                    if (bytes.size() > 32000000) throw new IOException();
                }
            }
            JSONObject backup = new JSONObject(bytes.toString("UTF-8"));
            if (backup.getInt("kalendar") != 1) throw new IOException();
            JSONObject data = backup.getJSONObject("entries");
            List<Entry> restored = new ArrayList<>();
            for (Iterator<String> keys = data.keys(); keys.hasNext();) {
                String key = keys.next();
                Entry e = Records.read(key, data.getString(key));
                Records.validate(e);
                restored.add(e);
            }
            new AlertDialog.Builder(this).setMessage("Broj unosa u kopiji: " + restored.size()
                    + ". Postojeći unosi iz kopije biće ažurirani. Ostali ostaju sačuvani. Proverite kontakte na novom telefonu.")
                    .setNegativeButton("Otkaži", null).setPositiveButton("Vrati", (dialog,w) -> {
                        for (Entry e : restored) Reminder.save(this,e);
                        refresh();
                        toast("Unosi su vraćeni.");
                        if (Build.VERSION.SDK_INT >= 33)
                            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},1);
                    }).show();
        } catch (Exception ex) { toast(export ? "Čuvanje nije uspelo." : "Kopija nije dostupna ili nije ispravna."); }
    }

    private void diaryList(List<Entry> items) {
        LinearLayout list = column();
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Dnevnik").setView(scroll).show();
        secure(dialog);
        for (Entry e : items) if (e.diary()) {
            TextView row = label(e.text, 16);
            row.setOnClickListener(v -> { dialog.dismiss(); actions(e); });
            list.addView(row);
        }
        if (list.getChildCount() == 0) list.addView(label("Nema beleški za ovaj dan.", 16));
    }

    private void search(boolean tasks) {
        LinearLayout box = column();
        EditText query = new EditText(this);
        query.setHint("Tekst ili ime kontakta");
        box.addView(query);
        LinearLayout results = column();
        ScrollView scroll = new ScrollView(this);
        scroll.addView(results);
        box.addView(scroll, -1, dp(340));
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(tasks ? "Zadaci" : "Pretraga").setView(box).show();
        if (!tasks) secure(dialog);
        List<Entry> entries = Reminder.entries(this);
        Runnable filter = () -> {
            String needle = query.getText().toString().trim().toLowerCase(Locale.ROOT);
            results.removeAllViews();
            for (Entry e : entries) {
                if (tasks && e.type != 4) continue;
                if (!(e.text + " " + e.name).toLowerCase(Locale.ROOT).contains(needle)) continue;
                Calendar target = Entry.calendar(e.date);
                if (e.rule != 0) {
                    if (Entry.key(day) > e.date) target.setTimeInMillis(day.getTimeInMillis());
                    while (!e.occurs(target)) target.add(Calendar.DATE, 1);
                }
                TextView row = label(shortDate(target) + " · " + Entry.TYPES[e.type] + "\n"
                        + (e.done ? "☑ " : "") + e.text, 16);
                row.setOnClickListener(v -> { dialog.dismiss(); select(target); actions(e); });
                results.addView(row);
            }
            if (results.getChildCount() == 0) results.addView(label("Nema rezultata.", 15));
        };
        query.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int a,int b,int c) {}
            public void onTextChanged(CharSequence s,int a,int b,int c) { filter.run(); }
            public void afterTextChanged(android.text.Editable e) {}
        });
        filter.run();
    }

    private Calendar monday() {
        Calendar start = (Calendar) day.clone();
        start.add(Calendar.DATE, -(start.get(Calendar.DAY_OF_WEEK)+5)%7);
        return start;
    }

    private int total(Calendar first, int days, List<Entry> entries) {
        Calendar cursor = (Calendar) first.clone();
        int minutes = 0;
        for (int i=0; i<days; i++) {
            List<Entry> matches = new ArrayList<>();
            for (Entry e : entries) if (e.timed() && e.occurs(cursor)) matches.add(e);
            minutes += Entry.busy(matches);
            cursor.add(Calendar.DATE, 1);
        }
        return minutes;
    }

    private void stats() {
        List<Entry> entries = Reminder.entries(this);
        Calendar first = (Calendar) day.clone();
        first.set(Calendar.DAY_OF_MONTH, 1);
        String[] captions = {"Izabrani dan", "Nedelja od " + shortDate(monday()), "Mesec od " + shortDate(first)};
        Calendar[] starts = {day, monday(), first};
        int[] lengths = {1,7,first.getActualMaximum(Calendar.DAY_OF_MONTH)};
        LinearLayout chart = column();
        for (int i=0; i<3; i++) {
            int minutes = total(starts[i], lengths[i], entries);
            int percent = Math.round(100f * minutes / (1440*lengths[i]));
            chart.addView(label(captions[i] + "\n" + minutes/60 + " h " + minutes%60 + " min · " + percent + "%", 16));
            ProgressBar bar = new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
            bar.setProgress(percent);
            chart.addView(bar);
        }
        new AlertDialog.Builder(this).setTitle("Zauzetost").setView(chart).show();
    }

    private static String churchQuery(String s) {
        return s.toLowerCase(Locale.ROOT).replace('č','c').replace('ć','c')
                .replace('š','s').replace('ž','z').replace("đ","dj").trim();
    }

    private void churchCalendar() {
        Calendar now = new GregorianCalendar();
        int year = now.get(Calendar.YEAR);
        Map<Integer,String> days = ChurchCalendar.year(year);
        Map<Integer,String> major = ChurchCalendar.year(year, true);
        List<Integer> visible = new ArrayList<>(days.keySet());
        String[] months = {"januar","februar","mart","april","maj","jun","jul","avgust",
                "septembar","oktobar","novembar","decembar"};
        String[] weekdays = {"Nedelja","Ponedeljak","Utorak","Sreda","Četvrtak","Petak","Subota"};
        Map<Integer,String> titles = new HashMap<>();
        for (int key : visible) {
            Calendar c = Entry.calendar(key);
            titles.put(key, (key == Entry.key(now) ? "Danas · " : "")
                    + weekdays[c.get(Calendar.DAY_OF_WEEK)-1] + ", " + key%100 + ". " + months[key/100%100-1]);
        }
        LinearLayout body = column();
        body.setPadding(dp(12),0,dp(12),0);
        body.setBackgroundColor(surface);
        EditText query = new EditText(this);
        query.setSingleLine();
        query.setHint("Pretraži praznike, svetitelje ili mesec");
        query.setTextSize(15);
        query.setTextColor(NAVY);
        query.setHintTextColor(dark ? 0xffbdc9da : 0xff536780);
        CheckBox important = new CheckBox(this);
        important.setText("Samo važni praznici i slave");
        important.setTextColor(NAVY);
        important.setChecked(true);
        body.addView(important);
        body.addView(query);
        ListView list = new ListView(this);
        BaseAdapter adapter = new BaseAdapter() {
            public int getCount() { return visible.size(); }
            public Integer getItem(int i) { return visible.get(i); }
            public long getItemId(int i) { return getItem(i); }
            public View getView(int i, View recycled, ViewGroup parent) {
                LinearLayout row = (LinearLayout) recycled;
                if (row == null) {
                    row = column();
                    row.addView(label("",13));
                    row.addView(label("",16));
                    row.getChildAt(1).setPadding(dp(8),0,dp(8),dp(12));
                }
                int key = getItem(i);
                TextView date = (TextView) row.getChildAt(0);
                date.setText(titles.get(key));
                date.setTypeface(null, Typeface.BOLD);
                date.setTextColor(major.containsKey(key) ? (dark ? 0xffffb3a5 : 0xff973522) : NAVY);
                TextView name = (TextView) row.getChildAt(1);
                name.setTypeface(null, major.containsKey(key) ? Typeface.BOLD : Typeface.NORMAL);
                name.setText(important.isChecked() ? major.get(key) : days.get(key));
                return row;
            }
        };
        list.setAdapter(adapter);
        TextView empty = label("Nema rezultata za ovu pretragu.",16);
        body.addView(empty);
        list.setEmptyView(empty);
        body.addView(list, -1, (int)(getResources().getDisplayMetrics().heightPixels * 0.47f));
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Crkveni kalendar · " + year)
                .setView(body).setNegativeButton("Zatvori",null).create();
        list.setOnItemClickListener((parent,view,index,id) -> {
            dialog.dismiss();
            select(Entry.calendar((int)id));
        });
        Runnable filter = () -> {
            String term = churchQuery(query.getText().toString());
            visible.clear();
            Map<Integer,String> source = important.isChecked() ? major : days;
            int start = 0;
            for (int key : source.keySet()) {
                if (!churchQuery(titles.get(key) + " " + source.get(key)).contains(term)) continue;
                if (term.isEmpty() && key < Entry.key(now)) start++;
                visible.add(key);
            }
            adapter.notifyDataSetChanged();
            if (!visible.isEmpty()) list.setSelection(Math.min(start, visible.size()-1));
        };
        important.setOnCheckedChangeListener((button,checked) -> filter.run());
        query.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int a,int b,int c) {}
            public void afterTextChanged(android.text.Editable s) {}
            public void onTextChanged(CharSequence s,int a,int b,int c) { filter.run(); }
        });
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        dialog.show();
        filter.run();
    }

    private void week() {
        LinearLayout layout = column();
        LinearLayout navigation = new LinearLayout(this);
        layout.addView(navigation);
        HorizontalScrollView horizontal = new HorizontalScrollView(this);
        ScrollView vertical = new ScrollView(this);
        LinearLayout columns = new LinearLayout(this);
        horizontal.addView(columns);
        vertical.addView(horizontal);
        layout.addView(vertical, -1, dp(420));
        AlertDialog dialog = new AlertDialog.Builder(this).setView(layout).show();
        Calendar start = monday();
        List<Entry> entries = Reminder.entries(this);
        TextView caption = label("", 15);
        caption.setGravity(Gravity.CENTER);
        Runnable draw = () -> {
            caption.setText(shortDate(start));
            columns.removeAllViews();
            for (int i=-1; i<7; i++) {
                Calendar date = (Calendar) start.clone();
                date.add(Calendar.DATE, i);
                LinearLayout col = column();
                columns.addView(col, dp(i < 0 ? 45 : 98), -2);
                String title = i < 0 ? "Sat" : new SimpleDateFormat("EEE d.",Locale.forLanguageTag("sr-Latn-RS")).format(date.getTime());
                Button header = button(title,v -> { dialog.dismiss(); select(date); });
                header.setEnabled(i >= 0);
                col.addView(header,-1,dp(46));
                String info = i < 0 ? "" : Holidays.name(date);
                List<Entry> events = new ArrayList<>();
                if (i >= 0) for (Entry e : entries) {
                    if (e.diary() || !e.occurs(date)) continue;
                    if (e.timed()) events.add(e);
                    else info += (info.isEmpty() ? "" : "\n") + e.title(date.get(Calendar.YEAR));
                }
                TextView note = label(info,12);
                note.setPadding(dp(3),0,dp(3),0);
                if (i >= 0) note.setOnClickListener(v -> { dialog.dismiss(); select(date); });
                col.addView(note,-1,dp(48));
                FrameLayout timeline = new FrameLayout(this);
                col.addView(timeline,-1,dp(1440));
                for (int h=0; h<24; h++) {
                    int hour = h;
                    TextView slot = label(i < 0 ? String.valueOf(h) : "", 12);
                    slot.setBackgroundColor(surface);
                    if (i >= 0) slot.setOnClickListener(v -> { dialog.dismiss(); select(date); edit(hour); });
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1,dp(59));
                    lp.topMargin = dp(h*60);
                    lp.rightMargin = dp(1);
                    timeline.addView(slot,lp);
                }
                // Divide overlapping intervals into lanes within each connected group.
                for (int first=0; first<events.size();) {
                    int last = first, end = events.get(first).end;
                    while (last < events.size() && events.get(last).start < end) {
                        end = Math.max(end, events.get(last++).end);
                    }
                    int width = Math.max(1, dp(97)/(last-first));
                    for (int j=first; j<last; j++) {
                        Entry e = events.get(j);
                        TextView block = label(Entry.time(e.start) + "\n" + e.text,12);
                        block.setPadding(dp(2),0,0,0);
                        block.setTextColor(Color.WHITE);
                        block.setBackgroundColor(Entry.COLORS[e.type]);
                        block.setOnClickListener(v -> { dialog.dismiss(); select(date); actions(e); });
                        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(width,dp(e.end-e.start));
                        lp.topMargin = dp(e.start);
                        lp.leftMargin = width*(j-first);
                        timeline.addView(block,lp);
                    }
                    first = last;
                }
            }
        };
        navigation.addView(button("‹",v -> { start.add(Calendar.DATE,-7); draw.run(); }),dp(50),-2);
        navigation.addView(caption,weight());
        navigation.addView(button("›",v -> { start.add(Calendar.DATE,7); draw.run(); }),dp(50),-2);
        draw.run();
    }
}


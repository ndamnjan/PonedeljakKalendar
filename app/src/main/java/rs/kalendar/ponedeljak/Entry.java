package rs.kalendar.ponedeljak;

import java.util.*;

final class Entry {
    static final String[] RULES = {"Bez ponavljanja", "Dnevno", "Nedeljno", "Mesečno", "Godišnje"};
    static final String[] TYPES = {"Sastanak", "Važno", "Rođendan", "Privatno", "Zadatak", "Dnevnik"};
    static final int[] COLORS = {0xff2369bd, 0xffc83144, 0xff137953, 0xffb65109, 0xff087584, 0xff8149b7};
    int type, born;
    String contact = "", name = "";
    final Set<Integer> skipped = new HashSet<>();
    final Set<Integer> alerts = new TreeSet<>();
    boolean done;

    String title(int year) {
        int age = year - born;
        return text + (type == 2 && born > 0 && age >= 0 ? " (" + age + ")" : "");
    }

    static Calendar calendar(int date) {
        return new GregorianCalendar(date/10000, date/100%100-1, date%100);
    }

    final String id, text;
    final int date, start, end, rule;

    Entry(String id, String text, int date, int start, int end, int rule) {
        this.id = id;
        this.text = text;
        this.date = date;
        this.start = start;
        this.end = end;
        this.rule = rule;
        type = diary() ? 5 : timed() ? 0 : 3;
        if (timed()) alerts.add(0);
    }

    boolean diary() { return start == -1; }
    boolean timed() { return start >= 0; }

    static boolean marked(Calendar day, List<Entry> entries) {
        for (Entry e : entries) if (!e.diary() && e.occurs(day)) return true;
        return false;
    }

    static int key(Calendar c) {
        return c.get(Calendar.YEAR)*10000 + (c.get(Calendar.MONTH)+1)*100 + c.get(Calendar.DAY_OF_MONTH);
    }

    boolean occurs(Calendar day) {
        int target = key(day);
        if (skipped.contains(target)) return false;
        if (target <= date || rule == 0) return target == date;
        switch (rule) {
            case 1: return true;
            case 2:
                Calendar first = new GregorianCalendar(date/10000, date/100%100-1, date%100);
                return first.get(Calendar.DAY_OF_WEEK) == day.get(Calendar.DAY_OF_WEEK);
            case 4:
                if (target/100%100 != date/100%100) return false;
                // Fall through to clamp leap days and short months.
            case 3:
                return target%100 == Math.min(date%100, day.getActualMaximum(Calendar.DAY_OF_MONTH));
            default: return false;
        }
    }

    long next(long now) {
        return next(now, 0);
    }

    long next(long now, int advance) {
        if (!timed() || done) return -1;
        Calendar day = new GregorianCalendar();
        day.setTimeInMillis(now + advance * 60000L);
        if (key(day) < date) day.set(date/10000, date/100%100-1, date%100);
        for (int i=0; i<=366L*(skipped.size()+1); i++) {
            if (occurs(day)) {
                Calendar alarm = (Calendar) day.clone();
                alarm.set(Calendar.HOUR_OF_DAY, start/60);
                alarm.set(Calendar.MINUTE, start%60);
                alarm.set(Calendar.SECOND, 0);
                alarm.set(Calendar.MILLISECOND, 0);
                alarm.add(Calendar.MINUTE, -advance);
                if (alarm.getTimeInMillis() > now) return alarm.getTimeInMillis();
            }
            if (rule == 0) break;
            day.add(Calendar.DATE, 1);
        }
        return -1;
    }

    static int busy(List<Entry> entries) {
        BitSet minutes = new BitSet(1440);
        for (Entry e : entries) if (e.timed()) minutes.set(e.start, e.end);
        return minutes.cardinality();
    }

    static String time(int m) { return String.format(Locale.US, "%02d:%02d", m/60, m%60); }
    String range() { return time(start) + " – " + time(end); }
}

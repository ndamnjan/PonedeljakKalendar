package rs.kalendar.ponedeljak;

import java.util.*;

final class Entry {
    static final String[] RULES = {"Bez ponavljanja", "Dnevno", "Nedeljno", "Mesečno", "Godišnje"};
    final String id, text;
    final int date, start, end, rule;

    Entry(String id, String text, int date, int start, int end, int rule) {
        this.id = id;
        this.text = text;
        this.date = date;
        this.start = start;
        this.end = end;
        this.rule = rule;
    }

    boolean diary() { return start < 0; }

    static int key(Calendar c) {
        return c.get(Calendar.YEAR)*10000 + (c.get(Calendar.MONTH)+1)*100 + c.get(Calendar.DAY_OF_MONTH);
    }

    boolean occurs(Calendar day) {
        int target = key(day);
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
        if (diary()) return -1;
        Calendar day = new GregorianCalendar();
        day.setTimeInMillis(now);
        if (key(day) < date) day.set(date/10000, date/100%100-1, date%100);
        for (int i=0; i<=366; i++) {
            if (occurs(day)) {
                Calendar alarm = (Calendar) day.clone();
                alarm.set(Calendar.HOUR_OF_DAY, start/60);
                alarm.set(Calendar.MINUTE, start%60);
                alarm.set(Calendar.SECOND, 0);
                alarm.set(Calendar.MILLISECOND, 0);
                if (alarm.getTimeInMillis() > now) return alarm.getTimeInMillis();
            }
            if (rule == 0) break;
            day.add(Calendar.DATE, 1);
        }
        return -1;
    }

    static int busy(List<Entry> entries) {
        BitSet minutes = new BitSet(1440);
        for (Entry e : entries) if (!e.diary()) minutes.set(e.start, e.end);
        return minutes.cardinality();
    }

    static String time(int m) { return String.format(Locale.US, "%02d:%02d", m/60, m%60); }
    String range() { return time(start) + " – " + time(end); }
}

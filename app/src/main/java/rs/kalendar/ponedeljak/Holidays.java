package rs.kalendar.ponedeljak;

import java.util.*;

final class Holidays {
    private static final Map<Integer,String> fixed = new HashMap<>();
    static {
        fixed.put(101, "Nova godina");
        fixed.put(102, "Nova godina");
        fixed.put(107, "Božić");
        fixed.put(215, "Sretenje · Dan državnosti");
        fixed.put(216, "Dan državnosti");
        fixed.put(501, "Praznik rada");
        fixed.put(502, "Praznik rada");
        fixed.put(1111, "Dan primirja");
        fixed.put(127, "Sveti Sava");
        fixed.put(422, "Dan sećanja na žrtve holokausta, genocida i drugih žrtava fašizma");
        fixed.put(509, "Dan pobede");
        fixed.put(628, "Vidovdan");
        fixed.put(1021, "Dan sećanja na srpske žrtve u Drugom svetskom ratu");
    }

    // Julian Easter converted to the Gregorian civil calendar.
    static Calendar easter(int year) {
        int d = (19*(year%19)+15)%30;
        int f = (2*(year%4)+4*(year%7)-d+34)%7;
        Calendar c = new GregorianCalendar(year, Calendar.MARCH, 22);
        c.add(Calendar.DATE, d+f+year/100-year/400-2);
        return c;
    }

    static String name(Calendar c) {
        int key = Entry.key(c);
        String label = fixed.get(key%10000);
        Calendar sunday = easter(key/10000);
        sunday.add(Calendar.DATE, -2);
        for (String s : new String[]{"Veliki petak", "Velika subota", "Vaskrs", "Vaskršnji ponedeljak"}) {
            if (Entry.key(sunday) == key) return label == null ? s : label + " · " + s;
            sunday.add(Calendar.DATE, 1);
        }
        if (label != null) return label;
        for (int date : new int[]{101,102,215,216,501,502,1111}) {
            Calendar holiday = Entry.calendar(key/10000*10000 + date);
            if (holiday.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) continue;
            do { holiday.add(Calendar.DATE, 1); } while (fixed.containsKey(Entry.key(holiday)%10000));
            if (key == Entry.key(holiday)) return fixed.get(date) + " · neradni dan";
        }
        return "";
    }
}

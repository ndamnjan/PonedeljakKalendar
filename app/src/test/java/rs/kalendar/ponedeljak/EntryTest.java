package rs.kalendar.ponedeljak;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class EntryTest {
    private Entry recurring(int rule) {
        return new Entry("id", "Test", 20240131, 540, 600, rule);
    }

    @Test public void recurrence() {
        Calendar next = new GregorianCalendar(2024, 1, 1);
        assertFalse(recurring(0).occurs(next));
        assertTrue(recurring(1).occurs(next));
        assertFalse(recurring(2).occurs(next));
        assertTrue(recurring(2).occurs(new GregorianCalendar(2024, 1, 7)));
        assertFalse(recurring(1).occurs(new GregorianCalendar(2024, 0, 30)));
        assertTrue(recurring(3).occurs(new GregorianCalendar(2024, 1, 29)));
        assertFalse(recurring(3).occurs(new GregorianCalendar(2024, 2, 29)));
        assertTrue(recurring(3).occurs(new GregorianCalendar(2024, 2, 31)));
        Entry leap = new Entry("id", "Test", 20240229, 540, 600, 4);
        assertTrue(leap.occurs(new GregorianCalendar(2025, 1, 28)));
        assertFalse(leap.occurs(new GregorianCalendar(2025, 2, 28)));
    }

    @Test public void overlappingAndMidnight() {
        assertEquals(120, Entry.busy(Arrays.asList(recurring(0),
                new Entry("b", "Test", 20240131, 570, 630, 0),
                new Entry("c", "Test", 20240131, 1410, 1440, 0),
                new Entry("d", "Test", 20240131, -1, -1, 0))));
    }

    @Test public void nextAlarm() {
        long now = new GregorianCalendar(2024, 0, 31, 9, 0).getTimeInMillis();
        assertEquals(-1, recurring(0).next(now));
        assertEquals(new GregorianCalendar(2024, 1, 29, 9, 0).getTimeInMillis(), recurring(3).next(now));
    }

    @Test public void birthdayMarksOnlyMatchingDatesWithoutBookingTime() {
        Entry birthday = new Entry("b", "Rođendan", 20240418, -2, -1, 4);
        Entry diary = new Entry("d", "Dnevnik", 20250419, -1, -1, 0);
        List<Entry> entries = Arrays.asList(birthday, diary);
        assertTrue(Entry.marked(new GregorianCalendar(2025, 3, 18), entries));
        assertFalse(Entry.marked(new GregorianCalendar(2025, 3, 19), entries));
        assertFalse(Entry.marked(new GregorianCalendar(2023, 3, 18), entries));
        assertTrue(Entry.marked(new GregorianCalendar(2024, 1, 7), Arrays.asList(recurring(2))));
        assertEquals(0, Entry.busy(entries));
        assertEquals(-1, birthday.next(0));
        assertEquals(60, Entry.busy(Arrays.asList(birthday, recurring(1))));
    }

    @Test public void alertsAndExceptions() {
        Entry e = recurring(2);
        e.skipped.add(20240207);
        long now = new GregorianCalendar(2024, 0, 31, 9, 0).getTimeInMillis();
        assertEquals(new GregorianCalendar(2024, 1, 14, 8, 45).getTimeInMillis(), e.next(now, 15));
        assertEquals(new GregorianCalendar(2024, 1, 13, 9, 0).getTimeInMillis(), e.next(now, 1440));
        assertFalse(e.occurs(Entry.calendar(20240207)));
        e.done = true;
        assertEquals(-1, e.next(now, 15));
    }

    @Test public void storedRecords() {
        Entry legacy = Records.read("legacy", "20240418:-2:-1:4:Ana: rođendan");
        assertEquals("Ana: rođendan", legacy.text);
        assertTrue(legacy.alerts.isEmpty());
        legacy.type = 2;
        legacy.born = 1990;
        legacy.contact = "content://com.android.contacts/contacts/lookup/abc/7";
        legacy.name = "Ana";
        legacy.skipped.add(20260418);
        Entry restored = Records.read("legacy", Records.encode(legacy));
        assertEquals(legacy.contact, restored.contact);
        assertEquals("Ana: rođendan (35)", restored.title(2025));
        assertFalse(restored.occurs(Entry.calendar(20260418)));
        Entry timed = recurring(1);
        timed.alerts.addAll(Arrays.asList(15,60,1440));
        assertEquals(timed.alerts, Records.read(timed.id, Records.encode(timed)).alerts);
        Entry diary = new Entry("d","a:b\nč",20250201,-1,-1,0);
        assertEquals(diary.text, Records.read("d",Records.encode(diary)).text);
    }

    @Test(expected=IllegalArgumentException.class) public void invalidBackup() {
        Entry e = recurring(1);
        e.contact = "file:///tmp/other";
        Records.read("id", Records.encode(e));
    }

    @Test public void holidays() {
        assertEquals("Vaskrs", Holidays.name(Entry.calendar(20240505)));
        assertEquals("Veliki petak", Holidays.name(Entry.calendar(20250418)));
        assertEquals("Božić", Holidays.name(Entry.calendar(20260107)));
        assertTrue(Holidays.name(Entry.calendar(20260217)).contains("neradni"));
        assertEquals("", Holidays.name(Entry.calendar(20260218)));
    }
}

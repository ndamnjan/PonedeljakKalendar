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
}

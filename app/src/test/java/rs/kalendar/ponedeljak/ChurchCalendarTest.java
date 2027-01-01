package rs.kalendar.ponedeljak;

import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class ChurchCalendarTest {
    @Test public void dates() {
        Map<Integer,String> days = ChurchCalendar.year(2027);
        Map<Integer,String> selected = ChurchCalendar.year(2027,true);
        assertEquals("Božić", selected.get(20270107));
        assertFalse(selected.containsKey(20270101));
        assertTrue(selected.get(20270502).contains("Vaskrs"));
        assertFalse(selected.get(20270502).contains("Matrona"));
        assertTrue(selected.get(20270619).contains("zadušnice"));
        assertTrue(ChurchCalendar.year(2024,true).get(20240506).contains("Đurđevdan"));
        assertTrue(ChurchCalendar.year(2024,true).get(20240506).contains("ponedeljak"));
        assertEquals(365, days.size());
        for (int date : new int[]{306,619,1009,1106})
            assertTrue(days.get(20270000+date).contains("zadušnice"));
        assertTrue(days.get(20270502).contains("Vaskrs ·"));
        assertTrue(days.get(20270502).contains("Matrona"));
        assertTrue(days.get(20270610).contains("Spasovdan"));
        assertTrue(days.get(20270620).contains("Duhovi"));
        assertTrue(days.get(20270103).startsWith("Oci"));
        assertTrue(days.get(20271226).startsWith("Materice"));
        days = ChurchCalendar.year(2028);
        assertEquals(366,days.size());
        assertTrue(days.get(20280229).contains("Pamfil"));
        assertTrue(days.get(20280313).contains("Kasijan"));
        assertTrue(days.get(20280314).contains("Evdokija"));
        assertTrue(days.get(20280416).contains("Vaskrs ·"));
        for (int y = 2025; y < 2100; y++) {
            Map<Integer,String> all = ChurchCalendar.year(y);
            assertTrue(all.get(y*10000+107).contains("Božić"));
            assertTrue(all.get(y*10000+1219).contains("Nikoljdan"));
            for (String s : all.values()) assertFalse(s.trim().isEmpty());
        }
    }
}
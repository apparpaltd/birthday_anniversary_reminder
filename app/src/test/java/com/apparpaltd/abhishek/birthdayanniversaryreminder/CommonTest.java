package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import org.junit.Test;
import static org.junit.Assert.*;

public class CommonTest {

    @Test
    public void testGetMonth() {
        assertEquals("Jan", Common.getMonth(1));
        assertEquals("Dec", Common.getMonth(12));
        assertEquals("0", Common.getMonth(13));
    }

    @Test
    public void testGetMonthFullName() {
        assertEquals("January", Common.getMonthFullName(1));
        assertEquals("December", Common.getMonthFullName(12));
        assertEquals("0", Common.getMonthFullName(0));
    }

    @Test
    public void testGetMonthInInt() {
        Common common = new Common();
        assertEquals(1, common.getMonthInInt("Jan"));
        assertEquals(12, common.getMonthInInt("Dec"));
        assertEquals(0, common.getMonthInInt("Invalid"));
    }

    @Test
    public void testConvertTime() {
        assertEquals("10:15 PM", Common.convertTime("22:15"));
        assertEquals("08:30 AM", Common.convertTime("08:30"));
        // Invalid time format should return input string
        assertEquals("invalid", Common.convertTime("invalid"));
    }

    @Test
    public void testValidateEmail() {
        assertTrue(Common.validate("test@example.com"));
        assertFalse(Common.validate("invalid-email"));
    }

    @Test
    public void testIsNotNull() {
        assertTrue(Common.isNotNull("hello"));
        assertFalse(Common.isNotNull("   "));
        assertFalse(Common.isNotNull(null));
    }
}

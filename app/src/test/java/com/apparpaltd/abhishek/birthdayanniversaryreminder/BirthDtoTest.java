package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import org.junit.Test;
import static org.junit.Assert.*;

public class BirthDtoTest {

    @Test
    public void testBirthDtoGettersAndSetters() {
        BirthDto dto = new BirthDto();
        dto.setName("John Doe");
        dto.setOccasion("Birthday");
        dto.setBirthDate("15-Oct-1990");
        dto.setAlarmFlag("Yes");
        dto.setAlarmTime("08:00");
        dto.setAlarmDay(15);
        dto.setAlarmMonth(10);
        dto.setContactNo("1234567890");
        dto.setSmsFlag("Yes");
        dto.setSmsData("Happy Birthday!");
        dto.setActivity("Main");

        assertEquals("John Doe", dto.getName());
        assertEquals("Birthday", dto.getOccasion());
        assertEquals("15-Oct-1990", dto.getBirthDate());
        assertEquals("Yes", dto.getAlarmFlag());
        assertEquals("08:00", dto.getAlarmTime());
        assertEquals(15, dto.getAlarmDay());
        assertEquals(10, dto.getAlarmMonth());
        assertEquals("1234567890", dto.getContactNo());
        assertEquals("Yes", dto.getSmsFlag());
        assertEquals("Happy Birthday!", dto.getSmsData());
        assertEquals("Main", dto.getActivity());
    }
}

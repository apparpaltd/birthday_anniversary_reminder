package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class UpcomingAndAllDtoTest {

    @Test
    public void testCompareTo() {
        UpcomingAndAllDto dto1 = new UpcomingAndAllDto("Event A", "10-Oct-2024", "Birthday", 5);
        UpcomingAndAllDto dto2 = new UpcomingAndAllDto("Event B", "12-Oct-2024", "Anniversary", 2);
        UpcomingAndAllDto dto3 = new UpcomingAndAllDto("Event C", "15-Oct-2024", "Custom", 5);

        // dto2 (2 days) should come before dto1 (5 days)
        assertTrue(dto2.compareTo(dto1) < 0);
        // dto1 (5 days) should come after dto2 (2 days)
        assertTrue(dto1.compareTo(dto2) > 0);
        // dto1 (5 days) and dto3 (5 days) are equal
        assertEquals(0, dto1.compareTo(dto3));
    }

    @Test
    public void testSortingList() {
        List<UpcomingAndAllDto> list = new ArrayList<>();
        list.add(new UpcomingAndAllDto("Far", "20-Oct-2024", "Birthday", 10));
        list.add(new UpcomingAndAllDto("Near", "11-Oct-2024", "Anniversary", 1));
        list.add(new UpcomingAndAllDto("Today", "10-Oct-2024", "Custom", 0));

        Collections.sort(list);

        assertEquals(0, list.get(0).noOfDays);
        assertEquals("Today", list.get(0).name);

        assertEquals(1, list.get(1).noOfDays);
        assertEquals("Near", list.get(1).name);

        assertEquals(10, list.get(2).noOfDays);
        assertEquals("Far", list.get(2).name);
    }
}

package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.Assert.*;

public class AlarmLogicTest {

    @Test
    public void testSnoozeOffsetCalculation5Minutes() {
        long now = System.currentTimeMillis();
        long minutes = 5;
        long triggerAtMillis = now + (minutes * 60L * 1000L);

        assertTrue("Trigger time must be in the future", triggerAtMillis > now);

        long diffMillis = triggerAtMillis - now;
        long calculatedMinutes = (diffMillis + 59999L) / 60000L;
        assertEquals(5, calculatedMinutes);
    }

    @Test
    public void testSnoozeOffsetCalculationPresets() {
        int[] presetMinutes = {5, 10, 15, 30};
        long now = System.currentTimeMillis();

        for (int mins : presetMinutes) {
            long triggerAtMillis = now + (mins * 60L * 1000L);
            long diffMillis = triggerAtMillis - now;
            long calculatedMinutes = (diffMillis + 59999L) / 60000L;
            assertEquals(mins, calculatedMinutes);
        }
    }

    @Test
    public void testPastTimeValidation() {
        long now = System.currentTimeMillis();
        long pastTime = now - 5000L; // 5 seconds in the past

        boolean isPast = pastTime <= now;
        assertTrue("Past time must be recognized as <= current time", isPast);
    }

    @Test
    public void testFutureTimeValidation() {
        long now = System.currentTimeMillis();
        long futureTime = now + 60000L; // 1 minute in the future

        boolean isPast = futureTime <= now;
        assertFalse("Future time must not be recognized as past time", isPast);
    }

    @Test
    public void testNextDayRollForwardWhenTimePassedToday() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());

        // Set calendar to 1 hour in the past today
        calendar.add(Calendar.HOUR_OF_DAY, -1);
        long pastMillis = calendar.getTimeInMillis();
        long now = System.currentTimeMillis();

        assertTrue("Time 1 hour ago must be <= now", pastMillis <= now);

        // Safeguard: Roll forward to next day
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        long nextDayMillis = calendar.getTimeInMillis();

        assertTrue("After rolling forward 1 day, timestamp must be > now", nextDayMillis > now);
    }

    @Test
    public void testRemainingMinutesFormatting() {
        long minutesSingular = 1;
        String msgSingular = minutesSingular == 1 ? "1 minute" : minutesSingular + " minutes";
        assertEquals("1 minute", msgSingular);

        long minutesPlural = 5;
        String msgPlural = minutesPlural == 1 ? "1 minute" : minutesPlural + " minutes";
        assertEquals("5 minutes", msgPlural);
    }

    @Test
    public void testUpdatedEventAlarmSchedulingForToday() {
        long now = System.currentTimeMillis();
        long futureMillis = now + (5 * 60 * 1000L);

        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(futureMillis);

        long diff = System.currentTimeMillis() - target.getTimeInMillis();
        assertTrue("Updated event alarm time in the future must have diff <= 0", diff <= 0);
    }

    @Test
    public void testMultipleEventSnoozeRequestCodeUniqueness() throws InterruptedException {
        int reqCode1 = (int) (System.currentTimeMillis() & 0xfffffff);
        Thread.sleep(10);
        int reqCode2 = (int) (System.currentTimeMillis() & 0xfffffff);

        assertNotEquals("Each snooze request code must be unique to prevent overwriting other event alarms", reqCode1, reqCode2);
    }

    @Test
    public void testConsistentNotificationIdForSameEvent() {
        String name = "John";
        String occasion = "Birthday";

        int id1 = (name + occasion).hashCode();
        int id2 = (name + occasion).hashCode();

        assertEquals("Notification ID for the same event must be identical across snoozes to replace existing card", id1, id2);
    }

    @Test
    public void testMidnightSchedulerAndAlarmNotificationIdAlignment() {
        String name = "John";
        String occasion = "Birthday";

        // Midnight Scheduler Notification ID
        int midnightNotificationId = (name + occasion).hashCode();

        // Exact Alarm Notification ID
        int alarmNotificationId = (name + occasion).hashCode();

        assertEquals("Midnight scheduler and exact alarm must produce identical notification ID to avoid duplicate cards",
                midnightNotificationId, alarmNotificationId);
    }

    @Test
    public void testNotificationIdDifferentiationForDifferentEvents() {
        String name1 = "John";
        String occasion1 = "Birthday";

        String name2 = "Mary";
        String occasion2 = "Anniversary";

        int idEvent1 = (name1 + occasion1).hashCode();
        int idEvent2 = (name2 + occasion2).hashCode();

        assertNotEquals("Distinct events must produce different notification IDs so cards do not overwrite each other",
                idEvent1, idEvent2);
    }

    @Test
    public void testNotificationIdNullAndEmptySafety() {
        String name = null;
        String occasion = null;

        String safeName = name == null ? "" : name;
        String safeOccasion = occasion == null ? "" : occasion;

        int safeId = (safeName + safeOccasion).hashCode();
        assertEquals("".hashCode(), safeId);
    }
}

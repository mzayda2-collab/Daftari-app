package com.example.daftarii.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** اختبارات الفترة التجريبية للزائر: 7 أيام (القصة #5). */
public class GuestTrialTest {

    private static final long HOUR = 3_600_000L;
    private static final long DAY = 24 * HOUR;
    private static final long START = 1_795_000_000_000L;

    @Test
    public void guestTrial_firstDay_sevenLeft() {
        assertEquals(7, GuestTrial.daysLeft(START, START));
        assertEquals(7, GuestTrial.daysLeft(START, START + 5 * HOUR));
    }

    @Test
    public void guestTrial_partialDayCountsAsFullDay() {
        // فات 5 أيام و 18 ساعة: ضايل 30 ساعة = يومين
        assertEquals(2, GuestTrial.daysLeft(START, START + 5 * DAY + 18 * HOUR));
    }

    @Test
    public void guestTrial_lastDay_oneLeft() {
        assertEquals(1, GuestTrial.daysLeft(START, START + 6 * DAY + 23 * HOUR));
        assertFalse(GuestTrial.isExpired(START, START + 6 * DAY + 23 * HOUR));
    }

    @Test
    public void guestTrial_afterSevenDays_expired() {
        assertEquals(0, GuestTrial.daysLeft(START, START + 7 * DAY));
        assertTrue(GuestTrial.isExpired(START, START + 7 * DAY));
        assertTrue(GuestTrial.isExpired(START, START + 30 * DAY));
    }

    @Test
    public void guestTrial_clockBeforeStart_notExpired() {
        assertEquals(7, GuestTrial.daysLeft(START, START - DAY));
    }

    @Test
    public void guestTrial_unknownStart_treatedAsNew() {
        assertEquals(7, GuestTrial.daysLeft(0, START));
    }
}

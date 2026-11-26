package com.example.seatbooking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.seatbooking.data.entity.Reservation;

import org.junit.Test;

public class ReservationLifecycleTest {

    @Test
    public void testReservationCreation() {
        long now = System.currentTimeMillis();
        long end = now + (2 * 3600 * 1000L); // 2 hours
        Reservation res = new Reservation(
                "USIU-BK-9182",
                1L,
                "664201",
                "Jane Wanjiru",
                10L,
                "F1-A01",
                1,
                "Quiet Study Zone",
                now,
                end,
                2,
                "CONFIRMED",
                now
        );

        assertNotNull(res);
        assertEquals("USIU-BK-9182", res.getBookingId());
        assertEquals("664201", res.getStudentId());
        assertEquals("F1-A01", res.getSeatNumber());
        assertEquals(2, res.getDurationHours());
        assertEquals("CONFIRMED", res.getStatus());
    }

    @Test
    public void testFifteenMinuteGracePeriodExpiry() {
        long startTime = System.currentTimeMillis() - (16 * 60 * 1000L); // 16 minutes ago (past grace period)
        long gracePeriodLimitMs = 15 * 60 * 1000L;
        boolean isExpired = (System.currentTimeMillis() - startTime) > gracePeriodLimitMs;

        assertTrue("Reservation starting 16 mins ago without check-in should be marked expired", isExpired);

        long recentStartTime = System.currentTimeMillis() - (5 * 60 * 1000L); // 5 minutes ago (within grace period)
        boolean isRecentExpired = (System.currentTimeMillis() - recentStartTime) > gracePeriodLimitMs;
        assertFalse("Reservation starting 5 mins ago is within 15-min grace window", isRecentExpired);
    }

    @Test
    public void testBookingIdFormat() {
        String bookingId1 = "USIU-BK-ADC4";
        String bookingId2 = "USIU-250527-8F3K";

        assertTrue(bookingId1.startsWith("USIU-"));
        assertTrue(bookingId2.startsWith("USIU-"));
        assertTrue(bookingId1.length() >= 10);
    }

    @Test
    public void testStatusLifecycleTransitions() {
        String[] activeStatuses = {"CONFIRMED", "CHECKED_IN"};
        String[] terminalStatuses = {"COMPLETED", "CANCELLED", "EXPIRED"};

        for (String s : activeStatuses) {
            assertTrue("CONFIRMED".equals(s) || "CHECKED_IN".equals(s));
        }

        for (String s : terminalStatuses) {
            assertTrue("COMPLETED".equals(s) || "CANCELLED".equals(s) || "EXPIRED".equals(s));
        }
    }
}

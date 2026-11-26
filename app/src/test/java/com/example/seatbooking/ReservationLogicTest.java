package com.example.seatbooking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.seatbooking.utils.DateTimeUtils;
import com.example.seatbooking.utils.QRCodeGenerator;

import org.junit.Test;

import android.graphics.Bitmap;

public class ReservationLogicTest {

    @Test
    public void testTimeWindowCalculation() {
        long now = 1700000000000L;
        long durationMs = 2 * 3600 * 1000L;
        long endTime = now + durationMs;

        assertEquals(now + 7200000L, endTime);
    }

    @Test
    public void testRemainingTimeTextExpired() {
        long pastTime = System.currentTimeMillis() - 10000L;
        String result = DateTimeUtils.getRemainingTimeText(pastTime);
        assertEquals("Expired", result);
    }

    @Test
    public void testRemainingTimeTextActive() {
        long futureTime = System.currentTimeMillis() + (30 * 60 * 1000L); // 30 mins
        String result = DateTimeUtils.getRemainingTimeText(futureTime);
        assertTrue(result.contains("remaining"));
    }
}

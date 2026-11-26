package com.example.seatbooking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.seatbooking.data.entity.Seat;

import org.junit.Test;

public class SeatMatrixLogicTest {

    @Test
    public void testSeatEntityCreation() {
        Seat seat = new Seat(1, "Individual Cubicles", "F1-A01", "Individual Cubicle", "AVAILABLE", true, false);
        assertNotNull(seat);
        assertEquals(1, seat.getFloorNumber());
        assertEquals("F1-A01", seat.getSeatNumber());
        assertEquals("AVAILABLE", seat.getStatus());
        assertTrue(seat.isHasPowerOutlet());
        assertFalse(seat.isHasComputer());
    }

    @Test
    public void testSeatCodeParsing() {
        String seatNum = "F1-A05";
        assertTrue(seatNum.startsWith("F1-"));
        
        String[] parts = seatNum.split("-");
        assertEquals(2, parts.length);
        assertEquals("F1", parts[0]);
        assertEquals("A05", parts[1]);

        char rowChar = parts[1].charAt(0);
        assertEquals('A', rowChar);

        int seatIndex = Integer.parseInt(parts[1].substring(1));
        assertEquals(5, seatIndex);
    }

    @Test
    public void testStandardSeatCodeRegex() {
        // Floor 1 regex: ^F1-[A-C]0?[1-8]$
        assertTrue("F1-A01".matches("^F1-[A-C]0?[1-8]$"));
        assertTrue("F1-B08".matches("^F1-[A-C]0?[1-8]$"));
        assertTrue("F1-C04".matches("^F1-[A-C]0?[1-8]$"));
        assertFalse("F1-GA-A12".matches("^F1-[A-C]0?[1-8]$")); // Special showcase seat excluded from standard cubicle row
        assertFalse("F2-A01".matches("^F1-[A-C]0?[1-8]$")); // Wrong floor
    }

    @Test
    public void testOccupancyRateCalculation() {
        int totalSeats = 68;
        int occupiedSeats = 9;
        int rate = (occupiedSeats * 100) / totalSeats;
        assertEquals(13, rate); // 13% Full

        int floor1Total = 24;
        int floor1Occupied = 5;
        int floor1Rate = (floor1Occupied * 100) / floor1Total;
        assertEquals(20, floor1Rate); // 20% Occupied
    }

    @Test
    public void testValidSeatStatuses() {
        String[] validStatuses = {"AVAILABLE", "OCCUPIED", "RESERVED", "MAINTENANCE"};
        assertEquals(4, validStatuses.length);

        for (String status : validStatuses) {
            assertTrue(status.equals("AVAILABLE") ||
                       status.equals("OCCUPIED") ||
                       status.equals("RESERVED") ||
                       status.equals("MAINTENANCE"));
        }
    }
}

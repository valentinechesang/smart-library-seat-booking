package com.example.seatbooking.data.database;

import android.content.Context;
import android.util.Log;

import com.example.seatbooking.data.entity.Floor;
import com.example.seatbooking.data.entity.NotificationItem;
import com.example.seatbooking.data.entity.Reservation;
import com.example.seatbooking.data.entity.Seat;
import com.example.seatbooking.data.entity.Section;
import com.example.seatbooking.data.entity.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DatabaseSeeder {

    private static final String TAG = "DatabaseSeeder";

    public static void seedIfNecessary(Context context) {
        DatabaseClient client = DatabaseClient.getInstance(context);
        client.getExecutorService().execute(() -> {
            AppDatabase db = client.getAppDatabase();

            // Always ensure default student exists
            User existingStudent = db.userDao().findByStudentIdOrEmail("664201", "student@usiu.ac.ke");
            if (existingStudent == null) {
                User student = new User("664201", "Jane Wanjiru", "student@usiu.ac.ke", "password123", "STUDENT", "+254712345678", System.currentTimeMillis());
                db.userDao().insertUser(student);
            }

            // Always ensure default librarian exists
            User existingLib = db.userDao().findByStudentIdOrEmail("LIB-101", "librarian@usiu.ac.ke");
            if (existingLib == null) {
                User librarian = new User("LIB-101", "Dr. Peter Omondi", "librarian@usiu.ac.ke", "admin123", "LIBRARIAN", "+254798654321", System.currentTimeMillis());
                db.userDao().insertUser(librarian);
                Log.d(TAG, "Seeded default librarian account LIB-101");
            } else if (!"admin123".equals(existingLib.getPassword()) || !"LIBRARIAN".equalsIgnoreCase(existingLib.getRole())) {
                existingLib.setPassword("admin123");
                existingLib.setRole("LIBRARIAN");
                db.userDao().updateUser(existingLib);
            }

            // Check if floors/seats need to be seeded
            if (db.floorDao().getAllFloorsSync().isEmpty()) {
                Log.d(TAG, "Seeding database with default USIU Library data...");

                long now = System.currentTimeMillis();
                long studentUserId = existingStudent != null ? existingStudent.getId() : 1;

                // 2. Seed Floors
                List<Floor> floors = Arrays.asList(
                    new Floor(1, "1st Floor - Quiet Study Zone", "Individual cubicles and quiet reading areas", 24),
                    new Floor(2, "2nd Floor - Discussion & Media Lab", "Group study pods and multimedia stations", 20),
                    new Floor(3, "3rd Floor - Computer Lab & Research Zone", "High-performance PCs and thesis research desks", 20)
                );
                db.floorDao().insertFloors(floors);

                // 3. Seed Seats across 3 floors
                List<Seat> seats = new ArrayList<>();

                // Floor 1: 24 Seats
                for (int i = 1; i <= 8; i++) {
                    String status = (i == 3) ? "OCCUPIED" : ((i == 5) ? "RESERVED" : "AVAILABLE");
                    seats.add(new Seat(1, "Individual Cubicles", "F1-A0" + i, "Individual Cubicle", status, true, false));
                }
                for (int i = 1; i <= 8; i++) {
                    String status = (i == 2 || i == 6) ? "OCCUPIED" : "AVAILABLE";
                    seats.add(new Seat(1, "General Study Tables", "F1-B0" + i, "Study Table", status, true, false));
                }
                for (int i = 1; i <= 8; i++) {
                    String status = (i == 4) ? "RESERVED" : ((i == 8) ? "MAINTENANCE" : "AVAILABLE");
                    seats.add(new Seat(1, "Silent Reading Nook", "F1-C0" + i, "Armchair Desk", status, false, false));
                }

                // Floor 2: 20 Seats
                for (int i = 1; i <= 8; i++) {
                    String status = (i == 1 || i == 2) ? "OCCUPIED" : ((i == 7) ? "RESERVED" : "AVAILABLE");
                    seats.add(new Seat(2, "Group Discussion Pods", "F2-A0" + i, "Discussion Pod", status, true, false));
                }
                for (int i = 1; i <= 6; i++) {
                    String status = (i == 4) ? "OCCUPIED" : "AVAILABLE";
                    seats.add(new Seat(2, "Collaborative Media Stations", "F2-B0" + i, "Media Desk", status, true, true));
                }
                for (int i = 1; i <= 6; i++) {
                    seats.add(new Seat(2, "Project Meeting Tables", "F2-C0" + i, "Group Table", "AVAILABLE", true, false));
                }

                // Floor 3: 20 Seats
                for (int i = 1; i <= 8; i++) {
                    String status = (i == 1 || i == 5) ? "OCCUPIED" : "AVAILABLE";
                    seats.add(new Seat(3, "Computer Lab Workstations", "F3-A0" + i, "PC Station", status, true, true));
                }
                for (int i = 1; i <= 6; i++) {
                    String status = (i == 2) ? "RESERVED" : "AVAILABLE";
                    seats.add(new Seat(3, "Reference Catalog Section", "F3-B0" + i, "Reference Desk", status, true, false));
                }
                for (int i = 1; i <= 6; i++) {
                    seats.add(new Seat(3, "Postgraduate Research Zone", "F3-C0" + i, "Research Desk", "AVAILABLE", true, true));
                }

                // Add specific wireframe showcase seats
                seats.add(new Seat(2, "Quiet Zone", "F2-QZ-B4", "Discussion Pod", "RESERVED", true, false));
                seats.add(new Seat(1, "Group Area", "F1-GA-A12", "Study Table", "AVAILABLE", true, false));
                seats.add(new Seat(3, "Computer Area", "F3-COMP-07", "PC Station", "AVAILABLE", true, true));
                seats.add(new Seat(2, "Quiet Zone", "F2-QZ-C3", "Discussion Pod", "AVAILABLE", true, false));

                db.seatDao().insertSeats(seats);

                // 4. Seed Reservations matching Figure 5 Wireframe
                // Active Upcoming: F2-QZ-B4
                long startTimeUpcoming = now + (15 * 60 * 1000); // 15 mins from now
                long endTimeUpcoming = startTimeUpcoming + (2 * 3600 * 1000);
                Reservation resUpcoming = new Reservation(
                    "USIU-250527-8F3K",
                    studentUserId,
                    "664201",
                    "Jane Wanjiru",
                    25,
                    "F2-QZ-B4",
                    2,
                    "Quiet Zone",
                    startTimeUpcoming,
                    endTimeUpcoming,
                    2,
                    "CONFIRMED",
                    now - (60 * 60 * 1000)
                );

                // Past 1: F1-GA-A12 (Completed)
                long past1Start = now - (2 * 24 * 3600 * 1000L); // 2 days ago
                long past1End = past1Start + (2 * 3600 * 1000L);
                Reservation resPast1 = new Reservation(
                    "USIU-250526-9A12",
                    studentUserId,
                    "664201",
                    "Jane Wanjiru",
                    12,
                    "F1-GA-A12",
                    1,
                    "Group Area",
                    past1Start,
                    past1End,
                    2,
                    "COMPLETED",
                    past1Start - (3 * 3600 * 1000L)
                );

                // Past 2: F3-COMP-07 (Completed)
                long past2Start = now - (4 * 24 * 3600 * 1000L); // 4 days ago
                long past2End = past2Start + (2 * 3600 * 1000L);
                Reservation resPast2 = new Reservation(
                    "USIU-250524-7C07",
                    studentUserId,
                    "664201",
                    "Jane Wanjiru",
                    50,
                    "F3-COMP-07",
                    3,
                    "Computer Area",
                    past2Start,
                    past2End,
                    2,
                    "COMPLETED",
                    past2Start - (3 * 3600 * 1000L)
                );

                // Cancelled: F2-QZ-C3 (Cancelled)
                long cancelStart = now - (5 * 24 * 3600 * 1000L); // 5 days ago
                long cancelEnd = cancelStart + (2 * 3600 * 1000L);
                Reservation resCancel = new Reservation(
                    "USIU-250523-3C03",
                    studentUserId,
                    "664201",
                    "Jane Wanjiru",
                    30,
                    "F2-QZ-C3",
                    2,
                    "Quiet Zone",
                    cancelStart,
                    cancelEnd,
                    2,
                    "CANCELLED",
                    cancelStart - (12 * 3600 * 1000L)
                );

                db.reservationDao().insertReservation(resUpcoming);
                db.reservationDao().insertReservation(resPast1);
                db.reservationDao().insertReservation(resPast2);
                db.reservationDao().insertReservation(resCancel);

                // Seed Notifications
                NotificationItem notif1 = new NotificationItem(
                    studentUserId,
                    "Booking Confirmed! 🎉",
                    "Your reservation for Seat F2-QZ-B4 (2nd Floor - Quiet Zone) has been confirmed.",
                    "CONFIRMATION",
                    now - (60 * 60 * 1000),
                    false
                );
                NotificationItem notif2 = new NotificationItem(
                    studentUserId,
                    "15-Minute Check-in Reminder ⏰",
                    "Please check in at the library desk within 15 minutes of your booking start time to avoid auto-cancellation.",
                    "REMINDER",
                    now - (15 * 60 * 1000),
                    false
                );
                db.notificationDao().insertNotification(notif1);
                db.notificationDao().insertNotification(notif2);

                Log.d(TAG, "Database successfully seeded with USIU Library initial data.");
            }
        });
    }
}

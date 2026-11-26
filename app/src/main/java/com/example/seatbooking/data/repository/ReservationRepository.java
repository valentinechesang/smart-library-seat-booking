package com.example.seatbooking.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.seatbooking.data.dao.NotificationDao;
import com.example.seatbooking.data.dao.ReservationDao;
import com.example.seatbooking.data.dao.SeatDao;
import com.example.seatbooking.data.database.DatabaseClient;
import com.example.seatbooking.data.entity.NotificationItem;
import com.example.seatbooking.data.entity.Reservation;
import com.example.seatbooking.data.entity.Seat;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;

public class ReservationRepository {

    private final ReservationDao reservationDao;
    private final SeatDao seatDao;
    private final NotificationDao notificationDao;
    private final ExecutorService executorService;

    public interface BookingCallback {
        void onSuccess(Reservation reservation);
        void onError(String errorMessage);
    }

    public interface ActionCallback {
        void onSuccess(String message);
        void onError(String errorMessage);
    }

    public ReservationRepository(Context context) {
        DatabaseClient client = DatabaseClient.getInstance(context);
        reservationDao = client.getAppDatabase().reservationDao();
        seatDao = client.getAppDatabase().seatDao();
        notificationDao = client.getAppDatabase().notificationDao();
        executorService = client.getExecutorService();
    }

    public void createReservation(long userId, String studentId, String studentName, Seat seat, int durationHours, BookingCallback callback) {
        executorService.execute(() -> {
            long now = System.currentTimeMillis();
            long endTime = now + ((long) durationHours * 3600 * 1000);

            // Ensure seat exists in database with valid ID
            Seat dbSeat = seatDao.getSeatBySeatNumber(seat.getSeatNumber());
            long actualSeatId;
            if (dbSeat != null) {
                actualSeatId = dbSeat.getId();
            } else {
                actualSeatId = seatDao.insertSeat(seat);
            }
            seat.setId(actualSeatId);

            // 1. Double booking prevention check for the specific seat
            int conflicts = reservationDao.checkDoubleBooking(actualSeatId, now, endTime);
            if (conflicts > 0) {
                callback.onError("Seat " + seat.getSeatNumber() + " has already been reserved for the selected time slot.");
                return;
            }

            // 2. Check if student has an overlapping active reservation for this exact time window
            if (userId > 0) {
                int userConflicts = reservationDao.checkUserDoubleBooking(userId, now, endTime);
                if (userConflicts > 0) {
                    callback.onError("You already have an active reservation during this time window. Please choose another time or cancel your existing booking.");
                    return;
                }
            }

            // 3. Generate booking ID
            String shortUuid = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            String bookingId = "USIU-BK-" + shortUuid;

            Reservation reservation = new Reservation(
                bookingId,
                userId,
                studentId,
                studentName,
                seat.getId(),
                seat.getSeatNumber(),
                seat.getFloorNumber(),
                seat.getSectionName(),
                now,
                endTime,
                durationHours,
                "CONFIRMED",
                now
            );

            long rowId = reservationDao.insertReservation(reservation);
            reservation.setId(rowId);

            // Update seat status to RESERVED (Yellow)
            seatDao.updateSeatStatus(seat.getId(), "RESERVED");

            // Insert confirmation notification
            NotificationItem confirmationNotif = new NotificationItem(
                userId,
                "Booking Confirmed! 🎉",
                "Successfully booked Seat " + seat.getSeatNumber() + " (" + seat.getFloorNumber() + "th Floor) for " + durationHours + " hour(s). Booking ID: " + bookingId,
                "CONFIRMATION",
                now,
                false
            );
            notificationDao.insertNotification(confirmationNotif);

            callback.onSuccess(reservation);
        });
    }

    public LiveData<List<Reservation>> getReservationsByUserId(long userId) {
        return reservationDao.getReservationsByUserId(userId);
    }

    public LiveData<List<Reservation>> getReservationsByUserIdAndStatus(long userId, String status) {
        return reservationDao.getReservationsByUserIdAndStatus(userId, status);
    }

    public LiveData<List<Reservation>> getAllReservations() {
        return reservationDao.getAllReservations();
    }

    public void cancelReservation(Reservation reservation, ActionCallback callback) {
        executorService.execute(() -> {
            reservation.setStatus("CANCELLED");
            reservationDao.updateReservation(reservation);

            // Update seat back to AVAILABLE
            seatDao.updateSeatStatus(reservation.getSeatId(), "AVAILABLE");

            // Notification
            NotificationItem cancelNotif = new NotificationItem(
                reservation.getUserId(),
                "Reservation Cancelled ❌",
                "Your reservation for Seat " + reservation.getSeatNumber() + " has been cancelled.",
                "CANCELLATION",
                System.currentTimeMillis(),
                false
            );
            notificationDao.insertNotification(cancelNotif);

            callback.onSuccess("Reservation successfully cancelled.");
        });
    }

    public void extendReservation(Reservation reservation, int extraHours, ActionCallback callback) {
        executorService.execute(() -> {
            long newEndTime = reservation.getEndTime() + ((long) extraHours * 3600 * 1000);
            int newDuration = reservation.getDurationHours() + extraHours;

            reservation.setEndTime(newEndTime);
            reservation.setDurationHours(newDuration);
            reservationDao.updateReservation(reservation);

            // Notification
            NotificationItem extendNotif = new NotificationItem(
                reservation.getUserId(),
                "Reservation Extended ⏳",
                "Your reservation for Seat " + reservation.getSeatNumber() + " has been extended by " + extraHours + " hour(s).",
                "CONFIRMATION",
                System.currentTimeMillis(),
                false
            );
            notificationDao.insertNotification(extendNotif);

            callback.onSuccess("Reservation extended by " + extraHours + " hour(s).");
        });
    }

    public void checkInReservation(String bookingId, ActionCallback callback) {
        executorService.execute(() -> {
            Reservation reservation = reservationDao.getReservationByBookingId(bookingId);
            if (reservation == null) {
                callback.onError("Invalid Booking ID or QR Code.");
                return;
            }

            if ("CANCELLED".equals(reservation.getStatus()) || "EXPIRED".equals(reservation.getStatus())) {
                callback.onError("This reservation is no longer active (" + reservation.getStatus() + ").");
                return;
            }

            if ("CHECKED_IN".equals(reservation.getStatus())) {
                callback.onError("Student is already checked in for Seat " + reservation.getSeatNumber() + ".");
                return;
            }

            reservation.setStatus("CHECKED_IN");
            reservationDao.updateReservation(reservation);

            // Update seat to OCCUPIED (Red)
            seatDao.updateSeatStatus(reservation.getSeatId(), "OCCUPIED");

            // Notification
            NotificationItem checkInNotif = new NotificationItem(
                reservation.getUserId(),
                "Check-In Verified! ✅",
                "You have checked in for Seat " + reservation.getSeatNumber() + ". Enjoy your study session!",
                "CONFIRMATION",
                System.currentTimeMillis(),
                false
            );
            notificationDao.insertNotification(checkInNotif);

            callback.onSuccess("Check-in successful for " + reservation.getStudentName() + " (Seat " + reservation.getSeatNumber() + ").");
        });
    }

    public void releaseExpiredSeats(ActionCallback callback) {
        executorService.execute(() -> {
            long now = System.currentTimeMillis();
            long gracePeriodMs = 15 * 60 * 1000; // 15 minutes grace period
            List<Reservation> expired = reservationDao.getExpiredUnclaimedReservations(now, gracePeriodMs);

            int releasedCount = 0;
            for (Reservation res : expired) {
                res.setStatus("EXPIRED");
                reservationDao.updateReservation(res);

                seatDao.updateSeatStatus(res.getSeatId(), "AVAILABLE");

                NotificationItem expireNotif = new NotificationItem(
                    res.getUserId(),
                    "Reservation Expired ⏰",
                    "Your reservation for Seat " + res.getSeatNumber() + " was released due to non-check-in within the 15-minute grace period.",
                    "EXPIRATION",
                    now,
                    false
                );
                notificationDao.insertNotification(expireNotif);
                releasedCount++;
            }

            callback.onSuccess("Released " + releasedCount + " unused seat(s).");
        });
    }

    public LiveData<Integer> getCheckedInCount() {
        return reservationDao.getCheckedInCount();
    }

    public LiveData<Integer> getConfirmedCount() {
        return reservationDao.getConfirmedCount();
    }
}

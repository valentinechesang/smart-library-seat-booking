package com.example.seatbooking.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.seatbooking.data.entity.Reservation;

import java.util.List;

@Dao
public interface ReservationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertReservation(Reservation reservation);

    @Update
    void updateReservation(Reservation reservation);

    @Query("SELECT * FROM reservations WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<Reservation>> getReservationsByUserId(long userId);

    @Query("SELECT * FROM reservations WHERE userId = :userId AND status IN ('CONFIRMED', 'CHECKED_IN') ORDER BY startTime ASC")
    LiveData<List<Reservation>> getActiveReservationsByUserId(long userId);

    @Query("SELECT * FROM reservations WHERE userId = :userId AND status = :status ORDER BY createdAt DESC")
    LiveData<List<Reservation>> getReservationsByUserIdAndStatus(long userId, String status);

    @Query("SELECT * FROM reservations ORDER BY createdAt DESC")
    LiveData<List<Reservation>> getAllReservations();

    @Query("SELECT * FROM reservations ORDER BY createdAt DESC")
    List<Reservation> getAllReservationsSync();

    @Query("SELECT * FROM reservations WHERE bookingId = :bookingId LIMIT 1")
    Reservation getReservationByBookingId(String bookingId);

    @Query("SELECT * FROM reservations WHERE id = :id LIMIT 1")
    Reservation getReservationById(long id);

    @Query("SELECT * FROM reservations WHERE seatId = :seatId AND status IN ('CONFIRMED', 'CHECKED_IN') LIMIT 1")
    Reservation getActiveReservationForSeat(long seatId);

    @Query("SELECT * FROM reservations WHERE userId = :userId AND status IN ('CONFIRMED', 'CHECKED_IN') LIMIT 1")
    Reservation getActiveReservationForUser(long userId);

    // Double booking prevention check
    @Query("SELECT COUNT(*) FROM reservations WHERE seatId = :seatId AND status IN ('CONFIRMED', 'CHECKED_IN') AND ((startTime < :endTime AND endTime > :startTime))")
    int checkDoubleBooking(long seatId, long startTime, long endTime);

    @Query("SELECT COUNT(*) FROM reservations WHERE userId = :userId AND status IN ('CONFIRMED', 'CHECKED_IN') AND ((startTime < :endTime AND endTime > :startTime))")
    int checkUserDoubleBooking(long userId, long startTime, long endTime);

    @Query("SELECT * FROM reservations WHERE status = 'CONFIRMED' AND startTime + :gracePeriodMs < :currentTime")
    List<Reservation> getExpiredUnclaimedReservations(long currentTime, long gracePeriodMs);

    @Query("SELECT COUNT(*) FROM reservations WHERE status = 'CHECKED_IN'")
    LiveData<Integer> getCheckedInCount();

    @Query("SELECT COUNT(*) FROM reservations WHERE status = 'CONFIRMED'")
    LiveData<Integer> getConfirmedCount();
}

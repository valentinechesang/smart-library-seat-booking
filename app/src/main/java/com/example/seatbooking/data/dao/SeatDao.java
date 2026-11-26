package com.example.seatbooking.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.seatbooking.data.entity.Seat;

import java.util.List;

@Dao
public interface SeatDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSeats(List<Seat> seats);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertSeat(Seat seat);

    @Query("SELECT * FROM seats WHERE seatNumber = :seatNumber LIMIT 1")
    Seat getSeatBySeatNumber(String seatNumber);

    @Update
    void updateSeat(Seat seat);

    @Query("SELECT * FROM seats WHERE floorNumber = :floorNumber ORDER BY seatNumber ASC")
    LiveData<List<Seat>> getSeatsByFloor(int floorNumber);

    @Query("SELECT * FROM seats WHERE floorNumber = :floorNumber ORDER BY seatNumber ASC")
    List<Seat> getSeatsByFloorSync(int floorNumber);

    @Query("SELECT * FROM seats WHERE floorNumber = :floorNumber AND sectionName = :sectionName ORDER BY seatNumber ASC")
    LiveData<List<Seat>> getSeatsByFloorAndSection(int floorNumber, String sectionName);

    @Query("SELECT * FROM seats WHERE id = :id LIMIT 1")
    Seat getSeatById(long id);

    @Query("UPDATE seats SET status = :status WHERE id = :id")
    void updateSeatStatus(long id, String status);

    @Query("SELECT COUNT(*) FROM seats WHERE floorNumber = :floorNumber")
    LiveData<Integer> getTotalSeatsCountByFloor(int floorNumber);

    @Query("SELECT COUNT(*) FROM seats WHERE floorNumber = :floorNumber AND status = 'AVAILABLE'")
    LiveData<Integer> getAvailableSeatsCountByFloor(int floorNumber);

    @Query("SELECT COUNT(*) FROM seats WHERE floorNumber = :floorNumber AND status = 'OCCUPIED'")
    LiveData<Integer> getOccupiedSeatsCountByFloor(int floorNumber);

    @Query("SELECT COUNT(*) FROM seats WHERE floorNumber = :floorNumber AND status = 'RESERVED'")
    LiveData<Integer> getReservedSeatsCountByFloor(int floorNumber);

    @Query("SELECT COUNT(*) FROM seats")
    LiveData<Integer> getTotalSeatsCountAll();

    @Query("SELECT COUNT(*) FROM seats WHERE status = 'AVAILABLE'")
    LiveData<Integer> getAvailableSeatsCountAll();

    @Query("SELECT COUNT(*) FROM seats WHERE status = 'OCCUPIED'")
    LiveData<Integer> getOccupiedSeatsCountAll();

    @Query("SELECT COUNT(*) FROM seats WHERE status = 'RESERVED'")
    LiveData<Integer> getReservedSeatsCountAll();
}

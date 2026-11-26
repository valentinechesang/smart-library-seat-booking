package com.example.seatbooking.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.seatbooking.data.entity.Floor;

import java.util.List;

@Dao
public interface FloorDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertFloors(List<Floor> floors);

    @Query("SELECT * FROM floors ORDER BY floorNumber ASC")
    LiveData<List<Floor>> getAllFloors();

    @Query("SELECT * FROM floors ORDER BY floorNumber ASC")
    List<Floor> getAllFloorsSync();

    @Query("SELECT * FROM floors WHERE floorNumber = :floorNumber LIMIT 1")
    Floor getFloorByNumber(int floorNumber);
}

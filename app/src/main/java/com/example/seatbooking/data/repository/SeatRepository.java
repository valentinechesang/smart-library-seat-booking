package com.example.seatbooking.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.seatbooking.data.dao.SeatDao;
import com.example.seatbooking.data.database.DatabaseClient;
import com.example.seatbooking.data.entity.Seat;

import java.util.List;
import java.util.concurrent.ExecutorService;

public class SeatRepository {

    private final SeatDao seatDao;
    private final ExecutorService executorService;

    public interface SeatCallback<T> {
        void onResult(T result);
    }

    public SeatRepository(Context context) {
        DatabaseClient client = DatabaseClient.getInstance(context);
        seatDao = client.getAppDatabase().seatDao();
        executorService = client.getExecutorService();
    }

    public LiveData<List<Seat>> getSeatsByFloor(int floorNumber) {
        return seatDao.getSeatsByFloor(floorNumber);
    }

    public LiveData<List<Seat>> getSeatsByFloorAndSection(int floorNumber, String sectionName) {
        return seatDao.getSeatsByFloorAndSection(floorNumber, sectionName);
    }

    public void updateSeatStatus(long seatId, String status, Runnable onComplete) {
        executorService.execute(() -> {
            seatDao.updateSeatStatus(seatId, status);
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    public LiveData<Integer> getTotalSeatsCountByFloor(int floorNumber) {
        return seatDao.getTotalSeatsCountByFloor(floorNumber);
    }

    public LiveData<Integer> getAvailableSeatsCountByFloor(int floorNumber) {
        return seatDao.getAvailableSeatsCountByFloor(floorNumber);
    }

    public LiveData<Integer> getOccupiedSeatsCountByFloor(int floorNumber) {
        return seatDao.getOccupiedSeatsCountByFloor(floorNumber);
    }

    public LiveData<Integer> getReservedSeatsCountByFloor(int floorNumber) {
        return seatDao.getReservedSeatsCountByFloor(floorNumber);
    }

    public LiveData<Integer> getTotalSeatsCountAll() {
        return seatDao.getTotalSeatsCountAll();
    }

    public LiveData<Integer> getAvailableSeatsCountAll() {
        return seatDao.getAvailableSeatsCountAll();
    }

    public LiveData<Integer> getOccupiedSeatsCountAll() {
        return seatDao.getOccupiedSeatsCountAll();
    }

    public LiveData<Integer> getReservedSeatsCountAll() {
        return seatDao.getReservedSeatsCountAll();
    }
}

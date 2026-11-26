package com.example.seatbooking.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "floors")
public class Floor {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private int floorNumber; // 1, 2, or 3
    private String name; // e.g. "1st Floor - Quiet Zone"
    private String description;
    private int totalSeats;

    public Floor(int floorNumber, String name, String description, int totalSeats) {
        this.floorNumber = floorNumber;
        this.name = name;
        this.description = description;
        this.totalSeats = totalSeats;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public void setFloorNumber(int floorNumber) {
        this.floorNumber = floorNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }
}

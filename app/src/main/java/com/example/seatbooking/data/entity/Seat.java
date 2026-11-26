package com.example.seatbooking.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "seats")
public class Seat {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private int floorNumber; // 1, 2, or 3
    private String sectionName; // e.g. "Individual Cubicles"
    private String seatNumber; // e.g. "F1-A01"
    private String seatType; // e.g. "Cubicle", "PC Station", "Group Table"
    private String status; // "AVAILABLE", "OCCUPIED", "RESERVED", "MAINTENANCE"
    private boolean hasPowerOutlet;
    private boolean hasComputer;

    public Seat(int floorNumber, String sectionName, String seatNumber, String seatType, String status, boolean hasPowerOutlet, boolean hasComputer) {
        this.floorNumber = floorNumber;
        this.sectionName = sectionName;
        this.seatNumber = seatNumber;
        this.seatType = seatType;
        this.status = status;
        this.hasPowerOutlet = hasPowerOutlet;
        this.hasComputer = hasComputer;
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

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public String getSeatType() {
        return seatType;
    }

    public void setSeatType(String seatType) {
        this.seatType = seatType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isHasPowerOutlet() {
        return hasPowerOutlet;
    }

    public void setHasPowerOutlet(boolean hasPowerOutlet) {
        this.hasPowerOutlet = hasPowerOutlet;
    }

    public boolean isHasComputer() {
        return hasComputer;
    }

    public void setHasComputer(boolean hasComputer) {
        this.hasComputer = hasComputer;
    }
}

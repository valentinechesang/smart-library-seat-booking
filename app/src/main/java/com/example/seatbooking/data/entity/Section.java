package com.example.seatbooking.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sections")
public class Section {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private int floorNumber; // 1, 2, or 3
    private String name; // e.g. "Individual Cubicles", "Group Study", "Computer Lab"
    private String description;

    public Section(int floorNumber, String name, String description) {
        this.floorNumber = floorNumber;
        this.name = name;
        this.description = description;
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
}

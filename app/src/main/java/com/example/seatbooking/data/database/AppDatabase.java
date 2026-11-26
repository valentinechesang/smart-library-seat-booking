package com.example.seatbooking.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.seatbooking.data.dao.FloorDao;
import com.example.seatbooking.data.dao.NotificationDao;
import com.example.seatbooking.data.dao.ReservationDao;
import com.example.seatbooking.data.dao.SeatDao;
import com.example.seatbooking.data.dao.UserDao;
import com.example.seatbooking.data.entity.Floor;
import com.example.seatbooking.data.entity.NotificationItem;
import com.example.seatbooking.data.entity.Reservation;
import com.example.seatbooking.data.entity.Seat;
import com.example.seatbooking.data.entity.Section;
import com.example.seatbooking.data.entity.User;

@Database(entities = {User.class, Floor.class, Section.class, Seat.class, Reservation.class, NotificationItem.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DB_NAME = "usiu_seat_booking.db";
    private static volatile AppDatabase instance;

    public abstract UserDao userDao();
    public abstract FloorDao floorDao();
    public abstract SeatDao seatDao();
    public abstract ReservationDao reservationDao();
    public abstract NotificationDao notificationDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, DB_NAME)
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}

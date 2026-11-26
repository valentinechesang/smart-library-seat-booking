package com.example.seatbooking.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.seatbooking.data.entity.User;

import java.util.List;

@Dao
public interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertUser(User user);

    @Update
    void updateUser(User user);

    @Query("SELECT * FROM users WHERE (LOWER(TRIM(studentId)) = LOWER(TRIM(:identifier)) OR LOWER(TRIM(email)) = LOWER(TRIM(:identifier)) OR (LOWER(TRIM(:identifier)) IN ('admin', 'librarian') AND role = 'LIBRARIAN') OR (LOWER(TRIM(:identifier)) = 'student' AND role = 'STUDENT')) AND TRIM(password) = TRIM(:password) LIMIT 1")
    User login(String identifier, String password);

    @Query("SELECT * FROM users WHERE LOWER(TRIM(studentId)) = LOWER(TRIM(:studentId)) OR LOWER(TRIM(email)) = LOWER(TRIM(:email)) LIMIT 1")
    User findByStudentIdOrEmail(String studentId, String email);

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    User getUserById(long id);

    @Query("UPDATE users SET password = :newPassword WHERE id = :userId")
    void updatePassword(long userId, String newPassword);

    @Query("SELECT * FROM users WHERE role = :role")
    LiveData<List<User>> getUsersByRole(String role);
}

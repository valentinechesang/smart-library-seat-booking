package com.example.seatbooking.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.seatbooking.data.dao.NotificationDao;
import com.example.seatbooking.data.database.DatabaseClient;
import com.example.seatbooking.data.entity.NotificationItem;

import java.util.List;
import java.util.concurrent.ExecutorService;

public class NotificationRepository {

    private final NotificationDao notificationDao;
    private final ExecutorService executorService;

    public NotificationRepository(Context context) {
        DatabaseClient client = DatabaseClient.getInstance(context);
        notificationDao = client.getAppDatabase().notificationDao();
        executorService = client.getExecutorService();
    }

    public LiveData<List<NotificationItem>> getNotificationsByUserId(long userId) {
        return notificationDao.getNotificationsByUserId(userId);
    }

    public LiveData<Integer> getUnreadCount(long userId) {
        return notificationDao.getUnreadCount(userId);
    }

    public void markAllAsRead(long userId) {
        executorService.execute(() -> notificationDao.markAllAsRead(userId));
    }
}

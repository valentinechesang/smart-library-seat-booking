package com.example.seatbooking.data.database;

import android.content.Context;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DatabaseClient {
    private static volatile DatabaseClient instance;
    private final AppDatabase appDatabase;
    private final ExecutorService executorService;

    private DatabaseClient(Context context) {
        appDatabase = AppDatabase.getInstance(context);
        executorService = Executors.newFixedThreadPool(4);
    }

    public static synchronized DatabaseClient getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseClient(context);
        }
        return instance;
    }

    public AppDatabase getAppDatabase() {
        return appDatabase;
    }

    public ExecutorService getExecutorService() {
        return executorService;
    }
}

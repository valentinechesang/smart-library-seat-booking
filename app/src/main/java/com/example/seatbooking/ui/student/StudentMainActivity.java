package com.example.seatbooking.ui.student;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.seatbooking.R;
import com.example.seatbooking.data.repository.NotificationRepository;
import com.example.seatbooking.databinding.ActivityStudentMainBinding;
import com.example.seatbooking.ui.auth.LoginActivity;
import com.example.seatbooking.utils.SessionManager;

public class StudentMainActivity extends AppCompatActivity {

    private ActivityStudentMainBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Header Menu Shortcut
        binding.btnHeaderMenu.setOnClickListener(v -> {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_profile);
        });

        // Header Bell Shortcut to Notifications
        binding.btnHeaderBell.setOnClickListener(v -> {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_notifications);
        });

        // Dynamic Unread Badge
        NotificationRepository notifRepo = new NotificationRepository(this);
        notifRepo.getUnreadCount(sessionManager.getUserId()).observe(this, count -> {
            binding.viewNotifBadge.setVisibility(count != null && count > 0 ? View.VISIBLE : View.GONE);
        });

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_seats) {
                loadFragment(new AvailableSeatsFragment());
                return true;
            } else if (itemId == R.id.nav_bookings) {
                loadFragment(new MyBookingsFragment());
                return true;
            } else if (itemId == R.id.nav_book_seat) {
                startActivity(new Intent(this, SeatBookingActivity.class));
                return false;
            } else if (itemId == R.id.nav_notifications) {
                loadFragment(new NotificationsFragment());
                return true;
            } else if (itemId == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
                return true;
            }
            return false;
        });

        // Default fragment
        if (savedInstanceState == null) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_seats);
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}

package com.example.seatbooking.ui.admin;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.seatbooking.R;
import com.example.seatbooking.databinding.ActivityLibrarianDashboardBinding;
import com.example.seatbooking.ui.auth.LoginActivity;
import com.example.seatbooking.utils.SessionManager;

public class LibrarianDashboardActivity extends AppCompatActivity {

    private ActivityLibrarianDashboardBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLibrarianDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        String name = sessionManager.getFullName();
        if (name != null && !name.isEmpty()) {
            binding.tvAdminTitle.setText("Librarian: " + name);
        } else {
            binding.tvAdminTitle.setText("Librarian Dashboard");
        }

        binding.btnAdminLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        binding.adminBottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_admin_occupancy) {
                loadFragment(new LibrarianOccupancyFragment());
                return true;
            } else if (itemId == R.id.nav_admin_reservations) {
                loadFragment(new LibrarianReservationsFragment());
                return true;
            } else if (itemId == R.id.nav_admin_reports) {
                loadFragment(new ReportsAnalyticsFragment());
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            binding.adminBottomNav.setSelectedItemId(R.id.nav_admin_occupancy);
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.adminFragmentContainer, fragment)
                .commit();
    }
}

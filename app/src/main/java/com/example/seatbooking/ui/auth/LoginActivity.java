package com.example.seatbooking.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.seatbooking.data.database.DatabaseSeeder;
import com.example.seatbooking.data.entity.User;
import com.example.seatbooking.data.repository.UserRepository;
import com.example.seatbooking.databinding.ActivityLoginBinding;
import com.example.seatbooking.ui.admin.LibrarianDashboardActivity;
import com.example.seatbooking.ui.student.StudentMainActivity;
import com.example.seatbooking.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private UserRepository userRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Seeder & Repositories
        DatabaseSeeder.seedIfNecessary(this);
        userRepository = new UserRepository(this);
        sessionManager = new SessionManager(this);

        // Do not auto-skip so Login screen, Demos, Register, and Forgot Password are always accessible
        // if (sessionManager.isLoggedIn()) {
        //     navigateToHome();
        //     return;
        // }

        // Check if coming from registration
        checkRegistrationIntent(getIntent());

        // Login Submit
        binding.btnLogin.setOnClickListener(v -> performLogin());

        // Quick Demo Sign In
        binding.btnDemoStudent.setOnClickListener(v -> {
            binding.etIdentifier.setText("664201");
            binding.etPassword.setText("password123");
            performLogin();
        });

        binding.btnDemoLibrarian.setOnClickListener(v -> {
            binding.etIdentifier.setText("LIB-101");
            binding.etPassword.setText("admin123");
            performLogin();
        });

        // Navigation Links
        binding.tvRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        binding.tvForgotPassword.setOnClickListener(v -> startActivity(new Intent(this, ForgotPasswordActivity.class)));
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        checkRegistrationIntent(intent);
    }

    private void checkRegistrationIntent(Intent intent) {
        if (intent != null && intent.hasExtra("registered_student_id")) {
            String registeredId = intent.getStringExtra("registered_student_id");
            binding.etIdentifier.setText(registeredId);
            binding.etPassword.setText("");
            binding.etPassword.requestFocus();
            Toast.makeText(this, "Registration successful! Enter your password to sign in.", Toast.LENGTH_LONG).show();
        }
    }

    private void performLogin() {
        String identifier = binding.etIdentifier.getText() != null ? binding.etIdentifier.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";

        if (identifier.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter your Student ID/Email and password.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnLogin.setEnabled(false);
        userRepository.login(identifier, password, user -> runOnUiThread(() -> {
            binding.btnLogin.setEnabled(true);
            if (user != null) {
                sessionManager.createLoginSession(user);
                Toast.makeText(this, "Welcome " + user.getFullName() + "!", Toast.LENGTH_SHORT).show();
                navigateToHome();
            } else {
                Toast.makeText(this, "Invalid credentials. Please check your Student ID and password.", Toast.LENGTH_LONG).show();
            }
        }));
    }

    private void navigateToHome() {
        if (sessionManager.isLibrarian()) {
            startActivity(new Intent(this, LibrarianDashboardActivity.class));
        } else {
            startActivity(new Intent(this, StudentMainActivity.class));
        }
        finish();
    }
}

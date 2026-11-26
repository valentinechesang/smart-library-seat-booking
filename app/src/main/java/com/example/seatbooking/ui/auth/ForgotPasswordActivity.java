package com.example.seatbooking.ui.auth;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.seatbooking.data.repository.UserRepository;
import com.example.seatbooking.databinding.ActivityForgotPasswordBinding;

public class ForgotPasswordActivity extends AppCompatActivity {

    private ActivityForgotPasswordBinding binding;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userRepository = new UserRepository(this);

        binding.btnResetSubmit.setOnClickListener(v -> performPasswordReset());
        binding.tvForgotBackToLogin.setOnClickListener(v -> finish());
    }

    private void performPasswordReset() {
        String identifier = binding.etResetIdentifier.getText() != null ? binding.etResetIdentifier.getText().toString().trim() : "";
        String newPassword = binding.etNewPassword.getText() != null ? binding.etNewPassword.getText().toString().trim() : "";

        if (identifier.isEmpty()) {
            Toast.makeText(this, "Please enter your Student ID or Email.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPassword.isEmpty() || newPassword.length() < 4) {
            Toast.makeText(this, "Please enter a new password (at least 4 characters).", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnResetSubmit.setEnabled(false);

        userRepository.resetPassword(identifier, newPassword, success -> runOnUiThread(() -> {
            binding.btnResetSubmit.setEnabled(true);
            if (success) {
                Toast.makeText(this, "Password updated successfully! You can now log in with your new password.", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "No student account found for '" + identifier + "'. Please check your Student ID or Email.", Toast.LENGTH_LONG).show();
            }
        }));
    }
}

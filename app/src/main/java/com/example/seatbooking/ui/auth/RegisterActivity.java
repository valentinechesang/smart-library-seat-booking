package com.example.seatbooking.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.seatbooking.data.entity.User;
import com.example.seatbooking.data.repository.UserRepository;
import com.example.seatbooking.databinding.ActivityRegisterBinding;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userRepository = new UserRepository(this);

        binding.btnRegisterSubmit.setOnClickListener(v -> performRegistration());
        binding.tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void performRegistration() {
        String studentId = binding.etRegStudentId.getText() != null ? binding.etRegStudentId.getText().toString().trim() : "";
        String fullName = binding.etRegFullName.getText() != null ? binding.etRegFullName.getText().toString().trim() : "";
        String email = binding.etRegEmail.getText() != null ? binding.etRegEmail.getText().toString().trim() : "";
        String phone = binding.etRegPhone.getText() != null ? binding.etRegPhone.getText().toString().trim() : "";
        String password = binding.etRegPassword.getText() != null ? binding.etRegPassword.getText().toString().trim() : "";

        if (studentId.isEmpty() || fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnRegisterSubmit.setEnabled(false);
        User newUser = new User(studentId, fullName, email, password, "STUDENT", phone, System.currentTimeMillis());

        userRepository.registerUser(newUser, success -> runOnUiThread(() -> {
            binding.btnRegisterSubmit.setEnabled(true);
            if (success) {
                Intent intent = new Intent(this, LoginActivity.class);
                intent.putExtra("registered_student_id", studentId);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Student ID (" + studentId + ") or Email (" + email + ") is already registered.", Toast.LENGTH_LONG).show();
            }
        }));
    }
}

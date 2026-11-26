package com.example.seatbooking.ui.student;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.seatbooking.data.entity.Reservation;
import com.example.seatbooking.data.entity.Seat;
import com.example.seatbooking.data.repository.ReservationRepository;
import com.example.seatbooking.data.repository.SeatRepository;
import com.example.seatbooking.databinding.ActivitySeatBookingBinding;
import com.example.seatbooking.utils.DateTimeUtils;
import com.example.seatbooking.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SeatBookingActivity extends AppCompatActivity {

    private ActivitySeatBookingBinding binding;
    private ReservationRepository reservationRepository;
    private SeatRepository seatRepository;
    private SessionManager sessionManager;

    private int floorNumber = 2;
    private String sectionName = "Quiet Zone";
    private String seatNumber = "F2-QZ-B4";
    private long seatId = 1;
    private int selectedDurationHours = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySeatBookingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        reservationRepository = new ReservationRepository(this);
        seatRepository = new SeatRepository(this);
        sessionManager = new SessionManager(this);

        // Read extras if passed
        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra("floor_number")) floorNumber = intent.getIntExtra("floor_number", 2);
            if (intent.hasExtra("section_name")) sectionName = intent.getStringExtra("section_name");
            if (intent.hasExtra("seat_number")) seatNumber = intent.getStringExtra("seat_number");
            if (intent.hasExtra("seat_id")) seatId = intent.getLongExtra("seat_id", 1);
        }

        // Setup Views
        binding.tvBookingFloorValue.setText("Floor " + floorNumber);
        binding.tvBookingSectionValue.setText(sectionName);
        binding.tvBookingSeatCode.setText(seatNumber);

        binding.tvDetailsFloor.setText("Floor " + floorNumber);
        binding.tvDetailsSection.setText(sectionName);
        binding.tvDetailsSeatNum.setText(seatNumber);
        binding.tvMiniMapTitle.setText(sectionName + " – Floor " + floorNumber);
        binding.tvMiniSeatTarget.setText(seatNumber.length() >= 2 ? seatNumber.substring(seatNumber.length() - 2) : "B4");

        // Back button & Bell
        binding.btnBookingBack.setOnClickListener(v -> finish());
        binding.btnBookingBell.setOnClickListener(v -> finish());

        // Floor selector dialog
        binding.cardSelectFloor.setOnClickListener(v -> {
            String[] floors = {"Floor 1", "Floor 2", "Floor 3"};
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Select Floor")
                    .setItems(floors, (dialog, which) -> {
                        floorNumber = which + 1;
                        updateDisplayValues();
                    })
                    .show();
        });

        // Section selector dialog
        binding.cardSelectSection.setOnClickListener(v -> {
            String[] sections = {"Quiet Zone", "Group Area", "Silent Zone", "Computer Area"};
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Select Study Section")
                    .setItems(sections, (dialog, which) -> {
                        sectionName = sections[which];
                        updateDisplayValues();
                    })
                    .show();
        });

        // Duration Pills
        binding.btnDuration1h.setOnClickListener(v -> selectDuration(1));
        binding.btnDuration2h.setOnClickListener(v -> selectDuration(2));
        binding.btnDuration3h.setOnClickListener(v -> selectDuration(3));
        binding.btnDuration4h.setOnClickListener(v -> selectDuration(4));
        binding.btnDurationCustom.setOnClickListener(v -> selectDuration(2));

        selectDuration(2); // default 2 hours

        // Confirm Booking
        binding.btnSubmitBooking.setOnClickListener(v -> performBooking());
    }

    private void selectDuration(int hours) {
        selectedDurationHours = hours;

        stylePill(binding.btnDuration1h, hours == 1);
        stylePill(binding.btnDuration2h, hours == 2);
        stylePill(binding.btnDuration3h, hours == 3);
        stylePill(binding.btnDuration4h, hours == 4);
        stylePill(binding.btnDurationCustom, false);

        long now = System.currentTimeMillis();
        long end = now + ((long) selectedDurationHours * 3600 * 1000);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
        binding.tvSummaryDate.setText("Date: " + dateFormat.format(new Date(now)));
        binding.tvSummaryTime.setText("Time: " + DateTimeUtils.formatTimeSlot(now, end) + " (" + selectedDurationHours + (selectedDurationHours == 1 ? " Hour)" : " Hours)"));
    }

    private void stylePill(MaterialButton button, boolean isSelected) {
        if (isSelected) {
            button.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1E1B4B")));
            button.setTextColor(Color.WHITE);
            button.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#1E1B4B")));
        } else {
            button.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            button.setTextColor(Color.parseColor("#1E1B4B"));
            button.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#CBD5E1")));
        }
    }

    private void updateDisplayValues() {
        binding.tvBookingFloorValue.setText("Floor " + floorNumber);
        binding.tvBookingSectionValue.setText(sectionName);

        String prefix = "QZ";
        if ("Group Area".equals(sectionName)) prefix = "GA";
        else if ("Silent Zone".equals(sectionName)) prefix = "SZ";
        else if ("Computer Area".equals(sectionName)) prefix = "COMP";
        seatNumber = "F" + floorNumber + "-" + prefix + "-B4";

        binding.tvBookingSeatCode.setText(seatNumber);
        binding.tvDetailsFloor.setText("Floor " + floorNumber);
        binding.tvDetailsSection.setText(sectionName);
        binding.tvDetailsSeatNum.setText(seatNumber);
        binding.tvMiniMapTitle.setText(sectionName + " – Floor " + floorNumber);
    }

    private void performBooking() {
        binding.btnSubmitBooking.setEnabled(false);

        long userId = sessionManager.getUserId() > 0 ? sessionManager.getUserId() : 1;
        String studentId = !sessionManager.getStudentId().isEmpty() ? sessionManager.getStudentId() : "664201";
        String studentName = !sessionManager.getFullName().isEmpty() ? sessionManager.getFullName() : "Jane Wanjiru";

        Seat seat = new Seat(floorNumber, sectionName, seatNumber, "Study Seat", "AVAILABLE", true, false);
        seat.setId(seatId);

        reservationRepository.createReservation(
            userId,
            studentId,
            studentName,
            seat,
            selectedDurationHours,
            new ReservationRepository.BookingCallback() {
                @Override
                public void onSuccess(Reservation reservation) {
                    runOnUiThread(() -> {
                        Intent intent = new Intent(SeatBookingActivity.this, BookingConfirmationActivity.class);
                        intent.putExtra("booking_id", reservation.getBookingId());
                        intent.putExtra("seat_number", reservation.getSeatNumber());
                        intent.putExtra("floor_number", reservation.getFloorNumber());
                        intent.putExtra("section_name", reservation.getSectionName());
                        intent.putExtra("start_time", reservation.getStartTime());
                        intent.putExtra("end_time", reservation.getEndTime());
                        startActivity(intent);
                        finish();
                    });
                }

                @Override
                public void onError(String errorMessage) {
                    runOnUiThread(() -> {
                        binding.btnSubmitBooking.setEnabled(true);
                        Toast.makeText(SeatBookingActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    });
                }
            }
        );
    }
}

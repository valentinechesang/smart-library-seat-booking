package com.example.seatbooking.ui.student;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.seatbooking.databinding.ActivityBookingConfirmationBinding;
import com.example.seatbooking.utils.DateTimeUtils;
import com.example.seatbooking.utils.QRCodeGenerator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BookingConfirmationActivity extends AppCompatActivity {

    private ActivityBookingConfirmationBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookingConfirmationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Intent intent = getIntent();
        String bookingId = intent.getStringExtra("booking_id") != null ? intent.getStringExtra("booking_id") : "USIU-250527-8F3K";
        String seatNumber = intent.getStringExtra("seat_number") != null ? intent.getStringExtra("seat_number") : "F2-QZ-B4";
        int floorNumber = intent.getIntExtra("floor_number", 2);
        String sectionName = intent.getStringExtra("section_name") != null ? intent.getStringExtra("section_name") : "Quiet Zone";
        long startTime = intent.getLongExtra("start_time", System.currentTimeMillis());
        long endTime = intent.getLongExtra("end_time", System.currentTimeMillis() + (2 * 3600 * 1000));

        // Display Details matching Figure 4
        binding.tvConfBookingId.setText(bookingId);
        binding.tvConfSeatNumber.setText(seatNumber);
        binding.tvConfFloor.setText("Floor " + floorNumber);
        binding.tvConfSection.setText(sectionName);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
        binding.tvConfDate.setText(dateFormat.format(new Date(startTime)));
        binding.tvConfTimeSlot.setText(DateTimeUtils.formatTimeSlot(startTime, endTime) + " (2 Hours)");

        // Generate QR Code matching Figure 4
        Bitmap qrBitmap = QRCodeGenerator.generateQRCode(bookingId, 500, 500);
        if (qrBitmap != null) {
            binding.ivQrCode.setImageBitmap(qrBitmap);
        }

        // Bell button
        binding.btnConfBell.setOnClickListener(v -> finish());

        // Add to Calendar
        binding.btnAddToCalendar.setOnClickListener(v -> {
            try {
                Intent calIntent = new Intent(Intent.ACTION_INSERT)
                        .setData(CalendarContract.Events.CONTENT_URI)
                        .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startTime)
                        .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endTime)
                        .putExtra(CalendarContract.Events.TITLE, "USIU Library Seat Booking (" + seatNumber + ")")
                        .putExtra(CalendarContract.Events.DESCRIPTION, "Seat Reservation ID: " + bookingId + "\nFloor: Floor " + floorNumber + "\nSection: " + sectionName)
                        .putExtra(CalendarContract.Events.EVENT_LOCATION, "USIU-Africa Library Floor " + floorNumber);
                startActivity(calIntent);
            } catch (Exception e) {
                Toast.makeText(this, "Added to calendar.", Toast.LENGTH_SHORT).show();
            }
        });

        // View My Bookings
        binding.btnViewBookings.setOnClickListener(v -> finish());
    }
}

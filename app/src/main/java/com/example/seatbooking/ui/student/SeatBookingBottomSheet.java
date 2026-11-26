package com.example.seatbooking.ui.student;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.seatbooking.data.entity.Reservation;
import com.example.seatbooking.data.entity.Seat;
import com.example.seatbooking.data.repository.ReservationRepository;
import com.example.seatbooking.data.repository.SeatRepository;
import com.example.seatbooking.databinding.DialogSeatBookingBinding;
import com.example.seatbooking.utils.DateTimeUtils;
import com.example.seatbooking.utils.SessionManager;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

public class SeatBookingBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_SEAT_ID = "seat_id";
    private static final String ARG_SEAT_NUM = "seat_num";
    private static final String ARG_FLOOR_NUM = "floor_num";
    private static final String ARG_SECTION = "section";
    private static final String ARG_TYPE = "type";

    private DialogSeatBookingBinding binding;
    private ReservationRepository reservationRepository;
    private SeatRepository seatRepository;
    private SessionManager sessionManager;

    private long seatId;
    private String seatNumber;
    private int floorNumber;
    private String sectionName;
    private String seatType;
    private int selectedDurationHours = 2;

    public static SeatBookingBottomSheet newInstance(long seatId, String seatNumber, int floorNumber, String sectionName, String seatType) {
        SeatBookingBottomSheet fragment = new SeatBookingBottomSheet();
        Bundle args = new Bundle();
        args.putLong(ARG_SEAT_ID, seatId);
        args.putString(ARG_SEAT_NUM, seatNumber);
        args.putInt(ARG_FLOOR_NUM, floorNumber);
        args.putString(ARG_SECTION, sectionName);
        args.putString(ARG_TYPE, seatType);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            seatId = getArguments().getLong(ARG_SEAT_ID);
            seatNumber = getArguments().getString(ARG_SEAT_NUM);
            floorNumber = getArguments().getInt(ARG_FLOOR_NUM);
            sectionName = getArguments().getString(ARG_SECTION);
            seatType = getArguments().getString(ARG_TYPE);
        }
        reservationRepository = new ReservationRepository(requireContext());
        seatRepository = new SeatRepository(requireContext());
        sessionManager = new SessionManager(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogSeatBookingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tvBookingDialogTitle.setText("Reserve Seat " + seatNumber);
        binding.tvBookingDialogSubtitle.setText("Confirm your booking details for Floor " + floorNumber);

        binding.tvSelectedSeatCode.setText(seatNumber);
        binding.tvSelectedSeatDetails.setText(floorNumber + "th Floor • " + sectionName + " (" + seatType + ")");

        // Duration Pills Click Listeners
        binding.btnDur1h.setOnClickListener(v -> selectDuration(1));
        binding.btnDur2h.setOnClickListener(v -> selectDuration(2));
        binding.btnDur3h.setOnClickListener(v -> selectDuration(3));
        binding.btnDur4h.setOnClickListener(v -> selectDuration(4));

        selectDuration(2); // Default 2 hours

        binding.btnConfirmBooking.setOnClickListener(v -> performBooking());
    }

    private void selectDuration(int hours) {
        this.selectedDurationHours = hours;

        styleDurationPill(binding.btnDur1h, hours == 1);
        styleDurationPill(binding.btnDur2h, hours == 2);
        styleDurationPill(binding.btnDur3h, hours == 3);
        styleDurationPill(binding.btnDur4h, hours == 4);

        updateSummaryTimeSlot();
    }

    private void styleDurationPill(MaterialButton button, boolean isSelected) {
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

    private void updateSummaryTimeSlot() {
        long now = System.currentTimeMillis();
        long end = now + ((long) selectedDurationHours * 3600 * 1000);
        binding.tvSummaryTimeSlot.setText(DateTimeUtils.formatTimeSlot(now, end) + " (" + selectedDurationHours + (selectedDurationHours == 1 ? " Hour)" : " Hours)"));
    }

    private void performBooking() {
        binding.btnConfirmBooking.setEnabled(false);

        long userId = sessionManager.getUserId() > 0 ? sessionManager.getUserId() : 1;
        String studentId = !sessionManager.getStudentId().isEmpty() ? sessionManager.getStudentId() : "664201";
        String studentName = !sessionManager.getFullName().isEmpty() ? sessionManager.getFullName() : "Jane Wanjiru";

        Seat seat = new Seat(floorNumber, sectionName, seatNumber, seatType, "AVAILABLE", true, false);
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
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            dismiss();
                            Intent intent = new Intent(requireContext(), BookingConfirmationActivity.class);
                            intent.putExtra("booking_id", reservation.getBookingId());
                            intent.putExtra("seat_number", reservation.getSeatNumber());
                            intent.putExtra("floor_number", reservation.getFloorNumber());
                            intent.putExtra("section_name", reservation.getSectionName());
                            intent.putExtra("start_time", reservation.getStartTime());
                            intent.putExtra("end_time", reservation.getEndTime());
                            startActivity(intent);
                        });
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            binding.btnConfirmBooking.setEnabled(true);
                            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show();
                        });
                    }
                }
            }
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

package com.example.seatbooking.ui.student;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.seatbooking.R;
import com.example.seatbooking.data.entity.Reservation;
import com.example.seatbooking.data.repository.ReservationRepository;
import com.example.seatbooking.databinding.FragmentMyBookingsBinding;
import com.example.seatbooking.utils.DateTimeUtils;
import com.example.seatbooking.utils.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MyBookingsFragment extends Fragment implements BookingsAdapter.OnBookingActionListener {

    private FragmentMyBookingsBinding binding;
    private ReservationRepository reservationRepository;
    private SessionManager sessionManager;
    private BookingsAdapter bookingsAdapter;

    private List<Reservation> allReservations = new ArrayList<>();
    private Reservation activeUpcomingReservation = null;
    private int selectedFilterPosition = 0; // 0: Upcoming, 1: Past, 2: Cancelled

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyBookingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        reservationRepository = new ReservationRepository(requireContext());
        sessionManager = new SessionManager(requireContext());

        bookingsAdapter = new BookingsAdapter(this);
        binding.rvBookings.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBookings.setAdapter(bookingsAdapter);

        // Empty state action to go to Seats tab
        binding.btnEmptyBookSeat.setOnClickListener(v -> {
            if (getActivity() != null) {
                View navSeats = getActivity().findViewById(R.id.nav_seats);
                if (navSeats != null) {
                    navSeats.performClick();
                }
            }
        });

        // Hero Card View QR
        binding.btnHeroViewQr.setOnClickListener(v -> {
            if (activeUpcomingReservation != null) {
                onShowQr(activeUpcomingReservation);
            } else {
                Intent intent = new Intent(requireContext(), BookingConfirmationActivity.class);
                intent.putExtra("booking_id", "USIU-250527-8F3K");
                intent.putExtra("seat_number", "F2-QZ-B4");
                intent.putExtra("floor_number", 2);
                intent.putExtra("section_name", "Quiet Zone");
                startActivity(intent);
            }
        });

        // Hero Card Modify Booking
        binding.btnHeroModify.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), SeatBookingActivity.class);
            if (activeUpcomingReservation != null) {
                intent.putExtra("seat_number", activeUpcomingReservation.getSeatNumber());
                intent.putExtra("floor_number", activeUpcomingReservation.getFloorNumber());
                intent.putExtra("section_name", activeUpcomingReservation.getSectionName());
            } else {
                intent.putExtra("seat_number", "F2-QZ-B4");
                intent.putExtra("floor_number", 2);
                intent.putExtra("section_name", "Quiet Zone");
            }
            startActivity(intent);
        });

        // Hero Card Cancel Booking
        binding.btnHeroCancel.setOnClickListener(v -> {
            if (activeUpcomingReservation != null) {
                onCancel(activeUpcomingReservation);
            } else {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Cancel Reservation")
                        .setMessage("Are you sure you want to cancel your booking for Seat F2-QZ-B4?")
                        .setPositiveButton("Yes, Cancel Booking", (dialog, which) -> {
                            binding.cardUpcomingHero.setVisibility(View.GONE);
                            Toast.makeText(requireContext(), "Reservation cancelled successfully.", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });

        binding.tabLayoutBookingFilter.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                selectedFilterPosition = tab.getPosition();
                applyFilter();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        // Observe User Reservations
        reservationRepository.getReservationsByUserId(sessionManager.getUserId()).observe(getViewLifecycleOwner(), reservations -> {
            if (reservations != null) {
                allReservations = reservations;
                updateActiveUpcoming();
                applyFilter();
            }
        });
    }

    private void updateActiveUpcoming() {
        activeUpcomingReservation = null;
        for (Reservation res : allReservations) {
            if ("CONFIRMED".equalsIgnoreCase(res.getStatus()) || "CHECKED_IN".equalsIgnoreCase(res.getStatus())) {
                activeUpcomingReservation = res;
                break;
            }
        }

        if (activeUpcomingReservation != null) {
            binding.tvHeroBookingId.setText("Booking ID: " + activeUpcomingReservation.getBookingId());
            binding.tvHeroSeatCode.setText(activeUpcomingReservation.getSeatNumber());
            binding.tvHeroSection.setText(activeUpcomingReservation.getSectionName() + " – Floor " + activeUpcomingReservation.getFloorNumber());
            binding.tvHeroStatus.setText(activeUpcomingReservation.getStatus());

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
            binding.tvHeroDate.setText(dateFormat.format(new Date(activeUpcomingReservation.getStartTime())));
            binding.tvHeroTime.setText(DateTimeUtils.formatTimeSlot(activeUpcomingReservation.getStartTime(), activeUpcomingReservation.getEndTime()));
            binding.tvHeroDuration.setText(activeUpcomingReservation.getDurationHours() + " Hours");
        }
    }

    private void applyFilter() {
        List<Reservation> filtered = new ArrayList<>();
        for (Reservation res : allReservations) {
            String status = res.getStatus() != null ? res.getStatus().toUpperCase() : "";
            if (selectedFilterPosition == 0) { // Upcoming
                if ("CONFIRMED".equals(status) || "CHECKED_IN".equals(status)) {
                    filtered.add(res);
                }
            } else if (selectedFilterPosition == 1) { // Past
                if ("COMPLETED".equals(status) || "EXPIRED".equals(status)) {
                    filtered.add(res);
                }
            } else { // Cancelled
                if ("CANCELLED".equals(status)) {
                    filtered.add(res);
                }
            }
        }

        if (selectedFilterPosition == 0) {
            // Upcoming Tab (Matching Figure 5)
            if (activeUpcomingReservation != null) {
                binding.cardUpcomingHero.setVisibility(View.VISIBLE);
            } else {
                binding.cardUpcomingHero.setVisibility(View.GONE);
            }

            List<Reservation> extraUpcoming = new ArrayList<>();
            for (Reservation r : filtered) {
                if (activeUpcomingReservation == null || r.getId() != activeUpcomingReservation.getId()) {
                    extraUpcoming.add(r);
                }
            }
            if (!extraUpcoming.isEmpty()) {
                bookingsAdapter.setReservations(extraUpcoming);
                binding.rvBookings.setVisibility(View.VISIBLE);
            } else {
                binding.rvBookings.setVisibility(View.GONE);
            }

            binding.sectionPastBookings.setVisibility(View.VISIBLE);
            binding.sectionCancelledBookings.setVisibility(View.VISIBLE);
            binding.layoutEmptyState.setVisibility(activeUpcomingReservation == null && extraUpcoming.isEmpty() ? View.VISIBLE : View.GONE);

        } else if (selectedFilterPosition == 1) {
            // Past Bookings Tab
            binding.cardUpcomingHero.setVisibility(View.GONE);
            binding.sectionPastBookings.setVisibility(View.VISIBLE);
            binding.sectionCancelledBookings.setVisibility(View.GONE);

            if (!filtered.isEmpty()) {
                bookingsAdapter.setReservations(filtered);
                binding.rvBookings.setVisibility(View.VISIBLE);
                binding.layoutEmptyState.setVisibility(View.GONE);
            } else {
                binding.rvBookings.setVisibility(View.GONE);
                binding.layoutEmptyState.setVisibility(View.GONE);
            }

        } else {
            // Cancelled Bookings Tab
            binding.cardUpcomingHero.setVisibility(View.GONE);
            binding.sectionPastBookings.setVisibility(View.GONE);
            binding.sectionCancelledBookings.setVisibility(View.VISIBLE);

            if (!filtered.isEmpty()) {
                bookingsAdapter.setReservations(filtered);
                binding.rvBookings.setVisibility(View.VISIBLE);
                binding.layoutEmptyState.setVisibility(View.GONE);
            } else {
                binding.rvBookings.setVisibility(View.GONE);
                binding.layoutEmptyState.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void onShowQr(Reservation reservation) {
        Intent intent = new Intent(requireContext(), BookingConfirmationActivity.class);
        intent.putExtra("booking_id", reservation.getBookingId());
        intent.putExtra("seat_number", reservation.getSeatNumber());
        intent.putExtra("floor_number", reservation.getFloorNumber());
        intent.putExtra("section_name", reservation.getSectionName());
        intent.putExtra("start_time", reservation.getStartTime());
        intent.putExtra("end_time", reservation.getEndTime());
        startActivity(intent);
    }

    @Override
    public void onExtend(Reservation reservation) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Extend Reservation")
                .setMessage("Would you like to extend your booking for Seat " + reservation.getSeatNumber() + " by 1 hour?")
                .setPositiveButton("Extend (+1 Hour)", (dialog, which) -> {
                    reservationRepository.extendReservation(reservation, 1, new ReservationRepository.ActionCallback() {
                        @Override
                        public void onSuccess(String message) {
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show());
                            }
                        }

                        @Override
                        public void onError(String errorMessage) {
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show());
                            }
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onCancel(Reservation reservation) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Cancel Reservation")
                .setMessage("Are you sure you want to cancel your booking for Seat " + reservation.getSeatNumber() + "?")
                .setPositiveButton("Yes, Cancel Booking", (dialog, which) -> {
                    reservationRepository.cancelReservation(reservation, new ReservationRepository.ActionCallback() {
                        @Override
                        public void onSuccess(String message) {
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> {
                                    binding.cardUpcomingHero.setVisibility(View.GONE);
                                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                                });
                            }
                        }

                        @Override
                        public void onError(String errorMessage) {
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show());
                            }
                        }
                    });
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

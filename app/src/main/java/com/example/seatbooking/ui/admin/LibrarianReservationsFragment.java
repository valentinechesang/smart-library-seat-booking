package com.example.seatbooking.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.seatbooking.data.entity.Reservation;
import com.example.seatbooking.data.repository.ReservationRepository;
import com.example.seatbooking.databinding.FragmentLibrarianReservationsBinding;

public class LibrarianReservationsFragment extends Fragment implements AdminReservationsAdapter.OnAdminReservationActionListener {

    private FragmentLibrarianReservationsBinding binding;
    private ReservationRepository reservationRepository;
    private AdminReservationsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLibrarianReservationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        reservationRepository = new ReservationRepository(requireContext());

        adapter = new AdminReservationsAdapter(this);
        binding.rvAdminReservations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAdminReservations.setAdapter(adapter);

        binding.btnOpenCheckInDialog.setOnClickListener(v -> {
            LibrarianCheckInDialog dialog = new LibrarianCheckInDialog();
            dialog.show(getParentFragmentManager(), "LibrarianCheckInDialog");
        });

        reservationRepository.getAllReservations().observe(getViewLifecycleOwner(), reservations -> {
            if (reservations != null) {
                adapter.setReservations(reservations);
            }
        });
    }

    @Override
    public void onCheckIn(Reservation reservation) {
        reservationRepository.checkInReservation(reservation.getBookingId(), new ReservationRepository.ActionCallback() {
            @Override
            public void onSuccess(String message) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show());
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show());
                }
            }
        });
    }

    @Override
    public void onCancel(Reservation reservation) {
        reservationRepository.cancelReservation(reservation, new ReservationRepository.ActionCallback() {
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
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

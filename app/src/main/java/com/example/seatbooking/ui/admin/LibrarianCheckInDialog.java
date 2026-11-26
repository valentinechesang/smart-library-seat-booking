package com.example.seatbooking.ui.admin;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.seatbooking.data.repository.ReservationRepository;
import com.example.seatbooking.databinding.DialogCheckInBinding;

public class LibrarianCheckInDialog extends DialogFragment {

    private DialogCheckInBinding binding;
    private ReservationRepository reservationRepository;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        binding = DialogCheckInBinding.inflate(LayoutInflater.from(requireContext()));
        reservationRepository = new ReservationRepository(requireContext());

        binding.btnSubmitCheckIn.setOnClickListener(v -> {
            String bookingId = binding.etCheckInBookingId.getText() != null ? binding.etCheckInBookingId.getText().toString().trim() : "";
            if (bookingId.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a valid Booking ID", Toast.LENGTH_SHORT).show();
                return;
            }

            reservationRepository.checkInReservation(bookingId, new ReservationRepository.ActionCallback() {
                @Override
                public void onSuccess(String message) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                            dismiss();
                        });
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show());
                    }
                }
            });
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(binding.getRoot())
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        return dialog;
    }
}

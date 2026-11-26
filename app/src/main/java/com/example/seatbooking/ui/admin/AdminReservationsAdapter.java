package com.example.seatbooking.ui.admin;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.seatbooking.data.entity.Reservation;
import com.example.seatbooking.databinding.ItemBookingCardBinding;
import com.example.seatbooking.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

public class AdminReservationsAdapter extends RecyclerView.Adapter<AdminReservationsAdapter.AdminReservationViewHolder> {

    public interface OnAdminReservationActionListener {
        void onCheckIn(Reservation reservation);
        void onCancel(Reservation reservation);
    }

    private List<Reservation> reservationList = new ArrayList<>();
    private final OnAdminReservationActionListener listener;

    public AdminReservationsAdapter(OnAdminReservationActionListener listener) {
        this.listener = listener;
    }

    public void setReservations(List<Reservation> reservations) {
        this.reservationList = reservations;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AdminReservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBookingCardBinding binding = ItemBookingCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new AdminReservationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminReservationViewHolder holder, int position) {
        holder.bind(reservationList.get(position));
    }

    @Override
    public int getItemCount() {
        return reservationList != null ? reservationList.size() : 0;
    }

    class AdminReservationViewHolder extends RecyclerView.ViewHolder {
        private final ItemBookingCardBinding binding;

        public AdminReservationViewHolder(ItemBookingCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Reservation reservation) {
            binding.tvCardBookingId.setText("ID: " + reservation.getBookingId() + " (" + reservation.getStudentName() + ")");
            binding.tvCardSeatNum.setText(reservation.getSeatNumber());
            binding.tvCardFloorSection.setText(reservation.getSectionName() + " – Floor " + reservation.getFloorNumber());
            binding.tvCardDate.setText(DateTimeUtils.formatDate(reservation.getStartTime()));
            binding.tvCardTimeSlot.setText(DateTimeUtils.formatTimeSlot(reservation.getStartTime(), reservation.getEndTime()));
            binding.tvCardDuration.setText(reservation.getDurationHours() + " Hours");

            String status = reservation.getStatus() != null ? reservation.getStatus() : "CONFIRMED";
            binding.tvCardStatusPill.setText(status);

            if ("CONFIRMED".equalsIgnoreCase(status)) {
                binding.tvCardBadge.setText("STUDENT BOOKED");
                binding.tvCardBadge.setBackgroundColor(Color.parseColor("#D97706"));
                binding.tvCardStatusPill.setTextColor(Color.parseColor("#D97706"));
                binding.tvCardStatusPill.setBackgroundColor(Color.parseColor("#FEF3C7"));
                binding.layoutCardActions.setVisibility(View.VISIBLE);
                binding.cardReminderBar.setVisibility(View.VISIBLE);
                binding.btnCardShowQr.setText("Confirm Check-In");
                binding.btnCardShowQr.setTextColor(Color.parseColor("#059669"));
                binding.btnCardExtend.setVisibility(View.GONE);
                binding.btnCardCancel.setVisibility(View.VISIBLE);
            } else if ("CHECKED_IN".equalsIgnoreCase(status)) {
                binding.tvCardBadge.setText("CHECKED IN");
                binding.tvCardBadge.setBackgroundColor(Color.parseColor("#22C55E"));
                binding.tvCardStatusPill.setTextColor(Color.parseColor("#22C55E"));
                binding.tvCardStatusPill.setBackgroundColor(Color.parseColor("#DCFCE7"));
                binding.layoutCardActions.setVisibility(View.GONE);
                binding.cardReminderBar.setVisibility(View.GONE);
            } else { // CANCELLED or EXPIRED
                binding.tvCardBadge.setText(status);
                binding.tvCardBadge.setBackgroundColor(Color.parseColor("#64748B"));
                binding.tvCardStatusPill.setTextColor(Color.parseColor("#EF4444"));
                binding.tvCardStatusPill.setBackgroundColor(Color.parseColor("#FEE2E2"));
                binding.layoutCardActions.setVisibility(View.GONE);
                binding.cardReminderBar.setVisibility(View.GONE);
            }

            binding.btnCardShowQr.setOnClickListener(v -> {
                if (listener != null) listener.onCheckIn(reservation);
            });

            binding.btnCardCancel.setOnClickListener(v -> {
                if (listener != null) listener.onCancel(reservation);
            });
        }
    }
}

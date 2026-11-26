package com.example.seatbooking.ui.student;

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

public class BookingsAdapter extends RecyclerView.Adapter<BookingsAdapter.BookingViewHolder> {

    public interface OnBookingActionListener {
        void onShowQr(Reservation reservation);
        void onExtend(Reservation reservation);
        void onCancel(Reservation reservation);
    }

    private List<Reservation> reservationList = new ArrayList<>();
    private final OnBookingActionListener listener;

    public BookingsAdapter(OnBookingActionListener listener) {
        this.listener = listener;
    }

    public void setReservations(List<Reservation> reservations) {
        this.reservationList = reservations;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBookingCardBinding binding = ItemBookingCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new BookingViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        holder.bind(reservationList.get(position));
    }

    @Override
    public int getItemCount() {
        return reservationList != null ? reservationList.size() : 0;
    }

    class BookingViewHolder extends RecyclerView.ViewHolder {
        private final ItemBookingCardBinding binding;

        public BookingViewHolder(ItemBookingCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Reservation reservation) {
            binding.tvCardBookingId.setText("Booking ID: " + reservation.getBookingId());
            binding.tvCardSeatNum.setText(reservation.getSeatNumber());
            binding.tvCardFloorSection.setText(reservation.getSectionName() + " – Floor " + reservation.getFloorNumber());
            binding.tvCardDate.setText(DateTimeUtils.formatDate(reservation.getStartTime()));
            binding.tvCardTimeSlot.setText(DateTimeUtils.formatTimeSlot(reservation.getStartTime(), reservation.getEndTime()));
            binding.tvCardDuration.setText(reservation.getDurationHours() + " Hours");

            String status = reservation.getStatus() != null ? reservation.getStatus() : "CONFIRMED";
            binding.tvCardStatusPill.setText(status);

            if ("CONFIRMED".equalsIgnoreCase(status)) {
                binding.tvCardBadge.setText("UPCOMING");
                binding.tvCardBadge.setBackgroundColor(Color.parseColor("#1E1B4B"));
                binding.tvCardStatusPill.setTextColor(Color.parseColor("#22C55E"));
                binding.tvCardStatusPill.setBackgroundColor(Color.parseColor("#DCFCE7"));
                binding.layoutCardActions.setVisibility(View.VISIBLE);
                binding.cardReminderBar.setVisibility(View.VISIBLE);
                binding.btnCardExtend.setVisibility(View.VISIBLE);
                binding.btnCardCancel.setVisibility(View.VISIBLE);
            } else if ("CHECKED_IN".equalsIgnoreCase(status)) {
                binding.tvCardBadge.setText("ACTIVE");
                binding.tvCardBadge.setBackgroundColor(Color.parseColor("#22C55E"));
                binding.tvCardStatusPill.setTextColor(Color.parseColor("#22C55E"));
                binding.tvCardStatusPill.setBackgroundColor(Color.parseColor("#DCFCE7"));
                binding.layoutCardActions.setVisibility(View.VISIBLE);
                binding.cardReminderBar.setVisibility(View.GONE);
                binding.btnCardExtend.setVisibility(View.VISIBLE);
                binding.btnCardCancel.setVisibility(View.GONE);
            } else { // CANCELLED or EXPIRED or COMPLETED
                binding.tvCardBadge.setText(status);
                binding.tvCardBadge.setBackgroundColor(Color.parseColor("#64748B"));
                binding.tvCardStatusPill.setTextColor(Color.parseColor("#EF4444"));
                binding.tvCardStatusPill.setBackgroundColor(Color.parseColor("#FEE2E2"));
                binding.layoutCardActions.setVisibility(View.GONE);
                binding.cardReminderBar.setVisibility(View.GONE);
            }

            binding.btnCardShowQr.setOnClickListener(v -> {
                if (listener != null) listener.onShowQr(reservation);
            });

            binding.btnCardExtend.setOnClickListener(v -> {
                if (listener != null) listener.onExtend(reservation);
            });

            binding.btnCardCancel.setOnClickListener(v -> {
                if (listener != null) listener.onCancel(reservation);
            });
        }
    }
}

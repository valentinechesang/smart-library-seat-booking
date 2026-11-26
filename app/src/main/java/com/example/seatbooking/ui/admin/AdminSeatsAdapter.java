package com.example.seatbooking.ui.admin;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.seatbooking.data.entity.Seat;
import com.example.seatbooking.databinding.ItemSeatCardBinding;

import java.util.ArrayList;
import java.util.List;

public class AdminSeatsAdapter extends RecyclerView.Adapter<AdminSeatsAdapter.AdminSeatViewHolder> {

    public interface OnAdminSeatClickListener {
        void onSeatToggle(Seat seat);
    }

    private List<Seat> seatList = new ArrayList<>();
    private final OnAdminSeatClickListener listener;

    public AdminSeatsAdapter(OnAdminSeatClickListener listener) {
        this.listener = listener;
    }

    public void setSeats(List<Seat> seats) {
        this.seatList = seats;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AdminSeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSeatCardBinding binding = ItemSeatCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new AdminSeatViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminSeatViewHolder holder, int position) {
        holder.bind(seatList.get(position));
    }

    @Override
    public int getItemCount() {
        return seatList != null ? seatList.size() : 0;
    }

    class AdminSeatViewHolder extends RecyclerView.ViewHolder {
        private final ItemSeatCardBinding binding;

        public AdminSeatViewHolder(ItemSeatCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Seat seat) {
            binding.tvSeatNumber.setText(seat.getSeatNumber());
            binding.tvSeatSection.setText(seat.getSectionName());
            binding.tvActionHint.setText("Tap to Manage");
            binding.tvActionArrow.setText("⚙️");

            String status = seat.getStatus() != null ? seat.getStatus() : "AVAILABLE";
            binding.tvSeatStatusPill.setText(status);

            switch (status) {
                case "AVAILABLE":
                    binding.tvSeatStatusPill.setTextColor(Color.parseColor("#059669"));
                    binding.tvSeatStatusPill.setBackgroundColor(Color.parseColor("#DCFCE7"));
                    binding.cardSeat.setStrokeColor(Color.parseColor("#10B981"));
                    break;
                case "OCCUPIED":
                    binding.tvSeatStatusPill.setTextColor(Color.parseColor("#DC2626"));
                    binding.tvSeatStatusPill.setBackgroundColor(Color.parseColor("#FEE2E2"));
                    binding.cardSeat.setStrokeColor(Color.parseColor("#EF4444"));
                    break;
                case "RESERVED":
                    binding.tvSeatStatusPill.setTextColor(Color.parseColor("#D97706"));
                    binding.tvSeatStatusPill.setBackgroundColor(Color.parseColor("#FEF3C7"));
                    binding.cardSeat.setStrokeColor(Color.parseColor("#F59E0B"));
                    break;
                default: // MAINTENANCE
                    binding.tvSeatStatusPill.setTextColor(Color.parseColor("#475569"));
                    binding.tvSeatStatusPill.setBackgroundColor(Color.parseColor("#F1F5F9"));
                    binding.cardSeat.setStrokeColor(Color.parseColor("#94A3B8"));
                    break;
            }

            binding.cardSeat.setOnClickListener(v -> {
                if (listener != null) listener.onSeatToggle(seat);
            });
        }
    }
}

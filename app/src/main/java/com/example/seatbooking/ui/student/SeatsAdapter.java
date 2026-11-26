package com.example.seatbooking.ui.student;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.seatbooking.data.entity.Seat;
import com.example.seatbooking.databinding.ItemSeatCardBinding;

import java.util.ArrayList;
import java.util.List;

public class SeatsAdapter extends RecyclerView.Adapter<SeatsAdapter.SeatViewHolder> {

    public interface OnSeatClickListener {
        void onSeatClick(Seat seat);
    }

    private List<Seat> seatList = new ArrayList<>();
    private final OnSeatClickListener listener;

    public SeatsAdapter(OnSeatClickListener listener) {
        this.listener = listener;
    }

    public void setSeats(List<Seat> seats) {
        this.seatList = seats;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSeatCardBinding binding = ItemSeatCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new SeatViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        holder.bind(seatList.get(position));
    }

    @Override
    public int getItemCount() {
        return seatList != null ? seatList.size() : 0;
    }

    class SeatViewHolder extends RecyclerView.ViewHolder {
        private final ItemSeatCardBinding binding;

        public SeatViewHolder(ItemSeatCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Seat seat) {
            binding.tvSeatNumber.setText(seat.getSeatNumber());
            binding.tvSeatSection.setText(seat.getSectionName() + " (" + seat.getSeatType() + ")");

            binding.tvPowerOutlet.setVisibility(seat.isHasPowerOutlet() ? View.VISIBLE : View.GONE);
            binding.tvComputerBadge.setVisibility(seat.isHasComputer() ? View.VISIBLE : View.GONE);

            String status = seat.getStatus() != null ? seat.getStatus() : "AVAILABLE";
            binding.tvSeatStatusPill.setText(status);

            switch (status) {
                case "AVAILABLE":
                    binding.tvSeatIcon.setText("🪑");
                    binding.tvSeatStatusPill.setText("AVAILABLE");
                    binding.tvSeatStatusPill.setTextColor(Color.parseColor("#059669"));
                    binding.tvSeatStatusPill.setBackgroundColor(Color.parseColor("#DCFCE7"));
                    binding.cardSeat.setStrokeColor(Color.parseColor("#10B981"));
                    binding.cardSeat.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
                    binding.cardSeat.setClickable(true);
                    binding.layoutActionHint.setVisibility(View.VISIBLE);
                    binding.tvActionHint.setText("Tap to Reserve");
                    binding.tvActionHint.setTextColor(Color.parseColor("#1E1B4B"));
                    binding.tvActionArrow.setVisibility(View.VISIBLE);
                    break;

                case "OCCUPIED":
                    binding.tvSeatIcon.setText("👤");
                    binding.tvSeatStatusPill.setText("IN USE");
                    binding.tvSeatStatusPill.setTextColor(Color.parseColor("#DC2626"));
                    binding.tvSeatStatusPill.setBackgroundColor(Color.parseColor("#FEE2E2"));
                    binding.cardSeat.setStrokeColor(Color.parseColor("#FCA5A5"));
                    binding.cardSeat.setCardBackgroundColor(Color.parseColor("#FEF2F2"));
                    binding.cardSeat.setClickable(false);
                    binding.layoutActionHint.setVisibility(View.VISIBLE);
                    binding.tvActionHint.setText("Occupied");
                    binding.tvActionHint.setTextColor(Color.parseColor("#94A3B8"));
                    binding.tvActionArrow.setVisibility(View.GONE);
                    break;

                case "RESERVED":
                    binding.tvSeatIcon.setText("⏳");
                    binding.tvSeatStatusPill.setText("RESERVED");
                    binding.tvSeatStatusPill.setTextColor(Color.parseColor("#D97706"));
                    binding.tvSeatStatusPill.setBackgroundColor(Color.parseColor("#FEF3C7"));
                    binding.cardSeat.setStrokeColor(Color.parseColor("#FCD34D"));
                    binding.cardSeat.setCardBackgroundColor(Color.parseColor("#FFFBEB"));
                    binding.cardSeat.setClickable(false);
                    binding.layoutActionHint.setVisibility(View.VISIBLE);
                    binding.tvActionHint.setText("Grace Period");
                    binding.tvActionHint.setTextColor(Color.parseColor("#D97706"));
                    binding.tvActionArrow.setVisibility(View.GONE);
                    break;

                default: // MAINTENANCE
                    binding.tvSeatIcon.setText("🔧");
                    binding.tvSeatStatusPill.setText("OFFLINE");
                    binding.tvSeatStatusPill.setTextColor(Color.parseColor("#64748B"));
                    binding.tvSeatStatusPill.setBackgroundColor(Color.parseColor("#F1F5F9"));
                    binding.cardSeat.setStrokeColor(Color.parseColor("#E2E8F0"));
                    binding.cardSeat.setCardBackgroundColor(Color.parseColor("#F9FAFB"));
                    binding.cardSeat.setClickable(false);
                    binding.layoutActionHint.setVisibility(View.GONE);
                    break;
            }

            binding.cardSeat.setOnClickListener(v -> {
                if ("AVAILABLE".equalsIgnoreCase(seat.getStatus()) && listener != null) {
                    listener.onSeatClick(seat);
                }
            });
        }
    }
}

package com.example.seatbooking.ui.admin;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.seatbooking.R;
import com.example.seatbooking.data.entity.Seat;
import com.example.seatbooking.data.repository.ReservationRepository;
import com.example.seatbooking.data.repository.SeatRepository;
import com.example.seatbooking.databinding.FragmentLibrarianOccupancyBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LibrarianOccupancyFragment extends Fragment implements AdminSeatsAdapter.OnAdminSeatClickListener {

    private FragmentLibrarianOccupancyBinding binding;
    private SeatRepository seatRepository;
    private ReservationRepository reservationRepository;
    private int selectedFloor = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLibrarianOccupancyBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        seatRepository = new SeatRepository(requireContext());
        reservationRepository = new ReservationRepository(requireContext());

        binding.btnReleaseUnused.setOnClickListener(v -> {
            reservationRepository.releaseExpiredSeats(new ReservationRepository.ActionCallback() {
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
        });

        binding.adminTabLayoutFloors.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                selectedFloor = tab.getPosition() + 1;
                observeAdminSeatGrid();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        observeFloorProgress();
        observeAdminSeatGrid();
    }

    private void observeFloorProgress() {
        // Overall Building KPIs
        seatRepository.getTotalSeatsCountAll().observe(getViewLifecycleOwner(), total -> {
            int tot = total != null ? total : 64;
            binding.tvKpiTotalSeats.setText(String.valueOf(tot));
            updateBuildingRate();
        });

        seatRepository.getAvailableSeatsCountAll().observe(getViewLifecycleOwner(), avail -> {
            binding.tvKpiAvailable.setText(String.valueOf(avail != null ? avail : 0));
        });

        seatRepository.getOccupiedSeatsCountAll().observe(getViewLifecycleOwner(), occ -> {
            binding.tvKpiOccupied.setText(String.valueOf(occ != null ? occ : 0));
            updateBuildingRate();
        });

        seatRepository.getReservedSeatsCountAll().observe(getViewLifecycleOwner(), res -> {
            binding.tvKpiReserved.setText(String.valueOf(res != null ? res : 0));
        });

        // Floor 1
        seatRepository.getOccupiedSeatsCountByFloor(1).observe(getViewLifecycleOwner(), occ -> {
            int occupied = occ != null ? occ : 0;
            binding.tvFloor1Occupied.setText("🔴 " + occupied + " Occupied");
            updateFloorPercent(1);
        });
        seatRepository.getReservedSeatsCountByFloor(1).observe(getViewLifecycleOwner(), res -> {
            int reserved = res != null ? res : 0;
            binding.tvFloor1Reserved.setText("🟡 " + reserved + " Reserved");
        });
        seatRepository.getAvailableSeatsCountByFloor(1).observe(getViewLifecycleOwner(), avail -> {
            int available = avail != null ? avail : 0;
            binding.tvFloor1Available.setText("🟢 " + available + " Available");
        });

        // Floor 2
        seatRepository.getOccupiedSeatsCountByFloor(2).observe(getViewLifecycleOwner(), occ -> {
            int occupied = occ != null ? occ : 0;
            binding.tvFloor2Occupied.setText("🔴 " + occupied + " Occupied");
            updateFloorPercent(2);
        });
        seatRepository.getReservedSeatsCountByFloor(2).observe(getViewLifecycleOwner(), res -> {
            int reserved = res != null ? res : 0;
            binding.tvFloor2Reserved.setText("🟡 " + reserved + " Reserved");
        });
        seatRepository.getAvailableSeatsCountByFloor(2).observe(getViewLifecycleOwner(), avail -> {
            int available = avail != null ? avail : 0;
            binding.tvFloor2Available.setText("🟢 " + available + " Available");
        });

        // Floor 3
        seatRepository.getOccupiedSeatsCountByFloor(3).observe(getViewLifecycleOwner(), occ -> {
            int occupied = occ != null ? occ : 0;
            binding.tvFloor3Occupied.setText("🔴 " + occupied + " Occupied");
            updateFloorPercent(3);
        });
        seatRepository.getReservedSeatsCountByFloor(3).observe(getViewLifecycleOwner(), res -> {
            int reserved = res != null ? res : 0;
            binding.tvFloor3Reserved.setText("🟡 " + reserved + " Reserved");
        });
        seatRepository.getAvailableSeatsCountByFloor(3).observe(getViewLifecycleOwner(), avail -> {
            int available = avail != null ? avail : 0;
            binding.tvFloor3Available.setText("🟢 " + available + " Available");
        });
    }

    private void updateBuildingRate() {
        try {
            int total = Integer.parseInt(binding.tvKpiTotalSeats.getText().toString());
            int occupied = Integer.parseInt(binding.tvKpiOccupied.getText().toString());
            if (total > 0) {
                int rate = (occupied * 100) / total;
                binding.tvBuildingOccupancyRate.setText(rate + "% Full");
            }
        } catch (Exception ignored) {}
    }

    private void updateFloorPercent(int floor) {
        seatRepository.getOccupiedSeatsCountByFloor(floor).observe(getViewLifecycleOwner(), occ -> {
            seatRepository.getTotalSeatsCountByFloor(floor).observe(getViewLifecycleOwner(), tot -> {
                int total = tot != null && tot > 0 ? tot : (floor == 1 ? 24 : 20);
                int occupied = occ != null ? occ : 0;
                int percent = (occupied * 100) / total;
                if (floor == 1) {
                    binding.pbFloor1.setProgress(percent);
                    binding.tvFloor1Percent.setText(percent + "% Occupied");
                } else if (floor == 2) {
                    binding.pbFloor2.setProgress(percent);
                    binding.tvFloor2Percent.setText(percent + "% Occupied");
                } else if (floor == 3) {
                    binding.pbFloor3.setProgress(percent);
                    binding.tvFloor3Percent.setText(percent + "% Occupied");
                }
            });
        });
    }

    private void observeAdminSeatGrid() {
        seatRepository.getSeatsByFloor(selectedFloor).observe(getViewLifecycleOwner(), seats -> {
            if (seats != null) {
                renderSeatMatrix(seats);
            }
        });
    }

    private void renderSeatMatrix(List<Seat> seats) {
        if (binding == null || getContext() == null) return;
        binding.tableAdminSeatMatrix.removeAllViews();

        if (seats == null || seats.isEmpty()) {
            binding.tvAdminMatrixSeatsCount.setText("0 seats");
            return;
        }

        List<Seat> floorZoneSeats = new ArrayList<>();
        Map<String, List<Seat>> rowMap = new LinkedHashMap<>();
        rowMap.put("A", new ArrayList<>());
        rowMap.put("B", new ArrayList<>());
        rowMap.put("C", new ArrayList<>());

        for (Seat seat : seats) {
            String seatNum = seat.getSeatNumber();
            if (seatNum != null && seatNum.matches("^F" + selectedFloor + "-[A-C]0?[1-8]$")) {
                floorZoneSeats.add(seat);
                String rowLetter = String.valueOf(seatNum.charAt(3));
                if (rowMap.containsKey(rowLetter)) {
                    rowMap.get(rowLetter).add(seat);
                }
            }
        }

        // Fallback if custom floor rows exist
        if (floorZoneSeats.isEmpty()) {
            for (Seat seat : seats) {
                String seatNum = seat.getSeatNumber();
                String rowLetter = "A";
                if (seatNum != null && seatNum.contains("-")) {
                    String[] parts = seatNum.split("-");
                    String lastPart = parts[parts.length - 1];
                    if (!lastPart.isEmpty() && Character.isLetter(lastPart.charAt(0))) {
                        rowLetter = String.valueOf(Character.toUpperCase(lastPart.charAt(0)));
                    }
                }
                if (!rowMap.containsKey(rowLetter)) {
                    rowMap.put(rowLetter, new ArrayList<>());
                }
                rowMap.get(rowLetter).add(seat);
                floorZoneSeats.add(seat);
            }
        }

        for (List<Seat> rowSeats : rowMap.values()) {
            rowSeats.sort((s1, s2) -> s1.getSeatNumber().compareTo(s2.getSeatNumber()));
        }

        binding.tvAdminMatrixSeatsCount.setText(floorZoneSeats.size() + " seats");
        String floorTitle;
        if (selectedFloor == 1) {
            floorTitle = "1st Floor • Quiet Study Zone";
        } else if (selectedFloor == 2) {
            floorTitle = "2nd Floor • Discussion & Media Lab";
        } else {
            floorTitle = "3rd Floor • Computer & Research";
        }
        binding.tvAdminMatrixZoneTitle.setText(floorTitle);

        float density = getResources().getDisplayMetrics().density;
        int cellSize = (int) (28 * density);
        int cellMargin = (int) (2 * density);

        for (Map.Entry<String, List<Seat>> entry : rowMap.entrySet()) {
            TableRow row = new TableRow(requireContext());
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, (int) (2.5f * density), 0, (int) (2.5f * density));

            // Row Letter Label (A, B, C...)
            TextView tvRowLetter = new TextView(requireContext());
            tvRowLetter.setText(entry.getKey());
            tvRowLetter.setTextColor(Color.parseColor("#1E1B4B"));
            tvRowLetter.setTextSize(12);
            tvRowLetter.setTypeface(null, android.graphics.Typeface.BOLD);
            tvRowLetter.setGravity(Gravity.CENTER);
            TableRow.LayoutParams letterParams = new TableRow.LayoutParams((int) (20 * density), cellSize);
            tvRowLetter.setLayoutParams(letterParams);
            row.addView(tvRowLetter);

            for (Seat seat : entry.getValue()) {
                FrameLayout frame = new FrameLayout(requireContext());
                TableRow.LayoutParams seatParams = new TableRow.LayoutParams(cellSize, cellSize);
                seatParams.setMargins(cellMargin, cellMargin, cellMargin, cellMargin);
                frame.setLayoutParams(seatParams);

                // Status background matching student dashboard
                int bgRes;
                String status = seat.getStatus() != null ? seat.getStatus().toUpperCase() : "AVAILABLE";
                if ("AVAILABLE".equals(status)) {
                    bgRes = R.drawable.bg_seat_available;
                } else if ("RESERVED".equals(status)) {
                    bgRes = R.drawable.bg_seat_reserved;
                } else if ("OCCUPIED".equals(status)) {
                    bgRes = R.drawable.bg_seat_occupied;
                } else {
                    bgRes = R.drawable.bg_seat_unavailable;
                }
                frame.setBackgroundResource(bgRes);

                // Seat Number Text
                String seatNumStr = seat.getSeatNumber();
                String numOnly = seatNumStr;
                if (seatNumStr != null && seatNumStr.contains("-")) {
                    String[] parts = seatNumStr.split("-");
                    String lastPart = parts[parts.length - 1];
                    if (lastPart.length() > 1) {
                        try {
                            numOnly = String.valueOf(Integer.parseInt(lastPart.substring(1)));
                        } catch (Exception e) {
                            numOnly = lastPart.substring(1);
                        }
                    }
                }

                TextView tvNum = new TextView(requireContext());
                tvNum.setText(numOnly);
                tvNum.setTextColor("MAINTENANCE".equals(status) ? Color.parseColor("#475569") : Color.WHITE);
                tvNum.setTextSize(10);
                tvNum.setTypeface(null, android.graphics.Typeface.BOLD);
                FrameLayout.LayoutParams numParams = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER
                );
                tvNum.setLayoutParams(numParams);
                frame.addView(tvNum);

                // Seat Click Listener opens status change dialog
                frame.setOnClickListener(v -> onSeatToggle(seat));

                row.addView(frame);
            }

            binding.tableAdminSeatMatrix.addView(row);
        }
    }

    @Override
    public void onSeatToggle(Seat seat) {
        String[] options = {"AVAILABLE", "OCCUPIED", "RESERVED", "MAINTENANCE"};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Change Seat Status: " + seat.getSeatNumber())
                .setItems(options, (dialog, which) -> {
                    String selectedStatus = options[which];
                    seatRepository.updateSeatStatus(seat.getId(), selectedStatus, () -> {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Seat " + seat.getSeatNumber() + " updated to " + selectedStatus, Toast.LENGTH_SHORT).show());
                        }
                    });
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

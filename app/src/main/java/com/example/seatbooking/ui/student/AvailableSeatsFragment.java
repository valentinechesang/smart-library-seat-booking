package com.example.seatbooking.ui.student;

import android.content.Intent;
import android.content.res.ColorStateList;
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
import com.example.seatbooking.data.repository.SeatRepository;
import com.example.seatbooking.databinding.FragmentAvailableSeatsBinding;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AvailableSeatsFragment extends Fragment {

    private FragmentAvailableSeatsBinding binding;
    private SeatRepository seatRepository;

    private int selectedFloor = 1;
    private String selectedSection = "Quiet Zone";
    private List<Seat> currentDbSeats = new ArrayList<>();

    // Status: 0: AVAILABLE (Green), 1: RESERVED (Yellow), 2: OCCUPIED (Red), 3: UNAVAILABLE (Gray)

    // ==========================================
    // FLOOR 1: Quiet Study Zone Patterns
    // ==========================================
    private final int[][] f1QuietZoneMatrix = {
        {0, 0, 2, 0, 1, 0, 0, 2}, // Row A
        {2, 2, 3, 1, 0, 0, 3, 0}, // Row B
        {0, 0, 0, 0, 2, 2, 0, 0}, // Row C
        {0, 1, 3, 0, 0, 1, 3, 0}, // Row D
        {2, 0, 0, 0, 0, 0, 1, 0}, // Row E
        {0, 0, 0, 3, 2, 0, 0, 0}  // Row F
    };

    private final int[][] f1GroupAreaMatrix = {
        {0, 0, 0, 2, 2, 0, 0, 1},
        {1, 0, 0, 0, 3, 0, 0, 0},
        {0, 2, 2, 0, 0, 0, 3, 0},
        {0, 0, 1, 1, 0, 0, 0, 2},
        {3, 0, 0, 0, 2, 2, 0, 0},
        {0, 0, 0, 0, 0, 1, 0, 0}
    };

    private final int[][] f1SilentZoneMatrix = {
        {0, 0, 0, 0, 1, 0, 2, 0},
        {0, 3, 0, 0, 0, 0, 0, 1},
        {2, 0, 0, 1, 0, 3, 0, 0},
        {0, 0, 2, 0, 0, 0, 0, 3},
        {1, 0, 0, 0, 2, 0, 0, 0},
        {0, 0, 3, 0, 0, 1, 0, 0}
    };

    private final int[][] f1ComputerAreaMatrix = {
        {0, 2, 0, 0, 1, 0, 0, 2},
        {0, 0, 3, 0, 0, 2, 0, 0},
        {1, 0, 0, 0, 2, 0, 3, 0},
        {0, 0, 2, 1, 0, 0, 0, 0},
        {0, 3, 0, 0, 0, 1, 2, 0},
        {2, 0, 0, 0, 0, 0, 0, 1}
    };

    // ==========================================
    // FLOOR 2: Discussion & Media Lab Patterns (Distinct layout & occupancy)
    // ==========================================
    private final int[][] f2QuietZoneMatrix = {
        {2, 0, 0, 1, 0, 2, 0, 0}, // Row A: seat 1 & 6 occupied, 4 reserved
        {0, 1, 0, 0, 2, 0, 0, 2}, // Row B: seat 2 reserved, 5 & 8 occupied
        {2, 0, 3, 0, 0, 1, 0, 0}, // Row C: seat 1 occupied, 3 maint, 6 reserved
        {0, 0, 0, 2, 1, 0, 3, 0}, // Row D: seat 4 occupied, 5 reserved, 7 maint
        {0, 2, 0, 0, 0, 2, 0, 1}, // Row E: seat 2 & 6 occupied, 8 reserved
        {1, 0, 0, 0, 2, 0, 0, 3}  // Row F: seat 1 reserved, 5 occupied, 8 maint
    };

    private final int[][] f2GroupAreaMatrix = {
        {2, 2, 0, 0, 1, 0, 2, 0},
        {0, 0, 2, 2, 0, 1, 0, 3},
        {1, 0, 0, 0, 2, 2, 0, 0},
        {2, 0, 1, 0, 0, 0, 2, 2},
        {0, 1, 0, 2, 2, 0, 0, 0},
        {0, 0, 3, 0, 0, 1, 2, 0}
    };

    private final int[][] f2SilentZoneMatrix = {
        {0, 1, 0, 2, 0, 0, 1, 0},
        {2, 0, 0, 0, 1, 3, 0, 0},
        {0, 0, 2, 0, 0, 0, 2, 1},
        {1, 2, 0, 0, 3, 0, 0, 0},
        {0, 0, 1, 0, 0, 2, 0, 2},
        {0, 3, 0, 1, 0, 0, 0, 0}
    };

    private final int[][] f2ComputerAreaMatrix = {
        {1, 0, 2, 0, 0, 2, 1, 0},
        {0, 2, 0, 1, 0, 0, 0, 3},
        {2, 0, 0, 0, 1, 2, 0, 0},
        {0, 1, 2, 0, 0, 0, 2, 1},
        {3, 0, 0, 2, 1, 0, 0, 0},
        {0, 0, 1, 0, 2, 2, 0, 0}
    };

    // ==========================================
    // FLOOR 3: Computer Lab & Research Zone Patterns (Distinct layout & occupancy)
    // ==========================================
    private final int[][] f3QuietZoneMatrix = {
        {0, 2, 2, 0, 0, 1, 0, 1}, // Row A: seats 2 & 3 occupied, 6 & 8 reserved
        {0, 0, 0, 2, 2, 0, 1, 0}, // Row B: seats 4 & 5 occupied, 7 reserved
        {1, 0, 2, 0, 0, 0, 3, 2}, // Row C: seat 1 reserved, 3 & 8 occupied, 7 maint
        {0, 2, 0, 1, 2, 0, 0, 0}, // Row D: seats 2 & 5 occupied, 4 reserved
        {2, 0, 1, 0, 0, 2, 2, 0}, // Row E: seats 1, 6, 7 occupied, 3 reserved
        {0, 0, 0, 1, 0, 0, 0, 2}  // Row F: seat 4 reserved, 8 occupied
    };

    private final int[][] f3GroupAreaMatrix = {
        {0, 1, 0, 0, 2, 2, 0, 0},
        {2, 0, 1, 0, 0, 0, 2, 2},
        {0, 2, 0, 2, 1, 0, 0, 3},
        {1, 0, 0, 0, 2, 2, 1, 0},
        {0, 0, 2, 1, 0, 0, 0, 2},
        {2, 2, 0, 0, 3, 0, 1, 0}
    };

    private final int[][] f3SilentZoneMatrix = {
        {2, 0, 1, 0, 0, 0, 2, 0},
        {0, 0, 0, 2, 1, 0, 0, 1},
        {0, 2, 0, 0, 0, 3, 2, 0},
        {3, 0, 1, 0, 2, 0, 0, 0},
        {0, 1, 0, 0, 0, 2, 1, 0},
        {1, 0, 2, 0, 0, 0, 0, 2}
    };

    private final int[][] f3ComputerAreaMatrix = {
        {2, 2, 1, 0, 0, 2, 2, 1},
        {1, 0, 2, 2, 1, 0, 0, 2},
        {0, 2, 2, 1, 0, 2, 1, 0},
        {2, 1, 0, 0, 2, 2, 0, 1},
        {1, 0, 2, 2, 0, 1, 2, 0},
        {0, 2, 1, 0, 3, 0, 2, 2}
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAvailableSeatsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        seatRepository = new SeatRepository(requireContext());

        // Setup 3 Floor Buttons (Figure 2)
        binding.btnFloor1.setOnClickListener(v -> selectFloor(1));
        binding.btnFloor2.setOnClickListener(v -> selectFloor(2));
        binding.btnFloor3.setOnClickListener(v -> selectFloor(3));

        // Setup 4 Study Section Buttons (Figure 2)
        binding.btnSecQuiet.setOnClickListener(v -> selectSection("Quiet Zone"));
        binding.btnSecGroup.setOnClickListener(v -> selectSection("Group Area"));
        binding.btnSecSilent.setOnClickListener(v -> selectSection("Silent Zone"));
        binding.btnSecComputer.setOnClickListener(v -> selectSection("Computer Area"));

        // Callout card
        binding.cardCalloutSelectSeat.setOnClickListener(v -> {
            launchBookingActivity("F" + selectedFloor + "-A02");
        });

        selectFloor(1);
    }

    private void selectFloor(int floor) {
        this.selectedFloor = floor;

        styleFloorButton(binding.btnFloor1, floor == 1);
        styleFloorButton(binding.btnFloor2, floor == 2);
        styleFloorButton(binding.btnFloor3, floor == 3);

        binding.tvStudySectionTitle.setText("Study Sections – Floor " + floor);

        // Update Floor counts
        if (floor == 1) {
            binding.tvTotalCount.setText("450");
            binding.tvAvailableCount.setText("178");
            binding.tvOccupiedCount.setText("192");
            binding.tvReservedCount.setText("80");
        } else if (floor == 2) {
            binding.tvTotalCount.setText("380");
            binding.tvAvailableCount.setText("142");
            binding.tvOccupiedCount.setText("168");
            binding.tvReservedCount.setText("70");
        } else {
            binding.tvTotalCount.setText("320");
            binding.tvAvailableCount.setText("115");
            binding.tvOccupiedCount.setText("145");
            binding.tvReservedCount.setText("60");
        }

        updateSeatsCountLabel();
        observeFloorDbSeats();
        renderSeatMatrix();
    }

    private void observeFloorDbSeats() {
        if (!isAdded()) return;
        seatRepository.getSeatsByFloor(selectedFloor).observe(getViewLifecycleOwner(), seats -> {
            if (seats != null) {
                currentDbSeats = seats;
                renderSeatMatrix();
            }
        });
    }

    private void styleFloorButton(MaterialButton button, boolean isSelected) {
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

    private void selectSection(String section) {
        this.selectedSection = section;

        styleSectionButton(binding.btnSecQuiet, "Quiet Zone".equals(section));
        styleSectionButton(binding.btnSecGroup, "Group Area".equals(section));
        styleSectionButton(binding.btnSecSilent, "Silent Zone".equals(section));
        styleSectionButton(binding.btnSecComputer, "Computer Area".equals(section));

        binding.tvMatrixZoneTitle.setText(section);
        updateSeatsCountLabel();
        renderSeatMatrix();
    }

    private void updateSeatsCountLabel() {
        if (binding == null) return;
        int[][] matrix = getMatrixForFloorAndSection(selectedFloor, selectedSection);
        int total = matrix.length * (matrix.length > 0 ? matrix[0].length : 0);
        binding.tvMatrixSeatsCount.setText(total + " seats");
    }

    private void styleSectionButton(MaterialButton button, boolean isSelected) {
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

    private int[][] getMatrixForFloorAndSection(int floor, String section) {
        if (floor == 1) {
            if ("Group Area".equals(section)) return f1GroupAreaMatrix;
            if ("Silent Zone".equals(section)) return f1SilentZoneMatrix;
            if ("Computer Area".equals(section)) return f1ComputerAreaMatrix;
            return f1QuietZoneMatrix;
        } else if (floor == 2) {
            if ("Group Area".equals(section)) return f2GroupAreaMatrix;
            if ("Silent Zone".equals(section)) return f2SilentZoneMatrix;
            if ("Computer Area".equals(section)) return f2ComputerAreaMatrix;
            return f2QuietZoneMatrix;
        } else {
            if ("Group Area".equals(section)) return f3GroupAreaMatrix;
            if ("Silent Zone".equals(section)) return f3SilentZoneMatrix;
            if ("Computer Area".equals(section)) return f3ComputerAreaMatrix;
            return f3QuietZoneMatrix;
        }
    }

    private void renderSeatMatrix() {
        if (binding == null || getContext() == null) return;
        binding.tableSeatMatrix.removeAllViews();

        int[][] baseMatrix = getMatrixForFloorAndSection(selectedFloor, selectedSection);

        // Clone base matrix so we do not mutate templates
        int[][] currentMatrix = new int[baseMatrix.length][];
        for (int i = 0; i < baseMatrix.length; i++) {
            currentMatrix[i] = baseMatrix[i].clone();
        }

        char[] rowLetters = {'A', 'B', 'C', 'D', 'E', 'F'};

        // Overlay live Room DB seats for this floor
        if (currentDbSeats != null) {
            for (Seat seat : currentDbSeats) {
                String seatNum = seat.getSeatNumber();
                if (seatNum != null && seatNum.contains("-")) {
                    String[] parts = seatNum.split("-");
                    String lastPart = parts[parts.length - 1]; // e.g. "A02" or "B04"
                    if (lastPart.length() >= 2 && Character.isLetter(lastPart.charAt(0))) {
                        char rowChar = Character.toUpperCase(lastPart.charAt(0));
                        int r = -1;
                        for (int k = 0; k < rowLetters.length; k++) {
                            if (rowLetters[k] == rowChar) {
                                r = k;
                                break;
                            }
                        }
                        try {
                            int c = Integer.parseInt(lastPart.substring(1)) - 1;
                            if (r >= 0 && r < currentMatrix.length && c >= 0 && c < currentMatrix[r].length) {
                                String s = seat.getStatus() != null ? seat.getStatus().toUpperCase() : "AVAILABLE";
                                if ("AVAILABLE".equals(s)) currentMatrix[r][c] = 0;
                                else if ("RESERVED".equals(s)) currentMatrix[r][c] = 1;
                                else if ("OCCUPIED".equals(s)) currentMatrix[r][c] = 2;
                                else currentMatrix[r][c] = 3;
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        }

        float density = getResources().getDisplayMetrics().density;
        int cellSize = (int) (28 * density);
        int cellMargin = (int) (2 * density);

        for (int r = 0; r < currentMatrix.length; r++) {
            TableRow row = new TableRow(requireContext());
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, (int) (2.5f * density), 0, (int) (2.5f * density));

            // Row Letter Label (A, B, C, D, E, F)
            TextView tvRowLetter = new TextView(requireContext());
            tvRowLetter.setText(String.valueOf(rowLetters[r]));
            tvRowLetter.setTextColor(Color.parseColor("#1E1B4B"));
            tvRowLetter.setTextSize(12);
            tvRowLetter.setTypeface(null, android.graphics.Typeface.BOLD);
            tvRowLetter.setGravity(Gravity.CENTER);
            TableRow.LayoutParams letterParams = new TableRow.LayoutParams((int) (20 * density), cellSize);
            tvRowLetter.setLayoutParams(letterParams);
            row.addView(tvRowLetter);

            // 8 Seat Squares per row
            for (int c = 0; c < currentMatrix[r].length; c++) {
                int seatStatus = currentMatrix[r][c];
                int seatNumberInt = c + 1;
                String seatCode = "F" + selectedFloor + "-" + (rowLetters[r]) + String.format(Locale.US, "%02d", seatNumberInt);

                FrameLayout frame = new FrameLayout(requireContext());
                TableRow.LayoutParams seatParams = new TableRow.LayoutParams(cellSize, cellSize);
                seatParams.setMargins(cellMargin, cellMargin, cellMargin, cellMargin);
                frame.setLayoutParams(seatParams);

                // Status background
                int bgRes;
                if (seatStatus == 0) {
                    bgRes = R.drawable.bg_seat_available;
                } else if (seatStatus == 1) {
                    bgRes = R.drawable.bg_seat_reserved;
                } else if (seatStatus == 2) {
                    bgRes = R.drawable.bg_seat_occupied;
                } else {
                    bgRes = R.drawable.bg_seat_unavailable;
                }
                frame.setBackgroundResource(bgRes);

                TextView tvNum = new TextView(requireContext());
                tvNum.setText(String.valueOf(seatNumberInt));
                tvNum.setTextColor(seatStatus == 3 ? Color.parseColor("#475569") : Color.WHITE);
                tvNum.setTextSize(10);
                tvNum.setTypeface(null, android.graphics.Typeface.BOLD);
                FrameLayout.LayoutParams numParams = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                );
                tvNum.setLayoutParams(numParams);
                frame.addView(tvNum);

                // Seat Click Listener
                frame.setOnClickListener(v -> {
                    if (seatStatus == 0) {
                        launchBookingActivity(seatCode);
                    } else if (seatStatus == 1) {
                        Toast.makeText(requireContext(), "Seat " + seatCode + " is currently reserved.", Toast.LENGTH_SHORT).show();
                    } else if (seatStatus == 2) {
                        Toast.makeText(requireContext(), "Seat " + seatCode + " is currently occupied.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(), "Seat " + seatCode + " is offline for maintenance.", Toast.LENGTH_SHORT).show();
                    }
                });

                row.addView(frame);
            }

            binding.tableSeatMatrix.addView(row);
        }
    }

    private void launchBookingActivity(String seatCode) {
        Intent intent = new Intent(requireContext(), SeatBookingActivity.class);
        intent.putExtra("seat_number", seatCode);
        intent.putExtra("floor_number", selectedFloor);
        intent.putExtra("section_name", selectedSection);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

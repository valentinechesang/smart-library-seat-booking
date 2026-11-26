package com.example.seatbooking.ui.student;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.seatbooking.data.repository.NotificationRepository;
import com.example.seatbooking.databinding.FragmentNotificationsBinding;
import com.example.seatbooking.utils.SessionManager;

public class NotificationsFragment extends Fragment {

    private FragmentNotificationsBinding binding;
    private NotificationRepository notificationRepository;
    private SessionManager sessionManager;
    private NotificationsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentNotificationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        notificationRepository = new NotificationRepository(requireContext());
        sessionManager = new SessionManager(requireContext());

        adapter = new NotificationsAdapter();
        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvNotifications.setAdapter(adapter);

        binding.tvMarkAllRead.setOnClickListener(v -> {
            notificationRepository.markAllAsRead(sessionManager.getUserId());
        });

        notificationRepository.getNotificationsByUserId(sessionManager.getUserId()).observe(getViewLifecycleOwner(), notifications -> {
            if (notifications != null) {
                adapter.setNotifications(notifications);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

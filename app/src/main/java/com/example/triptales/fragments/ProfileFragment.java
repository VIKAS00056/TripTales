package com.example.triptales.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.triptales.activities.LoginActivity;
import com.example.triptales.api.ApiClient;
import com.example.triptales.databinding.FragmentProfileBinding;
import com.example.triptales.models.UpdateProfileRequest;
import com.example.triptales.models.UserResponse;
import com.example.triptales.utils.SharedPrefManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;

    public ProfileFragment() {
        // Required empty public constructor
    }

    public static ProfileFragment newInstance() {
        return new ProfileFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loadLocalProfileData();
        fetchRemoteProfile();
        setupListeners();
    }

    private void loadLocalProfileData() {
        if (getContext() != null) {
            SharedPrefManager prefManager = SharedPrefManager.getInstance(getContext());
            binding.tvProfileName.setText(prefManager.getUserName());
            binding.tvProfileEmail.setText(prefManager.getUserEmail().isEmpty() ? "traveler@triptales.com" : prefManager.getUserEmail());

            String bio = prefManager.getUserBio();
            if (bio != null && !bio.isEmpty()) {
                binding.tvProfileBio.setText(bio);
            }

            binding.tvStatTrips.setText("0");
            binding.tvStatLikes.setText("0");
        }
    }

    private void fetchRemoteProfile() {
        if (getContext() == null || !SharedPrefManager.getInstance(getContext()).isLoggedIn()) {
            return;
        }

        ApiClient.getApiService(getContext()).getCurrentUser().enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(@NonNull Call<UserResponse> call, @NonNull Response<UserResponse> response) {
                if (binding != null && response.isSuccessful() && response.body() != null) {
                    UserResponse user = response.body();
                    binding.tvProfileName.setText(user.getFullName());
                    binding.tvProfileEmail.setText(user.getEmail());
                    if (user.getBio() != null && !user.getBio().isEmpty()) {
                        binding.tvProfileBio.setText(user.getBio());
                        if (getContext() != null) {
                            SharedPrefManager.getInstance(getContext()).updateUserBio(user.getBio());
                        }
                    }
                    binding.tvStatTrips.setText(String.valueOf(user.getTripsCount()));
                    binding.tvStatLikes.setText(String.valueOf(user.getLikesCount()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserResponse> call, @NonNull Throwable t) {
                // Keep local cached values
            }
        });
    }

    private void setupListeners() {
        binding.btnEditProfile.setOnClickListener(v -> showEditBioDialog());

        binding.btnServerSettings.setOnClickListener(v -> {
            if (getContext() != null) {
                com.example.triptales.utils.ServerConfigDialog.show(getContext(), this::fetchRemoteProfile);
            }
        });

        binding.btnLogout.setOnClickListener(v -> {
            if (getContext() != null) {
                SharedPrefManager.getInstance(getContext()).clearSession();
                Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                if (getActivity() != null) {
                    getActivity().finish();
                }
            }
        });
    }

    private void showEditBioDialog() {
        if (getContext() == null) return;

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(getContext());
        builder.setTitle("Edit Bio");

        final EditText input = new EditText(getContext());
        input.setHint("Write something about your travel passion...");
        input.setText(binding.tvProfileBio.getText().toString());
        input.setPadding(50, 30, 50, 30);
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newBio = input.getText().toString().trim();
            if (getContext() == null) return;

            SharedPrefManager prefManager = SharedPrefManager.getInstance(getContext());
            UpdateProfileRequest request = new UpdateProfileRequest(prefManager.getUserName(), newBio, null);

            ApiClient.getApiService(getContext()).updateCurrentUser(request).enqueue(new Callback<UserResponse>() {
                @Override
                public void onResponse(@NonNull Call<UserResponse> call, @NonNull Response<UserResponse> response) {
                    if (binding != null && response.isSuccessful() && response.body() != null) {
                        binding.tvProfileBio.setText(response.body().getBio());
                        prefManager.updateUserBio(response.body().getBio());
                        Toast.makeText(getContext(), "Bio updated successfully", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<UserResponse> call, @NonNull Throwable t) {
                    Toast.makeText(getContext(), "Failed to update: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

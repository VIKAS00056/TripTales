package com.example.triptales.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.triptales.adapters.CategoryAdapter;
import com.example.triptales.adapters.TripVerticalAdapter;
import com.example.triptales.api.ApiClient;
import com.example.triptales.databinding.FragmentExploreBinding;
import com.example.triptales.models.TripResponse;
import com.example.triptales.utils.Constants;
import com.example.triptales.utils.MockDataGenerator;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExploreFragment extends Fragment implements
        CategoryAdapter.OnCategoryClickListener,
        TripVerticalAdapter.OnTripActionListener {

    private FragmentExploreBinding binding;
    private TripVerticalAdapter tripAdapter;
    private String selectedCategory = "All";
    private String selectedTransport = null;
    private Double selectedMaxBudget = null;

    public ExploreFragment() {
        // Required empty public constructor
    }

    public static ExploreFragment newInstance() {
        return new ExploreFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentExploreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecyclerViews();
        setupSearchAndFilters();
        handleArguments();
        fetchTrips();
    }

    private void handleArguments() {
        if (getArguments() != null) {
            String filterTag = getArguments().getString("filterTag");
            if (filterTag != null) {
                if (filterTag.equalsIgnoreCase("popular")) {
                    fetchPopularTrips();
                    return;
                } else if (filterTag.equalsIgnoreCase("budget")) {
                    selectedMaxBudget = 10000.0;
                } else {
                    selectedCategory = filterTag;
                }
            }
        }
    }

    private void setupRecyclerViews() {
        // Categories
        CategoryAdapter categoryAdapter = new CategoryAdapter(Arrays.asList(Constants.CATEGORIES), this);
        binding.rvExploreCategories.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvExploreCategories.setAdapter(categoryAdapter);

        // Trips Feed (Preload instantly from local cache)
        tripAdapter = new TripVerticalAdapter(this);
        binding.rvTrips.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvTrips.setAdapter(tripAdapter);
        tripAdapter.setTrips(MockDataGenerator.getSampleTrips());

        binding.swipeRefresh.setOnRefreshListener(this::fetchTrips);
    }

    private void setupSearchAndFilters() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    fetchTrips();
                } else {
                    searchTrips(query);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.ivFilter.setOnClickListener(v -> showFilterDialog());
    }

    private void fetchTrips() {
        if (getContext() == null) return;
        setLoading(true);

        String catParam = (selectedCategory == null || selectedCategory.equalsIgnoreCase("All")) ? null : selectedCategory;

        ApiClient.getApiService(getContext()).filterTrips(
                catParam, selectedTransport, selectedMaxBudget, null, null
        ).enqueue(new Callback<List<TripResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<TripResponse>> call, @NonNull Response<List<TripResponse>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    updateFeed(response.body());
                } else {
                    updateFeed(MockDataGenerator.filterTrips(catParam, selectedTransport, selectedMaxBudget));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<TripResponse>> call, @NonNull Throwable t) {
                setLoading(false);
                updateFeed(MockDataGenerator.filterTrips(catParam, selectedTransport, selectedMaxBudget));
            }
        });
    }

    private void fetchPopularTrips() {
        if (getContext() == null) return;
        setLoading(true);

        ApiClient.getApiService(getContext()).getPopularTrips().enqueue(new Callback<List<TripResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<TripResponse>> call, @NonNull Response<List<TripResponse>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    updateFeed(response.body());
                } else {
                    updateFeed(MockDataGenerator.getPopularTrips());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<TripResponse>> call, @NonNull Throwable t) {
                setLoading(false);
                updateFeed(MockDataGenerator.getPopularTrips());
            }
        });
    }

    private void searchTrips(String query) {
        if (getContext() == null) return;

        ApiClient.getApiService(getContext()).searchTrips(query).enqueue(new Callback<List<TripResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<TripResponse>> call, @NonNull Response<List<TripResponse>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    updateFeed(response.body());
                } else {
                    updateFeed(MockDataGenerator.searchTrips(query));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<TripResponse>> call, @NonNull Throwable t) {
                updateFeed(MockDataGenerator.searchTrips(query));
            }
        });
    }

    private void updateFeed(List<TripResponse> trips) {
        if (binding == null) return;

        if (trips == null || trips.isEmpty()) {
            tripAdapter.setTrips(null);
            binding.layoutEmptyState.setVisibility(View.VISIBLE);
            binding.rvTrips.setVisibility(View.GONE);
        } else {
            tripAdapter.setTrips(trips);
            binding.layoutEmptyState.setVisibility(View.GONE);
            binding.rvTrips.setVisibility(View.VISIBLE);
        }
    }

    private void showFilterDialog() {
        if (getContext() == null) return;

        String[] sortOptions = {"All Trips", "Trending / Most Popular", "Budget under ₹10,000", "Budget under ₹15,000", "By Car", "By Bike", "By Train"};
        new MaterialAlertDialogBuilder(getContext())
                .setTitle("Filter & Sort Trips")
                .setItems(sortOptions, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            selectedMaxBudget = null;
                            selectedTransport = null;
                            fetchTrips();
                            break;
                        case 1:
                            fetchPopularTrips();
                            break;
                        case 2:
                            selectedMaxBudget = 10000.0;
                            fetchTrips();
                            break;
                        case 3:
                            selectedMaxBudget = 15000.0;
                            fetchTrips();
                            break;
                        case 4:
                            selectedTransport = "Car";
                            fetchTrips();
                            break;
                        case 5:
                            selectedTransport = "Bike";
                            fetchTrips();
                            break;
                        case 6:
                            selectedTransport = "Train";
                            fetchTrips();
                            break;
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setLoading(boolean isLoading) {
        if (binding != null) {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.swipeRefresh.setRefreshing(false);
        }
    }

    @Override
    public void onCategoryClick(String categoryName, int position) {
        this.selectedCategory = categoryName;
        fetchTrips();
    }

    @Override
    public void onTripClick(TripResponse trip) {
        if (getContext() != null && trip != null) {
            android.content.Intent intent = new android.content.Intent(getContext(), com.example.triptales.activities.TripDetailsActivity.class);
            intent.putExtra("trip", trip);
            startActivity(intent);
        }
    }

    @Override
    public void onLikeClick(TripResponse trip, int position) {
        Toast.makeText(getContext(), "Liked " + trip.getTitle(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (tripAdapter != null) tripAdapter.notifyDataSetChanged();
    }

    @Override
    public void onBookmarkClick(TripResponse trip, int position) {
        if (getContext() == null || trip == null || trip.getId() == null) return;

        boolean isSaved = trip.getIsSaved();
        if (isSaved) {
            com.example.triptales.utils.BookmarkManager.getInstance(getContext()).saveBookmark(trip);
            Toast.makeText(getContext(), "Saved to bucket list", Toast.LENGTH_SHORT).show();
            if (com.example.triptales.utils.SharedPrefManager.getInstance(getContext()).isLoggedIn()) {
                com.example.triptales.api.ApiClient.getApiService(getContext()).saveTrip(trip.getId()).enqueue(new retrofit2.Callback<com.example.triptales.models.ApiResponse>() {
                    @Override
                    public void onResponse(@NonNull retrofit2.Call<com.example.triptales.models.ApiResponse> call, @NonNull retrofit2.Response<com.example.triptales.models.ApiResponse> response) {}
                    @Override
                    public void onFailure(@NonNull retrofit2.Call<com.example.triptales.models.ApiResponse> call, @NonNull Throwable t) {}
                });
            }
        } else {
            com.example.triptales.utils.BookmarkManager.getInstance(getContext()).removeBookmark(trip.getId());
            Toast.makeText(getContext(), "Removed from bucket list", Toast.LENGTH_SHORT).show();
            if (com.example.triptales.utils.SharedPrefManager.getInstance(getContext()).isLoggedIn()) {
                com.example.triptales.api.ApiClient.getApiService(getContext()).unsaveTrip(trip.getId()).enqueue(new retrofit2.Callback<com.example.triptales.models.ApiResponse>() {
                    @Override
                    public void onResponse(@NonNull retrofit2.Call<com.example.triptales.models.ApiResponse> call, @NonNull retrofit2.Response<com.example.triptales.models.ApiResponse> response) {}
                    @Override
                    public void onFailure(@NonNull retrofit2.Call<com.example.triptales.models.ApiResponse> call, @NonNull Throwable t) {}
                });
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

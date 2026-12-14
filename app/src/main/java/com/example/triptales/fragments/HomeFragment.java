package com.example.triptales.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.triptales.R;
import com.example.triptales.adapters.CategoryAdapter;
import com.example.triptales.adapters.TripCompactAdapter;
import com.example.triptales.adapters.TripVerticalAdapter;
import com.example.triptales.api.ApiClient;
import com.example.triptales.databinding.FragmentHomeBinding;
import com.example.triptales.models.TripResponse;
import com.example.triptales.utils.Constants;
import com.example.triptales.utils.MockDataGenerator;
import com.example.triptales.utils.SharedPrefManager;

import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment implements
        CategoryAdapter.OnCategoryClickListener,
        TripCompactAdapter.OnTripClickListener,
        TripVerticalAdapter.OnTripActionListener {

    private FragmentHomeBinding binding;
    private CategoryAdapter categoryAdapter;
    private TripCompactAdapter trendingAdapter;
    private TripCompactAdapter budgetAdapter;
    private TripVerticalAdapter recentAdapter;

    public HomeFragment() {
        // Required empty public constructor
    }

    public static HomeFragment newInstance() {
        return new HomeFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupGreeting();
        setupRecyclerViews();
        setupListeners();
        loadHomeData();
    }

    private void setupGreeting() {
        if (getContext() != null) {
            String userName = SharedPrefManager.getInstance(getContext()).getUserName();
            if (userName != null && !userName.isEmpty() && !userName.equalsIgnoreCase("Traveler")) {
                binding.tvGreeting.setText(String.format("Hello, %s 👋", userName));
            } else {
                binding.tvGreeting.setText(R.string.greeting_hello);
            }
        }
    }

    private void setupRecyclerViews() {
        // Categories
        categoryAdapter = new CategoryAdapter(Arrays.asList(Constants.CATEGORIES), this);
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvCategories.setAdapter(categoryAdapter);

        // Trending Trips (Preload instantly from local cache)
        trendingAdapter = new TripCompactAdapter(this);
        binding.rvTrendingTrips.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvTrendingTrips.setAdapter(trendingAdapter);
        trendingAdapter.setTrips(MockDataGenerator.getPopularTrips());

        // Budget Trips (Preload instantly from local cache)
        budgetAdapter = new TripCompactAdapter(this);
        binding.rvBudgetTrips.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvBudgetTrips.setAdapter(budgetAdapter);
        budgetAdapter.setTrips(MockDataGenerator.getBudgetTrips(10000.0));

        // Recent Trips (Preload instantly from local cache)
        recentAdapter = new TripVerticalAdapter(this);
        binding.rvRecentTrips.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvRecentTrips.setAdapter(recentAdapter);
        recentAdapter.setTrips(MockDataGenerator.getSampleTrips());
    }

    private void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(this::loadHomeData);

        binding.layoutSearchBar.setOnClickListener(v -> navigateToExplore(null));
        binding.tvSeeAllTrending.setOnClickListener(v -> navigateToExplore("popular"));
        binding.tvSeeAllBudget.setOnClickListener(v -> navigateToExplore("budget"));
        binding.tvSeeAllRecent.setOnClickListener(v -> navigateToExplore("recent"));
    }

    private void loadHomeData() {
        if (getContext() == null) return;

        // Fetch Trending Trips in background without blocking
        ApiClient.getApiService(getContext()).getPopularTrips().enqueue(new Callback<List<TripResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<TripResponse>> call, @NonNull Response<List<TripResponse>> response) {
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    trendingAdapter.setTrips(response.body());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<TripResponse>> call, @NonNull Throwable t) {
                binding.swipeRefresh.setRefreshing(false);
            }
        });

        // Fetch Budget Trips
        ApiClient.getApiService(getContext()).getBudgetTrips(10000.0).enqueue(new Callback<List<TripResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<TripResponse>> call, @NonNull Response<List<TripResponse>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    budgetAdapter.setTrips(response.body());
                } else {
                    budgetAdapter.setTrips(MockDataGenerator.getBudgetTrips(10000.0));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<TripResponse>> call, @NonNull Throwable t) {
                budgetAdapter.setTrips(MockDataGenerator.getBudgetTrips(10000.0));
            }
        });

        // Fetch Recent Trips
        ApiClient.getApiService(getContext()).getTrips().enqueue(new Callback<List<TripResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<TripResponse>> call, @NonNull Response<List<TripResponse>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    recentAdapter.setTrips(response.body());
                } else {
                    recentAdapter.setTrips(MockDataGenerator.getSampleTrips());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<TripResponse>> call, @NonNull Throwable t) {
                recentAdapter.setTrips(MockDataGenerator.getSampleTrips());
            }
        });
    }

    private void navigateToExplore(String filterTag) {
        if (getActivity() != null) {
            ExploreFragment fragment = ExploreFragment.newInstance();
            if (filterTag != null) {
                Bundle args = new Bundle();
                args.putString("filterTag", filterTag);
                fragment.setArguments(args);
            }
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        }
    }

    @Override
    public void onCategoryClick(String categoryName, int position) {
        navigateToExplore(categoryName);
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
        if (trendingAdapter != null) trendingAdapter.notifyDataSetChanged();
        if (budgetAdapter != null) budgetAdapter.notifyDataSetChanged();
        if (recentAdapter != null) recentAdapter.notifyDataSetChanged();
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

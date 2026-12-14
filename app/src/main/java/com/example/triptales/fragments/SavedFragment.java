package com.example.triptales.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.triptales.activities.TripDetailsActivity;
import com.example.triptales.adapters.TripVerticalAdapter;
import com.example.triptales.api.ApiClient;
import com.example.triptales.databinding.FragmentSavedBinding;
import com.example.triptales.models.ApiResponse;
import com.example.triptales.models.TripResponse;
import com.example.triptales.utils.BookmarkManager;
import com.example.triptales.utils.SharedPrefManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SavedFragment extends Fragment implements
        TripVerticalAdapter.OnTripActionListener,
        BookmarkManager.OnBookmarkChangeListener {

    private FragmentSavedBinding binding;
    private TripVerticalAdapter adapter;

    public SavedFragment() {
        // Required empty public constructor
    }

    public static SavedFragment newInstance() {
        return new SavedFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSavedBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecyclerView();
        BookmarkManager.getInstance(requireContext()).addListener(this);
        loadSavedTrips();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSavedTrips();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            loadSavedTrips();
        }
    }

    @Override
    public void onBookmarkChanged() {
        if (getActivity() != null) {
            getActivity().runOnUiThread(this::loadSavedTrips);
        }
    }

    private void setupRecyclerView() {
        adapter = new TripVerticalAdapter(this);
        binding.rvSavedTrips.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvSavedTrips.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(this::loadSavedTrips);
    }

    public void loadSavedTrips() {
        if (getContext() == null || binding == null) return;

        // 1. Instant local load (offline-first & immediately responsive)
        List<TripResponse> localTrips = BookmarkManager.getInstance(getContext()).getSavedTrips();
        updateListUI(localTrips);

        if (!SharedPrefManager.getInstance(getContext()).isLoggedIn()) {
            binding.swipeRefresh.setRefreshing(false);
            binding.progressBar.setVisibility(View.GONE);
            return;
        }

        binding.progressBar.setVisibility(localTrips.isEmpty() ? View.VISIBLE : View.GONE);

        // 2. Sync with backend
        ApiClient.getApiService(getContext()).getSavedTrips().enqueue(new Callback<List<TripResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<TripResponse>> call, @NonNull Response<List<TripResponse>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    List<TripResponse> remoteTrips = response.body();
                    BookmarkManager.getInstance(getContext()).syncFromBackend(remoteTrips);
                    updateListUI(BookmarkManager.getInstance(getContext()).getSavedTrips());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<TripResponse>> call, @NonNull Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                // Keep local saved bookmarks already displayed
            }
        });
    }

    private void updateListUI(List<TripResponse> trips) {
        if (binding == null || adapter == null) return;
        if (trips != null && !trips.isEmpty()) {
            adapter.setTrips(trips);
            binding.layoutEmptyState.setVisibility(View.GONE);
            binding.rvSavedTrips.setVisibility(View.VISIBLE);
        } else {
            adapter.setTrips(java.util.Collections.emptyList());
            binding.layoutEmptyState.setVisibility(View.VISIBLE);
            binding.rvSavedTrips.setVisibility(View.GONE);
        }
    }

    @Override
    public void onTripClick(TripResponse trip) {
        if (getContext() != null && trip != null) {
            Intent intent = new Intent(getContext(), TripDetailsActivity.class);
            intent.putExtra("trip", trip);
            startActivity(intent);
        }
    }

    @Override
    public void onLikeClick(TripResponse trip, int position) {
        if (getContext() == null || trip == null || trip.getId() == null) return;

        if (!SharedPrefManager.getInstance(getContext()).isLoggedIn()) {
            Toast.makeText(getContext(), "Please log in to like trips", Toast.LENGTH_SHORT).show();
            return;
        }

        if (trip.getIsLiked()) {
            ApiClient.getApiService(getContext()).likeTrip(trip.getId()).enqueue(new Callback<>() {
                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) {}
                @Override
                public void onFailure(@NonNull Call call, @NonNull Throwable t) {}
            });
        } else {
            ApiClient.getApiService(getContext()).unlikeTrip(trip.getId()).enqueue(new Callback<>() {
                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) {}
                @Override
                public void onFailure(@NonNull Call call, @NonNull Throwable t) {}
            });
        }
    }

    @Override
    public void onBookmarkClick(TripResponse trip, int position) {
        if (getContext() == null || trip == null || trip.getId() == null) return;

        // 1. Immediately remove from local bookmarks
        BookmarkManager.getInstance(getContext()).removeBookmark(trip.getId());
        Toast.makeText(getContext(), "Removed from saved trips", Toast.LENGTH_SHORT).show();
        updateListUI(BookmarkManager.getInstance(getContext()).getSavedTrips());

        // 2. Sync removal with backend
        if (SharedPrefManager.getInstance(getContext()).isLoggedIn()) {
            ApiClient.getApiService(getContext()).unsaveTrip(trip.getId()).enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {}

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {}
            });
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (getContext() != null) {
            BookmarkManager.getInstance(getContext()).removeListener(this);
        }
        binding = null;
    }
}

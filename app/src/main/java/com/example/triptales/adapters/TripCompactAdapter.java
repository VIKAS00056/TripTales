package com.example.triptales.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.example.triptales.R;
import com.example.triptales.databinding.ItemTripCardCompactBinding;
import com.example.triptales.models.TripResponse;
import com.example.triptales.utils.MapUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TripCompactAdapter extends RecyclerView.Adapter<TripCompactAdapter.CompactViewHolder> {

    public interface OnTripClickListener {
        void onTripClick(TripResponse trip);
        void onBookmarkClick(TripResponse trip, int position);
    }

    private final List<TripResponse> trips = new ArrayList<>();
    private final OnTripClickListener listener;

    public TripCompactAdapter(OnTripClickListener listener) {
        this.listener = listener;
    }

    public void setTrips(List<TripResponse> newTrips) {
        trips.clear();
        if (newTrips != null) {
            trips.addAll(newTrips);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CompactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTripCardCompactBinding binding = ItemTripCardCompactBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new CompactViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CompactViewHolder holder, int position) {
        holder.bind(trips.get(position));
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    class CompactViewHolder extends RecyclerView.ViewHolder {
        private final ItemTripCardCompactBinding binding;

        public CompactViewHolder(ItemTripCardCompactBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(TripResponse trip) {
            Context context = itemView.getContext();

            binding.tvTitle.setText(trip.getTitle());
            binding.tvCategoryBadge.setText(trip.getCategory());
            binding.tvRoute.setText(String.format("%s → %s", trip.getStartingLocation(), trip.getDestination()));
            binding.tvCostPerPerson.setText(String.format(Locale.getDefault(), "₹%,.0f / person", trip.getCostPerPerson()));
            binding.tvDuration.setText(String.format(Locale.getDefault(), "%d Days", trip.getDuration()));

            // Load Cover Image via Glide with disk cache
            if (trip.getCoverImageUrl() != null && !trip.getCoverImageUrl().isEmpty()) {
                Glide.with(context)
                        .load(trip.getCoverImageUrl())
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .transform(new CenterCrop(), new RoundedCorners(24))
                        .placeholder(R.color.shimmer_base)
                        .error(R.color.shimmer_base)
                        .into(binding.ivCover);
            }

            // Bookmark State
            boolean isSaved = com.example.triptales.utils.BookmarkManager.getInstance(context).isBookmarked(trip.getId()) || Boolean.TRUE.equals(trip.getIsSaved());
            trip.setIsSaved(isSaved);
            updateBookmarkIcon(isSaved);

            // Open Map Route on Route click
            binding.tvRoute.setOnClickListener(v -> {
                MapUtils.openRouteInMaps(
                        context,
                        trip.getStartingLocation(),
                        trip.getDestination(),
                        trip.getIntermediateStops()
                );
            });

            // Bookmark button click
            binding.ivBookmark.setOnClickListener(v -> {
                trip.setIsSaved(!trip.getIsSaved());
                updateBookmarkIcon(trip.getIsSaved());
                if (listener != null) {
                    listener.onBookmarkClick(trip, getBindingAdapterPosition());
                }
            });

            // Card click
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTripClick(trip);
                }
            });
        }

        private void updateBookmarkIcon(boolean isSaved) {
            if (isSaved) {
                binding.ivBookmark.setImageResource(R.drawable.ic_bookmark_filled);
                binding.ivBookmark.setColorFilter(ContextCompat.getColor(itemView.getContext(), R.color.accent));
            } else {
                binding.ivBookmark.setImageResource(R.drawable.ic_nav_saved);
                binding.ivBookmark.setColorFilter(ContextCompat.getColor(itemView.getContext(), R.color.primary_dark));
            }
        }
    }
}

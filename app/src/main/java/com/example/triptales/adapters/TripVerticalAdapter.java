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
import com.example.triptales.databinding.ItemTripCardVerticalBinding;
import com.example.triptales.models.TripResponse;
import com.example.triptales.utils.MapUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TripVerticalAdapter extends RecyclerView.Adapter<TripVerticalAdapter.VerticalViewHolder> {

    public interface OnTripActionListener {
        void onTripClick(TripResponse trip);
        void onLikeClick(TripResponse trip, int position);
        void onBookmarkClick(TripResponse trip, int position);
    }

    private final List<TripResponse> trips = new ArrayList<>();
    private final OnTripActionListener listener;

    public TripVerticalAdapter(OnTripActionListener listener) {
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
    public VerticalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTripCardVerticalBinding binding = ItemTripCardVerticalBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new VerticalViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VerticalViewHolder holder, int position) {
        holder.bind(trips.get(position));
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    class VerticalViewHolder extends RecyclerView.ViewHolder {
        private final ItemTripCardVerticalBinding binding;

        public VerticalViewHolder(ItemTripCardVerticalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(TripResponse trip) {
            Context context = itemView.getContext();

            binding.tvTitle.setText(trip.getTitle());
            binding.tvCategory.setText(trip.getCategory());
            binding.tvDurationBadge.setText(String.format(Locale.getDefault(), "%d Days", trip.getDuration()));
            binding.tvTransportBadge.setText(trip.getTransportType());
            binding.tvAuthor.setText(String.format("By %s", trip.getAuthorName()));
            binding.tvCostPerPerson.setText(String.format(Locale.getDefault(), "₹%,.0f / person", trip.getCostPerPerson()));
            binding.tvLikeCount.setText(String.valueOf(trip.getLikesCount()));

            // Format Route
            String routeText = String.format("%s → %s", trip.getStartingLocation(), trip.getDestination());
            if (trip.getIntermediateStops() != null && !trip.getIntermediateStops().isEmpty()) {
                routeText = String.format("%s → %s → %s",
                        trip.getStartingLocation(),
                        String.join(" → ", trip.getIntermediateStops()),
                        trip.getDestination()
                );
            }
            binding.tvRoute.setText(routeText);

            // Load Cover Image via Glide with disk caching
            if (trip.getCoverImageUrl() != null && !trip.getCoverImageUrl().isEmpty()) {
                Glide.with(context)
                        .load(trip.getCoverImageUrl())
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .transform(new CenterCrop(), new RoundedCorners(28))
                        .placeholder(R.color.shimmer_base)
                        .error(R.color.shimmer_base)
                        .into(binding.ivCover);
            }

            // Update Icons State
            updateLikeState(trip.getIsLiked(), trip.getLikesCount());
            boolean isSaved = com.example.triptales.utils.BookmarkManager.getInstance(context).isBookmarked(trip.getId()) || Boolean.TRUE.equals(trip.getIsSaved());
            trip.setIsSaved(isSaved);
            updateBookmarkState(isSaved);

            // Open Route in Google Maps without needing API key!
            binding.tvRoute.setOnClickListener(v -> {
                MapUtils.openRouteInMaps(
                        context,
                        trip.getStartingLocation(),
                        trip.getDestination(),
                        trip.getIntermediateStops()
                );
            });

            // Like Click
            binding.layoutLikeBtn.setOnClickListener(v -> {
                boolean currentlyLiked = trip.getIsLiked();
                int currentLikes = trip.getLikesCount();
                trip.setIsLiked(!currentlyLiked);
                trip.setLikesCount(currentlyLiked ? Math.max(0, currentLikes - 1) : currentLikes + 1);
                updateLikeState(trip.getIsLiked(), trip.getLikesCount());

                if (listener != null) {
                    listener.onLikeClick(trip, getBindingAdapterPosition());
                }
            });

            // Bookmark Click
            binding.ivBookmark.setOnClickListener(v -> {
                trip.setIsSaved(!trip.getIsSaved());
                updateBookmarkState(trip.getIsSaved());

                if (listener != null) {
                    listener.onBookmarkClick(trip, getBindingAdapterPosition());
                }
            });

            // Card Click
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTripClick(trip);
                }
            });
        }

        private void updateLikeState(boolean isLiked, int count) {
            binding.tvLikeCount.setText(String.valueOf(count));
            if (isLiked) {
                binding.ivLike.setImageResource(R.drawable.ic_heart_filled);
                binding.ivLike.setColorFilter(ContextCompat.getColor(itemView.getContext(), R.color.error));
            } else {
                binding.ivLike.setImageResource(R.drawable.ic_heart);
                binding.ivLike.setColorFilter(ContextCompat.getColor(itemView.getContext(), R.color.text_secondary));
            }
        }

        private void updateBookmarkState(boolean isSaved) {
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

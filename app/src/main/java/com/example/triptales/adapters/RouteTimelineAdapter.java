package com.example.triptales.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.triptales.databinding.ItemRouteStopBinding;
import com.example.triptales.models.RouteStop;

import java.util.ArrayList;
import java.util.List;

public class RouteTimelineAdapter extends RecyclerView.Adapter<RouteTimelineAdapter.RouteStopViewHolder> {

    public interface OnStopClickListener {
        void onStopMapClick(RouteStop stop);
    }

    private final List<RouteStop> stops = new ArrayList<>();
    private final OnStopClickListener listener;

    public RouteTimelineAdapter(OnStopClickListener listener) {
        this.listener = listener;
    }

    public void setStops(List<RouteStop> newStops) {
        stops.clear();
        if (newStops != null) {
            stops.addAll(newStops);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RouteStopViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRouteStopBinding binding = ItemRouteStopBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new RouteStopViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RouteStopViewHolder holder, int position) {
        RouteStop current = stops.get(position);
        boolean isLast = (position == stops.size() - 1);

        // Show Day Header if it's the first stop, or if the day changed from the previous stop
        boolean showDayHeader = (position == 0) ||
                (!current.getDayNumber().equals(stops.get(position - 1).getDayNumber()));

        holder.bind(current, isLast, showDayHeader);
    }

    @Override
    public int getItemCount() {
        return stops.size();
    }

    class RouteStopViewHolder extends RecyclerView.ViewHolder {
        private final ItemRouteStopBinding binding;

        public RouteStopViewHolder(ItemRouteStopBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(RouteStop stop, boolean isLast, boolean showDayHeader) {
            // Day Header Section
            if (showDayHeader) {
                binding.llDayHeader.setVisibility(View.VISIBLE);
                binding.tvDayTitle.setText("🗓️ Day " + stop.getDayNumber() + " Schedule");
            } else {
                binding.llDayHeader.setVisibility(View.GONE);
            }

            // Badges
            binding.tvDayBadge.setText("Day " + stop.getDayNumber());
            binding.tvStopBadge.setText("Stop " + stop.getStopOrder());
            binding.tvStopName.setText(stop.getLocationName());

            String dist = stop.getDistanceOrTime();
            if (dist != null && !dist.trim().isEmpty()) {
                binding.tvStopDistance.setText(dist);
                binding.tvStopDistance.setVisibility(View.VISIBLE);
            } else {
                binding.tvStopDistance.setVisibility(View.GONE);
            }

            String desc = stop.getDescription();
            if (desc != null && !desc.trim().isEmpty()) {
                binding.tvStopDescription.setText(desc);
                binding.tvStopDescription.setVisibility(View.VISIBLE);
            } else {
                binding.tvStopDescription.setVisibility(View.GONE);
            }

            // Hide connecting line on the last stop
            binding.viewTimelineLine.setVisibility(isLast ? View.INVISIBLE : View.VISIBLE);

            // Open in Google Maps
            binding.btnStopMap.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onStopMapClick(stop);
                }
            });
        }
    }
}

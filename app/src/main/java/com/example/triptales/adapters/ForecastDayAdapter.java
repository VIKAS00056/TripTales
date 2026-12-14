package com.example.triptales.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.triptales.R;
import com.example.triptales.databinding.ItemForecastDayBinding;
import com.example.triptales.models.ForecastDay;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ForecastDayAdapter extends RecyclerView.Adapter<ForecastDayAdapter.ViewHolder> {

    private final List<ForecastDay> items = new ArrayList<>();

    public ForecastDayAdapter() {}

    public void setItems(List<ForecastDay> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemForecastDayBinding binding = ItemForecastDayBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemForecastDayBinding binding;

        public ViewHolder(ItemForecastDayBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ForecastDay day) {
            String dayText = day.getDayOfWeek() != null ? day.getDayOfWeek() : day.getDate();
            binding.tvForecastDayName.setText(dayText != null ? dayText : "Forecast");

            binding.tvForecastConditionText.setText(day.getConditionText() != null ? day.getConditionText() : "Clear");

            if (day.getMinTempC() != null && day.getMaxTempC() != null) {
                String tempRange = String.format(Locale.getDefault(), "%.0f° / %.0f°C", day.getMinTempC(), day.getMaxTempC());
                binding.tvForecastTempRange.setText(tempRange);
            } else if (day.getAvgTempC() != null) {
                String temp = String.format(Locale.getDefault(), "%.0f°C", day.getAvgTempC());
                binding.tvForecastTempRange.setText(temp);
            } else {
                binding.tvForecastTempRange.setText("--");
            }

            if (day.getChanceOfRain() != null && day.getChanceOfRain() > 0) {
                binding.tvForecastRainChance.setVisibility(View.VISIBLE);
                binding.tvForecastRainChance.setText(String.format(Locale.getDefault(), "💧 %d%% rain", day.getChanceOfRain()));
            } else {
                binding.tvForecastRainChance.setVisibility(View.GONE);
            }

            String iconUrl = day.getConditionIcon();
            if (iconUrl != null && !iconUrl.isEmpty()) {
                if (iconUrl.startsWith("//")) {
                    iconUrl = "https:" + iconUrl;
                }
                Glide.with(itemView.getContext())
                        .load(iconUrl)
                        .placeholder(R.drawable.ic_location)
                        .error(R.drawable.ic_location)
                        .into(binding.ivForecastConditionIcon);
            } else {
                binding.ivForecastConditionIcon.setImageResource(R.drawable.ic_location);
            }
        }
    }
}

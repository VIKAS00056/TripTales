package com.example.triptales.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.triptales.databinding.ItemTravelerWeatherReportBinding;
import com.example.triptales.models.SupportingComment;
import com.example.triptales.models.TravelerWeatherReport;

import java.util.ArrayList;
import java.util.List;

public class TravelerWeatherReportAdapter extends RecyclerView.Adapter<TravelerWeatherReportAdapter.ViewHolder> {

    public interface OnReportClickListener {
        void onReportClicked(TravelerWeatherReport report);
    }

    private final List<TravelerWeatherReport> items = new ArrayList<>();
    private final OnReportClickListener listener;

    public TravelerWeatherReportAdapter(OnReportClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<TravelerWeatherReport> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTravelerWeatherReportBinding binding = ItemTravelerWeatherReportBinding.inflate(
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

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemTravelerWeatherReportBinding binding;

        public ViewHolder(ItemTravelerWeatherReportBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(TravelerWeatherReport report) {
            binding.tvReportLocation.setText(report.getObservedLocation());
            binding.tvReportConditionBadge.setText(report.getConditionSummary());

            String excerpt = report.getExcerpt();
            if (excerpt != null && !excerpt.startsWith("“") && !excerpt.startsWith("\"")) {
                excerpt = "“" + excerpt + "”";
            }
            binding.tvReportExcerpt.setText(excerpt);

            SupportingComment sc = report.getSupportingComment();
            if (sc != null) {
                String meta = "Reported by " + sc.getAuthorName() + " • " + sc.getRelativeDate();
                binding.tvReportMeta.setText(meta);
            } else {
                binding.tvReportMeta.setText("Recently reported by traveler");
            }

            View.OnClickListener clickListener = v -> {
                if (listener != null) {
                    listener.onReportClicked(report);
                }
            };

            binding.cardWeatherReport.setOnClickListener(clickListener);
        }
    }
}

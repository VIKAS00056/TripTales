package com.example.triptales.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.triptales.databinding.ItemLocalFoodBinding;
import com.example.triptales.models.FoodRecommendation;

import java.util.ArrayList;
import java.util.List;

public class LocalFoodAdapter extends RecyclerView.Adapter<LocalFoodAdapter.ViewHolder> {

    public interface OnFoodClickListener {
        void onFoodClicked(FoodRecommendation food);
    }

    private final List<FoodRecommendation> items = new ArrayList<>();
    private final OnFoodClickListener listener;

    public LocalFoodAdapter(OnFoodClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<FoodRecommendation> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLocalFoodBinding binding = ItemLocalFoodBinding.inflate(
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
        private final ItemLocalFoodBinding binding;

        public ViewHolder(ItemLocalFoodBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(FoodRecommendation food) {
            binding.tvFoodName.setText(food.getFoodName());
            binding.tvFoodExplanation.setText(food.getExplanation());

            int count = food.getMentionCount();
            String badgeText = count == 1 ? "1 mention" : count + " mentions";
            binding.tvMentionCount.setText(badgeText);

            View.OnClickListener clickListener = v -> {
                if (listener != null) {
                    listener.onFoodClicked(food);
                }
            };

            binding.cardFoodItem.setOnClickListener(clickListener);
            binding.llViewSupportingComments.setOnClickListener(clickListener);
        }
    }
}

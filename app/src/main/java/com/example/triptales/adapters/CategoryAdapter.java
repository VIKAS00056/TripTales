package com.example.triptales.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.triptales.R;
import com.example.triptales.databinding.ItemCategoryChipBinding;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(String categoryName, int position);
    }

    private final List<String> categories;
    private final OnCategoryClickListener listener;
    private int selectedPosition = 0;

    public CategoryAdapter(List<String> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryChipBinding binding = ItemCategoryChipBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(categories.get(position), position == selectedPosition);
    }

    @Override
    public int getItemCount() {
        return categories != null ? categories.size() : 0;
    }

    public void setSelectedCategory(String category) {
        if (categories == null || category == null) return;
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).equalsIgnoreCase(category)) {
                int prev = selectedPosition;
                selectedPosition = i;
                notifyItemChanged(prev);
                notifyItemChanged(selectedPosition);
                break;
            }
        }
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final ItemCategoryChipBinding binding;

        public CategoryViewHolder(ItemCategoryChipBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(String categoryName, boolean isSelected) {
            binding.tvCategoryName.setText(categoryName);

            if (isSelected) {
                binding.layoutChip.setBackgroundResource(R.drawable.bg_chip_selected);
                binding.tvCategoryName.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
            } else {
                binding.layoutChip.setBackgroundResource(R.drawable.bg_chip_unselected);
                binding.tvCategoryName.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text_primary));
            }

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    int prev = selectedPosition;
                    selectedPosition = pos;
                    notifyItemChanged(prev);
                    notifyItemChanged(selectedPosition);
                    if (listener != null) {
                        listener.onCategoryClick(categoryName, pos);
                    }
                }
            });
        }
    }
}

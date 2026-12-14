package com.example.triptales.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.triptales.R;
import com.example.triptales.databinding.ItemPackingChecklistBinding;
import com.example.triptales.models.PackingItem;

import java.util.ArrayList;
import java.util.List;

public class PackingChecklistAdapter extends RecyclerView.Adapter<PackingChecklistAdapter.PackingViewHolder> {

    public interface OnChecklistChangeListener {
        void onCheckChanged(PackingItem item, int packedCount, int totalCount);
        void onItemDeleted(PackingItem item);
    }

    private final List<PackingItem> items = new ArrayList<>();
    private final OnChecklistChangeListener listener;

    public PackingChecklistAdapter(OnChecklistChangeListener listener) {
        this.listener = listener;
    }

    public void setItems(List<PackingItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    public int getPackedCount() {
        int count = 0;
        for (PackingItem item : items) {
            if (item.isChecked()) count++;
        }
        return count;
    }

    public int getTotalCount() {
        return items.size();
    }

    @NonNull
    @Override
    public PackingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPackingChecklistBinding binding = ItemPackingChecklistBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new PackingViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PackingViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class PackingViewHolder extends RecyclerView.ViewHolder {

        private final ItemPackingChecklistBinding binding;

        public PackingViewHolder(ItemPackingChecklistBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(PackingItem item) {
            binding.tvPackingTitle.setText(item.getTitle());

            // Avoid triggering listener while setting programmatic state
            binding.cbPackingItem.setOnCheckedChangeListener(null);
            binding.cbPackingItem.setChecked(item.isChecked());

            updateTextStrike(item.isChecked());

            binding.cbPackingItem.setOnCheckedChangeListener((buttonView, isChecked) -> {
                item.setChecked(isChecked);
                updateTextStrike(isChecked);
                if (listener != null) {
                    listener.onCheckChanged(item, getPackedCount(), getTotalCount());
                }
            });

            if (item.isCustom()) {
                binding.btnDeleteCustom.setVisibility(View.VISIBLE);
                binding.btnDeleteCustom.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onItemDeleted(item);
                    }
                });
            } else {
                binding.btnDeleteCustom.setVisibility(View.GONE);
            }
        }

        private void updateTextStrike(boolean isChecked) {
            if (isChecked) {
                binding.tvPackingTitle.setPaintFlags(
                        binding.tvPackingTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
                );
                binding.tvPackingTitle.setTextColor(
                        ContextCompat.getColor(itemView.getContext(), R.color.text_hint)
                );
            } else {
                binding.tvPackingTitle.setPaintFlags(
                        binding.tvPackingTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG)
                );
                binding.tvPackingTitle.setTextColor(
                        ContextCompat.getColor(itemView.getContext(), R.color.text_primary)
                );
            }
        }
    }
}

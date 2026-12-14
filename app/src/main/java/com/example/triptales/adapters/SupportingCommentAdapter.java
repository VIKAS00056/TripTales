package com.example.triptales.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.triptales.R;
import com.example.triptales.databinding.ItemSupportingCommentBinding;
import com.example.triptales.models.SupportingComment;

import java.util.ArrayList;
import java.util.List;

public class SupportingCommentAdapter extends RecyclerView.Adapter<SupportingCommentAdapter.ViewHolder> {

    private final List<SupportingComment> items = new ArrayList<>();

    public SupportingCommentAdapter() {}

    public void setItems(List<SupportingComment> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSupportingCommentBinding binding = ItemSupportingCommentBinding.inflate(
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
        private final ItemSupportingCommentBinding binding;

        public ViewHolder(ItemSupportingCommentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(SupportingComment comment) {
            binding.tvSupporterName.setText(comment.getAuthorName());
            binding.tvSupporterDate.setText(comment.getRelativeDate() != null ? comment.getRelativeDate() : "Recently");
            binding.tvSupporterContent.setText(comment.getContent());

            if (comment.getAuthorAvatar() != null && !comment.getAuthorAvatar().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(comment.getAuthorAvatar())
                        .placeholder(R.color.primary_light)
                        .error(R.color.primary_light)
                        .circleCrop()
                        .into(binding.ivSupporterAvatar);
            }
        }
    }
}

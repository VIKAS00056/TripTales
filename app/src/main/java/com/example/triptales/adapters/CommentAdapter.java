package com.example.triptales.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.triptales.R;
import com.example.triptales.databinding.ItemCommentBinding;
import com.example.triptales.models.CommentResponse;

import java.util.ArrayList;
import java.util.List;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private final List<CommentResponse> comments = new ArrayList<>();

    public CommentAdapter() {}

    public void setComments(List<CommentResponse> newComments) {
        comments.clear();
        if (newComments != null) {
            comments.addAll(newComments);
        }
        notifyDataSetChanged();
    }

    public void addComment(CommentResponse comment) {
        if (comment != null) {
            comments.add(0, comment);
            notifyItemInserted(0);
        }
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCommentBinding binding = ItemCommentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new CommentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        holder.bind(comments.get(position));
    }

    @Override
    public int getItemCount() {
        return comments.size();
    }

    static class CommentViewHolder extends RecyclerView.ViewHolder {
        private final ItemCommentBinding binding;

        public CommentViewHolder(ItemCommentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CommentResponse comment) {
            binding.tvCommentAuthor.setText(comment.getAuthorName());
            binding.tvCommentContent.setText(comment.getContent());
            binding.tvCommentDate.setText("Recently");

            if (comment.getAuthorAvatar() != null && !comment.getAuthorAvatar().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(comment.getAuthorAvatar())
                        .placeholder(R.color.primary_light)
                        .error(R.color.primary_light)
                        .circleCrop()
                        .into(binding.ivCommentAvatar);
            }
        }
    }
}

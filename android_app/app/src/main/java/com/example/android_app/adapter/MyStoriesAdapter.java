package com.example.android_app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.android_app.R;
import com.example.android_app.databinding.ItemMyStoryBinding;
import com.example.android_app.model.Story;

import java.util.ArrayList;
import java.util.List;

public class MyStoriesAdapter extends RecyclerView.Adapter<MyStoriesAdapter.ViewHolder> {

    public interface OnStoryActionListener {
        void onAddChapter(Story story);
        void onViewDetail(Story story);
    }

    private final List<Story> stories = new ArrayList<>();
    private final OnStoryActionListener listener;

    public MyStoriesAdapter(OnStoryActionListener listener) {
        this.listener = listener;
    }

    public void setStories(List<Story> list) {
        this.stories.clear();
        if (list != null) {
            this.stories.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMyStoryBinding binding = ItemMyStoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Story story = stories.get(position);
        holder.binding.tvTitle.setText(story.getName());
        holder.binding.tvAuthor.setText("Tác giả: " + (story.getAuthor() != null ? story.getAuthor() : "Chưa cập nhật"));
        holder.binding.tvChapterCount.setText("Tổng số chương: " + story.getChapterCount());

        Glide.with(holder.itemView.getContext())
                .load(story.getCoverUrl())
                .placeholder(R.drawable.ic_logo)
                .error(R.drawable.ic_logo)
                .into(holder.binding.ivCover);

        holder.binding.btnAddChapter.setOnClickListener(v -> {
            if (listener != null) listener.onAddChapter(story);
        });

        holder.binding.btnViewDetail.setOnClickListener(v -> {
            if (listener != null) listener.onViewDetail(story);
        });
    }

    @Override
    public int getItemCount() {
        return stories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemMyStoryBinding binding;

        ViewHolder(ItemMyStoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

package com.example.android_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android_app.adapter.MyStoriesAdapter;
import com.example.android_app.databinding.ActivityMyStoriesBinding;
import com.example.android_app.model.PageResponse;
import com.example.android_app.model.Story;
import com.example.android_app.model.StorySummaryResponse;
import com.example.android_app.network.ApiClient;
import com.example.android_app.util.ApiErrorParser;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyStoriesActivity extends AppCompatActivity {
    private ActivityMyStoriesBinding binding;
    private MyStoriesAdapter adapter;
    private Call<PageResponse<StorySummaryResponse>> storiesCall;

    private final ActivityResultLauncher<Intent> actionLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadMyStories();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyStoriesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.fabAddStory.setOnClickListener(v -> {
            Intent intent = new Intent(MyStoriesActivity.this, AddStoryActivity.class);
            actionLauncher.launch(intent);
        });

        setupRecyclerView();
        loadMyStories();
    }

    @Override
    protected void onDestroy() {
        if (storiesCall != null) storiesCall.cancel();
        super.onDestroy();
    }

    private void setupRecyclerView() {
        adapter = new MyStoriesAdapter(new MyStoriesAdapter.OnStoryActionListener() {
            @Override
            public void onAddChapter(Story story) {
                Intent intent = new Intent(MyStoriesActivity.this, AddChapterActivity.class);
                try {
                    long id = Long.parseLong(story.getId());
                    intent.putExtra("story_id", id);
                    intent.putExtra("story_name", story.getName());
                    intent.putExtra("next_chapter_no", story.getChapterCount() + 1);
                    actionLauncher.launch(intent);
                } catch (NumberFormatException e) {
                    Toast.makeText(MyStoriesActivity.this, "Mã truyện không hợp lệ", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onViewDetail(Story story) {
                Intent intent = new Intent(MyStoriesActivity.this, StoryDetailActivity.class);
                try {
                    long id = Long.parseLong(story.getId());
                    intent.putExtra("story_id", id);
                    intent.putExtra("story_name", story.getName());
                    intent.putExtra("story_author", story.getAuthor());
                    intent.putExtra("story_cover", story.getCoverUrl());
                    intent.putExtra("story_chapter_count", story.getChapterCount());
                    startActivity(intent);
                } catch (NumberFormatException e) {
                    Toast.makeText(MyStoriesActivity.this, "Mã truyện không hợp lệ", Toast.LENGTH_SHORT).show();
                }
            }
        });

        binding.rvMyStories.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMyStories.setAdapter(adapter);
    }

    private void loadMyStories() {
        String auth = ApiClient.authorization(this);
        if (auth == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvEmpty.setVisibility(View.GONE);

        if (storiesCall != null) storiesCall.cancel();
        storiesCall = ApiClient.api().getStories(auth, "latest", null, 0, 50);
        storiesCall.enqueue(new Callback<PageResponse<StorySummaryResponse>>() {
            @Override
            public void onResponse(Call<PageResponse<StorySummaryResponse>> call, Response<PageResponse<StorySummaryResponse>> response) {
                if (isFinishing() || isDestroyed() || call.isCanceled()) return;
                binding.progressBar.setVisibility(View.GONE);

                if (!response.isSuccessful() || response.body() == null) {
                    binding.tvEmpty.setText(ApiErrorParser.getMessage(response, "Không thể tải danh sách truyện"));
                    binding.tvEmpty.setVisibility(View.VISIBLE);
                    return;
                }

                List<Story> list = new ArrayList<>();
                for (StorySummaryResponse item : response.body().items) {
                    Story story = new Story(String.valueOf(item.id), item.title, item.authorName,
                            item.coverUrl, null, 0);
                    story.setStatus(item.status);
                    list.add(story);
                }

                adapter.setStories(list);
                if (list.isEmpty()) {
                    binding.tvEmpty.setVisibility(View.VISIBLE);
                } else {
                    binding.tvEmpty.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<PageResponse<StorySummaryResponse>> call, Throwable t) {
                if (isFinishing() || isDestroyed() || call.isCanceled()) return;
                binding.progressBar.setVisibility(View.GONE);
                binding.tvEmpty.setText("Lỗi kết nối máy chủ");
                binding.tvEmpty.setVisibility(View.VISIBLE);
            }
        });
    }
}

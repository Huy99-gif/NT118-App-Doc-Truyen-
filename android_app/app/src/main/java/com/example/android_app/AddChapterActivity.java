package com.example.android_app;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.android_app.databinding.ActivityAddChapterBinding;
import com.example.android_app.model.ChapterDetailResponse;
import com.example.android_app.model.CreateChapterRequest;
import com.example.android_app.network.ApiClient;
import com.example.android_app.util.ApiErrorParser;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddChapterActivity extends AppCompatActivity {
    private ActivityAddChapterBinding binding;
    private long storyId;
    private String storyName;
    private int nextChapterNo = 1;
    private Call<ChapterDetailResponse> createCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddChapterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        storyId = getIntent().getLongExtra("story_id", -1);
        storyName = getIntent().getStringExtra("story_name");
        nextChapterNo = getIntent().getIntExtra("next_chapter_no", 1);

        if (storyId <= 0) {
            Toast.makeText(this, "Không tìm thấy thông tin truyện", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.tvStoryName.setText("Truyện: " + (storyName != null ? storyName : ""));
        binding.etChapterNo.setText(String.valueOf(nextChapterNo));
        binding.etChapterTitle.setText("Chương " + nextChapterNo + ": ");

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSaveChapter.setOnClickListener(v -> submitChapter());
    }

    @Override
    protected void onDestroy() {
        if (createCall != null) createCall.cancel();
        super.onDestroy();
    }

    private void submitChapter() {
        String noStr = binding.etChapterNo.getText() == null ? "" : binding.etChapterNo.getText().toString().trim();
        String title = binding.etChapterTitle.getText() == null ? "" : binding.etChapterTitle.getText().toString().trim();
        String content = binding.etChapterContent.getText() == null ? "" : binding.etChapterContent.getText().toString().trim();

        if (noStr.isEmpty()) {
            binding.tilChapterNo.setError("Vui lòng nhập số chương");
            return;
        } else {
            binding.tilChapterNo.setError(null);
        }

        int chapterNo;
        try {
            chapterNo = Integer.parseInt(noStr);
        } catch (NumberFormatException e) {
            binding.tilChapterNo.setError("Số chương không hợp lệ");
            return;
        }

        if (title.isEmpty()) {
            binding.tilChapterTitle.setError("Vui lòng nhập tiêu đề chương");
            return;
        } else {
            binding.tilChapterTitle.setError(null);
        }

        if (content.isEmpty()) {
            binding.tilChapterContent.setError("Vui lòng nhập nội dung chương");
            return;
        } else {
            binding.tilChapterContent.setError(null);
        }

        String auth = ApiClient.authorization(this);
        if (auth == null) {
            Toast.makeText(this, "Phiên làm việc hết hạn", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnSaveChapter.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        CreateChapterRequest request = new CreateChapterRequest(chapterNo, title, content);
        createCall = ApiClient.api().createChapter(auth, storyId, request);
        createCall.enqueue(new Callback<ChapterDetailResponse>() {
            @Override
            public void onResponse(Call<ChapterDetailResponse> call, Response<ChapterDetailResponse> response) {
                if (isFinishing() || isDestroyed() || call.isCanceled()) return;
                binding.btnSaveChapter.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(AddChapterActivity.this,
                            "Đăng chương " + response.body().chapterNo + " thành công!",
                            Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(AddChapterActivity.this,
                            ApiErrorParser.getMessage(response, "Không thể đăng chương"),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ChapterDetailResponse> call, Throwable t) {
                if (isFinishing() || isDestroyed() || call.isCanceled()) return;
                binding.btnSaveChapter.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(AddChapterActivity.this,
                        "Lỗi kết nối máy chủ", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

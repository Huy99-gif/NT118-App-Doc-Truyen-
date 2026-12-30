package com.example.android_app;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.android_app.databinding.ActivityAddStoryBinding;
import com.example.android_app.model.CategoryResponse;
import com.example.android_app.model.CreateStoryRequest;
import com.example.android_app.model.StoryDetailResponse;
import com.example.android_app.model.UploadResponse;
import com.example.android_app.network.ApiClient;
import com.example.android_app.util.ApiErrorParser;
import com.google.android.material.chip.Chip;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddStoryActivity extends AppCompatActivity {
    private ActivityAddStoryBinding binding;
    private Call<List<CategoryResponse>> categoriesCall;
    private Call<StoryDetailResponse> createStoryCall;
    private Call<UploadResponse> uploadCall;
    private final List<CategoryResponse> categoriesList = new ArrayList<>();
    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddStoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        uploadCoverImage(uri);
                    }
                }
        );

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSelectImage.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        binding.btnSaveStory.setOnClickListener(v -> submitStory());

        loadCategories();
    }

    @Override
    protected void onDestroy() {
        if (categoriesCall != null) categoriesCall.cancel();
        if (createStoryCall != null) createStoryCall.cancel();
        if (uploadCall != null) uploadCall.cancel();
        super.onDestroy();
    }

    private void uploadCoverImage(Uri uri) {
        String auth = ApiClient.authorization(this);
        if (auth == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return;
            byte[] bytes = getBytes(inputStream);
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), bytes);
            MultipartBody.Part body = MultipartBody.Part.createFormData("file", "cover.jpg", requestFile);

            binding.cardCoverPreview.setVisibility(View.VISIBLE);
            Glide.with(this).load(uri).into(binding.ivCoverPreview);
            binding.btnSelectImage.setEnabled(false);
            binding.btnSelectImage.setText("Đang tải ảnh lên...");

            uploadCall = ApiClient.api().uploadImage(auth, body);
            uploadCall.enqueue(new Callback<UploadResponse>() {
                @Override
                public void onResponse(Call<UploadResponse> call, Response<UploadResponse> response) {
                    if (isFinishing() || isDestroyed()) return;
                    binding.btnSelectImage.setEnabled(true);
                    binding.btnSelectImage.setText("Chọn ảnh bìa khác");
                    if (response.isSuccessful() && response.body() != null) {
                        String uploadedUrl = response.body().getUrl();
                        binding.etCoverUrl.setText(uploadedUrl);
                        Toast.makeText(AddStoryActivity.this, "Tải ảnh lên thành công!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(AddStoryActivity.this,
                                ApiErrorParser.getMessage(response, "Không thể tải ảnh lên"),
                                Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<UploadResponse> call, Throwable t) {
                    if (isFinishing() || isDestroyed()) return;
                    binding.btnSelectImage.setEnabled(true);
                    binding.btnSelectImage.setText("Chọn ảnh bìa từ thiết bị");
                    Toast.makeText(AddStoryActivity.this, "Lỗi kết nối tải ảnh", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi đọc file ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }

    private void loadCategories() {
        String auth = ApiClient.authorization(this);
        if (auth == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.pbCategories.setVisibility(View.VISIBLE);
        categoriesCall = ApiClient.api().getCategories(auth);
        categoriesCall.enqueue(new Callback<List<CategoryResponse>>() {
            @Override
            public void onResponse(Call<List<CategoryResponse>> call, Response<List<CategoryResponse>> response) {
                if (isFinishing() || isDestroyed() || call.isCanceled()) return;
                binding.pbCategories.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    categoriesList.clear();
                    categoriesList.addAll(response.body());
                    populateCategoryChips();
                } else {
                    Toast.makeText(AddStoryActivity.this,
                            ApiErrorParser.getMessage(response, "Không thể tải danh sách thể loại"),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<CategoryResponse>> call, Throwable t) {
                if (isFinishing() || isDestroyed() || call.isCanceled()) return;
                binding.pbCategories.setVisibility(View.GONE);
                Toast.makeText(AddStoryActivity.this,
                        "Lỗi kết nối máy chủ", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateCategoryChips() {
        binding.cgCategories.removeAllViews();
        if (categoriesList.isEmpty()) {
            Toast.makeText(this, "Chưa có thể loại nào trong CSDL.", Toast.LENGTH_SHORT).show();
            return;
        }
        for (CategoryResponse cat : categoriesList) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip_filter, binding.cgCategories, false);
            chip.setText(cat.getName());
            chip.setTag(cat.getId());
            binding.cgCategories.addView(chip);
        }
    }

    private void submitStory() {
        String title = binding.etTitle.getText() == null ? "" : binding.etTitle.getText().toString().trim();
        String author = binding.etAuthor.getText() == null ? "" : binding.etAuthor.getText().toString().trim();
        String coverUrl = binding.etCoverUrl.getText() == null ? "" : binding.etCoverUrl.getText().toString().trim();
        String summary = binding.etSummary.getText() == null ? "" : binding.etSummary.getText().toString().trim();

        if (title.isEmpty()) {
            binding.tilTitle.setError("Tên truyện không được để trống");
            return;
        } else {
            binding.tilTitle.setError(null);
        }

        if (author.isEmpty()) {
            binding.tilAuthor.setError("Tên tác giả không được để trống");
            return;
        } else {
            binding.tilAuthor.setError(null);
        }

        if (summary.isEmpty()) {
            binding.tilSummary.setError("Tóm tắt nội dung không được để trống");
            return;
        } else {
            binding.tilSummary.setError(null);
        }

        String status = binding.chipCompleted.isChecked() ? "COMPLETED" : "ONGOING";
        boolean featured = binding.switchFeatured.isChecked();

        Set<Long> categoryIds = new HashSet<>();
        for (int i = 0; i < binding.cgCategories.getChildCount(); i++) {
            View child = binding.cgCategories.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                if (chip.isChecked() && chip.getTag() instanceof Long) {
                    categoryIds.add((Long) chip.getTag());
                }
            }
        }

        String auth = ApiClient.authorization(this);
        if (auth == null) {
            Toast.makeText(this, "Phiên làm việc hết hạn", Toast.LENGTH_SHORT).show();
            return;
        }

        CreateStoryRequest request = new CreateStoryRequest(
                title, author, coverUrl, summary, status, featured, categoryIds);

        binding.btnSaveStory.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        createStoryCall = ApiClient.api().createStory(auth, request);
        createStoryCall.enqueue(new Callback<StoryDetailResponse>() {
            @Override
            public void onResponse(Call<StoryDetailResponse> call, Response<StoryDetailResponse> response) {
                if (isFinishing() || isDestroyed() || call.isCanceled()) return;
                binding.btnSaveStory.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(AddStoryActivity.this,
                            "Thêm truyện thành công: " + response.body().title,
                            Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(AddStoryActivity.this,
                            ApiErrorParser.getMessage(response, "Không thể thêm truyện"),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<StoryDetailResponse> call, Throwable t) {
                if (isFinishing() || isDestroyed() || call.isCanceled()) return;
                binding.btnSaveStory.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(AddStoryActivity.this,
                        "Lỗi kết nối máy chủ", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

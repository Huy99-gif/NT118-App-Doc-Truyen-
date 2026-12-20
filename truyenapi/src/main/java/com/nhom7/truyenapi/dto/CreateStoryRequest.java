package com.nhom7.truyenapi.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record CreateStoryRequest(
        @NotBlank(message = "Tên truyện không được để trống") String title,
        @NotBlank(message = "Tên tác giả không được để trống") String authorName,
        String coverUrl,
        String summary,
        String status,
        boolean featured,
        Set<Long> categoryIds
) {
}

package com.nhom7.truyenapi.service;

import com.nhom7.truyenapi.dto.CategoryResponse;
import com.nhom7.truyenapi.repository.CategoryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll(Sort.by(Sort.Order.asc("name"))).stream()
                .map(category -> new CategoryResponse(category.getId(), category.getName()))
                .toList();
    }
}

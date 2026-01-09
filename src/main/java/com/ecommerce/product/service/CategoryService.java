package com.ecommerce.product.service;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.product.dto.CategoryDto;
import com.ecommerce.product.entity.Category;
import com.ecommerce.product.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryDto.Response> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public void createCategory(CategoryDto.Request request) {
        Category parent = null;
        if (request.getParentId() != null) {
            parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent Category not found"));
        }

        Category category = Category.builder()
                .name(request.getName())
                .parentCategory(parent)
                .isActive(true)
                .build();

        categoryRepository.save(category);
    }

    private CategoryDto.Response mapToResponse(Category category) {
        return CategoryDto.Response.builder()
                .id(category.getId())
                .name(category.getName())
                .parentCategoryName(
                        category.getParentCategory() != null ? category.getParentCategory().getName() : null)
                .build();
    }
}

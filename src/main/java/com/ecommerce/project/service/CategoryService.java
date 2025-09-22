package com.ecommerce.project.service;

import com.ecommerce.project.payload.CategoryDTO;
import com.ecommerce.project.payload.CategoryResponse;

public interface CategoryService {

    public CategoryDTO createCategory(CategoryDTO categoryDto);

    public CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    public CategoryDTO deleteCategory(Long categoryId);

    public CategoryDTO updateCategory(Long categoryId, CategoryDTO categoryDTO);
}

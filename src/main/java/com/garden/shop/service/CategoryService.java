package com.garden.shop.service;

import com.garden.shop.model.Category;
import com.garden.shop.dto.CategoryDTO;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    Category saveCategory(Category category);
    Optional<Category> findById(Long id);
    List<CategoryDTO> findAllCategories();
    List<Category> findSubCategories(Long parentId);
    void deleteCategory(Long id);
}
package com.example.taskflow.service;

import com.example.taskflow.model.Category;
import com.example.taskflow.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    // Lấy tất cả danh mục
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Lấy danh mục theo ID
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));
    }

    // Tạo danh mục mới
    public Category createCategory(String name, String icon, String color) {
        if (categoryRepository.existsByName(name)) {
            throw new RuntimeException("Danh mục đã tồn tại!");
        }
        Category category = new Category(name, icon, color);
        return categoryRepository.save(category);
    }

    // Xóa danh mục
    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }
}
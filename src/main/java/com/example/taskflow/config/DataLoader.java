package com.example.taskflow.config;

import com.example.taskflow.model.Category;
import com.example.taskflow.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public void run(String... args) throws Exception {
        if (categoryRepository.count() == 0) {
            System.out.println("=== TẠO DANH MỤC MẶC ĐỊNH ===");
            categoryRepository.save(new Category("Cá nhân", "🏠", "primary"));
            categoryRepository.save(new Category("Công việc", "💼", "success"));
            categoryRepository.save(new Category("Học tập", "🎓", "danger"));
            categoryRepository.save(new Category("Sức khỏe", "💪", "warning"));
            categoryRepository.save(new Category("Giải trí", "🎬", "info"));
            System.out.println("✅ Đã tạo 5 danh mục");
        }
    }
}
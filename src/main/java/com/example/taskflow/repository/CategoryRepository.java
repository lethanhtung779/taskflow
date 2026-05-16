package com.example.taskflow.repository;

import com.example.taskflow.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    // JpaRepository đã có sẵn các method: findById(), findAll(), save(), deleteById()
    // Không cần định nghĩa thêm

    Optional<Category> findByName(String name);
    boolean existsByName(String name);
}
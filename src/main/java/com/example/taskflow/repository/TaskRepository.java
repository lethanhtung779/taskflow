package com.example.taskflow.repository;

import com.example.taskflow.model.Task;
import com.example.taskflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    long countByUser(User user);
    // Lấy tất cả công việc của 1 user (sắp xếp theo ngày tạo mới nhất)
    List<Task> findByUserOrderByCreatedAtDesc(User user);

    // Lấy công việc theo trạng thái
    List<Task> findByUserAndIsDone(User user, boolean isDone);

    // Lấy công việc theo priority
    List<Task> findByUserAndPriority(User user, Task.Priority priority);

    // Lấy công việc quá hạn (due_date < today và chưa hoàn thành)
    @Query("SELECT t FROM Task t WHERE t.user = :user AND t.dueDate < :today AND t.isDone = false")
    List<Task> findOverdueTasks(@Param("user") User user, @Param("today") LocalDate today);

    // Lấy công việc đến hạn trong hôm nay
    @Query("SELECT t FROM Task t WHERE t.user = :user AND t.dueDate = :today")
    List<Task> findTasksDueToday(@Param("user") User user, @Param("today") LocalDate today);

    // Đếm số lượng công việc theo trạng thái
    long countByUserAndIsDone(User user, boolean isDone);

    // Tìm kiếm công việc theo từ khóa trong title
    List<Task> findByUserAndTitleContainingIgnoreCase(User user, String keyword);
}
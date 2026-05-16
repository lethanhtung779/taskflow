package com.example.taskflow.service;

import com.example.taskflow.model.Task;
import com.example.taskflow.model.User;
import com.example.taskflow.model.Category;
import com.example.taskflow.repository.TaskRepository;
import com.example.taskflow.repository.UserRepository;
import com.example.taskflow.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;  // ← PHẢI CÓ DÒNG NÀY

    // Lấy user theo username
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
    }

    public long getTotalTasksCount(User user) {
        return taskRepository.countByUser(user);
    }

    // Lấy tất cả task của user
    public List<Task> getTasksByUser(User user) {
        return taskRepository.findByUserOrderByCreatedAtDesc(user);
    }

    // Đếm task chưa hoàn thành
    public long getPendingTasksCount(User user) {
        return taskRepository.countByUserAndIsDone(user, false);
    }

    // Đếm task đã hoàn thành
    public long getCompletedTasksCount(User user) {
        return taskRepository.countByUserAndIsDone(user, true);
    }

    // Lấy task quá hạn
    public List<Task> getOverdueTasks(User user) {
        return taskRepository.findOverdueTasks(user, LocalDate.now());
    }

    // Tạo task mới
    public Task createTask(String title, User user) {
        Task task = new Task();
        task.setTitle(title);
        task.setUser(user);
        task.setDone(false);
        task.setStatus(Task.Status.PENDING);
        task.setPriority(Task.Priority.MEDIUM);
        task.setDueDate(LocalDate.now().plusDays(3));
        return taskRepository.save(task);
    }

    // Tạo task đầy đủ thông tin
    public Task createFullTask(Task task, User user) {
        task.setUser(user);
        task.setDone(false);
        task.setStatus(Task.Status.PENDING);

        if (task.getDueDate() == null) {
            task.setDueDate(LocalDate.now().plusDays(3));
        }
        if (task.getPriority() == null) {
            task.setPriority(Task.Priority.MEDIUM);
        }

        // ⚠️ Xử lý category: lấy từ database nếu có
        if (task.getCategory() != null && task.getCategory().getId() != null) {
            Long categoryId = task.getCategory().getId();
            System.out.println("Looking for category with ID: " + categoryId);

            // findById có sẵn trong JpaRepository
            java.util.Optional<Category> categoryOpt = categoryRepository.findById(categoryId);
            if (categoryOpt.isPresent()) {
                task.setCategory(categoryOpt.get());
                System.out.println("Found category: " + categoryOpt.get().getName());
            } else {
                System.out.println("Category not found with ID: " + categoryId);
                task.setCategory(null);
            }
        }

        Task savedTask = taskRepository.save(task);
        System.out.println("Saved task: " + savedTask.getTitle());
        return savedTask;
    }

    // Đánh dấu hoàn thành
    public Task markAsDone(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy task"));
        task.setDone(true);
        task.setStatus(Task.Status.DONE);
        return taskRepository.save(task);
    }

    // Đánh dấu chưa hoàn thành
    public Task markAsPending(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy task"));
        task.setDone(false);
        task.setStatus(Task.Status.PENDING);
        task.setCompletedAt(null);
        return taskRepository.save(task);
    }

    // Xóa task
    public void deleteTask(Long taskId) {
        taskRepository.deleteById(taskId);
    }

    // Lấy task theo ID
    public Task getTaskById(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy task"));
    }

    // Cập nhật task
    public Task updateTask(Long id, Task updatedTask) {
        Task existingTask = getTaskById(id);
        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setDescription(updatedTask.getDescription());
        existingTask.setDueDate(updatedTask.getDueDate());
        existingTask.setPriority(updatedTask.getPriority());

        // Cập nhật category
        if (updatedTask.getCategory() != null && updatedTask.getCategory().getId() != null) {
            Category category = categoryRepository.findById(updatedTask.getCategory().getId())
                    .orElse(null);
            existingTask.setCategory(category);
        } else {
            existingTask.setCategory(null);
        }

        return taskRepository.save(existingTask);
    }
}
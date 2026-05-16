package com.example.taskflow.controller;

import com.example.taskflow.model.Task;
import com.example.taskflow.model.User;
import com.example.taskflow.service.CategoryService;
import com.example.taskflow.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private CategoryService categoryService;  // Thêm dòng này

    @GetMapping("/tasks")
    public String listTasks(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = taskService.getUserByUsername(userDetails.getUsername());

        List<Task> tasks = taskService.getTasksByUser(user);

        // THÊM DEBUG NÀY
        System.out.println("=== DEBUG TASKS PAGE ===");
        System.out.println("Username: " + user.getUsername());
        System.out.println("Số lượng task tìm thấy: " + tasks.size());
        for (Task t : tasks) {
            System.out.println("  - ID: " + t.getId() + ", Title: " + t.getTitle() + ", Done: " + t.isDone());
        }

        model.addAttribute("tasks", tasks);
        model.addAttribute("pendingCount", taskService.getPendingTasksCount(user));
        model.addAttribute("completedCount", taskService.getCompletedTasksCount(user));
        model.addAttribute("newTask", new Task());
        model.addAttribute("categories", categoryService.getAllCategories());

        return "task-list";
    }

    // Thêm công việc mới
    @PostMapping("/task/add")
    public String addTask(@ModelAttribute Task newTask,
                          @AuthenticationPrincipal UserDetails userDetails) {
        User user = taskService.getUserByUsername(userDetails.getUsername());

        // Debug: in ra thông tin task nhận được
        System.out.println("=== THÊM TASK MỚI ===");
        System.out.println("Title: " + newTask.getTitle());
        System.out.println("Priority: " + newTask.getPriority());
        System.out.println("DueDate: " + newTask.getDueDate());
        System.out.println("Description: " + newTask.getDescription());
        if (newTask.getCategory() != null) {
            System.out.println("Category ID: " + newTask.getCategory().getId());
        } else {
            System.out.println("Category: null");
        }

        taskService.createFullTask(newTask, user);
        return "redirect:/tasks";
    }

    // Đánh dấu hoàn thành
    @GetMapping("/task/done/{id}")
    public String markAsDone(@PathVariable Long id) {
        taskService.markAsDone(id);
        return "redirect:/tasks";
    }

    // Đánh dấu chưa hoàn thành
    @GetMapping("/task/pending/{id}")
    public String markAsPending(@PathVariable Long id) {
        taskService.markAsPending(id);
        return "redirect:/tasks";
    }

    // Xóa công việc
    @GetMapping("/task/delete/{id}")
    public String deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return "redirect:/tasks";
    }

    // Form sửa công việc
    @GetMapping("/task/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Task task = taskService.getTaskById(id);
        model.addAttribute("task", task);
        return "task-edit";
    }

    // Cập nhật công việc
    @PostMapping("/task/update/{id}")
    public String updateTask(@PathVariable Long id,
                             @ModelAttribute Task updatedTask) {
        taskService.updateTask(id, updatedTask);
        return "redirect:/tasks";
    }


}
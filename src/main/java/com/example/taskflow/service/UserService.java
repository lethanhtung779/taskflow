package com.example.taskflow.service;


import com.example.taskflow.model.User;
import com.example.taskflow.repository.TaskRepository;
import com.example.taskflow.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Đăng ký người dùng mới
    public User registerUser(String username, String email, String password, String fullName) {
        // Kiểm tra username hoặc email đã tồn tại
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username đã tồn tại!");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email đã tồn tại!");
        }

        // Mã hóa mật khẩu
        String encodedPassword = passwordEncoder.encode(password);

        // Tạo user mới
        User user = new User(username, email, encodedPassword, fullName);

        return userRepository.save(user);
    }

    // Tìm user theo username
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // Xác thực mật khẩu
    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    // Cập nhật thông tin user
    public User updateUser(User user) {
        return userRepository.save(user);
    }

    // Lấy tổng số task của user (thêm vào TaskService nếu chưa có)

    // Lấy tổng số task của user
    public long getTotalTasksCount(User user) {
        return taskRepository.countByUser(user);  // ← Dùng taskRepository, không phải TaskRepository
    }

    // Lấy user theo ID
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
}

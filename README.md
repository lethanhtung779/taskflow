# 📋 TaskFlow - Quản lý Công việc Cá nhân

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-orange.svg)](https://www.mysql.com/)
[![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1-yellow.svg)](https://www.thymeleaf.org/)
[![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-purple.svg)](https://getbootstrap.com/)

## 🎯 Giới thiệu

**TaskFlow** là một ứng dụng web quản lý công việc cá nhân được xây dựng bằng **Java Spring Boot**. Ứng dụng giúp người dùng tổ chức, theo dõi và hoàn thành công việc hàng ngày một cách hiệu quả với giao diện thân thiện và nhiều tính năng hữu ích.

## ✨ Tính năng nổi bật

### 🔐 Xác thực & Bảo mật
- Đăng ký / Đăng nhập tài khoản
- Mã hóa mật khẩu BCrypt
- Phân quyền người dùng với Spring Security

### 📝 Quản lý công việc
- Thêm, sửa, xóa công việc
- Đánh dấu hoàn thành / làm lại
- Đặt độ ưu tiên (Cao / Trung bình / Thấp)
- Đặt hạn chót (Due Date)
- Phân loại công việc theo danh mục (Cá nhân, Công việc, Học tập, Sức khỏe, Giải trí)
- Tự động đánh dấu công việc quá hạn màu đỏ

### 🔍 Tìm kiếm & Lọc
- Tìm kiếm công việc theo tên
- Lọc theo trạng thái (Đang làm / Hoàn thành)
- Lọc theo độ ưu tiên
- Lọc theo danh mục
- Click vào thẻ thống kê để lọc nhanh

### 📊 Dashboard & Thống kê
- Biểu đồ tròn tỷ lệ hoàn thành
- Biểu đồ cột phân bố theo độ ưu tiên
- Thống kê số lượng công việc
- Hiển thị tỷ lệ phần trăm hoàn thành

### 👤 Hồ sơ cá nhân
- Xem và cập nhật thông tin
- Đổi mật khẩu
- Upload avatar
- Hiển thị thành tích (Badge)
- Thống kê cá nhân (Streak ngày)

### 🎨 Giao diện
- Responsive trên mọi thiết bị
- Hiệu ứng hover đẹp mắt

## 🛠️ Công nghệ sử dụng

| Loại | Công nghệ |
|------|-----------|
| **Ngôn ngữ** | Java 17 |
| **Framework** | Spring Boot 3.2, Spring MVC, Spring Security, Spring Data JPA |
| **Template Engine** | Thymeleaf |
| **Frontend** | HTML5, CSS3, JavaScript, Bootstrap 5, Chart.js |
| **Database** | MySQL 8.0 |
| **Build Tool** | Maven |
| **IDE** | IntelliJ IDEA |

## 📁 !Cấu trúc project!



```text
taskflow/
├── src/main/java/com/example/taskflow/
│   ├── config/          # Security, Web configuration
│   ├── controller/      # Handle requests (Auth, Task, Category, Profile)
│   ├── model/           # Entities (User, Task, Category)
│   ├── repository/      # JPA Repository
│   └── service/         # Business logic
│
├── src/main/resources/
│   ├── templates/       # Thymeleaf HTML files
│   ├── static/          # CSS, JS, Images
│   └── application.properties
│
├── uploads/
│   └── avatars/         # User avatars
│
└── pom.xml              # Maven dependencies
```

## 🚀 Cài đặt và chạy

### Yêu cầu
- Java 17+
- MySQL 8.0+
- Maven

### Các bước cài đặt

**1. Clone repository**
```bash
git clone https://github.com/lethanhtung779/taskflow.git
cd taskflow
``` 
**2. Tạo database MySQL**
```bash
CREATE DATABASE taskflow_db;
``` 

**3. Cấu hình kết nối database**
```bash
spring.datasource.url=jdbc:mysql://localhost:3306/taskflow_db
spring.datasource.username=root
spring.datasource.password=mat_khau_cua_ban
``` 

**4. Chạy ứng dụng**
```bash
mvn spring-boot:run
``` 
5. Truy cập

Mở trình duyệt: http://localhost:8080

Đăng ký tài khoản mới

Bắt đầu quản lý công việc!

## 📞 API Endpoints

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/login` | Trang đăng nhập |
| GET/POST | `/register` | Đăng ký tài khoản |
| GET | `/tasks` | Danh sách công việc |
| POST | `/task/add` | Thêm công việc |
| GET | `/task/done/{id}` | Đánh dấu hoàn thành |
| GET | `/task/delete/{id}` | Xóa công việc |
| GET/POST | `/task/edit/{id}` | Sửa công việc |
| GET | `/categories` | Quản lý danh mục |
| GET/POST | `/profile` | Hồ sơ cá nhân |

🎯 Kết quả đạt được
✅ Hoàn chỉnh một ứng dụng web full-stack

✅ Áp dụng thành công Spring Boot và các module

✅ Xây dựng giao diện đẹp, thân thiện với người dùng

✅ Triển khai các tính năng CRUD, tìm kiếm, lọc, thống kê

✅ Tích hợp xác thực và phân quyền người dùng

📈 Cải thiện trong tương lai
Gửi email nhắc nhở công việc

Xuất báo cáo Excel/PDF

API REST cho mobile app

Chia sẻ công việc với người dùng khác

Thông báo real-time (WebSocket)

Deploy lên cloud (Render/Railway)

👨‍💻 Tác giả
Lê Thanh Tùng

GitHub: @lethanhtung779

⭐ Ủng hộ
Nếu bạn thấy project này hữu ích, hãy cho mình một ⭐ nhé!
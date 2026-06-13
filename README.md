# 📋 TaskFlow - Personal Task Manager

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-orange.svg)](https://www.mysql.com/)
[![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1-yellow.svg)](https://www.thymeleaf.org/)
[![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-purple.svg)](https://getbootstrap.com/)

## 🎯 Introduction

**TaskFlow** is a personal task management web application built with **Java Spring Boot**. It helps users organize, track, and complete daily tasks efficiently with a user-friendly interface and many useful features.

## ✨ Key Features

### 🔐 Authentication & Security
- Register / Login
- BCrypt password encryption
- User authorization with Spring Security

### 📝 Task Management
- Add, edit, delete tasks
- Mark as complete / reopen
- Set priority (High / Medium / Low)
- Set due date
- Categorize by category (Personal, Work, Study, Health, Entertainment)
- Auto-highlight overdue tasks in red

### 🔍 Search & Filter
- Search tasks by name
- Filter by status (Active / Completed)
- Filter by priority
- Filter by category
- Click on stats cards for quick filtering

### 📊 Dashboard & Statistics
- Completion rate pie chart
- Priority distribution bar chart
- Task count statistics
- Completion percentage display

### 👤 Profile
- View and update personal info
- Change password
- Upload avatar
- Achievement badges
- Personal stats (day streak)

### 🎨 Interface
- Responsive across all devices
- Beautiful hover effects

## 🛠️ Tech Stack

| Type | Technology |
|------|-----------|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.2, Spring MVC, Spring Security, Spring Data JPA |
| **Template Engine** | Thymeleaf |
| **Frontend** | HTML5, CSS3, JavaScript, Bootstrap 5, Chart.js |
| **Database** | MySQL 8.0 |
| **Build Tool** | Maven |
| **IDE** | IntelliJ IDEA |

## 📁 Project Structure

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

## 🚀 Installation & Setup

### Prerequisites
- Java 17+
- MySQL 8.0+
- Maven

### Installation Steps

**1. Clone the repository**
```bash
git clone https://github.com/lethanhtung779/taskflow.git
cd taskflow
```

**2. Create MySQL database**
```bash
CREATE DATABASE taskflow_db;
```

**3. Configure database connection**
```bash
spring.datasource.url=jdbc:mysql://localhost:3306/taskflow_db
spring.datasource.username=root
spring.datasource.password=your_password
```

**4. Run the application**
```bash
mvn spring-boot:run
```

**5. Access the app**

Open your browser: http://localhost:8080

Register a new account

Start managing your tasks!

## 📞 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/login` | Login page |
| GET/POST | `/register` | Account registration |
| GET | `/tasks` | Task list |
| POST | `/task/add` | Add task |
| GET | `/task/done/{id}` | Mark as complete |
| GET | `/task/delete/{id}` | Delete task |
| GET/POST | `/task/edit/{id}` | Edit task |
| GET | `/categories` | Manage categories |
| GET/POST | `/profile` | User profile |

## 🎯 Achievements
✅ Complete full-stack web application

✅ Successfully applied Spring Boot and its modules

✅ Built a beautiful, user-friendly interface

✅ Implemented CRUD, search, filter, and statistics features

✅ Integrated authentication and authorization

## 📈 Future Improvements
- Email task reminders

- Export reports to Excel/PDF

- REST API for mobile apps

- Share tasks with other users

- Real-time notifications (WebSocket)

- Deploy to cloud (Render/Railway)

## 👨‍💻 Author
**Le Thanh Tung**

GitHub: [@lethanhtung779](https://github.com/lethanhtung779)

## ⭐ Support
If you find this project useful, please give it a ⭐!

package com.example.taskflow.service;

import com.example.taskflow.model.Task;
import com.example.taskflow.model.User;
import com.example.taskflow.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiChatService {

    @Autowired
    private TaskRepository taskRepository;

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.builder().build();

    private static final List<String> MODELS = List.of(
            "gemini-2.0-flash",
            "gemini-1.5-flash",
            "gemini-2.0-flash-lite"
    );

    public String chat(User user, String message) {
        String context = buildContext(user);
        String systemPrompt = """
Bạn là trợ lý AI thông minh của ứng dụng TaskFlow - quản lý công việc.

THÔNG TIN NGƯỜI DÙNG:
%s

NHIỆM VỤ:
- Trả lời bằng tiếng Việt, thân thiện, tự nhiên.
- Dựa vào dữ liệu công việc bên trên để trả lời các câu hỏi.
- Nếu người dùng hỏi về thống kê, hãy đưa ra số liệu cụ thể.
- Nếu người dùng hỏi về việc sắp đến hạn, hãy liệt kê các công việc sắp đến hạn.
- Nếu người dùng hỏi về việc quá hạn, hãy liệt kê và khuyến khích hoàn thành.
- Nếu người dùng hỏi về gợi ý, hãy đưa ra lời khuyên hữu ích.
- Luôn giữ câu trả lời ngắn gọn, súc tích (tối đa 3-4 câu).
""";
        String prompt = systemPrompt.formatted(context) + "\n\nNgười dùng hỏi: " + message;

        for (int i = 0; i < MODELS.size(); i++) {
            if (i > 0) {
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
            }
            String result = callGemini(MODELS.get(i), prompt);
            if (result != null) return result;
        }

        return """
⚠️ Gemini API đã hết hạn ngạch miễn phí.

Cách khắc phục:
1. Đợi 1 phút rồi thử lại
2. Vào https://aistudio.google.com/apikey tạo API key mới
3. Vào https://console.cloud.google.com/billing thêm tài khoản thanh toán
""";
    }

    private String buildContext(User user) {
        List<Task> allTasks = taskRepository.findByUserOrderByCreatedAtDesc(user);
        List<Task> pendingTasks = taskRepository.findByUserAndIsDone(user, false);
        List<Task> doneTasks = taskRepository.findByUserAndIsDone(user, true);
        List<Task> overdueTasks = taskRepository.findOverdueTasks(user, LocalDate.now());
        List<Task> dueTodayTasks = taskRepository.findTasksDueToday(user, LocalDate.now());

        long total = allTasks.size();
        long pending = pendingTasks.size();
        long done = doneTasks.size();
        long overdue = overdueTasks.size();

        StringBuilder ctx = new StringBuilder();
        ctx.append("- Tên: ").append(user.getFullName() != null ? user.getFullName() : user.getUsername()).append("\n");
        ctx.append("- Email: ").append(user.getEmail()).append("\n");
        ctx.append("- Tổng số công việc: ").append(total).append("\n");
        ctx.append("- Đã hoàn thành: ").append(done).append("\n");
        ctx.append("- Đang thực hiện: ").append(pending).append("\n");
        ctx.append("- Quá hạn: ").append(overdue).append("\n");
        ctx.append("- Đến hạn hôm nay: ").append(dueTodayTasks.size()).append("\n");

        if (!overdueTasks.isEmpty()) {
            ctx.append("\nCÔNG VIỆC QUÁ HẠN:\n");
            for (Task t : overdueTasks) {
                ctx.append("- ").append(t.getTitle()).append(" (hạn: ").append(t.getDueDate()).append(")\n");
            }
        }

        if (!dueTodayTasks.isEmpty()) {
            ctx.append("\nCÔNG VIỆC ĐẾN HẠN HÔM NAY:\n");
            for (Task t : dueTodayTasks) {
                ctx.append("- ").append(t.getTitle()).append(" [").append(t.getPriority()).append("]\n");
            }
        }

        if (!pendingTasks.isEmpty()) {
            ctx.append("\nCÔNG VIỆC ĐANG LÀM:\n");
            for (Task t : pendingTasks) {
                String dueStr = t.getDueDate() != null ? ", hạn: " + t.getDueDate() : "";
                ctx.append("- ").append(t.getTitle()).append(" [").append(t.getPriority()).append("]").append(dueStr).append("\n");
            }
        }

        Map<Task.Priority, Long> priorityCount = allTasks.stream()
                .collect(Collectors.groupingBy(Task::getPriority, Collectors.counting()));
        ctx.append("\nPHÂN BỐ ĐỘ ƯU TIÊN:\n");
        ctx.append("- Cao: ").append(priorityCount.getOrDefault(Task.Priority.HIGH, 0L)).append("\n");
        ctx.append("- Trung bình: ").append(priorityCount.getOrDefault(Task.Priority.MEDIUM, 0L)).append("\n");
        ctx.append("- Thấp: ").append(priorityCount.getOrDefault(Task.Priority.LOW, 0L)).append("\n");

        return ctx.toString();
    }

    private String callGemini(String model, String prompt) {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        Map<String, Object> content = new LinkedHashMap<>();
        Map<String, String> part = new LinkedHashMap<>();
        part.put("text", prompt);
        content.put("parts", List.of(part));
        requestBody.put("contents", List.of(content));

        try {
            var response = restClient.post()
                    .uri("https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey)
                    .header("Content-Type", "application/json")
                    .body(requestBody)
                    .retrieve()
                    .onStatus(status -> status.value() == 429, (req, res) -> {})
                    .body(Map.class);

            if (response != null) {
                List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
                if (candidates != null && !candidates.isEmpty()) {
                    Map<String, Object> first = candidates.get(0);
                    Map<String, Object> contentResp = (Map<String, Object>) first.get("content");
                    if (contentResp != null) {
                        List<Map<String, String>> parts = (List<Map<String, String>>) contentResp.get("parts");
                        if (parts != null && !parts.isEmpty()) {
                            return parts.get(0).get("text");
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Non-429 error (model not found, auth fail, etc.) -> skip this model
        }
        return null;
    }
}

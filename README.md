# Bài 5: Kiến trúc & Code — Thiết kế Loosely Coupled

Hệ thống CSKH R-Logistics gọi LLM để phân tích phản hồi khách hàng, thiết kế theo nguyên lý Loosely Coupled để đổi mô hình AI (Ollama local / OpenAI cloud) mà không sửa code Service.

## Cấu trúc

```
bai05-loosely-coupled/
└── src/main/java/com/ai_session02/demo/
    ├── service/FeedbackAnalysisService.java   # Service inject interface ChatModel
    └── config/ChatModelConfig.java            # Chọn bean @Primary theo @Profile
```

---

## 1. Mã nguồn FeedbackAnalysisService

Xem file `FeedbackAnalysisService.java`. Điểm chính:
- Đánh dấu `@Service`.
- Inject **interface** `ChatModel` qua constructor (không inject `OllamaChatModel`/`OpenAiChatModel`).
- Phương thức `analyzeFeedback(String feedbackText)` tạo `Prompt`, gọi `chatModel.call(prompt)`, lấy text từ `ChatResponse` bằng `response.getResult().getOutput().getText()`.

---

## 2. Vì sao inject ChatModel thể hiện đúng tư duy Loosely Coupled

**Programming to Interface (Lập trình hướng giao diện):** Service chỉ "biết" đến hợp đồng trừu tượng `ChatModel` — tức là "có một thứ nhận Prompt và trả về ChatResponse" — chứ không quan tâm ai hiện thực nó.

- **Giảm phụ thuộc (decoupling):** Logic nghiệp vụ tách hoàn toàn khỏi SDK của từng hãng. Đổi từ Ollama sang OpenAI/OpenRouter chỉ là đổi cấu hình, không đụng tới `FeedbackAnalysisService`.
- **Tránh Vendor Lock-in:** Không nhúng cứng SDK của một nhà cung cấp vào mã nghiệp vụ, nên dễ hoán đổi mô hình và dễ chuyển môi trường local/cloud.
- **Dễ test:** Có thể mock `ChatModel` khi viết unit test, không cần gọi thật LLM.
- **Tuân thủ Dependency Inversion (SOLID):** Module cấp cao (Service) phụ thuộc vào abstraction, không phụ thuộc vào chi tiết triển khai.

Ngược lại, nếu inject trực tiếp `OllamaChatModel`, khi muốn chuyển sang cloud thì phải sửa toàn bộ các Service — vi phạm nguyên lý và tăng chi phí bảo trì.

---

## 3. Giải quyết xung đột bean khi nạp cả 2 starter

Khi project có cả `spring-ai-starter-model-ollama` và `spring-ai-starter-model-openai`, Spring AI tạo **hai** bean kiểu `ChatModel` → khi inject vào Service sẽ bị lỗi **Ambiguous Bean Definition (NoUniqueBeanDefinitionException)**.

**Cách xử lý (xem `ChatModelConfig.java`):** kết hợp `@Profile` + `@Primary`.

- `@Profile("local")` + `@Primary` → bean trả về `OllamaChatModel` chỉ tồn tại và được ưu tiên khi chạy profile `local`.
- `@Profile("cloud")` + `@Primary` → bean trả về `OpenAiChatModel` chỉ tồn tại và được ưu tiên khi chạy profile `cloud`.

Nhờ đó ở mỗi thời điểm chỉ có **một** bean `ChatModel` được đánh `@Primary`, Spring biết chính xác cần tiêm bean nào vào `FeedbackAnalysisService` mà không xung đột.

Bổ trợ thêm ở tầng properties: tắt provider không dùng (`spring.ai.openai.chat.enabled=false` ở profile local và `spring.ai.ollama.chat.enabled=false` ở profile cloud) để giảm khả năng tạo bean thừa.

> Ngoài `@Primary`, có thể dùng `@Qualifier("localChatModel")` tại điểm inject để chỉ định đích danh bean, nhưng cách `@Profile` + `@Primary` gọn hơn vì Service không cần biết tên bean.

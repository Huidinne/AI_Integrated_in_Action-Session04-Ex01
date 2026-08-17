# Cơ chế nạp profile động trong Spring Boot

Spring Boot hỗ trợ chia cấu hình theo từng môi trường chạy bằng cách sử dụng Profile. Việc này giúp thay đổi tham số hệ thống dễ dàng mà không cần phải build lại mã nguồn.

---

## 1. Nguyên lý hoạt động

Spring Boot tìm file cấu hình theo quy tắc đặt tên như sau:
* File cấu hình chung: application.properties
* File cấu hình riêng cho từng profile: application-{profile}.properties

Khi một profile như cloud hay local được kích hoạt, Spring Boot sẽ đọc file application.properties trước để lấy các cấu hình chung, sau đó đọc tiếp file application-{profile}.properties để ghi đè các cấu hình riêng biệt.

---

## 2. Thứ tự ưu tiên khi kích hoạt profile

Khi cùng lúc có nhiều nơi khai báo active profile, Spring Boot sẽ áp dụng theo thứ tự ưu tiên từ cao xuống thấp như sau:

1. Tham số dòng lệnh (Command Line Arguments)
2. Thuộc tính hệ thống JVM (System Properties)
3. Biến môi trường của hệ điều hành (Environment Variables)
4. Khai báo trong file application.properties của dự án

Khai báo trong application.properties thường dùng để chạy ở local. Khi deploy lên server hoặc môi trường cloud, hệ thống sẽ dùng biến môi trường để ghi đè lên.

---

## 3. Phân tích từ code của dự án

Dự án hiện tại đang sử dụng hai profile chính là local và cloud.

Trong file application.properties:
```properties
spring.application.name=AI Logistics Incident Reporter
spring.profiles.active=local
```

Trong file application-local.properties:
```properties
spring.ai.openai.base-url=http://localhost:11434
spring.ai.openai.api-key=ollama
spring.ai.openai.chat.options.model=qwen2.5-coder:7b
```

Trong file application-cloud.properties:
```properties
spring.ai.openai.base-url=https://openrouter.ai/api
spring.ai.openai.api-key=${ROUTER_API_KEY}
spring.ai.openai.chat.options.model=google/gemini-2.5-flash
```

Khi chạy ở môi trường mặc định, chương trình sẽ tự nạp profile local để gọi LLM của Ollama. Còn khi chạy với profile cloud, hệ thống sẽ lấy API key từ biến môi trường ROUTER_API_KEY và gọi đến OpenRouter với model Gemini.

---

## 4. Cách chạy ứng dụng với profile khác nhau

Cách 1: Chạy bằng Gradle qua terminal
```bash
./gradlew bootRun --args='--spring.profiles.active=cloud'
```

Cách 2: Thiết lập biến môi trường trên Windows PowerShell
```powershell
$env:SPRING_PROFILES_ACTIVE="cloud"
$env:ROUTER_API_KEY="key_o_day"
./gradlew bootRun
```

Cách 3: Thiết lập trên hệ điều hành Linux hoặc macOS
```bash
SPRING_PROFILES_ACTIVE=cloud ROUTER_API_KEY=key_o_day ./gradlew bootRun
```

Cách 4: Chạy trực tiếp file JAR sau khi build
```bash
java -Dspring.profiles.active=cloud -jar build/libs/Ex_01-0.0.1-SNAPSHOT.jar
```

---

## 5. Lấy thông tin profile trong code Java

Lớp SystemConfigController sử dụng đối tượng Environment để lấy thông tin về profile đang chạy và trả về qua endpoint.

```java
@GetMapping("/config")
public Map<String, Object> getConfig() {
    Map<String, Object> config = new HashMap<>();
    config.put("applicationName", applicationName);
    config.put("activeProfiles", environment.getActiveProfiles().length > 0 ? environment.getActiveProfiles() : new String[]{"default"});
    config.put("llmModel", llmModel);
    config.put("baseUrl", baseUrl);
    return config;
}
```

---

## Kết Quả Xác Minh

### 1. Chạy Thử Với Profile `local`
Khi khởi chạy ứng dụng với profile `local` mặc định:
- **Lệnh chạy:** `./gradlew bootRun --args='--spring.profiles.active=local'`
- **Log Console Khởi Chạy:**
  ```text
  2026-08-17T13:59:30.873+07:00  INFO 5956 --- [AI Logistics Incident Reporter] [  restartedMain] org.example.ex_01.Ex01Application        : Starting Ex01Application using Java 21.0.10 with PID 5956 (C:\Users\longl\Desktop\AI Integrated in Action\Ex_01\build\classes\java\main started by longl in C:\Users\longl\Desktop\AI Integrated in Action\Ex_01)
  2026-08-17T13:59:30.882+07:00  INFO 5956 --- [AI Logistics Incident Reporter] [  restartedMain] org.example.ex_01.Ex01Application        : The following 1 profile is active: "local"
  ...
  2026-08-17T13:59:37.423+07:00  INFO 5956 --- [AI Logistics Incident Reporter] [  restartedMain] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
  2026-08-17T13:59:37.437+07:00  INFO 5956 --- [AI Logistics Incident Reporter] [  restartedMain] org.example.ex_01.Ex01Application        : Started Ex01Application in 8.626 seconds (process running for 11.158)
  ```
- **Kết quả gọi API:**
  ```json
  {
      "baseUrl":  "http://localhost:11434",
      "activeProfiles":  [
                             "local"
                         ],
      "llmModel":  "qwen2.5-coder:7b",
      "applicationName":  "AI Logistics Incident Reporter"
  }
  ```

---

### 2. Chạy Thử Với Profile `cloud`
Khi khởi chạy ứng dụng với profile `cloud`:
- **Lệnh chạy:** `$env:ROUTER_API_KEY="sk-or-v1-mock-key-value-12345"; ./gradlew bootRun --args='--spring.profiles.active=cloud'`
- **Log Console Khởi Chạy:**
  ```text
  2026-08-17T14:00:42.241+07:00  INFO 17772 --- [AI Logistics Incident Reporter] [  restartedMain] org.example.ex_01.Ex01Application        : Starting Ex01Application using Java 21.0.10 with PID 17772 (C:\Users\longl\Desktop\AI Integrated in Action\Ex_01\build\classes\java\main started by longl in C:\Users\longl\Desktop\AI Integrated in Action\Ex_01)
  2026-08-17T14:00:42.249+07:00  INFO 17772 --- [AI Logistics Incident Reporter] [  restartedMain] org.example.ex_01.Ex01Application        : The following 1 profile is active: "cloud"
  ...
  2026-08-17T14:00:46.334+07:00  INFO 17772 --- [AI Logistics Incident Reporter] [  restartedMain] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
  2026-08-17T14:00:46.341+07:00  INFO 17772 --- [AI Logistics Incident Reporter] [  restartedMain] org.example.ex_01.Ex01Application        : Started Ex01Application in 4.898 seconds (process running for 6.164)
  ```
- **Kết quả gọi API:**
  ```json
  {
      "baseUrl":  "https://openrouter.ai/api",
      "activeProfiles":  [
                             "cloud"
                         ],
      "llmModel":  "google/gemini-2.5-flash",
      "applicationName":  "AI Logistics Incident Reporter"
  }
  ```

Đáp án tối ưu: Phương án B.
Phương án B sử dụng đúng mục đích của Spring Profiles: tách cấu hình theo từng môi trường.

application.properties: cấu hình chung và xác định profile đang active.
application-local.properties: chỉ chứa cấu hình AI cho môi trường Development/Testing.
application-cloud.properties: chỉ chứa cấu hình AI cho Staging/Production.

Ví dụ:

# application.properties
spring.profiles.active=local

Khi chạy:

local
↓
application-local.properties
↓
Ollama + Qwen

Nếu đổi sang:

spring.profiles.active=cloud

thì:

cloud
↓
application-cloud.properties
↓
OpenRouter + Gemini

Điểm quan trọng: Java code không cần thay đổi. Spring Boot tự động nạp file application-{profile}.properties tương ứng với profile đang active.
2. Nhược điểm của phương án A

Phương án A không tận dụng Spring Profiles mà đưa cả Ollama và OpenRouter vào cùng một application.properties:

spring.profiles.active=local


spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=qwen2.5-coder:7b


spring.ai.openai.api-key=${OPENROUTER_API_KEY}
spring.ai.openai.base-url=https://openrouter.ai/api/v1
spring.ai.openai.chat.options.model=google/gemini-2.5-flash

Vấn đề chính là khi profile local được active, cả cấu hình Ollama và OpenAI/OpenRouter đều được nạp.

Nếu các starter tương ứng có mặt và auto-configuration của Spring AI được kích hoạt, ứng dụng có thể tạo nhiều ChatModel implementation/bean, chẳng hạn:

OllamaChatModel
OpenAiChatModel

Trong khi code sử dụng kiểu:

ChatModel chatModel

thì Spring có thể không biết phải inject implementation nào, dẫn đến lỗi kiểu:

NoUniqueBeanDefinitionException

hoặc yêu cầu phải sử dụng @Qualifier/cấu hình thêm.

Ngoài ra:

Cấu hình Production nằm chung với cấu hình Local.
Khó kiểm soát cấu hình nào thực sự được sử dụng.
Dễ vô tình yêu cầu biến môi trường OPENROUTER_API_KEY ngay cả khi chỉ muốn chạy Ollama local.
Khi thêm nhiều môi trường, file sẽ ngày càng khó quản lý.

=> A không đáp ứng tốt yêu cầu "chuyển đổi môi trường bằng configuration".

3. Nhược điểm của phương án C

Phương án C:

spring.ai.active-model-type=ollama
spring.ai.ollama.url=http://localhost:11434
spring.ai.openai.url=https://openrouter.ai/api/v1

có vấn đề nghiêm trọng hơn: các key được tự đặt ra không phải property chuẩn mà Spring AI tự động hiểu.

Ví dụ:

spring.ai.active-model-type=ollama

không phải cơ chế chuẩn của Spring Profiles để Spring AI tự động chọn Ollama.

Tương tự:

spring.ai.ollama.url=...
spring.ai.openai.url=...

không tương đương với các property chuẩn như:

spring.ai.ollama.base-url=...
spring.ai.openai.base-url=...

Do đó, việc khai báo:

spring.ai.active-model-type=ollama

không có nghĩa Spring AI sẽ tự động chỉ tạo/sử dụng Ollama ChatModel, trừ khi chính ứng dụng có Java code đọc property này và tự xử lý.

Điều này lại vi phạm yêu cầu:

Không sửa đổi bất kỳ dòng mã nguồn Java nào.

C còn thiếu các cấu hình quan trọng như:

spring.ai.ollama.chat.options.model=qwen2.5-coder:7b

và:

spring.ai.openai.api-key=${OPENROUTER_API_KEY}
spring.ai.openai.chat.options.model=google/gemini-2.5-flash

=> C không thể hoạt động đúng chỉ bằng cách khai báo các property trên.
Chọn phương án B vì nó thể hiện đúng bản chất của Spring Profiles: mỗi môi trường có một bộ cấu hình riêng và Spring Boot tự động nạp bộ cấu hình tương ứng dựa trên profile active.

Có thể chuyển:

spring.profiles.active=local

sang:

spring.profiles.active=cloud

mà không cần sửa Java code.
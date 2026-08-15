Luồng hoạt động
FeedbackAnalysisService
│
│ depends on
▼
ChatModel
│
┌────┴────┐
▼         ▼
OllamaChatModel  OpenAiChatModel
│         │
▼         ▼
Ollama    OpenRouter

Service không biết phía dưới đang sử dụng Ollama hay OpenRouter.

2. Vì sao inject ChatModel là Loosely Coupled?

Có hai cách thiết kế.

Cách 1 — Coupling chặt
@Service
public class FeedbackAnalysisService {


    private final OllamaChatModel ollamaChatModel;


    public FeedbackAnalysisService(OllamaChatModel ollamaChatModel) {
        this.ollamaChatModel = ollamaChatModel;
    }
}

Ở đây FeedbackAnalysisService phụ thuộc trực tiếp vào:

OllamaChatModel

Nếu muốn chuyển sang OpenAI/OpenRouter, Service phải thay đổi:

OllamaChatModel
↓
OpenAiChatModel

Điều này làm business service bị phụ thuộc vào implementation cụ thể.

Cách 2 — Programming to Interface
private final ChatModel chatModel;


public FeedbackAnalysisService(ChatModel chatModel) {
this.chatModel = chatModel;
}

FeedbackAnalysisService chỉ phụ thuộc vào abstraction:

              ChatModel
             /        \
            /          \
OllamaChatModel    OpenAiChatModel

Miễn là implementation tuân thủ interface ChatModel, Service có thể sử dụng nó.

Đây chính là tư duy:

Programming to Interface, not Implementation.

Ví dụ môi trường Local:

ChatModel
↓
OllamaChatModel
↓
Qwen

Môi trường Cloud:

ChatModel
↓
OpenAiChatModel
↓
OpenRouter
↓
Gemini

Code của:

FeedbackAnalysisService

không cần thay đổi.

Đây là một biểu hiện của Loose Coupling, đồng thời phù hợp với Dependency Inversion Principle (DIP) trong SOLID.

3. Vấn đề khi có cả Ollama và OpenAI starter

Nếu project có cả:

implementation 'org.springframework.ai:spring-ai-starter-model-ollama'
implementation 'org.springframework.ai:spring-ai-starter-model-openai'

thì về mặt khái niệm có thể xuất hiện:

ChatModel
├── OllamaChatModel
└── OpenAiChatModel

Khi Spring thấy:

public FeedbackAnalysisService(ChatModel chatModel)

nó phải xác định:

"Tôi phải inject OllamaChatModel hay OpenAiChatModel?"

Nếu cả hai đều là candidate cho injection thì có thể xảy ra:

NoUniqueBeanDefinitionException

hay Ambiguous Bean Definition.

Có hai cách xử lý phù hợp.

4. Cách 1 — Sử dụng @Profile

Đây là cách phù hợp nhất với bài toán Local/Cloud.

Ta có thể giới hạn bean theo Spring Profile.

Ví dụ:

@Configuration
public class AiModelConfig {


    @Bean
    @Profile("local")
    public ChatModel localChatModel(OllamaChatModel ollamaChatModel) {
        return ollamaChatModel;
    }


    @Bean
    @Profile("cloud")
    public ChatModel cloudChatModel(OpenAiChatModel openAiChatModel) {
        return openAiChatModel;
    }
}

Khi chạy:

--spring.profiles.active=local

Spring chỉ tạo:

local
↓
OllamaChatModel
↓
ChatModel bean

FeedbackAnalysisService nhận:

ChatModel

→ thực tế là Ollama.

Khi chạy:

--spring.profiles.active=cloud

Spring tạo:

cloud
↓
OpenAiChatModel
↓
ChatModel bean

→ thực tế là OpenAI-compatible model/OpenRouter.

Ưu điểm

Đây là lựa chọn tốt cho bài toán Hybrid AI:

                  ChatModel
                     ▲
                     │
              FeedbackAnalysisService
                     │
          ┌──────────┴──────────┐
          │                     │
       profile=local        profile=cloud
          │                     │
       Ollama               OpenRouter
          │                     │
        Qwen                 Gemini

Business Service không biết môi trường đang sử dụng model nào.

5. Cách 2 — Sử dụng @Primary

Một cách khác là đánh dấu một bean là bean ưu tiên:

@Bean
@Primary
public ChatModel chatModel(OllamaChatModel ollamaChatModel) {
return ollamaChatModel;
}

Nếu có nhiều bean cùng kiểu ChatModel, Spring sẽ ưu tiên bean có @Primary.

Ví dụ:

ChatModel
├── OllamaChatModel     ← @Primary
└── OpenAiChatModel

Khi đó:

public FeedbackAnalysisService(ChatModel chatModel)

sẽ nhận OllamaChatModel.

Nhưng có một vấn đề

Nếu muốn chuyển sang OpenRouter, phải thay đổi bean @Primary hoặc cách cấu hình.

Vì vậy với bài toán:

Local → Ollama
Cloud → OpenRouter

thì @Profile phù hợp hơn @Primary.
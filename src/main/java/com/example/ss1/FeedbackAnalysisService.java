package com.example.ss1;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;

@Service
public class FeedbackAnalysisService {

    private final ChatModel chatModel;

    public FeedbackAnalysisService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String analyzeFeedback(String feedbackText) {

        String prompt = """
                Hãy phân tích phản hồi khách hàng sau:

                "%s"

                Hãy xác định:
                1. Cảm xúc của khách hàng.
                2. Vấn đề chính.
                3. Mức độ nghiêm trọng.
                4. Đề xuất hướng xử lý.

                Trả về kết quả ngắn gọn, rõ ràng.
                """.formatted(feedbackText);

        ChatResponse response = chatModel.call(prompt);

        return response.getResult()
                .getOutput()
                .getText();
    }
}

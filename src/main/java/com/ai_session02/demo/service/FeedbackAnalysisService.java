package com.ai_session02.demo.service;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

/**
 * Service phan tich phan hoi khach hang cua R-Logistics.
 *
 * Diem mau chot: Service chi phu thuoc vao INTERFACE truu tuong ChatModel,
 * KHONG phu thuoc vao implementation cu the (OllamaChatModel / OpenAiChatModel).
 * Nho vay co the doi mo hinh AI (local <-> cloud) ma khong sua code Service.
 */
@Service
public class FeedbackAnalysisService {

    private final ChatModel chatModel;

    // Constructor injection: Spring tu tiem bean ChatModel dang @Primary theo profile.
    public FeedbackAnalysisService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * Nhan vao chuoi phan hoi cua khach hang, goi LLM phan tich va tra ve text ket qua.
     *
     * @param feedbackText noi dung phan hoi tho tu khach hang
     * @return noi dung text ket qua phan tich do model sinh ra
     */
    public String analyzeFeedback(String feedbackText) {
        String promptText = """
                Ban la tro ly phan tich phan hoi khach hang cua cong ty logistics.
                Hay phan tich doan phan hoi sau: xac dinh sac thai (tich cuc / tieu cuc / trung tinh),
                y dinh chinh cua khach hang, va de xuat huong xu ly ngan gon.

                Phan hoi khach hang:
                """ + feedbackText;

        // Tao Prompt tu chuoi va goi model
        Prompt prompt = new Prompt(promptText);
        ChatResponse response = chatModel.call(prompt);

        // Lay noi dung text tu ChatResponse
        return response.getResult().getOutput().getText();
    }
}

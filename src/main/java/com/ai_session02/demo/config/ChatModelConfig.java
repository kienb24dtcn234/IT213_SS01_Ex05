package com.ai_session02.demo.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

/**
 * Giai quyet xung dot bean (Ambiguous Bean Definition) khi du an nap ca 2 starter
 * Ollama va OpenAI -> Spring AI tao ra 2 bean ChatModel.
 *
 * Cach xu ly: chi dinh @Primary theo tung @Profile, de moi moi truong chi co
 * DUY NHAT mot bean ChatModel duoc uu tien tiem vao Service.
 */
@Configuration
public class ChatModelConfig {

    @Bean
    @Primary
    @Profile("local")
    ChatModel localChatModel(OllamaChatModel ollamaChatModel) {
        return ollamaChatModel;
    }

    @Bean
    @Primary
    @Profile("cloud")
    ChatModel cloudChatModel(OpenAiChatModel openAiChatModel) {
        return openAiChatModel;
    }
}

package com.getjob.simulationofinterviewai.config;

import com.getjob.simulationofinterviewai.aimemorystore.PersistentChatMemoryStore;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfigration {
    @Autowired
    private PersistentChatMemoryStore persistentChatMemoryStore;
    @Bean
    public ChatMemoryProvider persistentChatMemoryProvider() {
        return memoryId -> MessageWindowChatMemory
                .builder()
                .id(memoryId)
                .maxMessages(50)
                .chatMemoryStore(persistentChatMemoryStore)
                .build();
    }
}

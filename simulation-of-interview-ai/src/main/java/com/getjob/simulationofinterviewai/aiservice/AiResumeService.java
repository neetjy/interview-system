package com.getjob.simulationofinterviewai.aiservice;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

@AiService(wiringMode = EXPLICIT,
        chatModel = "qwenChatModel",
//        streamingChatModel = "qwenStreamingChatModel",
        chatMemoryProvider = "persistentChatMemoryProvider",
        tools = "resumeTools")
public interface AiResumeService {
    @SystemMessage(fromResource = "resume_critic.txt")
    String chat(@MemoryId int memoryId, @UserMessage String userMessage);
}

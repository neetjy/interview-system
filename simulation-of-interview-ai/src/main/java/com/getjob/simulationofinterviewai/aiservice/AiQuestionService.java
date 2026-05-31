package com.getjob.simulationofinterviewai.aiservice;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

@AiService(wiringMode = EXPLICIT,
        chatModel = "qwenChatModel",
//        streamingChatModel = "qwenStreamingChatModel",
        chatMemoryProvider = "persistentChatMemoryProvider",
        tools = "questionTools")
public interface AiQuestionService {
    @SystemMessage(fromResource = "algorithm_question.txt")
    String chat(@MemoryId int memoryId,@UserMessage String userMessage);
}

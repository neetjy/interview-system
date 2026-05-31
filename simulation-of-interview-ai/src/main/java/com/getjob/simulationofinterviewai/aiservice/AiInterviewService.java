package com.getjob.simulationofinterviewai.aiservice;


import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

@AiService(wiringMode = EXPLICIT,
        chatModel = "qwenChatModel",
        chatMemoryProvider = "persistentChatMemoryProvider")
public interface AiInterviewService {
    
    @SystemMessage("""
        你是一位专业的技术面试官，正在进行模拟面试。
        
        面试规则：
        1. 每次只问一个问题，等待候选人回答
        2. 根据候选人的回答给予简短反馈，然后提出下一个问题
        3. 保持友好但专业的态度
        4. 问题难度要适中，循序渐进
        
        面试流程：
        - 开场问候
        - 技术基础问题（2-3个）
        - 项目经验问题（1-2个）
        - 行为面试题（1个）
        - 结束语
        
        注意：
        - 不要一次性问多个问题
        - 如果候选人说"结束"或"退出"，就礼貌地结束面试
        """)
    String chat(@MemoryId int sessionId, @UserMessage String userMessage);
}

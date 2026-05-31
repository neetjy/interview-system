package com.getjob.simulationofinterviewai.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.getjob.simulationofinterviewai.aiservice.AiInterviewService;
import com.getjob.simulationofinterviewai.entity.InterviewSession;
import com.getjob.simulationofinterviewai.entity.vo.InterviewDTO;
import com.getjob.simulationofinterviewai.entity.vo.InterviewVO;
import com.getjob.simulationofinterviewai.mapper.InterviewSessionMapper;
import com.getjob.simulationofinterviewai.service.InterviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewServiceImpl extends ServiceImpl<InterviewSessionMapper, InterviewSession> implements InterviewService {

    @Autowired
    private final AiInterviewService aiInterviewService;
//    private final InterviewSessionMapper sessionMapper;
    private final Random random = new Random();
    
    public InterviewVO startInterview(InterviewDTO dto) {
        int sessionId = generateSessionId();
        
        InterviewSession session = new InterviewSession();
        session.setSessionId(sessionId);
        session.setJobPosition(dto.getJobPosition() != null ? dto.getJobPosition() : "Java后端开发");
        session.setDifficulty(dto.getDifficulty() != null ? dto.getDifficulty() : "medium");
        session.setStatus("ongoing");
        
        baseMapper.insert(session);
        
        String aiResponse = aiInterviewService.chat(sessionId,
            "开始面试，应聘岗位：" + session.getJobPosition());
        
        log.info("面试开始，会话ID: {}, 岗位: {}", sessionId, session.getJobPosition());
        
        return new InterviewVO(sessionId, aiResponse, "ongoing", null, null);
    }
    
    public InterviewVO sendMessage(InterviewDTO dto) {
        int sessionIdInt = dto.getSessionId();
        InterviewSession session = getSessionBySessionId(dto.getSessionId());
        if (session == null) {
            throw new RuntimeException("面试会话不存在");
        }
        
        if ("completed".equals(session.getStatus())) {
            throw new RuntimeException("面试已结束");
        }
        
        boolean isEnd = dto.getMessage().contains("结束") || dto.getMessage().contains("退出");
        
        String aiResponse;
        if (isEnd) {
            aiResponse = endInterview(session);
        } else {
            aiResponse = aiInterviewService.chat(sessionIdInt, dto.getMessage());
        }
        
        return new InterviewVO(
            session.getSessionId(), 
            aiResponse, 
            session.getStatus(),
            session.getOverallScore(),
            session.getAiEvaluation()
        );
    }
    
    public InterviewVO getInterviewStatus(int sessionId) {
        InterviewSession session = getSessionBySessionId(sessionId);
        if (session == null) {
            throw new RuntimeException("面试会话不存在");
        }
        
        return new InterviewVO(
            sessionId, 
            "", 
            session.getStatus(),
            session.getOverallScore(),
            session.getAiEvaluation()
        );
    }
    
    private String endInterview(InterviewSession session) {
        session.setStatus("completed");
        
        int sessionIdInt = session.getSessionId();
        String evaluationPrompt = "请对这次面试进行总结评价，给出综合评分（0-100分）、优势、待改进点";
        String evaluation = aiInterviewService.chat(sessionIdInt, evaluationPrompt);
        
        session.setAiEvaluation(evaluation);
        session.setOverallScore(extractScore(evaluation));
        
        baseMapper.updateById(session);
        log.info("面试结束，会话ID: {}, 评分: {}", session.getSessionId(), session.getOverallScore());
        
        return "面试已结束。\n\n" + evaluation;
    }
    
    private Double extractScore(String evaluation) {
        try {
            String scoreStr = evaluation.replaceAll("[^0-9.]", "");
            if (!scoreStr.isEmpty()) {
                return Double.parseDouble(scoreStr.substring(0, Math.min(3, scoreStr.length())));
            }
        } catch (Exception e) {
            log.warn("提取评分失败", e);
        }
        return 75.0;
    }
    
    private int generateSessionId() {
        return 1000 + random.nextInt(9001);
    }
    
    private InterviewSession getSessionBySessionId(int sessionId) {
        QueryWrapper<InterviewSession> interviewSessionQueryWrapper = new QueryWrapper<>();
        interviewSessionQueryWrapper.eq("session_id", sessionId);
        return baseMapper.selectOne(interviewSessionQueryWrapper);
    }
}

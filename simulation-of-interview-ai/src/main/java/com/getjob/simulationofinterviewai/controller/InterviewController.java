package com.getjob.simulationofinterviewai.controller;


import com.getjob.simulationofinterviewai.aiservice.AiInterviewService;
import com.getjob.simulationofinterviewai.common.Result;
import com.getjob.simulationofinterviewai.entity.vo.InterviewDTO;
import com.getjob.simulationofinterviewai.entity.vo.InterviewVO;
import com.getjob.simulationofinterviewai.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("/interview")
@RequiredArgsConstructor
@Tag(name = "AI模拟面试", description = "聊天式面试接口")
public class InterviewController {
    @Autowired
    private InterviewService interviewService;
    
    @Operation(summary = "开始面试")
    @PostMapping("/start")
    public Result<InterviewVO> startInterview(@RequestBody InterviewDTO dto) {
        try {
            InterviewVO result = interviewService.startInterview(dto);
            return Result.success("面试已开始", result);
        } catch (Exception e) {
            return Result.error("启动面试失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "发送消息")
    @PostMapping("/send")
    public Result<InterviewVO> sendMessage(@RequestBody InterviewDTO dto) {
        try {
            InterviewVO result = interviewService.sendMessage(dto);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("发送消息失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "获取面试状态")
    @GetMapping("/status/{sessionId}")
    public Result<InterviewVO> getStatus(@PathVariable int sessionId) {
        try {
            InterviewVO result = interviewService.getInterviewStatus(sessionId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取状态失败: " + e.getMessage());
        }
    }
}

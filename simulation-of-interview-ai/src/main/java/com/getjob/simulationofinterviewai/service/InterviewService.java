package com.getjob.simulationofinterviewai.service;

import com.getjob.simulationofinterviewai.entity.vo.InterviewDTO;
import com.getjob.simulationofinterviewai.entity.vo.InterviewVO;

public interface InterviewService {
    InterviewVO startInterview(InterviewDTO dto);

    InterviewVO sendMessage(InterviewDTO dto);

    InterviewVO getInterviewStatus(int sessionId);
}

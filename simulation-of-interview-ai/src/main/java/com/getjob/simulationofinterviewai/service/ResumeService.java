package com.getjob.simulationofinterviewai.service;

import com.getjob.simulationofinterviewai.entity.vo.ResumeAnalysisVO;
import org.springframework.web.multipart.MultipartFile;

public interface ResumeService {
    ResumeAnalysisVO uploadAndAnalyzeResume(MultipartFile file);
}

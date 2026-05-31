package com.getjob.simulationofinterviewai.entity.vo;

import lombok.Data;

@Data
public class ResumeAnalysisVO {
    private Long resumeId;
    private String candidateName;
    private String email;
    private String phone;
    private String education;
    private String experience;
    private String skills;
    private Double overallScore;
    private String aiAnalysis;
    private String suggestions;
}

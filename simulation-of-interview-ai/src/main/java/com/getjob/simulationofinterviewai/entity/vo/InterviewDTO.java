package com.getjob.simulationofinterviewai.entity.vo;


import lombok.Data;

@Data
public class InterviewDTO {
    private Integer sessionId;
    private String jobPosition;
    private String difficulty;
    private String message;
}

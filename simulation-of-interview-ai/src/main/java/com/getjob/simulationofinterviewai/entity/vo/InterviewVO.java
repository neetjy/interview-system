package com.getjob.simulationofinterviewai.entity.vo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewVO {
    private Integer sessionId;
    private String aiMessage;
    private String status;
    private Double score;
    private String evaluation;
}

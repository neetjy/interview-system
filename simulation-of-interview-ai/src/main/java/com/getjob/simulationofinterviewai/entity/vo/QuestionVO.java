package com.getjob.simulationofinterviewai.entity.vo;

import lombok.Data;

@Data
public class QuestionVO {
    private Long questionId;
    private String title;
    private String description;
    private String difficulty;
    private String category;
    private String testCases;
    private Integer timeLimit;
    private Integer memoryLimit;
}

package com.getjob.simulationofinterviewai.entity.vo;


import lombok.Data;

@Data
public class CodeEvaluationVO {
    private Long submissionId;
    private Boolean passed;
    private Double score;
    private String executionResult;
    private String aiFeedback;
    private String optimizationSuggestions;
    private Integer testCasePassed;
    private Integer testCaseTotal;
    private String referenceAnswer;
}

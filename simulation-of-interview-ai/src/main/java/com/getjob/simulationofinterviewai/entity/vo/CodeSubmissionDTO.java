package com.getjob.simulationofinterviewai.entity.vo;

import lombok.Data;

@Data
public class CodeSubmissionDTO {
    private Long questionId;
    private String code;
    private String language;
}

package com.getjob.simulationofinterviewai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("code_submission")
public class CodeSubmission {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long questionId;
    
    private String code;
    
    private String language;
    
    private String executionResult;
    
    private Boolean passed;
    
    private Double score;
    
    private String aiFeedback;
    
    private String optimizationSuggestions;
    
    private Integer testCasePassed;
    
    private Integer testCaseTotal;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}

package com.getjob.simulationofinterviewai.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("algorithm_question")
public class AlgorithmQuestion {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private String description;
    
    private String difficulty;
    
    private String category;
    
    private String testCases;
    
    private String referenceAnswer;
    
    private String referenceLanguage;
    
    private Integer timeLimit;
    
    private Integer memoryLimit;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    private Integer deleted;
}

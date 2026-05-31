package com.getjob.simulationofinterviewai.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("resume")
public class Resume {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
//    private String fileName;
//
//    private String filePath;
//
//    private String extractedText;
    
    private String candidateName;
    
    private String email;
    
    private String phone;
    
    private String education;
    
    private String experience;
    
    private String skills;
    
    private Double overallScore;
    
    private String aiAnalysis;
    
    private String suggestions;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    private Integer deleted;
}

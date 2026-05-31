package com.getjob.simulationofinterviewai.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("interview_session")
public class InterviewSession {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Integer sessionId;
    
    private String jobPosition;
    
    private String difficulty;
    
    private String status;
    
    private Double overallScore;
    
    private String aiEvaluation;
    
    private String strengths;
    
    private String weaknesses;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    private Integer deleted;
}

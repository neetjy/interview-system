package com.getjob.simulationofinterviewai.aitools;

import com.getjob.simulationofinterviewai.entity.Resume;
import com.getjob.simulationofinterviewai.entity.vo.ResumeUploadDTO;
import com.getjob.simulationofinterviewai.mapper.ResumeMapper;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ResumeTools {
    @Autowired
    private ResumeMapper resumeMapper;
    //将提取分析后的简历信息按照Resume这个实体类存入mysql数据库中
    @Tool(name = "saveResume",value = "将对话中的简历信息封装到resume实体类中，并存储到mysql的名为interview_ai的数据库对应的resume表中")
    public boolean saveResume(Resume resume) {
        // 保存简历逻辑
        resumeMapper.insert(resume);
        return true;
    }
}

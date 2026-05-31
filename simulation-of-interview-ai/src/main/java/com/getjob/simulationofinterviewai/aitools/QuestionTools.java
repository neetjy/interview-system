package com.getjob.simulationofinterviewai.aitools;

import com.getjob.simulationofinterviewai.common.Result;
import com.getjob.simulationofinterviewai.entity.AlgorithmQuestion;
import com.getjob.simulationofinterviewai.entity.Resume;
import com.getjob.simulationofinterviewai.mapper.AlgorithmQuestionMapper;
import com.getjob.simulationofinterviewai.mapper.ResumeMapper;
import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class QuestionTools {
    @Autowired
    private AlgorithmQuestionMapper questionMapper;

}

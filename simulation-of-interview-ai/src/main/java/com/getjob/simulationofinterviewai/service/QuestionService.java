package com.getjob.simulationofinterviewai.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.getjob.simulationofinterviewai.entity.AlgorithmQuestion;
import com.getjob.simulationofinterviewai.entity.vo.QuestionVO;

public interface QuestionService {

    QuestionVO generateQuestion();

    QuestionVO getRandomQuestion();

    QuestionVO getQuestionById(Long questionId);

    Page<AlgorithmQuestion> getAllquestion();
}

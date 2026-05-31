package com.getjob.simulationofinterviewai.service;

import com.getjob.simulationofinterviewai.entity.vo.CodeEvaluationVO;

public interface CodeEvaluationService {
    CodeEvaluationVO evaluateCode(Long questionId, String code, String language);
}

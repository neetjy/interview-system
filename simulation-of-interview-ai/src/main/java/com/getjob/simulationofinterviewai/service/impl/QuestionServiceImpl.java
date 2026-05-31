package com.getjob.simulationofinterviewai.service.impl;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.getjob.simulationofinterviewai.aiservice.AiQuestionService;
import com.getjob.simulationofinterviewai.entity.AlgorithmQuestion;
import com.getjob.simulationofinterviewai.entity.vo.QuestionVO;
import com.getjob.simulationofinterviewai.mapper.AlgorithmQuestionMapper;
import com.getjob.simulationofinterviewai.service.QuestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionServiceImpl extends ServiceImpl<AlgorithmQuestionMapper, AlgorithmQuestion> implements QuestionService{
    private final AlgorithmQuestionMapper questionMapper;
    private final AiQuestionService aiService;
//用来扩充题库
    public QuestionVO generateQuestion() {


        String result = aiService.chat(11,"现在开始生成一道题");

        try {
            result = extractJsonFromResponse(result);
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode jsonNode = mapper.readTree(result);

            AlgorithmQuestion question = new AlgorithmQuestion();
            question.setTitle(jsonNode.has("title") ? jsonNode.get("title").asText() : "未命名题目");
            question.setDescription(jsonNode.has("description") ? jsonNode.get("description").asText() : "");
            question.setDifficulty(jsonNode.has("difficulty") ? jsonNode.get("difficulty").asText() : "medium");
            question.setCategory(jsonNode.has("category") ? jsonNode.get("category").asText() : "其他");
            question.setTestCases(jsonNode.has("testCases") ? jsonNode.get("testCases").asText() : "[]");
            question.setReferenceAnswer(jsonNode.has("referenceAnswer") ? jsonNode.get("referenceAnswer").asText() : "");
            question.setReferenceLanguage(jsonNode.has("referenceLanguage") ? jsonNode.get("referenceLanguage").asText() : "java");
            question.setTimeLimit(jsonNode.has("timeLimit") ? jsonNode.get("timeLimit").asInt() : 1000);
            question.setMemoryLimit(jsonNode.has("memoryLimit") ? jsonNode.get("memoryLimit").asInt() : 256);

            questionMapper.insert(question);
            System.out.println(question);

            return convertToVO(question);
        } catch (Exception e) {
            log.error("解析题目失败", e);
            throw new RuntimeException("生成题目失败，请重试");
        }
    }

    //从数据库中随机获取一道题
    public QuestionVO getRandomQuestion() {
        List<AlgorithmQuestion> questions = questionMapper.selectList(null);
        if (questions.isEmpty()) {
            return generateQuestion();
        }
        Random random = new Random();
        AlgorithmQuestion question = questions.get(random.nextInt(questions.size()));
        return convertToVO(question);
    }

    public QuestionVO getQuestionById(Long questionId) {
        AlgorithmQuestion question = questionMapper.selectById(questionId);
        if (question == null) {
            throw new RuntimeException("题目不存在");
        }
        return convertToVO(question);
    }

    @Override
    public Page<AlgorithmQuestion> getAllquestion() {
        Page<AlgorithmQuestion> algorithmQuestionPage = baseMapper.selectPage(new Page<>(1, 10), null);
        return algorithmQuestionPage;
    }

    private QuestionVO convertToVO(AlgorithmQuestion question) {
        QuestionVO vo = new QuestionVO();
        vo.setQuestionId(question.getId());
        vo.setTitle(question.getTitle());
        vo.setDescription(question.getDescription());
        vo.setDifficulty(question.getDifficulty());
        vo.setCategory(question.getCategory());
        vo.setTestCases(question.getTestCases());
        vo.setTimeLimit(question.getTimeLimit());
        vo.setMemoryLimit(question.getMemoryLimit());
        return vo;
    }

    private String extractJsonFromResponse(String response) {
        int jsonStart = response.indexOf("{");
        int jsonEnd = response.lastIndexOf("}");
        if (jsonStart >= 0 && jsonEnd > jsonStart) {
            return response.substring(jsonStart, jsonEnd + 1);
        }
        return response;
    }
}

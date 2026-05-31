package com.getjob.simulationofinterviewai.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.getjob.simulationofinterviewai.aiservice.AiQuestionService;
import com.getjob.simulationofinterviewai.common.Result;
import com.getjob.simulationofinterviewai.entity.AlgorithmQuestion;
import com.getjob.simulationofinterviewai.entity.vo.CodeEvaluationVO;
import com.getjob.simulationofinterviewai.entity.vo.CodeSubmissionDTO;
import com.getjob.simulationofinterviewai.entity.vo.QuestionVO;
import com.getjob.simulationofinterviewai.service.CodeEvaluationService;
import com.getjob.simulationofinterviewai.service.QuestionService;
import com.getjob.simulationofinterviewai.service.impl.QuestionServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@RestController
@CrossOrigin
@Tag(name = "算法题", description = "题目接口")
@RequestMapping("/question")
public class QuestionController {

    @Autowired
    private AiQuestionService aiQuestionService;
    @Autowired
    private QuestionService questionService;
    @Autowired
    private CodeEvaluationService codeEvaluationService;
    //系统后台自用出50道题存入数据库
    @Operation(summary = "系统后台自用生成50道题存入数据库")
    @GetMapping("/pregenerate50question")
    public String pregenerate50Question() throws ExecutionException, InterruptedException {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        for (int i = 0; i < 50; i++) {
            Future<?> future = executor.submit(() -> {
                questionService.generateQuestion();
            });
            System.out.println("生成第" + i + "道算法题成功");
            future.get();
        }
        questionService.generateQuestion();
        return "生成50道算法题成功";
    }
    @Operation(summary = "拿取题库分页")
    @GetMapping("/getAllQuestion")
    public Result<Page<AlgorithmQuestion>> getAllQuestion() {
        try {
            Page<AlgorithmQuestion> question = questionService.getAllquestion();
            return Result.success(question);
        } catch (Exception e) {
            return Result.error("获取题库失败: " + e.getMessage());
        }
    }

    @Operation(summary = "从数据库中随机拿一道题，送进网页页面")
    @GetMapping("/getRandomQuestion")
    public Result<QuestionVO> getRandomQuestion() {
        return Result.success(questionService.getRandomQuestion());
    }


    @Operation(summary = "获取题目详情", description = "根据ID获取题目详情")
    @GetMapping("/{id}")
    public Result<QuestionVO> getQuestion(@PathVariable Long id) {
        try {
            QuestionVO question = questionService.getQuestionById(id);
            return Result.success(question);
        } catch (Exception e) {
            return Result.error("获取题目失败: " + e.getMessage());
        }
    }

    @Operation(summary = "提交代码评测", description = "提交代码并进行AI评测")
    @PostMapping("/submit")
    public Result<CodeEvaluationVO> submitCode(@RequestBody CodeSubmissionDTO submissionDTO) {
        try {
            CodeEvaluationVO result = codeEvaluationService.evaluateCode(
                    submissionDTO.getQuestionId(),
                    submissionDTO.getCode(),
                    submissionDTO.getLanguage()
            );
            return Result.success("代码评测完成", result);
        } catch (Exception e) {
            return Result.error("代码评测失败: " + e.getMessage());
        }
    }

}

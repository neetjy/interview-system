package com.getjob.simulationofinterviewai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.getjob.simulationofinterviewai.aiservice.AiCodeEvaluationService;
import com.getjob.simulationofinterviewai.entity.AlgorithmQuestion;
import com.getjob.simulationofinterviewai.entity.CodeSubmission;
import com.getjob.simulationofinterviewai.entity.vo.CodeEvaluationVO;
import com.getjob.simulationofinterviewai.mapper.AlgorithmQuestionMapper;
import com.getjob.simulationofinterviewai.mapper.CodeSubmissionMapper;
import com.getjob.simulationofinterviewai.service.CodeEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CodeEvaluationServiceImpl extends ServiceImpl<CodeSubmissionMapper, CodeSubmission> implements CodeEvaluationService {

    @Autowired
    private final CodeSubmissionMapper submissionMapper;
    @Autowired
    private final AlgorithmQuestionMapper questionMapper;
    @Autowired
    private final AiCodeEvaluationService aiService;

    public CodeEvaluationVO evaluateCode(Long questionId, String code, String language) {
        AlgorithmQuestion question = questionMapper.selectById(questionId);
        if (question == null) {
            throw new RuntimeException("题目不存在");
        }

        CodeSubmission submission = new CodeSubmission();
        submission.setQuestionId(questionId);
        submission.setCode(code);
        submission.setLanguage(language);

        boolean passed = false;
        String executionResult = "";
        int testCasePassed = 0;
        int testCaseTotal = 0;

        try {
            String testResult = executeCodeSimple(code, language, question.getTestCases());
            executionResult = testResult;

            testCaseTotal = extractTestCaseTotal(question.getTestCases());
            testCasePassed = extractTestCasePassed(testResult);
            passed = testCasePassed == testCaseTotal && testCaseTotal > 0;

        } catch (Exception e) {
            executionResult = "执行错误: " + e.getMessage();
            log.error("代码执行失败", e);
        }

        submission.setExecutionResult(executionResult);
        submission.setPassed(passed);
        submission.setTestCasePassed(testCasePassed);
        submission.setTestCaseTotal(testCaseTotal);

        String feedback = generateAIFeedback(code, question, passed, executionResult);
        submission.setAiFeedback(feedback);
        submission.setOptimizationSuggestions(generateOptimizationSuggestions(code, question));
        submission.setScore(calculateScore(passed, testCasePassed, testCaseTotal));

        submissionMapper.insert(submission);

        return convertToVO(submission, question.getReferenceAnswer());
    }

    private int extractTestCaseTotal(String testCases) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            List<Map<String, String>> testCaseList = mapper.readValue(
                    testCases,
                    new TypeReference<List<Map<String, String>>>() {}
            );
            return testCaseList.size();
        } catch (Exception e) {
            log.error("解析测试用例总数失败", e);
            return 0;
        }
    }

    private int extractTestCasePassed(String result) {
        try {
            String[] lines = result.split("\n");
            if (lines.length > 0) {
                String firstLine = lines[0];
                if (firstLine.contains("测试结果:")) {
                    String[] parts = firstLine.split(":")[1].trim().split("/");
                    return Integer.parseInt(parts[0].trim());
                }
            }
        } catch (Exception e) {
            log.error("解析通过的测试用例数失败", e);
        }
        return 0;
    }
    
    private String executeCodeSimple(String code, String language, String testCases) {
        if ("java".equalsIgnoreCase(language)) {
            return executeJavaCode(code,testCases);
        } else if ("python".equalsIgnoreCase(language) || "python3".equalsIgnoreCase(language)) {
            return executePythonCode(code,testCases);
        }
        return "不支持的语言: " + language;
    }

    private String executeJavaCode(String code, String testCases) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            List<Map<String, String>> testCaseList = mapper.readValue(
                    testCases,
                    new TypeReference<List<Map<String, String>>>() {}
            );

            String tempDir = System.getProperty("java.io.tmpdir");
            String className = "Solution";
            String filePath = tempDir + className + ".java";

            java.nio.file.Files.write(java.nio.file.Paths.get(filePath), code.getBytes());

            Process compileProcess = Runtime.getRuntime().exec(
                    new String[]{"javac", filePath},
                    null,
                    new java.io.File(tempDir)
            );
            compileProcess.waitFor();

            if (compileProcess.exitValue() != 0) {
                BufferedReader errorReader = new BufferedReader(
                        new InputStreamReader(compileProcess.getErrorStream())
                );
                StringBuilder error = new StringBuilder();
                String line;
                while ((line = errorReader.readLine()) != null) {
                    error.append(line).append("\n");
                }
                return "编译错误:\n" + error.toString();
            }

            int passedCount = 0;
            int totalCount = testCaseList.size();
            StringBuilder result = new StringBuilder();

            for (int i = 0; i < testCaseList.size(); i++) {
                Map<String, String> testCase = testCaseList.get(i);
                String input = testCase.get("input");
                String expectedOutput = testCase.get("expectedOutput").trim();

                Process runProcess = Runtime.getRuntime().exec(
                        new String[]{"java", "-cp", tempDir, className},
                        null,
                        new java.io.File(tempDir)
                );

                if (input != null && !input.isEmpty()) {
                    try (OutputStreamWriter writer = new OutputStreamWriter(runProcess.getOutputStream())) {
                        writer.write(input);
                        writer.flush();
                    }
                }

                runProcess.waitFor();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(runProcess.getInputStream())
                );
                StringBuilder actualOutput = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    actualOutput.append(line.trim()).append("\n");
                }

                String actualResult = actualOutput.toString().trim();

                boolean isPassed = expectedOutput.equals(actualResult);
                if (isPassed) {
                    passedCount++;
                    result.append(String.format("测试用例 %d: PASS\n", i + 1));
                } else {
                    result.append(String.format("测试用例 %d: FAIL\n", i + 1));
                    result.append(String.format("  期望输出: %s\n", expectedOutput));
                    result.append(String.format("  实际输出: %s\n", actualResult));
                }

                if (runProcess.exitValue() != 0) {
                    BufferedReader errorReader = new BufferedReader(
                            new InputStreamReader(runProcess.getErrorStream())
                    );
                    StringBuilder error = new StringBuilder();
                    while ((line = errorReader.readLine()) != null) {
                        error.append(line).append("\n");
                    }
                    result.append(String.format("测试用例 %d: ERROR\n", i + 1));
                    result.append(String.format("  错误信息: %s\n", error.toString()));
                }
            }

            result.insert(0, String.format("测试结果: %d/%d 通过\n\n", passedCount, totalCount));

            if (passedCount == totalCount) {
                result.append("\n所有测试用例通过!");
            }

            return result.toString();

        } catch (Exception e) {
            return "执行异常: " + e.getMessage();
        }
    }

    private String executePythonCode(String code, String testCases) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            List<Map<String, String>> testCaseList = mapper.readValue(
                    testCases,
                    new TypeReference<List<Map<String, String>>>() {}
            );

            int passedCount = 0;
            int totalCount = testCaseList.size();
            StringBuilder result = new StringBuilder();

            for (int i = 0; i < testCaseList.size(); i++) {
                Map<String, String> testCase = testCaseList.get(i);
                String input = testCase.get("input");
                String expectedOutput = testCase.get("expectedOutput").trim();

                ProcessBuilder pb = new ProcessBuilder("python3", "-c", code);
                pb.redirectErrorStream(true);
                Process process = pb.start();

                if (input != null && !input.isEmpty()) {
                    try (OutputStreamWriter writer = new OutputStreamWriter(process.getOutputStream())) {
                        writer.write(input);
                        writer.flush();
                    }
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream())
                );
                StringBuilder actualOutput = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    actualOutput.append(line.trim()).append("\n");
                }

                process.waitFor();

                String actualResult = actualOutput.toString().trim();
                boolean isPassed = expectedOutput.equals(actualResult);

                if (isPassed) {
                    passedCount++;
                    result.append(String.format("测试用例 %d: PASS\n", i + 1));
                } else {
                    result.append(String.format("测试用例 %d: FAIL\n", i + 1));
                    result.append(String.format("  期望输出: %s\n", expectedOutput));
                    result.append(String.format("  实际输出: %s\n", actualResult));
                }

                if (process.exitValue() != 0) {
                    result.append(String.format("测试用例 %d: ERROR\n", i + 1));
                    result.append(String.format("  错误信息: %s\n", actualOutput.toString()));
                }
            }

            result.insert(0, String.format("测试结果: %d/%d 通过\n\n", passedCount, totalCount));

            if (passedCount == totalCount) {
                result.append("\n所有测试用例通过!");
            }

            return result.toString();

        } catch (Exception e) {
            return "执行异常: " + e.getMessage();
        }
    }
    
    private String generateAIFeedback(String code, AlgorithmQuestion question, boolean passed, String executionResult) {
        String systemPrompt = """
            你是一位专业的代码评审专家。请对以下代码进行评价。
            
            请从以下几个维度评价：
            1. 代码正确性
            2. 代码可读性
            3. 代码效率
            4. 代码风格
            
            给出简洁的评价（100字以内）。
            """;
        
        String userMessage = String.format("""
            题目：%s
            用户需要被评价的代码：%s
            
            执行结果：%s
            是否通过：%s
            参考答案：%s
            """, question.getDescription(), code, executionResult, passed ? "是" : "否",question.getReferenceAnswer());
        
        return aiService.chat(11,systemPrompt+userMessage);
    }
    
    private String generateOptimizationSuggestions(String userCode, AlgorithmQuestion question) {
        String systemPrompt = """
            你是一位专业的算法优化专家。请对比用户代码和参考答案，给出具体的优化建议。
            
            请指出：
            1. 可以优化的地方
            2. 更好的实现方式
            3. 注意事项
            
            建议要具体、实用（200字以内）。
            """;
        
        String userMessage = String.format("""
            题目：%s
            用户需要评审的代码：%s
            
            参考答案：
            %s
            """,question.getDescription(), userCode, question.getReferenceAnswer());
        
        return aiService.chat(12, systemPrompt+userMessage);
    }
    
    private Double calculateScore(boolean passed, int testCasePassed, int testCaseTotal) {
        if (!passed) {
            return 40.0;
        }
        if (testCaseTotal == 0) {
            return 80.0;
        }
        double baseScore = 60.0;
        double testScore = 40.0 * testCasePassed / testCaseTotal;
        return baseScore + testScore;
    }
    
    private CodeEvaluationVO convertToVO(CodeSubmission submission, String referenceAnswer) {
        CodeEvaluationVO vo = new CodeEvaluationVO();
        vo.setSubmissionId(submission.getId());
        vo.setPassed(submission.getPassed());
        vo.setScore(submission.getScore());
        vo.setExecutionResult(submission.getExecutionResult());
        vo.setAiFeedback(submission.getAiFeedback());
        vo.setOptimizationSuggestions(submission.getOptimizationSuggestions());
        vo.setTestCasePassed(submission.getTestCasePassed());
        vo.setTestCaseTotal(submission.getTestCaseTotal());
        vo.setReferenceAnswer(referenceAnswer);
        return vo;
    }
}
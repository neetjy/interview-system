package com.getjob.simulationofinterviewai.controller;

import com.getjob.simulationofinterviewai.common.Result;
import com.getjob.simulationofinterviewai.entity.Resume;
import com.getjob.simulationofinterviewai.entity.vo.ResumeAnalysisVO;
import com.getjob.simulationofinterviewai.service.ResumeService;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.config.EnableWebFlux;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/resume")
@CrossOrigin
public class ResumeController {

    @Autowired
    private ResumeService resumeService;
    @Operation(summary = "上传并分析简历", description = "上传PDF简历，AI自动分析并评分")
    @PostMapping("/uploadAndAnalyzeResume")
    public Result<ResumeAnalysisVO> uploadAndAnalyzeResume(@RequestParam("resumes") MultipartFile file) {
        try {
//            ResumeAnalysisVO result = resumeService.uploadAndAnalyzeResume(file);
            ResumeAnalysisVO resumeAnalysisVO = resumeService.uploadAndAnalyzeResume(file);
            log.info("简历分析结果: {}", resumeAnalysisVO);
            return Result.success("简历分析成功", resumeAnalysisVO);
        } catch (Exception e) {
            return Result.error("简历分析失败: " + e.getMessage());
        }
    }
    /*@Operation(summary = "获取简历分析结果", description = "根据ID获取简历的详细分析结果")
    @GetMapping("/{id}")
    public Result<ResumeAnalysisVO> getAnalysis(@PathVariable Long id) {
        try {
            ResumeAnalysisVO result = resumeService.getResumeAnalysis(id);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取分析结果失败: " + e.getMessage());
        }
    }*/
}

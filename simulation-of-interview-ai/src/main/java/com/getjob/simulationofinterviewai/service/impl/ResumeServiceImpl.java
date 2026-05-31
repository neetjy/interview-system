package com.getjob.simulationofinterviewai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.getjob.simulationofinterviewai.aiservice.AiResumeService;
import com.getjob.simulationofinterviewai.entity.Resume;
import com.getjob.simulationofinterviewai.entity.vo.ResumeAnalysisVO;
import com.getjob.simulationofinterviewai.mapper.ResumeMapper;
import com.getjob.simulationofinterviewai.service.ResumeService;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Service
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper, Resume> implements ResumeService {
    @Value("${file.upload.path:./uploads/resumes/}")
    private String uploadPath;
    @Autowired
    private AiResumeService aiResumeService;
    @Autowired
    private ResumeMapper resumeMapper;
    @Override
    @Transactional
    public ResumeAnalysisVO uploadAndAnalyzeResume(MultipartFile file) {
        try {
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
                throw new IllegalArgumentException("只支持PDF格式的文件");
            }

            String fileName = UUID.randomUUID().toString() + "_" + originalFilename;
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            Path filePath = uploadDir.resolve(fileName);
            Files.copy(file.getInputStream(), filePath);

            ApachePdfBoxDocumentParser parser = new ApachePdfBoxDocumentParser();
            Document document = parser.parse(file.getInputStream());
            String extractedText = document.text();

//            Resume resume = new Resume();
//            resume.setFileName(originalFilename);
//            resume.setFilePath(filePath.toString());
//            resume.setExtractedText(extractedText);

            String analysisResult = aiResumeService.chat(1, extractedText);
//            log.info("简历分析结果: {}", analysisResult);

            String analysisResultJson = extractJsonFromResponse(analysisResult);
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode jsonNode = mapper.readTree(analysisResultJson);

            QueryWrapper<Resume> resumeQueryWrapper = new QueryWrapper<>();
            resumeQueryWrapper.eq("candidate_name", jsonNode.get("candidateName").asText()).last("LIMIT 1");
            Resume resume = resumeMapper.selectOne(resumeQueryWrapper);
            ResumeAnalysisVO resumeAnalysisVO = new ResumeAnalysisVO();
            BeanUtils.copyProperties(resume, resumeAnalysisVO);
            return resumeAnalysisVO;

        } catch (IOException e) {
            log.error("简历上传失败", e);
            throw new RuntimeException("简历上传失败: " + e.getMessage());
        }
    }
    //把ai回应的消息转换成json
    private String extractJsonFromResponse(String response) {
        int jsonStart = response.indexOf("{");
        int jsonEnd = response.lastIndexOf("}");
        if (jsonStart >= 0 && jsonEnd > jsonStart) {
            return response.substring(jsonStart, jsonEnd + 1);
        }
        return response;
    }
}

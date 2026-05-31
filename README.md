# AI模拟面试系统

## 项目简介
基于Spring Boot + LangChain4j + Vue3的智能面试平台，提供简历分析、代码笔试、AI面试一体化解决方案。

## 核心功能
1. **智能简历分析** - PDF解析 + AI评分（≥70分通过）
2. **代码能力测试** - AI出题 + 在线编程 + 自动评测
3. **AI模拟面试** - 聊天式面试 + 多轮对话 + 智能评价
4. **综合评估报告** - 代码(30%) + 面试(70%) = 综合评分

## 技术栈
- **后端**: Spring Boot 3.2.6 + LangChain4j 1.0.0-beta3 + MyBatis-Plus 3.5.11
- **数据库**: MySQL 8.0 + MongoDB
- **AI集成**: 阿里云百炼(qwen-max)
- **前端**: Vue 3 + Ant Design Vue + Pinia + Monaco Editor


## 快速启动
1. 执行SQL建表（见下方）
2. 配置application.properties（MySQL密码、API密钥）
3. 后端: `mvn spring-boot:run`
4. 前端: `npm install && npm run dev`

## 数据库表
在sql目录

## 预览
<img src="./image/系统首页.png" width="1000">
<br>
<img src="./image/简历上传分析.png" width="1000">
<br>
<img src="./image/代码提交.png" width="1000">
<br>
<img src="./image/代码评审结果.png" width="1000">
<br>
<img src="./image/模拟对话面试.png" width="1000">
<br>
<img src="./image/综合测评结果.png" width="1000">




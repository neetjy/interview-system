-- ============================================
-- AI模拟面试系统 - 完整数据库初始化脚本
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS interview_ai 
DEFAULT CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE interview_ai;

-- ============================================
-- 1. 简历表
-- ============================================
CREATE TABLE IF NOT EXISTS RESUME (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    candidate_name VARCHAR(100) COMMENT '候选人姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    education TEXT COMMENT '教育背景',
    experience TEXT COMMENT '工作经验',
    skills TEXT COMMENT '技能清单',
    overall_score DOUBLE COMMENT '综合评分（0-100）',
    ai_analysis TEXT COMMENT 'AI分析报告',
    suggestions TEXT COMMENT '改进建议',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除/1-已删除',
    INDEX idx_candidate_name (candidate_name),
    INDEX idx_create_time (create_time)
) ENGINE=INNODB DEFAULT CHARSET=utf8mb4 COMMENT='简历表';

-- ============================================
-- 2. 算法题目表
-- ============================================
CREATE TABLE IF NOT EXISTS algorithm_question (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(255) NOT NULL COMMENT '题目标题',
    description TEXT NOT NULL COMMENT '题目描述',
    difficulty VARCHAR(20) DEFAULT 'medium' COMMENT '难度级别：easy/medium/hard',
    category VARCHAR(50) DEFAULT '数组' COMMENT '分类：数组/链表/树/动态规划等',
    test_cases TEXT COMMENT '测试用例（JSON格式）',
    reference_answer TEXT COMMENT '参考答案代码',
    reference_language VARCHAR(20) DEFAULT 'java' COMMENT '参考代码语言',
    time_limit INT DEFAULT 1000 COMMENT '时间限制（毫秒）',
    memory_limit INT DEFAULT 256 COMMENT '内存限制（MB）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识',
    INDEX idx_difficulty (difficulty),
    INDEX idx_category (category)
) ENGINE=INNODB DEFAULT CHARSET=utf8mb4 COMMENT='算法题目表';

-- ============================================
-- 3. 代码提交记录表
-- ============================================
CREATE TABLE IF NOT EXISTS code_submission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    CODE TEXT NOT NULL COMMENT '提交的代码',
    LANGUAGE VARCHAR(20) NOT NULL COMMENT '编程语言：java/python',
    execution_result TEXT COMMENT '执行结果',
    passed BOOLEAN DEFAULT FALSE COMMENT '是否通过所有测试用例',
    score DOUBLE COMMENT '得分（0-100）',
    ai_feedback TEXT COMMENT 'AI代码评价',
    optimization_suggestions TEXT COMMENT '优化建议',
    test_case_passed INT DEFAULT 0 COMMENT '通过的测试用例数',
    test_case_total INT DEFAULT 0 COMMENT '总测试用例数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_question_id (question_id),
    INDEX idx_create_time (create_time),
    FOREIGN KEY (question_id) REFERENCES algorithm_question(id)
) ENGINE=INNODB DEFAULT CHARSET=utf8mb4 COMMENT='代码提交记录表';

-- ============================================
-- 4. AI面试会话表
-- ============================================
CREATE TABLE IF NOT EXISTS interview_session (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    session_id VARCHAR(64) NOT NULL COMMENT '会话标识（1000-10000的数字）',
    job_position VARCHAR(50) NOT NULL COMMENT '应聘岗位',
    difficulty VARCHAR(20) DEFAULT 'medium' COMMENT '难度级别：easy/medium/hard',
    STATUS VARCHAR(20) DEFAULT 'ongoing' COMMENT '状态：ongoing-进行中/completed-已结束',
    overall_score DOUBLE COMMENT '综合评分（0-100）',
    ai_evaluation TEXT COMMENT 'AI综合评价',
    strengths TEXT COMMENT '优势分析',
    weaknesses TEXT COMMENT '待改进点',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识',
    INDEX idx_session_id (session_id),
    INDEX idx_status (STATUS),
    INDEX idx_create_time (create_time)
) ENGINE=INNODB DEFAULT CHARSET=utf8mb4 COMMENT='AI模拟面试会话表';

-- ============================================
-- 验证
-- ============================================
SHOW TABLES;

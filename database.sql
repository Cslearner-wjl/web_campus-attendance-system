-- 校园考勤签到管理系统数据库脚本
-- MySQL8.0
-- 初始化账号密码均为：123456

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS attendance_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE attendance_system;

DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS makeup_application;
DROP TABLE IF EXISTS attendance_record;
DROP TABLE IF EXISTS attendance_task;
DROP TABLE IF EXISTS class_member;
DROP TABLE IF EXISTS class_info;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_role;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_code VARCHAR(32) NOT NULL COMMENT '角色代码：STUDENT/TEACHER/ADMIN',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(255) NULL COMMENT '角色说明',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT uk_sys_role_code UNIQUE (role_code),
    CONSTRAINT chk_sys_role_code CHECK (role_code IN ('STUDENT', 'TEACHER', 'ADMIN'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统角色表';

CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '登录用户名',
    password VARCHAR(100) NOT NULL COMMENT '登录密码，当前初始化为明文123456',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    student_no VARCHAR(32) NULL COMMENT '学号，仅学生使用',
    phone VARCHAR(20) NULL COMMENT '手机号',
    email VARCHAR(100) NULL COMMENT '邮箱',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '账号状态：1启用，0禁用',
    last_login_time DATETIME NULL COMMENT '最后登录时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT uk_sys_user_username UNIQUE (username),
    CONSTRAINT uk_sys_user_student_no UNIQUE (student_no),
    CONSTRAINT fk_sys_user_role FOREIGN KEY (role_id) REFERENCES sys_role (id),
    CONSTRAINT chk_sys_user_status CHECK (status IN (0, 1)),
    INDEX idx_sys_user_role_id (role_id),
    INDEX idx_sys_user_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户表';

CREATE TABLE class_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '班级ID',
    class_name VARCHAR(100) NOT NULL COMMENT '班级名称',
    class_code VARCHAR(50) NOT NULL COMMENT '班级编号',
    teacher_id BIGINT NOT NULL COMMENT '负责考勤管理员ID',
    description VARCHAR(255) NULL COMMENT '班级说明',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '班级状态：1启用，0停用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT uk_class_info_code UNIQUE (class_code),
    CONSTRAINT fk_class_info_teacher FOREIGN KEY (teacher_id) REFERENCES sys_user (id),
    CONSTRAINT chk_class_info_status CHECK (status IN (0, 1)),
    INDEX idx_class_info_teacher_id (teacher_id),
    INDEX idx_class_info_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='班级信息表';

CREATE TABLE class_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '班级成员ID',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    student_id BIGINT NOT NULL COMMENT '学生用户ID',
    join_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '成员状态：1在班，0移出',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT uk_class_member_class_student UNIQUE (class_id, student_id),
    CONSTRAINT fk_class_member_class FOREIGN KEY (class_id) REFERENCES class_info (id) ON DELETE CASCADE,
    CONSTRAINT fk_class_member_student FOREIGN KEY (student_id) REFERENCES sys_user (id),
    CONSTRAINT chk_class_member_status CHECK (status IN (0, 1)),
    INDEX idx_class_member_class_id (class_id),
    INDEX idx_class_member_student_id (student_id),
    INDEX idx_class_member_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='班级成员表';

CREATE TABLE attendance_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '考勤任务ID',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    title VARCHAR(100) NOT NULL COMMENT '任务标题',
    description VARCHAR(500) NULL COMMENT '任务说明',
    start_time DATETIME NOT NULL COMMENT '签到开始时间',
    end_time DATETIME NOT NULL COMMENT '签到结束时间',
    status VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT '持久化状态：NORMAL正常，CANCELLED已取消',
    created_by BIGINT NOT NULL COMMENT '创建人ID',
    cancel_reason VARCHAR(255) NULL COMMENT '取消原因',
    cancel_time DATETIME NULL COMMENT '取消时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_attendance_task_class FOREIGN KEY (class_id) REFERENCES class_info (id),
    CONSTRAINT fk_attendance_task_creator FOREIGN KEY (created_by) REFERENCES sys_user (id),
    CONSTRAINT chk_attendance_task_status CHECK (status IN ('NORMAL', 'CANCELLED')),
    CONSTRAINT chk_attendance_task_time CHECK (start_time < end_time),
    INDEX idx_attendance_task_class_id (class_id),
    INDEX idx_attendance_task_start_time (start_time),
    INDEX idx_attendance_task_end_time (end_time),
    INDEX idx_attendance_task_status (status),
    INDEX idx_attendance_task_creator (created_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='考勤任务表；NOT_STARTED/IN_PROGRESS/ENDED由后端动态计算，不持久化';

CREATE TABLE attendance_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '考勤记录ID',
    task_id BIGINT NOT NULL COMMENT '考勤任务ID',
    student_id BIGINT NOT NULL COMMENT '学生用户ID',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '记录状态：PENDING/SIGNED/TIMEOUT_UNSIGNED',
    sign_type VARCHAR(20) NOT NULL DEFAULT 'NULL' COMMENT '签到类型：NORMAL/MAKEUP/NULL',
    sign_time DATETIME NULL COMMENT '签到时间',
    sign_ip VARCHAR(45) NULL COMMENT '签到IP，兼容IPv6',
    sign_location VARCHAR(255) NULL COMMENT '签到位置',
    sign_device VARCHAR(100) NULL COMMENT '签到设备',
    remark VARCHAR(255) NULL COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT uk_attendance_record_task_student UNIQUE (task_id, student_id),
    CONSTRAINT fk_attendance_record_task FOREIGN KEY (task_id) REFERENCES attendance_task (id) ON DELETE CASCADE,
    CONSTRAINT fk_attendance_record_student FOREIGN KEY (student_id) REFERENCES sys_user (id),
    CONSTRAINT chk_attendance_record_status CHECK (status IN ('PENDING', 'SIGNED', 'TIMEOUT_UNSIGNED')),
    CONSTRAINT chk_attendance_record_sign_type CHECK (sign_type IN ('NORMAL', 'MAKEUP', 'NULL')),
    CONSTRAINT chk_attendance_record_status_sign_type CHECK (
        (status IN ('PENDING', 'TIMEOUT_UNSIGNED') AND sign_type = 'NULL')
        OR (status = 'SIGNED' AND sign_type IN ('NORMAL', 'MAKEUP'))
    ),
    CONSTRAINT chk_attendance_record_signed_time CHECK (status <> 'SIGNED' OR sign_time IS NOT NULL),
    INDEX idx_attendance_record_task_id (task_id),
    INDEX idx_attendance_record_student_id (student_id),
    INDEX idx_attendance_record_status (status),
    INDEX idx_attendance_record_sign_type (sign_type),
    INDEX idx_attendance_record_task_status (task_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='考勤记录表';

CREATE TABLE makeup_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '补签申请ID',
    record_id BIGINT NOT NULL COMMENT '考勤记录ID',
    task_id BIGINT NOT NULL COMMENT '考勤任务ID',
    student_id BIGINT NOT NULL COMMENT '申请学生ID',
    application_reason VARCHAR(500) NOT NULL COMMENT '补签原因',
    proof_url VARCHAR(255) NULL COMMENT '证明材料地址',
    audit_status VARCHAR(32) NOT NULL DEFAULT 'TEACHER_PENDING' COMMENT '审核状态',
    teacher_auditor_id BIGINT NULL COMMENT '考勤管理员审核人ID',
    teacher_audit_time DATETIME NULL COMMENT '考勤管理员审核时间',
    teacher_audit_remark VARCHAR(255) NULL COMMENT '考勤管理员审核意见',
    admin_auditor_id BIGINT NULL COMMENT '系统管理员复核人ID',
    admin_audit_time DATETIME NULL COMMENT '系统管理员复核时间',
    admin_audit_remark VARCHAR(255) NULL COMMENT '系统管理员复核意见',
    reject_reason VARCHAR(255) NULL COMMENT '驳回原因',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT uk_makeup_application_record_student UNIQUE (record_id, student_id),
    CONSTRAINT fk_makeup_application_record FOREIGN KEY (record_id) REFERENCES attendance_record (id) ON DELETE CASCADE,
    CONSTRAINT fk_makeup_application_task FOREIGN KEY (task_id) REFERENCES attendance_task (id) ON DELETE CASCADE,
    CONSTRAINT fk_makeup_application_student FOREIGN KEY (student_id) REFERENCES sys_user (id),
    CONSTRAINT fk_makeup_application_teacher FOREIGN KEY (teacher_auditor_id) REFERENCES sys_user (id) ON DELETE SET NULL,
    CONSTRAINT fk_makeup_application_admin FOREIGN KEY (admin_auditor_id) REFERENCES sys_user (id) ON DELETE SET NULL,
    CONSTRAINT chk_makeup_application_audit_status CHECK (
        audit_status IN (
            'TEACHER_PENDING',
            'TEACHER_APPROVED',
            'TEACHER_REJECTED',
            'ADMIN_PENDING',
            'ADMIN_APPROVED',
            'ADMIN_REJECTED'
        )
    ),
    INDEX idx_makeup_application_audit_status (audit_status),
    INDEX idx_makeup_application_student_id (student_id),
    INDEX idx_makeup_application_task_id (task_id),
    INDEX idx_makeup_application_teacher_auditor (teacher_auditor_id),
    INDEX idx_makeup_application_admin_auditor (admin_auditor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='补签申请表';

CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '操作日志ID',
    operator_id BIGINT NULL COMMENT '操作用户ID',
    username VARCHAR(50) NULL COMMENT '操作用户名',
    role_code VARCHAR(32) NULL COMMENT '操作用户角色',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型',
    module VARCHAR(50) NOT NULL COMMENT '业务模块',
    request_method VARCHAR(10) NULL COMMENT '请求方法',
    request_uri VARCHAR(255) NULL COMMENT '请求URI',
    request_ip VARCHAR(45) NULL COMMENT '请求IP',
    content VARCHAR(1000) NULL COMMENT '操作内容',
    success TINYINT NOT NULL DEFAULT 1 COMMENT '是否成功：1成功，0失败',
    error_msg VARCHAR(1000) NULL COMMENT '失败信息',
    operation_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    CONSTRAINT fk_operation_log_operator FOREIGN KEY (operator_id) REFERENCES sys_user (id) ON DELETE SET NULL,
    CONSTRAINT chk_operation_log_success CHECK (success IN (0, 1)),
    INDEX idx_operation_log_operator_id (operator_id),
    INDEX idx_operation_log_operation_time (operation_time),
    INDEX idx_operation_log_module (module),
    INDEX idx_operation_log_operation_type (operation_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='操作日志表';

INSERT INTO sys_role (id, role_code, role_name, description) VALUES
    (1, 'STUDENT', '学生', '查看自己的考勤任务和记录，进行签到和提交补签申请'),
    (2, 'TEACHER', '考勤管理员', '管理本人负责班级、考勤任务、考勤记录和补签初审'),
    (3, 'ADMIN', '系统管理员', '管理全局用户、班级、考勤任务、补签复核和统计数据');

INSERT INTO sys_user
    (id, username, password, real_name, role_id, student_no, phone, email, status)
VALUES
    -- 管理员和考勤管理员
    (1, 'admin',     '123456', '系统管理员', 3, NULL, '13800000001', 'admin@example.com', 1),
    (2, 'teacher01', '123456', '耿枫', 2, NULL, '13800000002', 'teacher01@example.com', 1),
    (6, 'teacher02', '123456', '刘春', 2, NULL, '13800000006', 'teacher02@example.com', 1),
    -- 软件zy2301 班级学生（28人，学号范围 1023003542 ~ 1023005536）
    ( 7, '1023003542', '123456', '骆震翰', 1, '1023003542', NULL, NULL, 1),
    ( 8, '1023004411', '123456', '徐彬',   1, '1023004411', NULL, NULL, 1),
    ( 9, '1023004418', '123456', '颜鹏诚', 1, '1023004418', NULL, NULL, 1),
    (10, '1023004435', '123456', '崔添宸', 1, '1023004435', NULL, NULL, 1),
    (11, '1023004436', '123456', '张少鵾', 1, '1023004436', NULL, NULL, 1),
    (12, '1023004439', '123456', '尹辰阳', 1, '1023004439', NULL, NULL, 1),
    (13, '1023004452', '123456', '高振昌', 1, '1023004452', NULL, NULL, 1),
    (14, '1023004453', '123456', '汪世城', 1, '1023004453', NULL, NULL, 1),
    (15, '1023004476', '123456', '蒙鹏',   1, '1023004476', NULL, NULL, 1),
    (16, '1023004479', '123456', '喻一轮', 1, '1023004479', NULL, NULL, 1),
    (17, '1023004490', '123456', '方永明', 1, '1023004490', NULL, NULL, 1),
    (18, '1023004494', '123456', '刘禾',   1, '1023004494', NULL, NULL, 1),
    (19, '1023004515', '123456', '吴宇轩', 1, '1023004515', NULL, NULL, 1),
    (20, '1023004517', '123456', '平家珅', 1, '1023004517', NULL, NULL, 1),
    (21, '1023004518', '123456', '黄信茗', 1, '1023004518', NULL, NULL, 1),
    (22, '1023004522', '123456', '周浩源', 1, '1023004522', NULL, NULL, 1),
    (23, '1023004527', '123456', '陶释然', 1, '1023004527', NULL, NULL, 1),
    (24, '1023004534', '123456', '田拯丞', 1, '1023004534', NULL, NULL, 1),
    (25, '1023004537', '123456', '石明昊', 1, '1023004537', NULL, NULL, 1),
    (26, '1023004545', '123456', '刘宇',   1, '1023004545', NULL, NULL, 1),
    (27, '1023004557', '123456', '邓佳扬', 1, '1023004557', NULL, NULL, 1),
    (28, '1023004603', '123456', '张纪',   1, '1023004603', NULL, NULL, 1),
    (29, '1023004612', '123456', '吴家乐', 1, '1023004612', NULL, NULL, 1),
    (30, '1023004620', '123456', '王健伟', 1, '1023004620', NULL, NULL, 1),
    (31, '1023004633', '123456', '王家祥', 1, '1023004633', NULL, NULL, 1),
    (32, '1023004663', '123456', '丁志辉', 1, '1023004663', NULL, NULL, 1),
    (33, '1023004664', '123456', '顾博天', 1, '1023004664', NULL, NULL, 1),
    (34, '1023005536', '123456', '程正阳', 1, '1023005536', NULL, NULL, 1),
    -- 软件zy2302 班级学生（25人，学号范围 1023004017 ~ 1023005319）
    (35, '1023004017', '123456', '李阳泽', 1, '1023004017', NULL, NULL, 1),
    (36, '1023004352', '123456', '黄坤伦', 1, '1023004352', NULL, NULL, 1),
    (37, '1023004357', '123456', '黄凯旋', 1, '1023004357', NULL, NULL, 1),
    (38, '1023004380', '123456', '张硕',   1, '1023004380', NULL, NULL, 1),
    (39, '1023004388', '123456', '叶鼎',   1, '1023004388', NULL, NULL, 1),
    (40, '1023004389', '123456', '李毅',   1, '1023004389', NULL, NULL, 1),
    (41, '1023004392', '123456', '王晨',   1, '1023004392', NULL, NULL, 1),
    (42, '1023004399', '123456', '万宇轩', 1, '1023004399', NULL, NULL, 1),
    (43, '1023004562', '123456', '郭瀚祺', 1, '1023004562', NULL, NULL, 1),
    (44, '1023004564', '123456', '周宇飞', 1, '1023004564', NULL, NULL, 1),
    (45, '1023004571', '123456', '张鹏翔', 1, '1023004571', NULL, NULL, 1),
    (46, '1023004573', '123456', '张明涛', 1, '1023004573', NULL, NULL, 1),
    (47, '1023004684', '123456', '徐子阳', 1, '1023004684', NULL, NULL, 1),
    (48, '1023004689', '123456', '夏徐松', 1, '1023004689', NULL, NULL, 1),
    (49, '1023004691', '123456', '贡蕲霖', 1, '1023004691', NULL, NULL, 1),
    (50, '1023004715', '123456', '邓翔允', 1, '1023004715', NULL, NULL, 1),
    (51, '1023004717', '123456', '宋欣远', 1, '1023004717', NULL, NULL, 1),
    (52, '1023004724', '123456', '高鑫',   1, '1023004724', NULL, NULL, 1),
    (53, '1023004739', '123456', '贾秋杰', 1, '1023004739', NULL, NULL, 1),
    (54, '1023004744', '123456', '秦川',   1, '1023004744', NULL, NULL, 1),
    (55, '1023004751', '123456', '龚丞瑞', 1, '1023004751', NULL, NULL, 1),
    (56, '1023004770', '123456', '谢海杰', 1, '1023004770', NULL, NULL, 1),
    (57, '1023004811', '123456', '李正庭', 1, '1023004811', NULL, NULL, 1),
    (58, '1023004956', '123456', '余睿翔', 1, '1023004956', NULL, NULL, 1),
    (59, '1023005319', '123456', '童飞',   1, '1023005319', NULL, NULL, 1);

INSERT INTO class_info
    (id, class_name, class_code, teacher_id, description, status)
VALUES
    (1, '软件zy2301', 'ZY2301', 2, '正式演示班级：web实验签到，28名学生', 1),
    (2, '软件zy2302', 'ZY2302', 6, '参考数据班级：Web应用开发课程签到与权限隔离验证，25名学生', 1);

INSERT INTO class_member
    (id, class_id, student_id, status)
VALUES
    -- 软件zy2301 成员（28人）
    ( 4, 1,  7, 1), ( 5, 1,  8, 1), ( 6, 1,  9, 1),
    ( 7, 1, 10, 1), ( 8, 1, 11, 1), ( 9, 1, 12, 1),
    (10, 1, 13, 1), (11, 1, 14, 1), (12, 1, 15, 1),
    (13, 1, 16, 1), (14, 1, 17, 1), (15, 1, 18, 1),
    (16, 1, 19, 1), (17, 1, 20, 1), (18, 1, 21, 1),
    (19, 1, 22, 1), (20, 1, 23, 1), (21, 1, 24, 1),
    (22, 1, 25, 1), (23, 1, 26, 1), (24, 1, 27, 1),
    (25, 1, 28, 1), (26, 1, 29, 1), (27, 1, 30, 1),
    (28, 1, 31, 1), (29, 1, 32, 1), (30, 1, 33, 1),
    (31, 1, 34, 1),
    -- 软件zy2302 成员（25人）
    (32, 2, 35, 1), (33, 2, 36, 1), (34, 2, 37, 1),
    (35, 2, 38, 1), (36, 2, 39, 1), (37, 2, 40, 1),
    (38, 2, 41, 1), (39, 2, 42, 1), (40, 2, 43, 1),
    (41, 2, 44, 1), (42, 2, 45, 1), (43, 2, 46, 1),
    (44, 2, 47, 1), (45, 2, 48, 1), (46, 2, 49, 1),
    (47, 2, 50, 1), (48, 2, 51, 1), (49, 2, 52, 1),
    (50, 2, 53, 1), (51, 2, 54, 1), (52, 2, 55, 1),
    (53, 2, 56, 1), (54, 2, 57, 1), (55, 2, 58, 1),
    (56, 2, 59, 1);

-- 预置演示考勤任务：attendance_task.status 只持久化 NORMAL/CANCELLED。
-- NOT_STARTED/IN_PROGRESS/ENDED 由后端根据 start_time/end_time 动态计算。
INSERT INTO attendance_task
    (id, class_id, title, description, start_time, end_time, status, created_by, cancel_reason, cancel_time)
VALUES
    (1, 1, 'web实验签到-演示签到成功',
        '正式演示任务：导入后处于签到时间窗口内，1023004612 可直接演示普通签到和重复签到拦截。',
        DATE_SUB(NOW(), INTERVAL 10 MINUTE), DATE_ADD(NOW(), INTERVAL 30 DAY), 'NORMAL', 2, NULL, NULL),
    (2, 1, 'web实验签到-演示补签流程',
        '正式演示任务：历史已结束，1023004612 保留为超时未签到且未申请补签，用于现场演示补签两级审核。',
        DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL 45 MINUTE), 'NORMAL', 2, NULL, NULL),
    (3, 1, 'web实验签到-演示已取消任务',
        '正式演示任务：用于验证已取消任务不能签到、不能补签、且不参与正式统计。',
        DATE_SUB(NOW(), INTERVAL 5 MINUTE), DATE_ADD(NOW(), INTERVAL 30 DAY), 'CANCELLED', 2,
        '实验课临时调整，取消本次签到。', NOW()),
    (4, 2, 'Web应用开发课程签到-第01周',
        '参考任务：软件zy2302 历史课程签到数据，用于展示统计和权限隔离。',
        DATE_SUB(NOW(), INTERVAL 21 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 21 DAY), INTERVAL 45 MINUTE), 'NORMAL', 6, NULL, NULL),
    (5, 2, 'Web应用开发课程签到-课堂抽查',
        '参考任务：软件zy2302 课堂抽查签到，包含正常签到、补签和缺勤样例。',
        DATE_SUB(NOW(), INTERVAL 14 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL 30 MINUTE), 'NORMAL', 6, NULL, NULL),
    (6, 2, 'Web应用开发课程签到-已取消参考',
        '参考任务：已取消任务样例，用于验证取消任务不参与正式统计。',
        DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL 30 MINUTE), 'CANCELLED', 6,
        '课程安排调整，取消本次签到。', DATE_SUB(NOW(), INTERVAL 7 DAY));

-- 软件zy2301：当前可签到演示任务，全员初始为 PENDING + NULL。
INSERT INTO attendance_record
    (task_id, student_id, status, sign_type, remark)
SELECT
    1,
    cm.student_id,
    'PENDING',
    'NULL',
    '当前演示任务，导入后可由学生端直接签到。'
FROM class_member cm
WHERE cm.class_id = 1
  AND cm.status = 1;

-- 软件zy2301：历史补签演示任务，先按完整快照生成正常签到记录。
INSERT INTO attendance_record
    (task_id, student_id, status, sign_type, sign_time, sign_ip, sign_location, sign_device, remark)
SELECT
    2,
    cm.student_id,
    'SIGNED',
    'NORMAL',
    DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL 15 MINUTE),
    '127.0.0.1',
    '学海楼103',
    'Chrome 浏览器',
    '历史补签演示任务基础记录。'
FROM class_member cm
WHERE cm.class_id = 1
  AND cm.status = 1;

-- 1023004612 保留为未提交补签的超时未签到记录；其余几条用于展示不同补签审核状态。
UPDATE attendance_record
SET status = 'TIMEOUT_UNSIGNED',
    sign_type = 'NULL',
    sign_time = NULL,
    sign_ip = NULL,
    sign_location = NULL,
    sign_device = NULL,
    remark = '超时未签到，可用于补签演示。'
WHERE task_id = 2
  AND student_id IN (28, 29, 30, 32, 33);

UPDATE attendance_record
SET status = 'SIGNED',
    sign_type = 'MAKEUP',
    sign_time = DATE_SUB(NOW(), INTERVAL 1 DAY),
    sign_ip = NULL,
    sign_location = '补签通过后系统记录',
    sign_device = NULL,
    remark = '管理员复核通过的补签记录。'
WHERE task_id = 2
  AND student_id = 31;

-- 软件zy2301：已取消任务仍保留任务创建时的记录快照，但不参与签到和统计。
INSERT INTO attendance_record
    (task_id, student_id, status, sign_type, remark)
SELECT
    3,
    cm.student_id,
    'PENDING',
    'NULL',
    '已取消任务记录快照，仅用于验证取消规则。'
FROM class_member cm
WHERE cm.class_id = 1
  AND cm.status = 1;

-- 软件zy2302：参考任务 1，生成历史签到记录并制造少量缺勤/补签样例。
INSERT INTO attendance_record
    (task_id, student_id, status, sign_type, sign_time, sign_ip, sign_location, sign_device, remark)
SELECT
    4,
    cm.student_id,
    'SIGNED',
    'NORMAL',
    DATE_ADD(DATE_SUB(NOW(), INTERVAL 21 DAY), INTERVAL 18 MINUTE),
    '127.0.0.1',
    '博学主楼',
    'Edge 浏览器',
    'Web应用开发课程历史签到记录。'
FROM class_member cm
WHERE cm.class_id = 2
  AND cm.status = 1;

UPDATE attendance_record
SET status = 'SIGNED',
    sign_type = 'MAKEUP',
    sign_time = DATE_SUB(NOW(), INTERVAL 20 DAY),
    sign_ip = NULL,
    sign_location = '补签通过后系统记录',
    sign_device = NULL,
    remark = '参考数据：补签复核通过。'
WHERE task_id = 4
  AND student_id = 35;

UPDATE attendance_record
SET status = 'TIMEOUT_UNSIGNED',
    sign_type = 'NULL',
    sign_time = NULL,
    sign_ip = NULL,
    sign_location = NULL,
    sign_device = NULL,
    remark = '参考数据：超时未签到。'
WHERE task_id = 4
  AND student_id IN (36, 37);

-- 软件zy2302：参考任务 2，生成课堂抽查记录。
INSERT INTO attendance_record
    (task_id, student_id, status, sign_type, sign_time, sign_ip, sign_location, sign_device, remark)
SELECT
    5,
    cm.student_id,
    'SIGNED',
    'NORMAL',
    DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL 10 MINUTE),
    '127.0.0.1',
    '博学东楼',
    '移动端浏览器',
    'Web应用开发课程课堂抽查记录。'
FROM class_member cm
WHERE cm.class_id = 2
  AND cm.status = 1;

UPDATE attendance_record
SET status = 'TIMEOUT_UNSIGNED',
    sign_type = 'NULL',
    sign_time = NULL,
    sign_ip = NULL,
    sign_location = NULL,
    sign_device = NULL,
    remark = '参考数据：课堂抽查缺勤。'
WHERE task_id = 5
  AND student_id IN (40, 41, 42);

-- 软件zy2302：已取消参考任务记录快照。
INSERT INTO attendance_record
    (task_id, student_id, status, sign_type, remark)
SELECT
    6,
    cm.student_id,
    'PENDING',
    'NULL',
    '已取消参考任务记录快照。'
FROM class_member cm
WHERE cm.class_id = 2
  AND cm.status = 1;

-- 软件zy2301：补签审核样例；1023004612 不预置申请，便于现场从学生端提交。
INSERT INTO makeup_application
    (record_id, task_id, student_id, application_reason, proof_url, audit_status,
     teacher_auditor_id, teacher_audit_time, teacher_audit_remark,
     admin_auditor_id, admin_audit_time, admin_audit_remark, reject_reason, create_time)
SELECT
    ar.id,
    ar.task_id,
    ar.student_id,
    '网络异常，实验课已在机房完成，请老师核验。',
    NULL,
    'TEACHER_PENDING',
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM attendance_record ar
WHERE ar.task_id = 2
  AND ar.student_id = 28;

INSERT INTO makeup_application
    (record_id, task_id, student_id, application_reason, proof_url, audit_status,
     teacher_auditor_id, teacher_audit_time, teacher_audit_remark,
     admin_auditor_id, admin_audit_time, admin_audit_remark, reject_reason, create_time)
SELECT
    ar.id,
    ar.task_id,
    ar.student_id,
    '实验电脑网络断开，课后补交签到说明。',
    NULL,
    'ADMIN_PENDING',
    2,
    DATE_SUB(NOW(), INTERVAL 20 HOUR),
    '已核验实验课出勤，提交管理员复核。',
    NULL,
    NULL,
    NULL,
    NULL,
    DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM attendance_record ar
WHERE ar.task_id = 2
  AND ar.student_id = 30;

INSERT INTO makeup_application
    (record_id, task_id, student_id, application_reason, proof_url, audit_status,
     teacher_auditor_id, teacher_audit_time, teacher_audit_remark,
     admin_auditor_id, admin_audit_time, admin_audit_remark, reject_reason, create_time)
SELECT
    ar.id,
    ar.task_id,
    ar.student_id,
    '签到时系统提示超时，但学生实际在课堂完成实验。',
    NULL,
    'ADMIN_APPROVED',
    2,
    DATE_SUB(NOW(), INTERVAL 22 HOUR),
    '课堂点名记录一致，初审通过。',
    1,
    DATE_SUB(NOW(), INTERVAL 18 HOUR),
    '复核通过，记录按补签计入。',
    NULL,
    DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM attendance_record ar
WHERE ar.task_id = 2
  AND ar.student_id = 31;

INSERT INTO makeup_application
    (record_id, task_id, student_id, application_reason, proof_url, audit_status,
     teacher_auditor_id, teacher_audit_time, teacher_audit_remark,
     admin_auditor_id, admin_audit_time, admin_audit_remark, reject_reason, create_time)
SELECT
    ar.id,
    ar.task_id,
    ar.student_id,
    '忘记点击签到，申请补签。',
    NULL,
    'TEACHER_REJECTED',
    2,
    DATE_SUB(NOW(), INTERVAL 20 HOUR),
    '课堂签到名单未见该学生记录，初审驳回。',
    NULL,
    NULL,
    NULL,
    '课堂签到名单未见该学生记录。',
    DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM attendance_record ar
WHERE ar.task_id = 2
  AND ar.student_id = 32;

INSERT INTO makeup_application
    (record_id, task_id, student_id, application_reason, proof_url, audit_status,
     teacher_auditor_id, teacher_audit_time, teacher_audit_remark,
     admin_auditor_id, admin_audit_time, admin_audit_remark, reject_reason, create_time)
SELECT
    ar.id,
    ar.task_id,
    ar.student_id,
    '已在实验课现场，但签到设备故障。',
    NULL,
    'ADMIN_REJECTED',
    2,
    DATE_SUB(NOW(), INTERVAL 21 HOUR),
    '教师初审通过，提交管理员复核。',
    1,
    DATE_SUB(NOW(), INTERVAL 17 HOUR),
    '证明材料不足，复核驳回。',
    '证明材料不足。',
    DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM attendance_record ar
WHERE ar.task_id = 2
  AND ar.student_id = 33;

-- 软件zy2302：参考补签样例。
INSERT INTO makeup_application
    (record_id, task_id, student_id, application_reason, proof_url, audit_status,
     teacher_auditor_id, teacher_audit_time, teacher_audit_remark,
     admin_auditor_id, admin_audit_time, admin_audit_remark, reject_reason, create_time)
SELECT
    ar.id,
    ar.task_id,
    ar.student_id,
    '参考数据：已核实学生课堂出勤。',
    NULL,
    'ADMIN_APPROVED',
    6,
    DATE_SUB(NOW(), INTERVAL 20 DAY),
    '初审通过。',
    1,
    DATE_SUB(NOW(), INTERVAL 20 DAY),
    '复核通过。',
    NULL,
    DATE_SUB(NOW(), INTERVAL 21 DAY)
FROM attendance_record ar
WHERE ar.task_id = 4
  AND ar.student_id = 35;

INSERT INTO makeup_application
    (record_id, task_id, student_id, application_reason, proof_url, audit_status,
     teacher_auditor_id, teacher_audit_time, teacher_audit_remark,
     admin_auditor_id, admin_audit_time, admin_audit_remark, reject_reason, create_time)
SELECT
    ar.id,
    ar.task_id,
    ar.student_id,
    '参考数据：忘记签到，申请补签。',
    NULL,
    'TEACHER_REJECTED',
    6,
    DATE_SUB(NOW(), INTERVAL 20 DAY),
    '参考数据：初审驳回。',
    NULL,
    NULL,
    NULL,
    '参考数据：未提供有效课堂出勤证明。',
    DATE_SUB(NOW(), INTERVAL 21 DAY)
FROM attendance_record ar
WHERE ar.task_id = 4
  AND ar.student_id = 37;

INSERT INTO operation_log
    (operator_id, username, role_code, operation_type, module, request_method, request_uri, request_ip, content, success)
VALUES
    (1, 'admin', 'ADMIN', 'INIT_DATABASE', 'DATABASE', 'SQL', '/database.sql', '127.0.0.1', '初始化数据库表结构和种子数据', 1);

-- 重设自增起始值
ALTER TABLE sys_user AUTO_INCREMENT = 60;
ALTER TABLE class_member AUTO_INCREMENT = 57;
ALTER TABLE attendance_task AUTO_INCREMENT = 7;
ALTER TABLE attendance_record AUTO_INCREMENT = 200;
ALTER TABLE makeup_application AUTO_INCREMENT = 20;
ALTER TABLE operation_log AUTO_INCREMENT = 2;

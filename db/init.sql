-- 高校选课系统实验数据库初始化脚本（MySQL 8.x）
-- 数据库名与账号仅为实验示例，请按本机环境修改；不要在仓库中提交真实密码。
-- 执行：mysql -u root -p < db/init.sql

CREATE DATABASE IF NOT EXISTS course_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE course_system;

CREATE TABLE IF NOT EXISTS students (
    student_id   VARCHAR(32)  NOT NULL,
    student_name VARCHAR(64)  NOT NULL,
    password     VARCHAR(128) NOT NULL,
    PRIMARY KEY (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS courses (
    course_id    VARCHAR(32)  NOT NULL,
    course_name  VARCHAR(128) NOT NULL,
    teacher_name VARCHAR(64)  NOT NULL,
    credits      INT NOT NULL,
    capacity     INT NOT NULL,
    remaining    INT NOT NULL,
    PRIMARY KEY (course_id),
    CONSTRAINT chk_course_remaining CHECK (remaining >= 0 AND remaining <= capacity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 使用 REPLACE 使脚本可重复执行；仅覆盖本实验的四门课程与两个账号。
REPLACE INTO students (student_id, student_name, password) VALUES
    ('20260001', '张三', 'demo123'),
    ('20260002', '李四', 'demo456');

REPLACE INTO courses (course_id, course_name, teacher_name, credits, capacity, remaining) VALUES
    ('CS001', 'Web应用开发', '王老师', 3, 40, 15),
    ('CS002', '计算机网络', '李老师', 4, 50, 8),
    ('CS003', '数据库原理', '张老师', 3, 40, 0),
    ('CS004', '操作系统', '刘老师', 4, 60, 20);

-- 验证数据
-- SELECT * FROM students;
-- SELECT * FROM courses ORDER BY course_id ASC;

-- 课程初始化数据
INSERT INTO course (course_code, course_name, description, credit, hours, course_type, department, teacher, max_students, current_students, semester, grade_requirement, major_requirement, status, remark) VALUES
('001', '语文', '语文课程，培养学生的阅读理解和写作能力', 3.0, 48, 'REQUIRED', '文学院', '张老师', 100, 0, '2024-2025-2', NULL, NULL, 'OPEN', NULL),
('002', '数学', '高等数学课程，培养逻辑思维和计算能力', 4.0, 64, 'REQUIRED', '理学院', '李老师', 120, 0, '2024-2025-2', NULL, NULL, 'OPEN', NULL),
('003', '英语', '大学英语课程，提升英语听说读写能力', 3.0, 48, 'REQUIRED', '外国语学院', '王老师', 80, 0, '2024-2025-2', NULL, NULL, 'OPEN', NULL),
('004', '计算机基础', '计算机基础知识与操作技能', 2.0, 32, 'PUBLIC', '计算机学院', '赵老师', 150, 0, '2024-2025-2', NULL, NULL, 'OPEN', NULL),
('005', '数据结构', '数据结构与算法基础', 3.5, 56, 'ELECTIVE', '计算机学院', '陈老师', 60, 0, '2024-2025-2', '2022,2023', '计算机科学与技术,软件工程', 'OPEN', '建议计算机相关专业选修');

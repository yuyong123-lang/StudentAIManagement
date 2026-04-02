-- 枚举类型初始化数据
INSERT INTO `enum_type` (`type_code`, `type_name`, `description`, `is_system`, `status`, `sort_order`) VALUES
('STUDENT_STATUS', '学生状态', '学生在校状态枚举', 1, 'ACTIVE', 1),
('GENDER', '性别', '性别枚举', 1, 'ACTIVE', 2),
('COURSE_TYPE', '课程类型', '课程类型枚举', 1, 'ACTIVE', 3),
('COURSE_STATUS', '课程状态', '课程状态枚举', 1, 'ACTIVE', 4),
('SELECT_TYPE', '选课类型', '学生选课类型枚举', 1, 'ACTIVE', 5),
('STUDENT_COURSE_STATUS', '选课状态', '学生选课状态枚举', 1, 'ACTIVE', 6);

-- 学生状态枚举值
INSERT INTO `enum_value` (`type_id`, `value_code`, `value_name`, `value_desc`, `color`, `is_default`, `is_system`, `status`, `sort_order`) VALUES
(1, 'STUDYING', '在读', '正在学校学习的学生', '#4ade80', 1, 1, 'ACTIVE', 1),
(1, 'SUSPENSION', '休学', '暂时休学的学生', '#fbbf24', 0, 1, 'ACTIVE', 2),
(1, 'GRADUATED', '毕业', '已毕业的学生', '#60a5fa', 0, 1, 'ACTIVE', 3),
(1, 'DROPOUT', '退学', '已退学的学生', '#f87171', 0, 1, 'ACTIVE', 4);

-- 性别枚举值
INSERT INTO `enum_value` (`type_id`, `value_code`, `value_name`, `value_desc`, `color`, `is_default`, `is_system`, `status`, `sort_order`) VALUES
(2, 'MALE', '男', '男性', '#60a5fa', 0, 1, 'ACTIVE', 1),
(2, 'FEMALE', '女', '女性', '#ec4899', 0, 1, 'ACTIVE', 2);

-- 课程类型枚举值
INSERT INTO `enum_value` (`type_id`, `value_code`, `value_name`, `value_desc`, `color`, `is_default`, `is_system`, `status`, `sort_order`) VALUES
(3, 'REQUIRED', '必修', '必修课程', '#f87171', 1, 1, 'ACTIVE', 1),
(3, 'ELECTIVE', '选修', '选修课程', '#4ade80', 0, 1, 'ACTIVE', 2),
(3, 'PUBLIC', '公共', '公共课程', '#60a5fa', 0, 1, 'ACTIVE', 3);

-- 课程状态枚举值
INSERT INTO `enum_value` (`type_id`, `value_code`, `value_name`, `value_desc`, `color`, `is_default`, `is_system`, `status`, `sort_order`) VALUES
(4, 'OPEN', '开课', '课程已开放选课', '#4ade80', 1, 1, 'ACTIVE', 1),
(4, 'CLOSED', '关闭', '课程已关闭选课', '#fbbf24', 0, 1, 'ACTIVE', 2),
(4, 'FINISHED', '结束', '课程已结束', '#60a5fa', 0, 1, 'ACTIVE', 3);

-- 选课类型枚举值
INSERT INTO `enum_value` (`type_id`, `value_code`, `value_name`, `value_desc`, `color`, `is_default`, `is_system`, `status`, `sort_order`) VALUES
(5, 'NORMAL', '正常', '正常选课', '#4ade80', 1, 1, 'ACTIVE', 1),
(5, 'RETAKE', '重修', '重修选课', '#fbbf24', 0, 1, 'ACTIVE', 2),
(5, 'AUDIT', '旁听', '旁听选课', '#60a5fa', 0, 1, 'ACTIVE', 3);

-- 选课状态枚举值
INSERT INTO `enum_value` (`type_id`, `value_code`, `value_name`, `value_desc`, `color`, `is_default`, `is_system`, `status`, `sort_order`) VALUES
(6, 'SELECTED', '已选', '已选课', '#4ade80', 1, 1, 'ACTIVE', 1),
(6, 'DROPPED', '退选', '已退选', '#f87171', 0, 1, 'ACTIVE', 2),
(6, 'COMPLETED', '完成', '课程完成', '#60a5fa', 0, 1, 'ACTIVE', 3);

package org.dylan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 课程信息实体类
 * 对应数据库表: course
 */
@Data
@Entity
@Table(name = "course", indexes = {
    @Index(name = "idx_course_code", columnList = "course_code", unique = true),
    @Index(name = "idx_course_name", columnList = "course_name"),
    @Index(name = "idx_department", columnList = "department"),
    @Index(name = "idx_status", columnList = "status")
})
public class Course {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 课程代码 (唯一)
     */
    @Column(name = "course_code", nullable = false, unique = true, length = 20)
    private String courseCode;

    /**
     * 课程名称
     */
    @Column(name = "course_name", nullable = false, length = 100)
    private String courseName;

    /**
     * 课程描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 学分
     */
    @Column(nullable = false, precision = 3, scale = 1)
    private BigDecimal credit;

    /**
     * 学时
     */
    @Column
    private Integer hours;

    /**
     * 课程类型: REQUIRED-必修, ELECTIVE-选修, PUBLIC-公共课
     */
    @Column(name = "course_type", nullable = false, length = 20)
    private String courseType = "ELECTIVE";

    /**
     * 开课院系
     */
    @Column(length = 100)
    private String department;

    /**
     * 授课教师
     */
    @Column(length = 50)
    private String teacher;

    /**
     * 最大选课人数
     */
    @Column(name = "max_students")
    private Integer maxStudents = 100;

    /**
     * 当前选课人数
     */
    @Column(name = "current_students")
    private Integer currentStudents = 0;

    /**
     * 学期: 格式如 2024-2025-1 (表示2024-2025学年第一学期)
     */
    @Column(length = 20)
    private String semester;

    /**
     * 年级要求 (多个年级用逗号分隔，为空表示不限制)
     */
    @Column(name = "grade_requirement", length = 100)
    private String gradeRequirement;

    /**
     * 专业要求 (多个专业用逗号分隔，为空表示不限制)
     */
    @Column(name = "major_requirement", length = 255)
    private String majorRequirement;

    /**
     * 课程状态: OPEN-开放选课, CLOSED-已关闭, FINISHED-已结束
     */
    @Column(nullable = false, length = 20)
    private String status = "OPEN";

    /**
     * 备注
     */
    @Column(columnDefinition = "TEXT")
    private String remark;

    /**
     * 学生选课记录
     */
    @OneToMany(mappedBy = "course", fetch = FetchType.LAZY)
    private List<StudentCourse> studentCourses;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}

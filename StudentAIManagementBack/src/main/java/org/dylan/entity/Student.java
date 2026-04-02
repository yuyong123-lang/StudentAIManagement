package org.dylan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生信息实体类
 * 对应数据库表: student
 */
@Data
@Entity
@Table(name = "student", indexes = {
    @Index(name = "idx_student_no", columnList = "student_no", unique = true),
    @Index(name = "idx_class_name", columnList = "class_name"),
    @Index(name = "idx_grade", columnList = "grade"),
    @Index(name = "idx_status", columnList = "status")
})
public class Student {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 学号 (唯一)
     */
    @Column(name = "student_no", nullable = false, unique = true, length = 20)
    private String studentNo;

    /**
     * 姓名
     */
    @Column(nullable = false, length = 50)
    private String name;

    /**
     * 性别: MALE-男, FEMALE-女
     */
    @Column(length = 10)
    private String gender;

    /**
     * 出生日期
     */
    @Column(name = "birth_date")
    private LocalDate birthDate;

    /**
     * 联系电话
     */
    @Column(length = 20)
    private String phone;

    /**
     * 电子邮箱
     */
    @Column(length = 100)
    private String email;

    /**
     * 班级
     */
    @Column(name = "class_name", length = 50)
    private String className;

    /**
     * 年级
     */
    @Column(length = 20)
    private String grade;

    /**
     * 班级ID (关联班级表)
     */
    @Column(name = "class_id")
    private Long classId;

    /**
     * 班级信息
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", insertable = false, updatable = false)
    private ClassEntity classInfo;

    /**
     * 专业
     */
    @Column(length = 100)
    private String major;

    /**
     * 院系
     */
    @Column(length = 100)
    private String department;

    /**
     * 家庭住址
     */
    @Column(length = 255)
    private String address;

    /**
     * 在校状态: STUDYING-在读, SUSPENSION-休学, GRADUATED-毕业
     */
    @Column(nullable = false, length = 20)
    private String status = "STUDYING";

    /**
     * 入学日期
     */
    @Column(name = "enrollment_date")
    private LocalDate enrollmentDate;

    /**
     * 备注
     */
    @Column(columnDefinition = "TEXT")
    private String remark;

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

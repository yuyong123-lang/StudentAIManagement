package org.dylan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学生选课记录实体类
 * 对应数据库表: student_course
 */
@Data
@Entity
@Table(name = "student_course", indexes = {
    @Index(name = "idx_sc_student", columnList = "student_id"),
    @Index(name = "idx_sc_course", columnList = "course_id"),
    @Index(name = "idx_sc_semester", columnList = "semester"),
    @Index(name = "idx_sc_status", columnList = "status")
})
public class StudentCourse {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联的学生
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    /**
     * 关联的课程
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    /**
     * 学期 (冗余字段，方便查询)
     */
    @Column(length = 20)
    private String semester;

    /**
     * 选课状态: SELECTED-已选课, DROPPED-已退课, COMPLETED-已完成
     */
    @Column(nullable = false, length = 20)
    private String status = "SELECTED";

    /**
     * 选课类型: NORMAL-正常选课, RETAKE-重修, AUDIT-旁听
     */
    @Column(name = "select_type", length = 20)
    private String selectType = "NORMAL";

    /**
     * 平时成绩
     */
    @Column(name = "usual_score", precision = 5, scale = 2)
    private BigDecimal usualScore;

    /**
     * 期末成绩
     */
    @Column(name = "exam_score", precision = 5, scale = 2)
    private BigDecimal examScore;

    /**
     * 总评成绩
     */
    @Column(name = "total_score", precision = 5, scale = 2)
    private BigDecimal totalScore;

    /**
     * 绩点
     */
    @Column(name = "grade_point", precision = 3, scale = 2)
    private BigDecimal gradePoint;

    /**
     * 是否通过
     */
    @Column(name = "is_passed")
    private Boolean isPassed;

    /**
     * 选课时间
     */
    @Column(name = "select_time")
    private LocalDateTime selectTime;

    /**
     * 退课时间
     */
    @Column(name = "drop_time")
    private LocalDateTime dropTime;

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

    /**
     * 选课时自动设置选课时间
     */
    @PrePersist
    public void prePersist() {
        if (this.selectTime == null && "SELECTED".equals(this.status)) {
            this.selectTime = LocalDateTime.now();
        }
        if (this.semester == null && this.course != null) {
            this.semester = this.course.getSemester();
        }
    }
}

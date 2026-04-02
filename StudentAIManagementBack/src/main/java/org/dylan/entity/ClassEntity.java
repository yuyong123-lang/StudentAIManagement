package org.dylan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 班级实体类
 */
@Data
@Entity
@Table(name = "class", indexes = {
    @Index(name = "idx_class_grade", columnList = "grade_id"),
    @Index(name = "idx_class_school", columnList = "school_id"),
    @Index(name = "idx_class_status", columnList = "status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_grade_class_name", columnNames = {"grade_id", "name"})
})
public class ClassEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属年级
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grade_id", nullable = false)
    private Grade grade;

    /**
     * 所属学校 (冗余字段，便于查询)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    /**
     * 班级名称
     */
    @Column(nullable = false, length = 50)
    private String name;

    /**
     * 班级代码
     */
    @Column(length = 30)
    private String code;

    /**
     * 教室位置
     */
    @Column(length = 50)
    private String classroom;

    /**
     * 班级容量
     */
    private Integer capacity = 50;

    /**
     * 当前人数
     */
    @Column(name = "current_count")
    private Integer currentCount = 0;

    /**
     * 班主任
     */
    @Column(name = "head_teacher", length = 50)
    private String headTeacher;

    /**
     * 描述
     */
    @Column(length = 255)
    private String description;

    /**
     * 状态: ACTIVE-启用, INACTIVE-禁用
     */
    @Column(length = 20)
    private String status = "ACTIVE";

    /**
     * 排序
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}

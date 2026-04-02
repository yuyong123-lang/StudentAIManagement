package org.dylan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 年级实体类
 */
@Data
@Entity
@Table(name = "grade", indexes = {
    @Index(name = "idx_grade_school", columnList = "school_id"),
    @Index(name = "idx_grade_status", columnList = "status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_school_grade_name", columnNames = {"school_id", "name"})
})
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属学校
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    /**
     * 年级名称
     */
    @Column(nullable = false, length = 50)
    private String name;

    /**
     * 年级代码
     */
    @Column(length = 30)
    private String code;

    /**
     * 年级级别 (1-6表示一到六年级等)
     */
    private Integer level;

    /**
     * 学年起始年 (如2024表示2024级)
     */
    @Column(length = 10)
    private String year;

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

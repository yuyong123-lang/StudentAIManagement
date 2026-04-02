package org.dylan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 学校实体类
 */
@Data
@Entity
@Table(name = "school", indexes = {
    @Index(name = "idx_school_code", columnList = "code", unique = true),
    @Index(name = "idx_school_status", columnList = "status")
})
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 学校名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 学校代码
     */
    @Column(length = 50)
    private String code;

    /**
     * 学校类型
     */
    @Column(length = 20)
    private String type;

    /**
     * 地址
     */
    @Column(length = 255)
    private String address;

    /**
     * 联系电话
     */
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    /**
     * 描述
     */
    @Column(columnDefinition = "TEXT")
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

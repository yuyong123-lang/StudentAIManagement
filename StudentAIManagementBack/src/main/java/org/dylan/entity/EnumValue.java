package org.dylan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 枚举值实体类
 */
@Data
@Entity
@Table(name = "enum_value", indexes = {
    @Index(name = "idx_enum_value_type", columnList = "type_id"),
    @Index(name = "idx_enum_value_status", columnList = "status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_type_value_code", columnNames = {"type_id", "value_code"})
})
public class EnumValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属枚举类型
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id", nullable = false)
    private EnumType enumType;

    /**
     * 值代码
     */
    @Column(name = "value_code", nullable = false, length = 50)
    private String valueCode;

    /**
     * 值名称 (显示文本)
     */
    @Column(name = "value_name", nullable = false, length = 100)
    private String valueName;

    /**
     * 值描述
     */
    @Column(name = "value_desc", length = 255)
    private String valueDesc;

    /**
     * 显示颜色 (前端使用)
     */
    @Column(length = 20)
    private String color;

    /**
     * 图标
     */
    @Column(length = 50)
    private String icon;

    /**
     * 是否默认值
     */
    @Column(name = "is_default")
    private Boolean isDefault = false;

    /**
     * 是否系统内置 (不可删除)
     */
    @Column(name = "is_system")
    private Boolean isSystem = false;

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

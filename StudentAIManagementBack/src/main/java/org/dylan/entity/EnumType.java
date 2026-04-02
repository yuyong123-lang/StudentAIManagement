package org.dylan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 枚举类型实体类
 */
@Data
@Entity
@Table(name = "enum_type", indexes = {
    @Index(name = "idx_enum_type_code", columnList = "type_code", unique = true),
    @Index(name = "idx_enum_type_status", columnList = "status")
})
public class EnumType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 类型代码
     */
    @Column(name = "type_code", nullable = false, unique = true, length = 50)
    private String typeCode;

    /**
     * 类型名称
     */
    @Column(name = "type_name", nullable = false, length = 100)
    private String typeName;

    /**
     * 描述
     */
    @Column(length = 255)
    private String description;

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

    /**
     * 枚举值列表
     */
    @OneToMany(mappedBy = "enumType", fetch = FetchType.LAZY)
    private List<EnumValue> values;
}

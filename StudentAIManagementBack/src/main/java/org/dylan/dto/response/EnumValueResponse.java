package org.dylan.dto.response;

import lombok.Data;
import org.dylan.entity.EnumValue;

import java.time.LocalDateTime;

/**
 * 枚举值响应DTO
 */
@Data
public class EnumValueResponse {

    private Long id;
    private Long typeId;
    private String typeCode;
    private String valueCode;
    private String valueName;
    private String valueDesc;
    private String color;
    private String icon;
    private Boolean isDefault;
    private Boolean isSystem;
    private String status;
    private Integer sortOrder;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static EnumValueResponse from(EnumValue enumValue) {
        if (enumValue == null) return null;
        EnumValueResponse response = new EnumValueResponse();
        response.setId(enumValue.getId());
        response.setTypeId(enumValue.getEnumType() != null ? enumValue.getEnumType().getId() : null);
        response.setTypeCode(enumValue.getEnumType() != null ? enumValue.getEnumType().getTypeCode() : null);
        response.setValueCode(enumValue.getValueCode());
        response.setValueName(enumValue.getValueName());
        response.setValueDesc(enumValue.getValueDesc());
        response.setColor(enumValue.getColor());
        response.setIcon(enumValue.getIcon());
        response.setIsDefault(enumValue.getIsDefault());
        response.setIsSystem(enumValue.getIsSystem());
        response.setStatus(enumValue.getStatus());
        response.setSortOrder(enumValue.getSortOrder());
        response.setCreateTime(enumValue.getCreateTime());
        response.setUpdateTime(enumValue.getUpdateTime());
        return response;
    }
}

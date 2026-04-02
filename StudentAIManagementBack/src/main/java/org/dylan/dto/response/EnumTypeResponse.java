package org.dylan.dto.response;

import lombok.Data;
import org.dylan.entity.EnumType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 枚举类型响应DTO
 */
@Data
public class EnumTypeResponse {

    private Long id;
    private String typeCode;
    private String typeName;
    private String description;
    private Boolean isSystem;
    private String status;
    private Integer sortOrder;
    private List<EnumValueResponse> values;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static EnumTypeResponse from(EnumType enumType) {
        if (enumType == null) return null;
        EnumTypeResponse response = new EnumTypeResponse();
        response.setId(enumType.getId());
        response.setTypeCode(enumType.getTypeCode());
        response.setTypeName(enumType.getTypeName());
        response.setDescription(enumType.getDescription());
        response.setIsSystem(enumType.getIsSystem());
        response.setStatus(enumType.getStatus());
        response.setSortOrder(enumType.getSortOrder());
        response.setCreateTime(enumType.getCreateTime());
        response.setUpdateTime(enumType.getUpdateTime());
        if (enumType.getValues() != null) {
            response.setValues(enumType.getValues().stream()
                    .map(EnumValueResponse::from)
                    .collect(Collectors.toList()));
        }
        return response;
    }
}

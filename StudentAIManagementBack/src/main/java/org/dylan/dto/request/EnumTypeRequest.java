package org.dylan.dto.request;

import lombok.Data;

/**
 * 枚举类型请求DTO
 */
@Data
public class EnumTypeRequest {

    private String typeCode;

    private String typeName;

    private String description;

    private Boolean isSystem;

    private String status;

    private Integer sortOrder;
}

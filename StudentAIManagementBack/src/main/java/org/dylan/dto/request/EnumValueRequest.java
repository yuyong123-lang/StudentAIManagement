package org.dylan.dto.request;

import lombok.Data;

/**
 * 枚举值请求DTO
 */
@Data
public class EnumValueRequest {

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
}

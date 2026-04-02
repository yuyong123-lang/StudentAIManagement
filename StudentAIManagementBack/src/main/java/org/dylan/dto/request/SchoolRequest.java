package org.dylan.dto.request;

import lombok.Data;

/**
 * 学校请求DTO
 */
@Data
public class SchoolRequest {

    private String name;

    private String code;

    private String type;

    private String address;

    private String contactPhone;

    private String description;

    private String status;

    private Integer sortOrder;
}

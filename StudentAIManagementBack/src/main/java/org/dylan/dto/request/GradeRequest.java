package org.dylan.dto.request;

import lombok.Data;

/**
 * 年级请求DTO
 */
@Data
public class GradeRequest {

    private Long schoolId;

    private String name;

    private String code;

    private Integer level;

    private String year;

    private String description;

    private String status;

    private Integer sortOrder;
}

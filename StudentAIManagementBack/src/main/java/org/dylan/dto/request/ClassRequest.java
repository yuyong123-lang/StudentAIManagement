package org.dylan.dto.request;

import lombok.Data;

/**
 * 班级请求DTO
 */
@Data
public class ClassRequest {

    private Long gradeId;

    private String name;

    private String code;

    private String classroom;

    private Integer capacity;

    private String headTeacher;

    private String description;

    private String status;

    private Integer sortOrder;
}

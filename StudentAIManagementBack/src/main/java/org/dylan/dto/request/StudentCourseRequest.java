package org.dylan.dto.request;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 学生选课请求DTO
 */
@Data
public class StudentCourseRequest {

    private Long id;

    private Long studentId;

    private Long courseId;

    private String selectType;

    private String remark;
}

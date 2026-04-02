package org.dylan.dto.request;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 课程请求DTO
 */
@Data
public class CourseRequest {

    private Long id;

    private String courseCode;

    private String courseName;

    private String description;

    private BigDecimal credit;

    private Integer hours;

    private String courseType;

    private String department;

    private String teacher;

    private Integer maxStudents;

    private String semester;

    private String gradeRequirement;

    private String majorRequirement;

    private String status;

    private String remark;
}

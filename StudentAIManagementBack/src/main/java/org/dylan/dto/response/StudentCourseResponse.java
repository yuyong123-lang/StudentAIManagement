package org.dylan.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学生选课响应DTO
 */
@Data
public class StudentCourseResponse {

    private Long id;

    private Long studentId;

    private String studentNo;

    private String studentName;

    private String className;

    private Long courseId;

    private String courseCode;

    private String courseName;

    private BigDecimal credit;

    private String courseType;

    private String teacher;

    private String semester;

    private String status;

    private String selectType;

    private BigDecimal usualScore;

    private BigDecimal examScore;

    private BigDecimal totalScore;

    private BigDecimal gradePoint;

    private Boolean isPassed;

    private LocalDateTime selectTime;

    private LocalDateTime dropTime;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

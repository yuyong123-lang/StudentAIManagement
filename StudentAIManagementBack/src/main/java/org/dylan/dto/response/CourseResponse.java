package org.dylan.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 课程响应DTO
 */
@Data
public class CourseResponse {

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

    private Integer currentStudents;

    private Integer availableSlots;

    private String semester;

    private String gradeRequirement;

    private String majorRequirement;

    private String status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    /**
     * 课程安排列表
     */
    private List<CourseScheduleResponse> schedules;
}

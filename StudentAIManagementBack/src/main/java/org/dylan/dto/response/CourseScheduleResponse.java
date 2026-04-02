package org.dylan.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 课程安排响应DTO
 */
@Data
public class CourseScheduleResponse {

    private Long id;

    private Long courseId;

    private String courseCode;

    private String courseName;

    private Integer dayOfWeek;

    private String dayOfWeekName;

    private Integer startSection;

    private Integer endSection;

    private LocalTime startTime;

    private LocalTime endTime;

    private String classroom;

    private String building;

    private Integer startWeek;

    private Integer endWeek;

    private String weekType;

    private LocalDate startDate;

    private LocalDate endDate;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

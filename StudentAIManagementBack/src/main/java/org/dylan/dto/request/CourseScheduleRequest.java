package org.dylan.dto.request;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 课程安排请求DTO
 */
@Data
public class CourseScheduleRequest {

    private Long id;

    private Long courseId;

    private Integer dayOfWeek;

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
}

package org.dylan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 课程安排/课表实体类
 * 对应数据库表: course_schedule
 */
@Data
@Entity
@Table(name = "course_schedule", indexes = {
    @Index(name = "idx_schedule_course", columnList = "course_id"),
    @Index(name = "idx_schedule_day", columnList = "day_of_week"),
    @Index(name = "idx_schedule_classroom", columnList = "classroom")
})
public class CourseSchedule {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联的课程
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    /**
     * 星期几: 1-7 (周一到周日)
     */
    @Column(name = "day_of_week", nullable = false)
    private Integer dayOfWeek;

    /**
     * 开始节次 (如第1节课)
     */
    @Column(name = "start_section", nullable = false)
    private Integer startSection;

    /**
     * 结束节次 (如第2节课)
     */
    @Column(name = "end_section", nullable = false)
    private Integer endSection;

    /**
     * 开始时间 (具体时间点)
     */
    @Column(name = "start_time")
    private LocalTime startTime;

    /**
     * 结束时间 (具体时间点)
     */
    @Column(name = "end_time")
    private LocalTime endTime;

    /**
     * 教室/上课地点
     */
    @Column(length = 100)
    private String classroom;

    /**
     * 教学楼
     */
    @Column(name = "building", length = 50)
    private String building;

    /**
     * 开始周次
     */
    @Column(name = "start_week")
    private Integer startWeek = 1;

    /**
     * 结束周次
     */
    @Column(name = "end_week")
    private Integer endWeek = 16;

    /**
     * 单双周: ALL-每周, ODD-单周, EVEN-双周
     */
    @Column(name = "week_type", length = 10)
    private String weekType = "ALL";

    /**
     * 上课日期范围 - 开始日期
     */
    @Column(name = "start_date")
    private LocalDate startDate;

    /**
     * 上课日期范围 - 结束日期
     */
    @Column(name = "end_date")
    private LocalDate endDate;

    /**
     * 备注
     */
    @Column(columnDefinition = "TEXT")
    private String remark;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}

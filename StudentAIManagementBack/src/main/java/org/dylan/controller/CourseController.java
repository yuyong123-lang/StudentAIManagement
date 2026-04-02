package org.dylan.controller;

import lombok.RequiredArgsConstructor;
import org.dylan.common.result.PageResult;
import org.dylan.common.result.Result;
import org.dylan.dto.request.CourseRequest;
import org.dylan.dto.request.CourseScheduleRequest;
import org.dylan.dto.response.CourseResponse;
import org.dylan.dto.response.CourseScheduleResponse;
import org.dylan.service.CourseScheduleService;
import org.dylan.service.CourseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 课程管理控制器
 */
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final CourseScheduleService scheduleService;

    /**
     * 创建课程
     */
    @PostMapping
    public Result<CourseResponse> create(@RequestBody CourseRequest request) {
        return Result.success(courseService.create(request));
    }

    /**
     * 更新课程
     */
    @PutMapping("/{id}")
    public Result<CourseResponse> update(@PathVariable Long id, @RequestBody CourseRequest request) {
        return Result.success(courseService.update(id, request));
    }

    /**
     * 删除课程
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.success();
    }

    /**
     * 根据ID查询课程
     */
    @GetMapping("/{id}")
    public Result<CourseResponse> getById(@PathVariable Long id) {
        CourseResponse response = courseService.getById(id);
        // 获取课程安排
        List<CourseScheduleResponse> schedules = scheduleService.getByCourseId(id);
        response.setSchedules(schedules);
        return Result.success(response);
    }

    /**
     * 根据课程代码查询
     */
    @GetMapping("/code/{courseCode}")
    public Result<CourseResponse> getByCourseCode(@PathVariable String courseCode) {
        return Result.success(courseService.getByCourseCode(courseCode));
    }

    /**
     * 分页查询课程
     */
    @GetMapping
    public Result<PageResult<CourseResponse>> query(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String courseType,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(courseService.query(keyword, courseType, department, semester, status, page, size));
    }

    /**
     * 获取所有院系
     */
    @GetMapping("/departments")
    public Result<List<String>> getAllDepartments() {
        return Result.success(courseService.getAllDepartments());
    }

    /**
     * 获取所有学期
     */
    @GetMapping("/semesters")
    public Result<List<String>> getAllSemesters() {
        return Result.success(courseService.getAllSemesters());
    }

    /**
     * 获取所有教师
     */
    @GetMapping("/teachers")
    public Result<List<String>> getAllTeachers() {
        return Result.success(courseService.getAllTeachers());
    }

    /**
     * 获取可选课程列表
     */
    @GetMapping("/available")
    public Result<List<CourseResponse>> getAvailableCourses() {
        return Result.success(courseService.getAvailableCourses());
    }

    /**
     * 获取统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        return Result.success(courseService.getStatistics());
    }

    // ==================== 课程安排相关接口 ====================

    /**
     * 创建课程安排
     */
    @PostMapping("/{courseId}/schedules")
    public Result<CourseScheduleResponse> createSchedule(
            @PathVariable Long courseId,
            @RequestBody CourseScheduleRequest request) {
        request.setCourseId(courseId);
        return Result.success(scheduleService.create(request));
    }

    /**
     * 批量设置课程安排（会先删除旧安排）
     */
    @PostMapping("/{courseId}/schedules/batch")
    public Result<List<CourseScheduleResponse>> batchCreateSchedules(
            @PathVariable Long courseId,
            @RequestBody List<CourseScheduleRequest> requests) {
        return Result.success(scheduleService.batchCreate(courseId, requests));
    }

    /**
     * 更新课程安排
     */
    @PutMapping("/schedules/{scheduleId}")
    public Result<CourseScheduleResponse> updateSchedule(
            @PathVariable Long scheduleId,
            @RequestBody CourseScheduleRequest request) {
        return Result.success(scheduleService.update(scheduleId, request));
    }

    /**
     * 删除课程安排
     */
    @DeleteMapping("/schedules/{scheduleId}")
    public Result<Void> deleteSchedule(@PathVariable Long scheduleId) {
        scheduleService.delete(scheduleId);
        return Result.success();
    }

    /**
     * 获取课程的所有安排
     */
    @GetMapping("/{courseId}/schedules")
    public Result<List<CourseScheduleResponse>> getCourseSchedules(@PathVariable Long courseId) {
        return Result.success(scheduleService.getByCourseId(courseId));
    }

    /**
     * 检查教室是否被占用
     */
    @GetMapping("/schedules/check-occupied")
    public Result<Boolean> checkClassroomOccupied(
            @RequestParam String classroom,
            @RequestParam Integer dayOfWeek,
            @RequestParam Integer startSection,
            @RequestParam Integer endSection,
            @RequestParam(required = false) Long excludeId) {
        return Result.success(scheduleService.isClassroomOccupied(
                classroom, dayOfWeek, startSection, endSection, excludeId));
    }

    /**
     * 获取所有教学楼
     */
    @GetMapping("/buildings")
    public Result<List<String>> getAllBuildings() {
        return Result.success(scheduleService.getAllBuildings());
    }

    /**
     * 获取所有教室
     */
    @GetMapping("/classrooms")
    public Result<List<String>> getAllClassrooms() {
        return Result.success(scheduleService.getAllClassrooms());
    }
}

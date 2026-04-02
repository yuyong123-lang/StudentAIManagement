package org.dylan.controller;

import lombok.RequiredArgsConstructor;
import org.dylan.common.result.PageResult;
import org.dylan.common.result.Result;
import org.dylan.dto.request.StudentCourseRequest;
import org.dylan.dto.response.StudentCourseResponse;
import org.dylan.service.StudentCourseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生选课控制器
 */
@RestController
@RequestMapping("/api/student-courses")
@RequiredArgsConstructor
public class StudentCourseController {

    private final StudentCourseService studentCourseService;

    /**
     * 学生选课
     */
    @PostMapping
    public Result<StudentCourseResponse> selectCourse(@RequestBody StudentCourseRequest request) {
        return Result.success(studentCourseService.selectCourse(request));
    }

    /**
     * 批量选课
     */
    @PostMapping("/batch")
    public Result<List<StudentCourseResponse>> batchSelectCourse(
            @RequestParam Long studentId,
            @RequestBody List<Long> courseIds,
            @RequestParam(required = false, defaultValue = "NORMAL") String selectType) {
        return Result.success(studentCourseService.batchSelectCourse(studentId, courseIds, selectType));
    }

    /**
     * 学生退课
     */
    @DeleteMapping("/{id}")
    public Result<Void> dropCourse(@PathVariable Long id) {
        studentCourseService.dropCourse(id);
        return Result.success();
    }

    /**
     * 根据学生ID和课程ID退课
     */
    @DeleteMapping("/by-student-course")
    public Result<Void> dropCourseByStudentAndCourse(
            @RequestParam Long studentId,
            @RequestParam Long courseId) {
        studentCourseService.dropCourseByStudentAndCourse(studentId, courseId);
        return Result.success();
    }

    /**
     * 根据ID查询选课记录
     */
    @GetMapping("/{id}")
    public Result<StudentCourseResponse> getById(@PathVariable Long id) {
        return Result.success(studentCourseService.getById(id));
    }

    /**
     * 根据学生ID查询选课记录
     */
    @GetMapping("/student/{studentId}")
    public Result<PageResult<StudentCourseResponse>> queryByStudentId(
            @PathVariable Long studentId,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(studentCourseService.queryByStudentId(studentId, semester, status, page, size));
    }

    /**
     * 根据课程ID查询选课学生
     */
    @GetMapping("/course/{courseId}")
    public Result<PageResult<StudentCourseResponse>> queryByCourseId(
            @PathVariable Long courseId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(studentCourseService.queryByCourseId(courseId, status, page, size));
    }

    /**
     * 多条件查询选课记录
     */
    @GetMapping
    public Result<PageResult<StudentCourseResponse>> query(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(studentCourseService.query(studentId, courseId, semester, status, keyword, page, size));
    }

    /**
     * 检查学生是否已选某门课
     */
    @GetMapping("/check-selected")
    public Result<Boolean> checkSelected(
            @RequestParam Long studentId,
            @RequestParam Long courseId) {
        return Result.success(studentCourseService.hasSelectedCourse(studentId, courseId));
    }

    /**
     * 获取学生某学期的选课列表
     */
    @GetMapping("/student/{studentId}/semester/{semester}")
    public Result<List<StudentCourseResponse>> getStudentSemesterCourses(
            @PathVariable Long studentId,
            @PathVariable String semester) {
        return Result.success(studentCourseService.getStudentSemesterCourses(studentId, semester));
    }

    /**
     * 获取学生某学期的总学分
     */
    @GetMapping("/student/{studentId}/semester/{semester}/credits")
    public Result<Double> getStudentSemesterCredits(
            @PathVariable Long studentId,
            @PathVariable String semester) {
        return Result.success(studentCourseService.getStudentSemesterCredits(studentId, semester));
    }

    /**
     * 更新成绩
     */
    @PutMapping("/{id}/score")
    public Result<StudentCourseResponse> updateScore(
            @PathVariable Long id,
            @RequestParam(required = false) Double usualScore,
            @RequestParam(required = false) Double examScore) {
        return Result.success(studentCourseService.updateScore(id, usualScore, examScore));
    }

    /**
     * 获取学生选课统计信息
     */
    @GetMapping("/student/{studentId}/statistics")
    public Result<Map<String, Object>> getStatistics(@PathVariable Long studentId) {
        return Result.success(studentCourseService.getStatistics(studentId));
    }
}

package org.dylan.controller;

import lombok.RequiredArgsConstructor;
import org.dylan.common.result.PageResult;
import org.dylan.common.result.Result;
import org.dylan.dto.request.StudentQueryRequest;
import org.dylan.dto.request.StudentRequest;
import org.dylan.dto.response.StudentResponse;
import org.dylan.service.StudentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生管理控制器
 */
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    /**
     * 创建学生
     */
    @PostMapping
    public Result<StudentResponse> create(@RequestBody StudentRequest request) {
        return Result.success(studentService.create(request));
    }

    /**
     * 更新学生
     */
    @PutMapping("/{id}")
    public Result<StudentResponse> update(@PathVariable Long id, @RequestBody StudentRequest request) {
        return Result.success(studentService.update(id, request));
    }

    /**
     * 删除学生
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<StudentResponse> getById(@PathVariable Long id) {
        return Result.success(studentService.getById(id));
    }

    /**
     * 根据学号查询
     */
    @GetMapping("/no/{studentNo}")
    public Result<StudentResponse> getByStudentNo(@PathVariable String studentNo) {
        return Result.success(studentService.getByStudentNo(studentNo));
    }

    /**
     * 分页查询
     */
    @GetMapping
    public Result<PageResult<StudentResponse>> query(StudentQueryRequest request) {
        return Result.success(studentService.query(request));
    }

    /**
     * 获取所有年级
     */
    @GetMapping("/grades")
    public Result<List<String>> getAllGrades() {
        return Result.success(studentService.getAllGrades());
    }

    /**
     * 获取所有班级
     */
    @GetMapping("/classes")
    public Result<List<String>> getAllClasses() {
        return Result.success(studentService.getAllClasses());
    }

    /**
     * 统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        return Result.success(studentService.getStatistics());
    }

    /**
     * 批量创建
     */
    @PostMapping("/batch")
    public Result<List<StudentResponse>> batchCreate(@RequestBody List<StudentRequest> requests) {
        return Result.success(studentService.batchCreate(requests));
    }
}

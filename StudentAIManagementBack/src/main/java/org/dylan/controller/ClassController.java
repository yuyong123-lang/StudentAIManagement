package org.dylan.controller;

import lombok.RequiredArgsConstructor;
import org.dylan.common.result.Result;
import org.dylan.dto.request.ClassRequest;
import org.dylan.dto.response.ClassResponse;
import org.dylan.service.ClassService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClassController {

    private final ClassService classService;

    @GetMapping
    public Result<List<ClassResponse>> getAll() {
        return Result.success(classService.getAll());
    }

    @GetMapping("/by-grade/{gradeId}")
    public Result<List<ClassResponse>> getByGradeId(@PathVariable Long gradeId) {
        return Result.success(classService.getByGradeId(gradeId));
    }

    @GetMapping("/by-grade/{gradeId}/active")
    public Result<List<ClassResponse>> getActiveByGradeId(@PathVariable Long gradeId) {
        return Result.success(classService.getActiveByGradeId(gradeId));
    }

    @GetMapping("/by-school/{schoolId}")
    public Result<List<ClassResponse>> getBySchoolId(@PathVariable Long schoolId) {
        return Result.success(classService.getBySchoolId(schoolId));
    }

    @GetMapping("/{id}")
    public Result<ClassResponse> getById(@PathVariable Long id) {
        return Result.success(classService.getById(id));
    }

    @PostMapping
    public Result<ClassResponse> create(@RequestBody ClassRequest request) {
        return Result.success(classService.create(request));
    }

    @PutMapping("/{id}")
    public Result<ClassResponse> update(@PathVariable Long id, @RequestBody ClassRequest request) {
        return Result.success(classService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        classService.delete(id);
        return Result.success();
    }
}

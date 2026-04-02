package org.dylan.controller;

import lombok.RequiredArgsConstructor;
import org.dylan.common.result.Result;
import org.dylan.dto.request.GradeRequest;
import org.dylan.dto.response.GradeResponse;
import org.dylan.service.GradeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @GetMapping
    public Result<List<GradeResponse>> getAll() {
        return Result.success(gradeService.getAll());
    }

    @GetMapping("/by-school/{schoolId}")
    public Result<List<GradeResponse>> getBySchoolId(@PathVariable Long schoolId) {
        return Result.success(gradeService.getBySchoolId(schoolId));
    }

    @GetMapping("/by-school/{schoolId}/active")
    public Result<List<GradeResponse>> getActiveBySchoolId(@PathVariable Long schoolId) {
        return Result.success(gradeService.getActiveBySchoolId(schoolId));
    }

    @GetMapping("/{id}")
    public Result<GradeResponse> getById(@PathVariable Long id) {
        return Result.success(gradeService.getById(id));
    }

    @PostMapping
    public Result<GradeResponse> create(@RequestBody GradeRequest request) {
        return Result.success(gradeService.create(request));
    }

    @PutMapping("/{id}")
    public Result<GradeResponse> update(@PathVariable Long id, @RequestBody GradeRequest request) {
        return Result.success(gradeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        gradeService.delete(id);
        return Result.success();
    }
}

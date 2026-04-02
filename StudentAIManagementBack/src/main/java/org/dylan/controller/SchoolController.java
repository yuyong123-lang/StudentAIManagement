package org.dylan.controller;

import lombok.RequiredArgsConstructor;
import org.dylan.common.result.Result;
import org.dylan.dto.request.SchoolRequest;
import org.dylan.dto.response.OrgTreeResponse;
import org.dylan.dto.response.SchoolResponse;
import org.dylan.service.SchoolService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schools")
@RequiredArgsConstructor
public class SchoolController {

    private final SchoolService schoolService;

    @GetMapping
    public Result<List<SchoolResponse>> getAll() {
        return Result.success(schoolService.getAll());
    }

    @GetMapping("/active")
    public Result<List<SchoolResponse>> getAllActive() {
        return Result.success(schoolService.getAllActive());
    }

    @GetMapping("/{id}")
    public Result<SchoolResponse> getById(@PathVariable Long id) {
        return Result.success(schoolService.getById(id));
    }

    @PostMapping
    public Result<SchoolResponse> create(@RequestBody SchoolRequest request) {
        return Result.success(schoolService.create(request));
    }

    @PutMapping("/{id}")
    public Result<SchoolResponse> update(@PathVariable Long id, @RequestBody SchoolRequest request) {
        return Result.success(schoolService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        schoolService.delete(id);
        return Result.success();
    }
}

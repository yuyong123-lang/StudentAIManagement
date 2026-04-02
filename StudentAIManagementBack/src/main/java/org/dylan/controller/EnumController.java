package org.dylan.controller;

import lombok.RequiredArgsConstructor;
import org.dylan.common.result.Result;
import org.dylan.dto.request.EnumTypeRequest;
import org.dylan.dto.request.EnumValueRequest;
import org.dylan.dto.response.EnumTypeResponse;
import org.dylan.dto.response.EnumValueResponse;
import org.dylan.service.EnumTypeService;
import org.dylan.service.EnumValueService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enums")
@RequiredArgsConstructor
public class EnumController {

    private final EnumTypeService enumTypeService;
    private final EnumValueService enumValueService;

    // ==================== 枚举类型 ====================

    @GetMapping("/types")
    public Result<List<EnumTypeResponse>> getAllTypes() {
        return Result.success(enumTypeService.getAll());
    }

    @GetMapping("/types/active")
    public Result<List<EnumTypeResponse>> getAllActiveTypes() {
        return Result.success(enumTypeService.getAllActive());
    }

    @GetMapping("/types/{typeCode}")
    public Result<EnumTypeResponse> getTypeByCode(@PathVariable String typeCode) {
        return Result.success(enumTypeService.getByTypeCode(typeCode));
    }

    @GetMapping("/types/id/{id}")
    public Result<EnumTypeResponse> getTypeById(@PathVariable Long id) {
        return Result.success(enumTypeService.getById(id));
    }

    @PostMapping("/types")
    public Result<EnumTypeResponse> createType(@RequestBody EnumTypeRequest request) {
        return Result.success(enumTypeService.create(request));
    }

    @PutMapping("/types/{id}")
    public Result<EnumTypeResponse> updateType(@PathVariable Long id, @RequestBody EnumTypeRequest request) {
        return Result.success(enumTypeService.update(id, request));
    }

    @DeleteMapping("/types/{id}")
    public Result<Void> deleteType(@PathVariable Long id) {
        enumTypeService.delete(id);
        return Result.success();
    }

    // ==================== 枚举值 ====================

    @GetMapping("/values/{typeCode}")
    public Result<List<EnumValueResponse>> getValuesByTypeCode(@PathVariable String typeCode) {
        return Result.success(enumValueService.getByTypeCode(typeCode));
    }

    @GetMapping("/values/{typeCode}/{valueCode}")
    public Result<EnumValueResponse> getValueByCode(
            @PathVariable String typeCode,
            @PathVariable String valueCode) {
        return Result.success(enumValueService.getByCode(typeCode, valueCode));
    }

    @GetMapping("/values/id/{id}")
    public Result<EnumValueResponse> getValueById(@PathVariable Long id) {
        return Result.success(enumValueService.getById(id));
    }

    @PostMapping("/values")
    public Result<EnumValueResponse> createValue(@RequestBody EnumValueRequest request) {
        return Result.success(enumValueService.create(request));
    }

    @PutMapping("/values/{id}")
    public Result<EnumValueResponse> updateValue(@PathVariable Long id, @RequestBody EnumValueRequest request) {
        return Result.success(enumValueService.update(id, request));
    }

    @DeleteMapping("/values/{id}")
    public Result<Void> deleteValue(@PathVariable Long id) {
        enumValueService.delete(id);
        return Result.success();
    }
}

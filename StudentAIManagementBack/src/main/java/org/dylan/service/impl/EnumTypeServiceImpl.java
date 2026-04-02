package org.dylan.service.impl;

import lombok.RequiredArgsConstructor;
import org.dylan.dto.request.EnumTypeRequest;
import org.dylan.dto.response.EnumTypeResponse;
import org.dylan.entity.EnumType;
import org.dylan.repository.EnumTypeRepository;
import org.dylan.service.EnumTypeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnumTypeServiceImpl implements EnumTypeService {

    private final EnumTypeRepository enumTypeRepository;

    @Override
    @Transactional
    public EnumTypeResponse create(EnumTypeRequest request) {
        if (enumTypeRepository.existsByTypeCode(request.getTypeCode())) {
            throw new IllegalArgumentException("枚举类型代码已存在: " + request.getTypeCode());
        }
        EnumType enumType = new EnumType();
        copyRequestToEntity(request, enumType);
        return EnumTypeResponse.from(enumTypeRepository.save(enumType));
    }

    @Override
    @Transactional
    public EnumTypeResponse update(Long id, EnumTypeRequest request) {
        EnumType enumType = enumTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("枚举类型不存在: " + id));

        if (StringUtils.hasText(request.getTypeCode()) && !request.getTypeCode().equals(enumType.getTypeCode())) {
            if (enumTypeRepository.existsByTypeCode(request.getTypeCode())) {
                throw new IllegalArgumentException("枚举类型代码已存在: " + request.getTypeCode());
            }
        }

        copyRequestToEntity(request, enumType);
        return EnumTypeResponse.from(enumTypeRepository.save(enumType));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        EnumType enumType = enumTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("枚举类型不存在: " + id));
        if (Boolean.TRUE.equals(enumType.getIsSystem())) {
            throw new IllegalArgumentException("系统内置枚举类型无法删除");
        }
        enumTypeRepository.delete(enumType);
    }

    @Override
    public EnumTypeResponse getById(Long id) {
        EnumType enumType = enumTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("枚举类型不存在: " + id));
        return EnumTypeResponse.from(enumType);
    }

    @Override
    public EnumTypeResponse getByTypeCode(String typeCode) {
        EnumType enumType = enumTypeRepository.findByTypeCode(typeCode)
                .orElseThrow(() -> new IllegalArgumentException("枚举类型不存在: " + typeCode));
        return EnumTypeResponse.from(enumType);
    }

    @Override
    public List<EnumTypeResponse> getAll() {
        return enumTypeRepository.findAll().stream()
                .map(EnumTypeResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<EnumTypeResponse> getAllActive() {
        return enumTypeRepository.findAllActive().stream()
                .map(EnumTypeResponse::from)
                .collect(Collectors.toList());
    }

    private void copyRequestToEntity(EnumTypeRequest request, EnumType enumType) {
        if (StringUtils.hasText(request.getTypeCode())) {
            enumType.setTypeCode(request.getTypeCode());
        }
        if (StringUtils.hasText(request.getTypeName())) {
            enumType.setTypeName(request.getTypeName());
        }
        if (request.getDescription() != null) {
            enumType.setDescription(request.getDescription());
        }
        if (request.getIsSystem() != null) {
            enumType.setIsSystem(request.getIsSystem());
        }
        if (StringUtils.hasText(request.getStatus())) {
            enumType.setStatus(request.getStatus());
        }
        if (request.getSortOrder() != null) {
            enumType.setSortOrder(request.getSortOrder());
        }
    }
}

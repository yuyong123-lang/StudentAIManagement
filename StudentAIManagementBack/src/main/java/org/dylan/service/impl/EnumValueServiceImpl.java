package org.dylan.service.impl;

import lombok.RequiredArgsConstructor;
import org.dylan.dto.request.EnumValueRequest;
import org.dylan.dto.response.EnumValueResponse;
import org.dylan.entity.EnumType;
import org.dylan.entity.EnumValue;
import org.dylan.repository.EnumTypeRepository;
import org.dylan.repository.EnumValueRepository;
import org.dylan.service.EnumValueService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnumValueServiceImpl implements EnumValueService {

    private final EnumValueRepository enumValueRepository;
    private final EnumTypeRepository enumTypeRepository;

    @Override
    @Transactional
    public EnumValueResponse create(EnumValueRequest request) {
        EnumType enumType = getEnumType(request);

        if (enumValueRepository.existsByEnumTypeIdAndValueCode(enumType.getId(), request.getValueCode())) {
            throw new IllegalArgumentException("枚举值代码已存在: " + request.getValueCode());
        }

        EnumValue enumValue = new EnumValue();
        enumValue.setEnumType(enumType);
        copyRequestToEntity(request, enumValue);

        // 如果设置为默认值，清除其他默认值
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            clearOtherDefaults(enumType.getId());
        }

        return EnumValueResponse.from(enumValueRepository.save(enumValue));
    }

    @Override
    @Transactional
    public EnumValueResponse update(Long id, EnumValueRequest request) {
        EnumValue enumValue = enumValueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("枚举值不存在: " + id));

        if (StringUtils.hasText(request.getValueCode()) && !request.getValueCode().equals(enumValue.getValueCode())) {
            Long typeId = request.getTypeId() != null ? request.getTypeId() : enumValue.getEnumType().getId();
            if (enumValueRepository.existsByEnumTypeIdAndValueCode(typeId, request.getValueCode())) {
                throw new IllegalArgumentException("枚举值代码已存在: " + request.getValueCode());
            }
        }

        // 如果更换了枚举类型
        if (request.getTypeId() != null && !request.getTypeId().equals(enumValue.getEnumType().getId())) {
            EnumType enumType = enumTypeRepository.findById(request.getTypeId())
                    .orElseThrow(() -> new IllegalArgumentException("枚举类型不存在: " + request.getTypeId()));
            enumValue.setEnumType(enumType);
        } else if (StringUtils.hasText(request.getTypeCode()) &&
                !request.getTypeCode().equals(enumValue.getEnumType().getTypeCode())) {
            EnumType enumType = enumTypeRepository.findByTypeCode(request.getTypeCode())
                    .orElseThrow(() -> new IllegalArgumentException("枚举类型不存在: " + request.getTypeCode()));
            enumValue.setEnumType(enumType);
        }

        // 如果设置为默认值，清除其他默认值
        if (Boolean.TRUE.equals(request.getIsDefault()) && !Boolean.TRUE.equals(enumValue.getIsDefault())) {
            clearOtherDefaults(enumValue.getEnumType().getId());
        }

        copyRequestToEntity(request, enumValue);
        return EnumValueResponse.from(enumValueRepository.save(enumValue));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        EnumValue enumValue = enumValueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("枚举值不存在: " + id));
        if (Boolean.TRUE.equals(enumValue.getIsSystem())) {
            throw new IllegalArgumentException("系统内置枚举值无法删除");
        }
        enumValueRepository.delete(enumValue);
    }

    @Override
    public EnumValueResponse getById(Long id) {
        EnumValue enumValue = enumValueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("枚举值不存在: " + id));
        return EnumValueResponse.from(enumValue);
    }

    @Override
    public List<EnumValueResponse> getByTypeCode(String typeCode) {
        return enumValueRepository.findActiveByTypeCode(typeCode).stream()
                .map(EnumValueResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public EnumValueResponse getByCode(String typeCode, String valueCode) {
        EnumValue enumValue = enumValueRepository.findByEnumTypeTypeCodeAndValueCode(typeCode, valueCode)
                .orElseThrow(() -> new IllegalArgumentException("枚举值不存在: " + typeCode + "/" + valueCode));
        return EnumValueResponse.from(enumValue);
    }

    private EnumType getEnumType(EnumValueRequest request) {
        if (request.getTypeId() != null) {
            return enumTypeRepository.findById(request.getTypeId())
                    .orElseThrow(() -> new IllegalArgumentException("枚举类型不存在: " + request.getTypeId()));
        }
        if (StringUtils.hasText(request.getTypeCode())) {
            return enumTypeRepository.findByTypeCode(request.getTypeCode())
                    .orElseThrow(() -> new IllegalArgumentException("枚举类型不存在: " + request.getTypeCode()));
        }
        throw new IllegalArgumentException("必须指定枚举类型ID或代码");
    }

    private void clearOtherDefaults(Long typeId) {
        enumValueRepository.findByEnumTypeIdAndStatusOrderBySortOrderAsc(typeId, "ACTIVE")
                .forEach(v -> {
                    if (Boolean.TRUE.equals(v.getIsDefault())) {
                        v.setIsDefault(false);
                        enumValueRepository.save(v);
                    }
                });
    }

    private void copyRequestToEntity(EnumValueRequest request, EnumValue enumValue) {
        if (StringUtils.hasText(request.getValueCode())) {
            enumValue.setValueCode(request.getValueCode());
        }
        if (StringUtils.hasText(request.getValueName())) {
            enumValue.setValueName(request.getValueName());
        }
        if (request.getValueDesc() != null) {
            enumValue.setValueDesc(request.getValueDesc());
        }
        if (request.getColor() != null) {
            enumValue.setColor(request.getColor());
        }
        if (request.getIcon() != null) {
            enumValue.setIcon(request.getIcon());
        }
        if (request.getIsDefault() != null) {
            enumValue.setIsDefault(request.getIsDefault());
        }
        if (request.getIsSystem() != null) {
            enumValue.setIsSystem(request.getIsSystem());
        }
        if (StringUtils.hasText(request.getStatus())) {
            enumValue.setStatus(request.getStatus());
        }
        if (request.getSortOrder() != null) {
            enumValue.setSortOrder(request.getSortOrder());
        }
    }
}

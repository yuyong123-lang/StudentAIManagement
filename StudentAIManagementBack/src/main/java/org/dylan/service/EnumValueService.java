package org.dylan.service;

import org.dylan.dto.request.EnumValueRequest;
import org.dylan.dto.response.EnumValueResponse;

import java.util.List;

public interface EnumValueService {

    EnumValueResponse create(EnumValueRequest request);

    EnumValueResponse update(Long id, EnumValueRequest request);

    void delete(Long id);

    EnumValueResponse getById(Long id);

    List<EnumValueResponse> getByTypeCode(String typeCode);

    EnumValueResponse getByCode(String typeCode, String valueCode);
}

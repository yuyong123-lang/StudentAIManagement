package org.dylan.service;

import org.dylan.dto.request.EnumTypeRequest;
import org.dylan.dto.response.EnumTypeResponse;

import java.util.List;

public interface EnumTypeService {

    EnumTypeResponse create(EnumTypeRequest request);

    EnumTypeResponse update(Long id, EnumTypeRequest request);

    void delete(Long id);

    EnumTypeResponse getById(Long id);

    EnumTypeResponse getByTypeCode(String typeCode);

    List<EnumTypeResponse> getAll();

    List<EnumTypeResponse> getAllActive();
}

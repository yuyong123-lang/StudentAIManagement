package org.dylan.service;

import org.dylan.dto.request.GradeRequest;
import org.dylan.dto.response.GradeResponse;

import java.util.List;

public interface GradeService {

    GradeResponse create(GradeRequest request);

    GradeResponse update(Long id, GradeRequest request);

    void delete(Long id);

    GradeResponse getById(Long id);

    List<GradeResponse> getBySchoolId(Long schoolId);

    List<GradeResponse> getActiveBySchoolId(Long schoolId);

    List<GradeResponse> getAll();
}

package org.dylan.service;

import org.dylan.dto.request.ClassRequest;
import org.dylan.dto.response.ClassResponse;

import java.util.List;

public interface ClassService {

    ClassResponse create(ClassRequest request);

    ClassResponse update(Long id, ClassRequest request);

    void delete(Long id);

    ClassResponse getById(Long id);

    List<ClassResponse> getByGradeId(Long gradeId);

    List<ClassResponse> getActiveByGradeId(Long gradeId);

    List<ClassResponse> getBySchoolId(Long schoolId);

    List<ClassResponse> getAll();

    void updateStudentCount(Long classId);
}

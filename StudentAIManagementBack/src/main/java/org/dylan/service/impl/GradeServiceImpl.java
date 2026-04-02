package org.dylan.service.impl;

import lombok.RequiredArgsConstructor;
import org.dylan.dto.request.GradeRequest;
import org.dylan.dto.response.GradeResponse;
import org.dylan.entity.Grade;
import org.dylan.entity.School;
import org.dylan.repository.ClassRepository;
import org.dylan.repository.GradeRepository;
import org.dylan.repository.SchoolRepository;
import org.dylan.service.GradeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GradeServiceImpl implements GradeService {

    private final GradeRepository gradeRepository;
    private final SchoolRepository schoolRepository;
    private final ClassRepository classRepository;

    @Override
    @Transactional
    public GradeResponse create(GradeRequest request) {
        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> new IllegalArgumentException("学校不存在: " + request.getSchoolId()));

        if (gradeRepository.existsBySchoolIdAndName(request.getSchoolId(), request.getName())) {
            throw new IllegalArgumentException("该学校下年级名称已存在: " + request.getName());
        }

        Grade grade = new Grade();
        grade.setSchool(school);
        copyRequestToEntity(request, grade);
        return GradeResponse.from(gradeRepository.save(grade));
    }

    @Override
    @Transactional
    public GradeResponse update(Long id, GradeRequest request) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("年级不存在: " + id));

        if (StringUtils.hasText(request.getName()) && !request.getName().equals(grade.getName())) {
            Long schoolId = request.getSchoolId() != null ? request.getSchoolId() : grade.getSchool().getId();
            if (gradeRepository.existsBySchoolIdAndName(schoolId, request.getName())) {
                throw new IllegalArgumentException("该学校下年级名称已存在: " + request.getName());
            }
        }

        if (request.getSchoolId() != null && !request.getSchoolId().equals(grade.getSchool().getId())) {
            School school = schoolRepository.findById(request.getSchoolId())
                    .orElseThrow(() -> new IllegalArgumentException("学校不存在: " + request.getSchoolId()));
            grade.setSchool(school);
        }

        copyRequestToEntity(request, grade);
        return GradeResponse.from(gradeRepository.save(grade));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("年级不存在: " + id));
        long classCount = gradeRepository.countClassesByGradeId(id);
        if (classCount > 0) {
            throw new IllegalArgumentException("该年级下存在班级，无法删除");
        }
        gradeRepository.delete(grade);
    }

    @Override
    public GradeResponse getById(Long id) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("年级不存在: " + id));
        GradeResponse response = GradeResponse.from(grade);
        response.setClassCount(gradeRepository.countClassesByGradeId(id));
        return response;
    }

    @Override
    public List<GradeResponse> getBySchoolId(Long schoolId) {
        return gradeRepository.findBySchoolIdOrderBySortOrderAsc(schoolId).stream()
                .map(grade -> {
                    GradeResponse response = GradeResponse.from(grade);
                    response.setClassCount(gradeRepository.countClassesByGradeId(grade.getId()));
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<GradeResponse> getActiveBySchoolId(Long schoolId) {
        return gradeRepository.findActiveBySchoolId(schoolId).stream()
                .map(grade -> {
                    GradeResponse response = GradeResponse.from(grade);
                    response.setClassCount(gradeRepository.countClassesByGradeId(grade.getId()));
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<GradeResponse> getAll() {
        return gradeRepository.findAll().stream()
                .map(grade -> {
                    GradeResponse response = GradeResponse.from(grade);
                    response.setClassCount(gradeRepository.countClassesByGradeId(grade.getId()));
                    return response;
                })
                .collect(Collectors.toList());
    }

    private void copyRequestToEntity(GradeRequest request, Grade grade) {
        if (StringUtils.hasText(request.getName())) {
            grade.setName(request.getName());
        }
        if (request.getCode() != null) {
            grade.setCode(request.getCode());
        }
        if (request.getLevel() != null) {
            grade.setLevel(request.getLevel());
        }
        if (request.getYear() != null) {
            grade.setYear(request.getYear());
        }
        if (request.getDescription() != null) {
            grade.setDescription(request.getDescription());
        }
        if (StringUtils.hasText(request.getStatus())) {
            grade.setStatus(request.getStatus());
        }
        if (request.getSortOrder() != null) {
            grade.setSortOrder(request.getSortOrder());
        }
    }
}

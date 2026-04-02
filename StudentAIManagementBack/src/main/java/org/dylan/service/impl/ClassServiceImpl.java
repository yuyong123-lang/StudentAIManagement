package org.dylan.service.impl;

import lombok.RequiredArgsConstructor;
import org.dylan.dto.request.ClassRequest;
import org.dylan.dto.response.ClassResponse;
import org.dylan.entity.ClassEntity;
import org.dylan.entity.Grade;
import org.dylan.entity.School;
import org.dylan.repository.ClassRepository;
import org.dylan.repository.GradeRepository;
import org.dylan.repository.StudentRepository;
import org.dylan.service.ClassService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClassServiceImpl implements ClassService {

    private final ClassRepository classRepository;
    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;

    @Override
    @Transactional
    public ClassResponse create(ClassRequest request) {
        Grade grade = gradeRepository.findById(request.getGradeId())
                .orElseThrow(() -> new IllegalArgumentException("年级不存在: " + request.getGradeId()));

        if (classRepository.existsByGradeIdAndName(request.getGradeId(), request.getName())) {
            throw new IllegalArgumentException("该年级下班级名称已存在: " + request.getName());
        }

        ClassEntity classEntity = new ClassEntity();
        classEntity.setGrade(grade);
        classEntity.setSchool(grade.getSchool());
        copyRequestToEntity(request, classEntity);
        return ClassResponse.from(classRepository.save(classEntity));
    }

    @Override
    @Transactional
    public ClassResponse update(Long id, ClassRequest request) {
        ClassEntity classEntity = classRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("班级不存在: " + id));

        if (StringUtils.hasText(request.getName()) && !request.getName().equals(classEntity.getName())) {
            Long gradeId = request.getGradeId() != null ? request.getGradeId() : classEntity.getGrade().getId();
            if (classRepository.existsByGradeIdAndName(gradeId, request.getName())) {
                throw new IllegalArgumentException("该年级下班级名称已存在: " + request.getName());
            }
        }

        if (request.getGradeId() != null && !request.getGradeId().equals(classEntity.getGrade().getId())) {
            Grade grade = gradeRepository.findById(request.getGradeId())
                    .orElseThrow(() -> new IllegalArgumentException("年级不存在: " + request.getGradeId()));
            classEntity.setGrade(grade);
            classEntity.setSchool(grade.getSchool());
        }

        copyRequestToEntity(request, classEntity);
        return ClassResponse.from(classRepository.save(classEntity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ClassEntity classEntity = classRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("班级不存在: " + id));
        long studentCount = classRepository.countStudentsByClassId(id);
        if (studentCount > 0) {
            throw new IllegalArgumentException("该班级下存在学生，无法删除");
        }
        classRepository.delete(classEntity);
    }

    @Override
    public ClassResponse getById(Long id) {
        ClassEntity classEntity = classRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("班级不存在: " + id));
        return ClassResponse.from(classEntity);
    }

    @Override
    public List<ClassResponse> getByGradeId(Long gradeId) {
        return classRepository.findByGradeIdOrderBySortOrderAsc(gradeId).stream()
                .map(ClassResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClassResponse> getActiveByGradeId(Long gradeId) {
        return classRepository.findActiveByGradeId(gradeId).stream()
                .map(ClassResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClassResponse> getBySchoolId(Long schoolId) {
        return classRepository.findBySchoolIdOrderBySortOrderAsc(schoolId).stream()
                .map(ClassResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClassResponse> getAll() {
        return classRepository.findAll().stream()
                .map(ClassResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateStudentCount(Long classId) {
        classRepository.updateStudentCount(classId);
    }

    private void copyRequestToEntity(ClassRequest request, ClassEntity classEntity) {
        if (StringUtils.hasText(request.getName())) {
            classEntity.setName(request.getName());
        }
        if (request.getCode() != null) {
            classEntity.setCode(request.getCode());
        }
        if (request.getClassroom() != null) {
            classEntity.setClassroom(request.getClassroom());
        }
        if (request.getCapacity() != null) {
            classEntity.setCapacity(request.getCapacity());
        }
        if (request.getHeadTeacher() != null) {
            classEntity.setHeadTeacher(request.getHeadTeacher());
        }
        if (request.getDescription() != null) {
            classEntity.setDescription(request.getDescription());
        }
        if (StringUtils.hasText(request.getStatus())) {
            classEntity.setStatus(request.getStatus());
        }
        if (request.getSortOrder() != null) {
            classEntity.setSortOrder(request.getSortOrder());
        }
    }
}

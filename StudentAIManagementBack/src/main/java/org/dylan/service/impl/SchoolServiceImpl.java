package org.dylan.service.impl;

import lombok.RequiredArgsConstructor;
import org.dylan.dto.request.SchoolRequest;
import org.dylan.dto.response.ClassResponse;
import org.dylan.dto.response.GradeResponse;
import org.dylan.dto.response.OrgTreeResponse;
import org.dylan.dto.response.SchoolResponse;
import org.dylan.entity.ClassEntity;
import org.dylan.entity.Grade;
import org.dylan.entity.School;
import org.dylan.repository.ClassRepository;
import org.dylan.repository.GradeRepository;
import org.dylan.repository.SchoolRepository;
import org.dylan.repository.StudentRepository;
import org.dylan.service.ClassService;
import org.dylan.service.GradeService;
import org.dylan.service.SchoolService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SchoolServiceImpl implements SchoolService {

    private final SchoolRepository schoolRepository;
    private final GradeRepository gradeRepository;
    private final ClassRepository classRepository;
    private final StudentRepository studentRepository;

    @Override
    @Transactional
    public SchoolResponse create(SchoolRequest request) {
        if (StringUtils.hasText(request.getCode()) && schoolRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("学校代码已存在: " + request.getCode());
        }
        School school = new School();
        copyRequestToEntity(request, school);
        return SchoolResponse.from(schoolRepository.save(school));
    }

    @Override
    @Transactional
    public SchoolResponse update(Long id, SchoolRequest request) {
        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("学校不存在: " + id));
        if (StringUtils.hasText(request.getCode()) && !request.getCode().equals(school.getCode())) {
            if (schoolRepository.existsByCode(request.getCode())) {
                throw new IllegalArgumentException("学校代码已存在: " + request.getCode());
            }
        }
        copyRequestToEntity(request, school);
        return SchoolResponse.from(schoolRepository.save(school));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("学校不存在: " + id));
        long gradeCount = schoolRepository.countGradesBySchoolId(id);
        if (gradeCount > 0) {
            throw new IllegalArgumentException("该学校下存在年级，无法删除");
        }
        schoolRepository.delete(school);
    }

    @Override
    public SchoolResponse getById(Long id) {
        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("学校不存在: " + id));
        SchoolResponse response = SchoolResponse.from(school);
        response.setGradeCount(schoolRepository.countGradesBySchoolId(id));
        return response;
    }

    @Override
    public List<SchoolResponse> getAll() {
        return schoolRepository.findAll().stream()
                .map(school -> {
                    SchoolResponse response = SchoolResponse.from(school);
                    response.setGradeCount(schoolRepository.countGradesBySchoolId(school.getId()));
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<SchoolResponse> getAllActive() {
        return schoolRepository.findAllActive().stream()
                .map(school -> {
                    SchoolResponse response = SchoolResponse.from(school);
                    response.setGradeCount(schoolRepository.countGradesBySchoolId(school.getId()));
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Override
    public OrgTreeResponse getOrgTree() {
        List<School> schools = schoolRepository.findAllActive();
        OrgTreeResponse root = new OrgTreeResponse();
        root.setLabel("组织架构");
        root.setType("root");
        root.setChildren(new ArrayList<>());

        for (School school : schools) {
            OrgTreeResponse schoolNode = new OrgTreeResponse();
            schoolNode.setId(school.getId());
            schoolNode.setLabel(school.getName());
            schoolNode.setType("school");
            schoolNode.setCode(school.getCode());
            schoolNode.setStatus(school.getStatus());
            schoolNode.setSortOrder(school.getSortOrder());
            schoolNode.setChildren(new ArrayList<>());

            List<Grade> grades = gradeRepository.findActiveBySchoolId(school.getId());
            for (Grade grade : grades) {
                OrgTreeResponse gradeNode = new OrgTreeResponse();
                gradeNode.setId(grade.getId());
                gradeNode.setLabel(grade.getName());
                gradeNode.setType("grade");
                gradeNode.setParentId(school.getId());
                gradeNode.setCode(grade.getCode());
                gradeNode.setStatus(grade.getStatus());
                gradeNode.setSortOrder(grade.getSortOrder());
                gradeNode.setChildren(new ArrayList<>());

                List<ClassEntity> classes = classRepository.findActiveByGradeId(grade.getId());
                for (ClassEntity classEntity : classes) {
                    OrgTreeResponse classNode = new OrgTreeResponse();
                    classNode.setId(classEntity.getId());
                    classNode.setLabel(classEntity.getName());
                    classNode.setType("class");
                    classNode.setParentId(grade.getId());
                    classNode.setCode(classEntity.getCode());
                    classNode.setStatus(classEntity.getStatus());
                    classNode.setSortOrder(classEntity.getSortOrder());
                    classNode.setHeadTeacher(classEntity.getHeadTeacher());
                    classNode.setCapacity(classEntity.getCapacity());
                    classNode.setCurrentCount(classEntity.getCurrentCount());
                    classNode.setStudentCount(classEntity.getCurrentCount());
                    gradeNode.getChildren().add(classNode);
                }
                schoolNode.getChildren().add(gradeNode);
            }
            root.getChildren().add(schoolNode);
        }
        return root;
    }

    private void copyRequestToEntity(SchoolRequest request, School school) {
        if (StringUtils.hasText(request.getName())) {
            school.setName(request.getName());
        }
        if (request.getCode() != null) {
            school.setCode(request.getCode());
        }
        if (request.getType() != null) {
            school.setType(request.getType());
        }
        if (request.getAddress() != null) {
            school.setAddress(request.getAddress());
        }
        if (request.getContactPhone() != null) {
            school.setContactPhone(request.getContactPhone());
        }
        if (request.getDescription() != null) {
            school.setDescription(request.getDescription());
        }
        if (StringUtils.hasText(request.getStatus())) {
            school.setStatus(request.getStatus());
        }
        if (request.getSortOrder() != null) {
            school.setSortOrder(request.getSortOrder());
        }
    }
}

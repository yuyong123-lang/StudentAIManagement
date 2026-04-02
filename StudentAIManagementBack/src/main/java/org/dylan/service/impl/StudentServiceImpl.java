package org.dylan.service.impl;

import lombok.RequiredArgsConstructor;
import org.dylan.common.result.PageResult;
import org.dylan.dto.request.StudentQueryRequest;
import org.dylan.dto.request.StudentRequest;
import org.dylan.dto.response.StudentResponse;
import org.dylan.entity.Student;
import org.dylan.repository.StudentRepository;
import org.dylan.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 学生服务实现类
 */
@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    @Override
    @Transactional
    public StudentResponse create(StudentRequest request) {
        // 检查学号是否已存在
        if (studentRepository.existsByStudentNo(request.getStudentNo())) {
            throw new IllegalArgumentException("学号已存在: " + request.getStudentNo());
        }

        Student student = new Student();
        copyRequestToEntity(request, student);

        // 默认状态
        if (!StringUtils.hasText(student.getStatus())) {
            student.setStatus("STUDYING");
        }

        Student saved = studentRepository.save(student);
        return StudentResponse.from(saved);
    }

    @Override
    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在: " + id));

        // 如果修改了学号，检查新学号是否已存在
        if (StringUtils.hasText(request.getStudentNo())
                && !request.getStudentNo().equals(student.getStudentNo())) {
            if (studentRepository.existsByStudentNo(request.getStudentNo())) {
                throw new IllegalArgumentException("学号已存在: " + request.getStudentNo());
            }
        }

        copyRequestToEntity(request, student);
        Student saved = studentRepository.save(student);
        return StudentResponse.from(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new IllegalArgumentException("学生不存在: " + id);
        }
        studentRepository.deleteById(id);
    }

    @Override
    public StudentResponse getById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在: " + id));
        return StudentResponse.from(student);
    }

    @Override
    public StudentResponse getByStudentNo(String studentNo) {
        Student student = studentRepository.findByStudentNo(studentNo)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在: " + studentNo));
        return StudentResponse.from(student);
    }

    @Override
    public PageResult<StudentResponse> query(StudentQueryRequest request) {
        PageRequest pageRequest = PageRequest.of(
                request.getPageNum() - 1,
                request.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        Page<Student> page = studentRepository.search(
                request.getKeyword(),
                request.getClassName(),
                request.getGrade(),
                request.getStatus(),
                request.getClassId(),
                pageRequest
        );

        Page<StudentResponse> responsePage = page.map(StudentResponse::from);
        return PageResult.of(responsePage);
    }

    @Override
    public List<String> getAllGrades() {
        return studentRepository.findAll().stream()
                .map(Student::getGrade)
                .filter(StringUtils::hasText)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getAllClasses() {
        return studentRepository.findAll().stream()
                .map(Student::getClassName)
                .filter(StringUtils::hasText)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // 总数
        stats.put("total", studentRepository.count());

        // 按年级统计
        Map<String, Long> gradeCount = new HashMap<>();
        studentRepository.countByGrade().forEach(row -> {
            gradeCount.put((String) row[0], (Long) row[1]);
        });
        stats.put("gradeCount", gradeCount);

        // 按班级统计
        Map<String, Long> classCount = new HashMap<>();
        studentRepository.countByClassName().forEach(row -> {
            classCount.put((String) row[0], (Long) row[1]);
        });
        stats.put("classCount", classCount);

        // 按状态统计
        Map<String, Long> statusCount = new HashMap<>();
        statusCount.put("STUDYING", (long) studentRepository.findByStatus("STUDYING").size());
        statusCount.put("SUSPENSION", (long) studentRepository.findByStatus("SUSPENSION").size());
        statusCount.put("GRADUATED", (long) studentRepository.findByStatus("GRADUATED").size());
        stats.put("statusCount", statusCount);

        return stats;
    }

    @Override
    @Transactional
    public List<StudentResponse> batchCreate(List<StudentRequest> requests) {
        return requests.stream()
                .map(this::create)
                .collect(Collectors.toList());
    }

    @Override
    public Student getEntityById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在: " + id));
    }

    @Override
    @Transactional
    public Student saveEntity(Student student) {
        return studentRepository.save(student);
    }

    /**
     * 复制请求属性到实体
     */
    private void copyRequestToEntity(StudentRequest request, Student student) {
        if (StringUtils.hasText(request.getStudentNo())) {
            student.setStudentNo(request.getStudentNo());
        }
        if (StringUtils.hasText(request.getName())) {
            student.setName(request.getName());
        }
        if (StringUtils.hasText(request.getGender())) {
            student.setGender(request.getGender());
        }
        if (request.getBirthDate() != null) {
            student.setBirthDate(request.getBirthDate());
        }
        if (StringUtils.hasText(request.getPhone())) {
            student.setPhone(request.getPhone());
        }
        if (StringUtils.hasText(request.getEmail())) {
            student.setEmail(request.getEmail());
        }
        if (StringUtils.hasText(request.getClassName())) {
            student.setClassName(request.getClassName());
        }
        if (StringUtils.hasText(request.getGrade())) {
            student.setGrade(request.getGrade());
        }
        if (request.getClassId() != null) {
            student.setClassId(request.getClassId());
        }
        if (StringUtils.hasText(request.getMajor())) {
            student.setMajor(request.getMajor());
        }
        if (StringUtils.hasText(request.getDepartment())) {
            student.setDepartment(request.getDepartment());
        }
        if (StringUtils.hasText(request.getAddress())) {
            student.setAddress(request.getAddress());
        }
        if (StringUtils.hasText(request.getStatus())) {
            student.setStatus(request.getStatus());
        }
        if (request.getEnrollmentDate() != null) {
            student.setEnrollmentDate(request.getEnrollmentDate());
        }
        if (request.getRemark() != null) {
            student.setRemark(request.getRemark());
        }
    }
}

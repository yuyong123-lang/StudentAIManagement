package org.dylan.service.impl;

import lombok.RequiredArgsConstructor;
import org.dylan.common.result.PageResult;
import org.dylan.dto.request.StudentCourseRequest;
import org.dylan.dto.response.StudentCourseResponse;
import org.dylan.entity.Course;
import org.dylan.entity.Student;
import org.dylan.entity.StudentCourse;
import org.dylan.repository.CourseRepository;
import org.dylan.repository.StudentCourseRepository;
import org.dylan.repository.StudentRepository;
import org.dylan.service.CourseService;
import org.dylan.service.StudentCourseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 学生选课服务实现
 */
@Service
@RequiredArgsConstructor
public class StudentCourseServiceImpl implements StudentCourseService {

    private final StudentCourseRepository studentCourseRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final CourseService courseService;

    @Override
    @Transactional
    public StudentCourseResponse selectCourse(StudentCourseRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new RuntimeException("学生不存在: " + request.getStudentId()));

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("课程不存在: " + request.getCourseId()));

        // 检查课程是否开放选课
        if (!"OPEN".equals(course.getStatus())) {
            throw new RuntimeException("该课程未开放选课");
        }

        // 检查是否已选
        if (hasSelectedCourse(request.getStudentId(), request.getCourseId())) {
            throw new RuntimeException("已选择该课程，请勿重复选课");
        }

        // 检查是否满足年级要求
        if (course.getGradeRequirement() != null && !course.getGradeRequirement().isEmpty()) {
            if (!course.getGradeRequirement().contains(student.getGrade())) {
                throw new RuntimeException("该课程仅限 " + course.getGradeRequirement() + " 年级学生选修");
            }
        }

        // 检查是否满足专业要求
        if (course.getMajorRequirement() != null && !course.getMajorRequirement().isEmpty()) {
            if (student.getMajor() == null || !course.getMajorRequirement().contains(student.getMajor())) {
                throw new RuntimeException("该课程仅限 " + course.getMajorRequirement() + " 专业学生选修");
            }
        }

        // 检查课程容量
        if (course.getCurrentStudents() >= course.getMaxStudents()) {
            throw new RuntimeException("该课程已满，无法选课");
        }

        StudentCourse studentCourse = new StudentCourse();
        studentCourse.setStudent(student);
        studentCourse.setCourse(course);
        studentCourse.setSemester(course.getSemester());
        studentCourse.setStatus("SELECTED");
        studentCourse.setSelectType(request.getSelectType() != null ? request.getSelectType() : "NORMAL");
        studentCourse.setSelectTime(LocalDateTime.now());
        if (request.getRemark() != null) {
            studentCourse.setRemark(request.getRemark());
        }

        studentCourse = studentCourseRepository.save(studentCourse);

        // 更新课程当前选课人数
        course.setCurrentStudents(course.getCurrentStudents() + 1);
        courseRepository.save(course);

        return toResponse(studentCourse);
    }

    @Override
    @Transactional
    public List<StudentCourseResponse> batchSelectCourse(Long studentId, List<Long> courseIds, String selectType) {
        return courseIds.stream()
                .map(courseId -> {
                    StudentCourseRequest request = new StudentCourseRequest();
                    request.setStudentId(studentId);
                    request.setCourseId(courseId);
                    request.setSelectType(selectType);
                    return selectCourse(request);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void dropCourse(Long id) {
        StudentCourse studentCourse = studentCourseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("选课记录不存在: " + id));

        if (!"SELECTED".equals(studentCourse.getStatus())) {
            throw new RuntimeException("该课程已退选或已完成，无法退课");
        }

        studentCourse.setStatus("DROPPED");
        studentCourse.setDropTime(LocalDateTime.now());
        studentCourseRepository.save(studentCourse);

        // 更新课程当前选课人数
        Course course = studentCourse.getCourse();
        course.setCurrentStudents(Math.max(0, course.getCurrentStudents() - 1));
        courseRepository.save(course);
    }

    @Override
    @Transactional
    public void dropCourseByStudentAndCourse(Long studentId, Long courseId) {
        StudentCourse studentCourse = studentCourseRepository.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new RuntimeException("选课记录不存在"));
        dropCourse(studentCourse.getId());
    }

    @Override
    public StudentCourseResponse getById(Long id) {
        StudentCourse studentCourse = studentCourseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("选课记录不存在: " + id));
        return toResponse(studentCourse);
    }

    @Override
    public PageResult<StudentCourseResponse> queryByStudentId(Long studentId, String semester,
                                                               String status, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "selectTime"));
        Page<StudentCourse> scPage;

        if (semester != null && status != null) {
            scPage = studentCourseRepository.searchStudentCourses(studentId, null, semester, status, null, pageRequest);
        } else if (status != null) {
            scPage = studentCourseRepository.searchStudentCourses(studentId, null, null, status, null, pageRequest);
        } else {
            scPage = studentCourseRepository.findByStudentId(studentId, pageRequest);
        }

        List<StudentCourseResponse> responses = scPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return PageResult.of(responses, scPage.getTotalElements(), page, size, scPage.getTotalPages());
    }

    @Override
    public PageResult<StudentCourseResponse> queryByCourseId(Long courseId, String status,
                                                              int page, int size) {
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "selectTime"));
        Page<StudentCourse> scPage;

        if (status != null) {
            scPage = studentCourseRepository.searchStudentCourses(null, courseId, null, status, null, pageRequest);
        } else {
            scPage = studentCourseRepository.findByCourseId(courseId, pageRequest);
        }

        List<StudentCourseResponse> responses = scPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return PageResult.of(responses, scPage.getTotalElements(), page, size, scPage.getTotalPages());
    }

    @Override
    public PageResult<StudentCourseResponse> query(Long studentId, Long courseId, String semester,
                                                    String status, String keyword, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "selectTime"));
        Page<StudentCourse> scPage = studentCourseRepository.searchStudentCourses(
                studentId, courseId, semester, status, keyword, pageRequest);

        List<StudentCourseResponse> responses = scPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return PageResult.of(responses, scPage.getTotalElements(), page, size, scPage.getTotalPages());
    }

    @Override
    public boolean hasSelectedCourse(Long studentId, Long courseId) {
        return studentCourseRepository.existsByStudentIdAndCourseIdAndStatusSelected(studentId, courseId);
    }

    @Override
    public List<StudentCourseResponse> getStudentSemesterCourses(Long studentId, String semester) {
        return studentCourseRepository.findByStudentIdAndSemester(studentId, semester).stream()
                .filter(sc -> "SELECTED".equals(sc.getStatus()))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Double getStudentSemesterCredits(Long studentId, String semester) {
        Double credits = studentCourseRepository.sumCreditByStudentIdAndSemester(studentId, semester);
        return credits != null ? credits : 0.0;
    }

    @Override
    @Transactional
    public StudentCourseResponse updateScore(Long id, Double usualScore, Double examScore) {
        StudentCourse studentCourse = studentCourseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("选课记录不存在: " + id));

        if (usualScore != null) {
            studentCourse.setUsualScore(BigDecimal.valueOf(usualScore).setScale(2, RoundingMode.HALF_UP));
        }
        if (examScore != null) {
            studentCourse.setExamScore(BigDecimal.valueOf(examScore).setScale(2, RoundingMode.HALF_UP));
        }

        // 计算总评成绩 (平时30% + 期末70%)
        if (studentCourse.getUsualScore() != null && studentCourse.getExamScore() != null) {
            BigDecimal total = studentCourse.getUsualScore().multiply(BigDecimal.valueOf(0.3))
                    .add(studentCourse.getExamScore().multiply(BigDecimal.valueOf(0.7)))
                    .setScale(2, RoundingMode.HALF_UP);
            studentCourse.setTotalScore(total);

            // 计算绩点
            BigDecimal gradePoint = calculateGradePoint(total);
            studentCourse.setGradePoint(gradePoint);

            // 判断是否通过 (60分及格)
            studentCourse.setIsPassed(total.compareTo(BigDecimal.valueOf(60)) >= 0);
        }

        studentCourse = studentCourseRepository.save(studentCourse);
        return toResponse(studentCourse);
    }

    @Override
    public Map<String, Object> getStatistics(Long studentId) {
        Map<String, Object> stats = new HashMap<>();

        // 获取所有选课记录
        List<StudentCourse> allCourses = studentCourseRepository.findByStudentId(studentId);

        // 统计
        long totalCourses = allCourses.stream().filter(sc -> "SELECTED".equals(sc.getStatus())).count();
        long completedCourses = allCourses.stream().filter(sc -> "COMPLETED".equals(sc.getStatus())).count();
        long passedCourses = allCourses.stream()
                .filter(sc -> sc.getIsPassed() != null && sc.getIsPassed())
                .count();

        // 计算总学分
        double totalCredits = allCourses.stream()
                .filter(sc -> "SELECTED".equals(sc.getStatus()) || "COMPLETED".equals(sc.getStatus()))
                .mapToDouble(sc -> sc.getCourse().getCredit().doubleValue())
                .sum();

        // 计算平均绩点
        double avgGradePoint = allCourses.stream()
                .filter(sc -> sc.getGradePoint() != null)
                .mapToDouble(sc -> sc.getGradePoint().doubleValue())
                .average()
                .orElse(0.0);

        stats.put("totalCourses", totalCourses);
        stats.put("completedCourses", completedCourses);
        stats.put("passedCourses", passedCourses);
        stats.put("totalCredits", totalCredits);
        stats.put("avgGradePoint", Math.round(avgGradePoint * 100.0) / 100.0);

        return stats;
    }

    @Override
    public StudentCourse getEntityById(Long id) {
        return studentCourseRepository.findById(id).orElse(null);
    }

    private BigDecimal calculateGradePoint(BigDecimal score) {
        double s = score.doubleValue();
        double gp;
        if (s >= 90) gp = 4.0;
        else if (s >= 85) gp = 3.7;
        else if (s >= 82) gp = 3.3;
        else if (s >= 78) gp = 3.0;
        else if (s >= 75) gp = 2.7;
        else if (s >= 72) gp = 2.3;
        else if (s >= 68) gp = 2.0;
        else if (s >= 64) gp = 1.5;
        else if (s >= 60) gp = 1.0;
        else gp = 0.0;
        return BigDecimal.valueOf(gp).setScale(2, RoundingMode.HALF_UP);
    }

    private StudentCourseResponse toResponse(StudentCourse sc) {
        StudentCourseResponse response = new StudentCourseResponse();
        response.setId(sc.getId());
        response.setStudentId(sc.getStudent().getId());
        response.setStudentNo(sc.getStudent().getStudentNo());
        response.setStudentName(sc.getStudent().getName());
        response.setClassName(sc.getStudent().getClassName());
        response.setCourseId(sc.getCourse().getId());
        response.setCourseCode(sc.getCourse().getCourseCode());
        response.setCourseName(sc.getCourse().getCourseName());
        response.setCredit(sc.getCourse().getCredit());
        response.setCourseType(sc.getCourse().getCourseType());
        response.setTeacher(sc.getCourse().getTeacher());
        response.setSemester(sc.getSemester());
        response.setStatus(sc.getStatus());
        response.setSelectType(sc.getSelectType());
        response.setUsualScore(sc.getUsualScore());
        response.setExamScore(sc.getExamScore());
        response.setTotalScore(sc.getTotalScore());
        response.setGradePoint(sc.getGradePoint());
        response.setIsPassed(sc.getIsPassed());
        response.setSelectTime(sc.getSelectTime());
        response.setDropTime(sc.getDropTime());
        response.setRemark(sc.getRemark());
        response.setCreateTime(sc.getCreateTime());
        response.setUpdateTime(sc.getUpdateTime());
        return response;
    }
}

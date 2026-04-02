package org.dylan.service.impl;

import lombok.RequiredArgsConstructor;
import org.dylan.common.result.PageResult;
import org.dylan.dto.request.CourseRequest;
import org.dylan.dto.response.CourseResponse;
import org.dylan.dto.response.CourseScheduleResponse;
import org.dylan.entity.Course;
import org.dylan.repository.CourseRepository;
import org.dylan.service.CourseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 课程服务实现
 */
@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;

    @Override
    @Transactional
    public CourseResponse create(CourseRequest request) {
        if (courseRepository.existsByCourseCode(request.getCourseCode())) {
            throw new RuntimeException("课程代码已存在: " + request.getCourseCode());
        }

        Course course = new Course();
        copyProperties(request, course);
        course = courseRepository.save(course);
        return toResponse(course);
    }

    @Override
    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("课程不存在: " + id));

        // 如果修改了课程代码，检查是否重复
        if (!course.getCourseCode().equals(request.getCourseCode())) {
            if (courseRepository.existsByCourseCode(request.getCourseCode())) {
                throw new RuntimeException("课程代码已存在: " + request.getCourseCode());
            }
        }

        copyProperties(request, course);
        course = courseRepository.save(course);
        return toResponse(course);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new RuntimeException("课程不存在: " + id);
        }
        courseRepository.deleteById(id);
    }

    @Override
    public CourseResponse getById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("课程不存在: " + id));
        return toResponse(course);
    }

    @Override
    public CourseResponse getByCourseCode(String courseCode) {
        Course course = courseRepository.findByCourseCode(courseCode)
                .orElseThrow(() -> new RuntimeException("课程不存在: " + courseCode));
        return toResponse(course);
    }

    @Override
    public PageResult<CourseResponse> query(String keyword, String courseType, String department,
                                            String semester, String status, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Course> coursePage = courseRepository.searchCourses(keyword, courseType, department, semester, status, pageRequest);

        List<CourseResponse> responses = coursePage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return PageResult.of(responses, coursePage.getTotalElements(), page, size, coursePage.getTotalPages());
    }

    @Override
    public List<String> getAllDepartments() {
        return courseRepository.findAllDepartments();
    }

    @Override
    public List<String> getAllSemesters() {
        return courseRepository.findAllSemesters();
    }

    @Override
    public List<String> getAllTeachers() {
        return courseRepository.findAllTeachers();
    }

    @Override
    public List<CourseResponse> getAvailableCourses() {
        return courseRepository.findAvailableCourses().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", courseRepository.count());
        stats.put("open", courseRepository.countByStatus("OPEN"));
        stats.put("closed", courseRepository.countByStatus("CLOSED"));
        stats.put("departments", courseRepository.findAllDepartments().size());
        stats.put("teachers", courseRepository.findAllTeachers().size());
        return stats;
    }

    @Override
    @Transactional
    public void updateCurrentStudents(Long courseId) {
        courseRepository.findById(courseId).ifPresent(course -> {
            course.setCurrentStudents(course.getStudentCourses() != null ?
                    (int) course.getStudentCourses().stream()
                            .filter(sc -> "SELECTED".equals(sc.getStatus()))
                            .count() : 0);
            courseRepository.save(course);
        });
    }

    @Override
    public Course getEntityById(Long id) {
        return courseRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Course saveEntity(Course course) {
        return courseRepository.save(course);
    }

    private void copyProperties(CourseRequest request, Course course) {
        if (request.getCourseCode() != null) course.setCourseCode(request.getCourseCode());
        if (request.getCourseName() != null) course.setCourseName(request.getCourseName());
        if (request.getDescription() != null) course.setDescription(request.getDescription());
        if (request.getCredit() != null) course.setCredit(request.getCredit());
        if (request.getHours() != null) course.setHours(request.getHours());
        if (request.getCourseType() != null) course.setCourseType(request.getCourseType());
        if (request.getDepartment() != null) course.setDepartment(request.getDepartment());
        if (request.getTeacher() != null) course.setTeacher(request.getTeacher());
        if (request.getMaxStudents() != null) course.setMaxStudents(request.getMaxStudents());
        if (request.getSemester() != null) course.setSemester(request.getSemester());
        if (request.getGradeRequirement() != null) course.setGradeRequirement(request.getGradeRequirement());
        if (request.getMajorRequirement() != null) course.setMajorRequirement(request.getMajorRequirement());
        if (request.getStatus() != null) course.setStatus(request.getStatus());
        if (request.getRemark() != null) course.setRemark(request.getRemark());
    }

    private CourseResponse toResponse(Course course) {
        CourseResponse response = new CourseResponse();
        response.setId(course.getId());
        response.setCourseCode(course.getCourseCode());
        response.setCourseName(course.getCourseName());
        response.setDescription(course.getDescription());
        response.setCredit(course.getCredit());
        response.setHours(course.getHours());
        response.setCourseType(course.getCourseType());
        response.setDepartment(course.getDepartment());
        response.setTeacher(course.getTeacher());
        response.setMaxStudents(course.getMaxStudents());
        response.setCurrentStudents(course.getCurrentStudents());
        response.setAvailableSlots(course.getMaxStudents() - course.getCurrentStudents());
        response.setSemester(course.getSemester());
        response.setGradeRequirement(course.getGradeRequirement());
        response.setMajorRequirement(course.getMajorRequirement());
        response.setStatus(course.getStatus());
        response.setRemark(course.getRemark());
        response.setCreateTime(course.getCreateTime());
        response.setUpdateTime(course.getUpdateTime());
        return response;
    }
}

package org.dylan.service.impl;

import lombok.RequiredArgsConstructor;
import org.dylan.dto.request.CourseScheduleRequest;
import org.dylan.dto.response.CourseScheduleResponse;
import org.dylan.entity.Course;
import org.dylan.entity.CourseSchedule;
import org.dylan.repository.CourseRepository;
import org.dylan.repository.CourseScheduleRepository;
import org.dylan.service.CourseScheduleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程安排服务实现
 */
@Service
@RequiredArgsConstructor
public class CourseScheduleServiceImpl implements CourseScheduleService {

    private final CourseScheduleRepository scheduleRepository;
    private final CourseRepository courseRepository;

    private static final String[] DAY_NAMES = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    @Override
    @Transactional
    public CourseScheduleResponse create(CourseScheduleRequest request) {
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("课程不存在: " + request.getCourseId()));

        // 检查教室冲突
        if (isClassroomOccupied(request.getClassroom(), request.getDayOfWeek(),
                request.getStartSection(), request.getEndSection(), null)) {
            throw new RuntimeException("该时间段教室已被占用: " + request.getClassroom());
        }

        CourseSchedule schedule = new CourseSchedule();
        copyProperties(request, schedule, course);
        schedule = scheduleRepository.save(schedule);
        return toResponse(schedule);
    }

    @Override
    @Transactional
    public List<CourseScheduleResponse> batchCreate(Long courseId, List<CourseScheduleRequest> requests) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("课程不存在: " + courseId));

        // 先删除旧的安排
        scheduleRepository.deleteByCourseId(courseId);

        // 创建新的安排
        List<CourseSchedule> schedules = requests.stream()
                .map(request -> {
                    CourseSchedule schedule = new CourseSchedule();
                    copyProperties(request, schedule, course);
                    return schedule;
                })
                .collect(Collectors.toList());

        schedules = scheduleRepository.saveAll(schedules);
        return schedules.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CourseScheduleResponse update(Long id, CourseScheduleRequest request) {
        CourseSchedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("课程安排不存在: " + id));

        Course course = schedule.getCourse();
        if (request.getCourseId() != null && !request.getCourseId().equals(course.getId())) {
            course = courseRepository.findById(request.getCourseId())
                    .orElseThrow(() -> new RuntimeException("课程不存在: " + request.getCourseId()));
        }

        // 检查教室冲突
        if (isClassroomOccupied(request.getClassroom(), request.getDayOfWeek(),
                request.getStartSection(), request.getEndSection(), id)) {
            throw new RuntimeException("该时间段教室已被占用: " + request.getClassroom());
        }

        copyProperties(request, schedule, course);
        schedule = scheduleRepository.save(schedule);
        return toResponse(schedule);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!scheduleRepository.existsById(id)) {
            throw new RuntimeException("课程安排不存在: " + id);
        }
        scheduleRepository.deleteById(id);
    }

    @Override
    public List<CourseScheduleResponse> getByCourseId(Long courseId) {
        return scheduleRepository.findByCourseId(courseId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CourseScheduleResponse getById(Long id) {
        CourseSchedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("课程安排不存在: " + id));
        return toResponse(schedule);
    }

    @Override
    public boolean isClassroomOccupied(String classroom, Integer dayOfWeek, Integer startSection,
                                        Integer endSection, Long excludeId) {
        if (classroom == null || classroom.isEmpty()) {
            return false;
        }
        if (excludeId != null) {
            return scheduleRepository.isClassroomOccupied(classroom, dayOfWeek, startSection, endSection, excludeId);
        } else {
            return scheduleRepository.isClassroomOccupiedForNew(classroom, dayOfWeek, startSection, endSection);
        }
    }

    @Override
    public List<String> getAllBuildings() {
        return scheduleRepository.findAllBuildings();
    }

    @Override
    public List<String> getAllClassrooms() {
        return scheduleRepository.findAllClassrooms();
    }

    @Override
    public CourseSchedule getEntityById(Long id) {
        return scheduleRepository.findById(id).orElse(null);
    }

    private void copyProperties(CourseScheduleRequest request, CourseSchedule schedule, Course course) {
        schedule.setCourse(course);
        if (request.getDayOfWeek() != null) schedule.setDayOfWeek(request.getDayOfWeek());
        if (request.getStartSection() != null) schedule.setStartSection(request.getStartSection());
        if (request.getEndSection() != null) schedule.setEndSection(request.getEndSection());
        if (request.getStartTime() != null) schedule.setStartTime(request.getStartTime());
        if (request.getEndTime() != null) schedule.setEndTime(request.getEndTime());
        if (request.getClassroom() != null) schedule.setClassroom(request.getClassroom());
        if (request.getBuilding() != null) schedule.setBuilding(request.getBuilding());
        if (request.getStartWeek() != null) schedule.setStartWeek(request.getStartWeek());
        if (request.getEndWeek() != null) schedule.setEndWeek(request.getEndWeek());
        if (request.getWeekType() != null) schedule.setWeekType(request.getWeekType());
        if (request.getStartDate() != null) schedule.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) schedule.setEndDate(request.getEndDate());
        if (request.getRemark() != null) schedule.setRemark(request.getRemark());
    }

    private CourseScheduleResponse toResponse(CourseSchedule schedule) {
        CourseScheduleResponse response = new CourseScheduleResponse();
        response.setId(schedule.getId());
        response.setCourseId(schedule.getCourse().getId());
        response.setCourseCode(schedule.getCourse().getCourseCode());
        response.setCourseName(schedule.getCourse().getCourseName());
        response.setDayOfWeek(schedule.getDayOfWeek());
        response.setDayOfWeekName(DAY_NAMES[schedule.getDayOfWeek()]);
        response.setStartSection(schedule.getStartSection());
        response.setEndSection(schedule.getEndSection());
        response.setStartTime(schedule.getStartTime());
        response.setEndTime(schedule.getEndTime());
        response.setClassroom(schedule.getClassroom());
        response.setBuilding(schedule.getBuilding());
        response.setStartWeek(schedule.getStartWeek());
        response.setEndWeek(schedule.getEndWeek());
        response.setWeekType(schedule.getWeekType());
        response.setStartDate(schedule.getStartDate());
        response.setEndDate(schedule.getEndDate());
        response.setRemark(schedule.getRemark());
        response.setCreateTime(schedule.getCreateTime());
        response.setUpdateTime(schedule.getUpdateTime());
        return response;
    }
}

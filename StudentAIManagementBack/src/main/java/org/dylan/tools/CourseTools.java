package org.dylan.tools;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dylan.dto.request.CourseRequest;
import org.dylan.dto.request.CourseScheduleRequest;
import org.dylan.dto.request.StudentCourseRequest;
import org.dylan.dto.response.CourseResponse;
import org.dylan.dto.response.CourseScheduleResponse;
import org.dylan.dto.response.StudentCourseResponse;
import org.dylan.service.CourseScheduleService;
import org.dylan.service.CourseService;
import org.dylan.service.StudentCourseService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI工具类 - 提供课程管理和选课相关的工具函数
 * 使用Spring AI的@Tool注解，让AI可以自动调用这些方法
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CourseTools {

    private final CourseService courseService;
    private final CourseScheduleService scheduleService;
    private final StudentCourseService studentCourseService;

    // ==================== 课程管理工具 ====================

    @Tool(description = "创建新课程。返回创建的课程完整信息，包含自动生成的ID。")
    public CourseResponse createCourse(
            @ToolParam(description = "课程代码，必填，唯一标识，如：CS101") String courseCode,
            @ToolParam(description = "课程名称，必填") String courseName,
            @ToolParam(description = "学分，必填，如：3.0") Double credit,
            @ToolParam(description = "课程类型，必填：REQUIRED(必修)、ELECTIVE(选修)、PUBLIC(公共课)") String courseType,
            @ToolParam(description = "学时，可选，如：48") Integer hours,
            @ToolParam(description = "课程描述，可选") String description,
            @ToolParam(description = "开课院系，可选") String department,
            @ToolParam(description = "授课教师，可选") String teacher,
            @ToolParam(description = "最大选课人数，可选，默认100") Integer maxStudents,
            @ToolParam(description = "学期，可选，格式如：2024-2025-1") String semester,
            @ToolParam(description = "年级要求，可选，多个年级用逗号分隔") String gradeRequirement,
            @ToolParam(description = "专业要求，可选，多个专业用逗号分隔") String majorRequirement,
            @ToolParam(description = "备注，可选") String remark
    ) {
        log.info("AI调用工具: createCourse, courseCode={}, courseName={}", courseCode, courseName);
        try {
            CourseRequest request = new CourseRequest();
            request.setCourseCode(courseCode);
            request.setCourseName(courseName);
            request.setCredit(credit != null ? BigDecimal.valueOf(credit) : BigDecimal.ONE);
            request.setCourseType(courseType != null ? courseType : "ELECTIVE");
            request.setHours(hours);
            request.setDescription(description);
            request.setDepartment(department);
            request.setTeacher(teacher);
            request.setMaxStudents(maxStudents != null ? maxStudents : 100);
            request.setSemester(semester);
            request.setGradeRequirement(gradeRequirement);
            request.setMajorRequirement(majorRequirement);
            request.setStatus("OPEN");
            request.setRemark(remark);

            CourseResponse response = courseService.create(request);
            log.info("创建课程成功: id={}, courseCode={}", response.getId(), response.getCourseCode());
            return response;
        } catch (Exception e) {
            log.error("创建课程失败: {}", e.getMessage());
            throw new RuntimeException("创建课程失败: " + e.getMessage());
        }
    }

    @Tool(description = "更新课程信息。根据课程ID更新指定字段。返回更新后的课程信息。")
    public CourseResponse updateCourse(
            @ToolParam(description = "课程ID，必填") Long id,
            @ToolParam(description = "课程代码，可选") String courseCode,
            @ToolParam(description = "课程名称，可选") String courseName,
            @ToolParam(description = "学分，可选") Double credit,
            @ToolParam(description = "课程类型，可选：REQUIRED、ELECTIVE、PUBLIC") String courseType,
            @ToolParam(description = "学时，可选") Integer hours,
            @ToolParam(description = "课程描述，可选") String description,
            @ToolParam(description = "开课院系，可选") String department,
            @ToolParam(description = "授课教师，可选") String teacher,
            @ToolParam(description = "最大选课人数，可选") Integer maxStudents,
            @ToolParam(description = "学期，可选") String semester,
            @ToolParam(description = "年级要求，可选") String gradeRequirement,
            @ToolParam(description = "专业要求，可选") String majorRequirement,
            @ToolParam(description = "课程状态，可选：OPEN(开放选课)、CLOSED(已关闭)、FINISHED(已结束)") String status,
            @ToolParam(description = "备注，可选") String remark
    ) {
        log.info("AI调用工具: updateCourse, id={}", id);
        try {
            CourseRequest request = new CourseRequest();
            request.setCourseCode(courseCode);
            request.setCourseName(courseName);
            request.setCredit(credit != null ? BigDecimal.valueOf(credit) : null);
            request.setCourseType(courseType);
            request.setHours(hours);
            request.setDescription(description);
            request.setDepartment(department);
            request.setTeacher(teacher);
            request.setMaxStudents(maxStudents);
            request.setSemester(semester);
            request.setGradeRequirement(gradeRequirement);
            request.setMajorRequirement(majorRequirement);
            request.setStatus(status);
            request.setRemark(remark);

            CourseResponse response = courseService.update(id, request);
            log.info("更新课程成功: id={}", response.getId());
            return response;
        } catch (Exception e) {
            log.error("更新课程失败: {}", e.getMessage());
            throw new RuntimeException("更新课程失败: " + e.getMessage());
        }
    }

    @Tool(description = "删除课程。根据课程ID删除课程记录。返回操作结果消息。")
    public String deleteCourse(
            @ToolParam(description = "课程ID") Long id
    ) {
        log.info("AI调用工具: deleteCourse, id={}", id);
        try {
            CourseResponse course = courseService.getById(id);
            String courseInfo = String.format("%s(课程代码:%s)", course.getCourseName(), course.getCourseCode());

            courseService.delete(id);
            log.info("删除课程成功: {}", courseInfo);
            return "成功删除课程: " + courseInfo;
        } catch (Exception e) {
            log.error("删除课程失败: {}", e.getMessage());
            throw new RuntimeException("删除课程失败: " + e.getMessage());
        }
    }

    @Tool(description = "查询课程列表。支持按关键字、课程类型、院系、学期、状态等条件筛选。返回课程列表。")
    public List<CourseResponse> queryCourses(
            @ToolParam(description = "搜索关键字，可选，可匹配课程代码、课程名称、教师等") String keyword,
            @ToolParam(description = "课程类型筛选，可选：REQUIRED、ELECTIVE、PUBLIC") String courseType,
            @ToolParam(description = "院系筛选，可选") String department,
            @ToolParam(description = "学期筛选，可选") String semester,
            @ToolParam(description = "状态筛选，可选：OPEN、CLOSED、FINISHED") String status,
            @ToolParam(description = "页码，默认1") Integer page,
            @ToolParam(description = "每页数量，默认10，最大100") Integer size
    ) {
        log.info("AI调用工具: queryCourses, keyword={}, courseType={}", keyword, courseType);
        try {
            var result = courseService.query(
                    keyword, courseType, department, semester, status,
                    page != null ? page : 1,
                    size != null ? Math.min(size, 100) : 10
            );
            List<CourseResponse> courses = result.getList();
            log.info("查询到 {} 条课程记录", courses.size());
            return courses;
        } catch (Exception e) {
            log.error("查询课程失败: {}", e.getMessage());
            throw new RuntimeException("查询课程失败: " + e.getMessage());
        }
    }

    @Tool(description = "根据ID获取单个课程的详细信息，包含课程安排。返回课程的完整信息。")
    public CourseResponse getCourseById(
            @ToolParam(description = "课程ID") Long id
    ) {
        log.info("AI调用工具: getCourseById, id={}", id);
        try {
            CourseResponse response = courseService.getById(id);
            // 获取课程安排
            List<CourseScheduleResponse> schedules = scheduleService.getByCourseId(id);
            response.setSchedules(schedules);
            log.info("查询课程成功: {}", response.getCourseName());
            return response;
        } catch (Exception e) {
            log.error("查询课程失败: {}", e.getMessage());
            throw new RuntimeException("查询课程失败: " + e.getMessage());
        }
    }

    @Tool(description = "根据课程代码获取课程详细信息。返回课程的完整信息。")
    public CourseResponse getCourseByCode(
            @ToolParam(description = "课程代码") String courseCode
    ) {
        log.info("AI调用工具: getCourseByCode, courseCode={}", courseCode);
        try {
            CourseResponse response = courseService.getByCourseCode(courseCode);
            log.info("查询课程成功: {}", response.getCourseName());
            return response;
        } catch (Exception e) {
            log.error("查询课程失败: {}", e.getMessage());
            throw new RuntimeException("查询课程失败: " + e.getMessage());
        }
    }

    @Tool(description = "获取可选课程列表。返回所有开放选课且未满的课程。")
    public List<CourseResponse> getAvailableCourses() {
        log.info("AI调用工具: getAvailableCourses");
        try {
            List<CourseResponse> courses = courseService.getAvailableCourses();
            log.info("获取可选课程成功: {} 门", courses.size());
            return courses;
        } catch (Exception e) {
            log.error("获取可选课程失败: {}", e.getMessage());
            throw new RuntimeException("获取可选课程失败: " + e.getMessage());
        }
    }

    @Tool(description = "获取课程统计信息。返回总数、开放数量、各院系分布等统计数据。")
    public Map<String, Object> getCourseStatistics() {
        log.info("AI调用工具: getCourseStatistics");
        try {
            Map<String, Object> stats = courseService.getStatistics();
            log.info("获取课程统计信息成功: 总数={}", stats.get("total"));
            return stats;
        } catch (Exception e) {
            log.error("获取课程统计信息失败: {}", e.getMessage());
            throw new RuntimeException("获取课程统计信息失败: " + e.getMessage());
        }
    }

    @Tool(description = "获取所有院系列表。返回系统中存在的所有院系。")
    public List<String> getAllDepartments() {
        log.info("AI调用工具: getAllDepartments");
        try {
            List<String> departments = courseService.getAllDepartments();
            log.info("获取院系列表成功: {}", departments);
            return departments;
        } catch (Exception e) {
            log.error("获取院系列表失败: {}", e.getMessage());
            throw new RuntimeException("获取院系列表失败: " + e.getMessage());
        }
    }

    @Tool(description = "获取所有学期列表。返回系统中存在的所有学期。")
    public List<String> getAllSemesters() {
        log.info("AI调用工具: getAllSemesters");
        try {
            List<String> semesters = courseService.getAllSemesters();
            log.info("获取学期列表成功: {}", semesters);
            return semesters;
        } catch (Exception e) {
            log.error("获取学期列表失败: {}", e.getMessage());
            throw new RuntimeException("获取学期列表失败: " + e.getMessage());
        }
    }

    // ==================== 课程安排工具 ====================

    @Tool(description = "为课程添加上课时间安排。如：周一第1-2节课在A101教室。")
    public CourseScheduleResponse addCourseSchedule(
            @ToolParam(description = "课程ID，必填") Long courseId,
            @ToolParam(description = "星期几，必填，1-7表示周一到周日") Integer dayOfWeek,
            @ToolParam(description = "开始节次，必填，如：1表示第1节课") Integer startSection,
            @ToolParam(description = "结束节次，必填，如：2表示第2节课") Integer endSection,
            @ToolParam(description = "教室，可选，如：A101") String classroom,
            @ToolParam(description = "教学楼，可选") String building,
            @ToolParam(description = "开始周次，可选，默认1") Integer startWeek,
            @ToolParam(description = "结束周次，可选，默认16") Integer endWeek,
            @ToolParam(description = "单双周类型，可选：ALL(每周)、ODD(单周)、EVEN(双周)，默认ALL") String weekType
    ) {
        log.info("AI调用工具: addCourseSchedule, courseId={}, dayOfWeek={}", courseId, dayOfWeek);
        try {
            CourseScheduleRequest request = new CourseScheduleRequest();
            request.setCourseId(courseId);
            request.setDayOfWeek(dayOfWeek);
            request.setStartSection(startSection);
            request.setEndSection(endSection);
            request.setClassroom(classroom);
            request.setBuilding(building);
            request.setStartWeek(startWeek != null ? startWeek : 1);
            request.setEndWeek(endWeek != null ? endWeek : 16);
            request.setWeekType(weekType != null ? weekType : "ALL");

            CourseScheduleResponse response = scheduleService.create(request);
            log.info("添加课程安排成功: id={}", response.getId());
            return response;
        } catch (Exception e) {
            log.error("添加课程安排失败: {}", e.getMessage());
            throw new RuntimeException("添加课程安排失败: " + e.getMessage());
        }
    }

    @Tool(description = "获取课程的所有上课时间安排。返回课程的时间表列表。")
    public List<CourseScheduleResponse> getCourseSchedules(
            @ToolParam(description = "课程ID") Long courseId
    ) {
        log.info("AI调用工具: getCourseSchedules, courseId={}", courseId);
        try {
            List<CourseScheduleResponse> schedules = scheduleService.getByCourseId(courseId);
            log.info("获取课程安排成功: {} 条记录", schedules.size());
            return schedules;
        } catch (Exception e) {
            log.error("获取课程安排失败: {}", e.getMessage());
            throw new RuntimeException("获取课程安排失败: " + e.getMessage());
        }
    }

    @Tool(description = "删除课程的某个上课时间安排。返回操作结果消息。")
    public String deleteCourseSchedule(
            @ToolParam(description = "课程安排ID") Long scheduleId
    ) {
        log.info("AI调用工具: deleteCourseSchedule, scheduleId={}", scheduleId);
        try {
            scheduleService.delete(scheduleId);
            log.info("删除课程安排成功");
            return "成功删除课程安排";
        } catch (Exception e) {
            log.error("删除课程安排失败: {}", e.getMessage());
            throw new RuntimeException("删除课程安排失败: " + e.getMessage());
        }
    }

    // ==================== 学生选课工具 ====================

    @Tool(description = "为学生选课。学生ID和课程ID必填。返回选课结果。")
    public StudentCourseResponse selectCourse(
            @ToolParam(description = "学生ID，必填") Long studentId,
            @ToolParam(description = "课程ID，必填") Long courseId,
            @ToolParam(description = "选课类型，可选：NORMAL(正常选课)、RETAKE(重修)、AUDIT(旁听)，默认NORMAL") String selectType,
            @ToolParam(description = "备注，可选") String remark
    ) {
        log.info("AI调用工具: selectCourse, studentId={}, courseId={}", studentId, courseId);
        try {
            StudentCourseRequest request = new StudentCourseRequest();
            request.setStudentId(studentId);
            request.setCourseId(courseId);
            request.setSelectType(selectType != null ? selectType : "NORMAL");
            request.setRemark(remark);

            StudentCourseResponse response = studentCourseService.selectCourse(request);
            log.info("选课成功: studentId={}, courseId={}", studentId, courseId);
            return response;
        } catch (Exception e) {
            log.error("选课失败: {}", e.getMessage());
            throw new RuntimeException("选课失败: " + e.getMessage());
        }
    }

    @Tool(description = "为学生批量选课。学生ID和课程ID列表必填。返回选课结果列表。")
    public List<StudentCourseResponse> batchSelectCourse(
            @ToolParam(description = "学生ID，必填") Long studentId,
            @ToolParam(description = "课程ID列表，必填，多个ID用逗号分隔，如：1,2,3") String courseIds,
            @ToolParam(description = "选课类型，可选：NORMAL、RETAKE、AUDIT，默认NORMAL") String selectType
    ) {
        log.info("AI调用工具: batchSelectCourse, studentId={}, courseIds={}", studentId, courseIds);
        try {
            List<Long> ids = List.of(courseIds.split(",")).stream()
                    .map(String::trim)
                    .map(Long::parseLong)
                    .collect(Collectors.toList());

            List<StudentCourseResponse> responses = studentCourseService.batchSelectCourse(
                    studentId, ids, selectType != null ? selectType : "NORMAL");
            log.info("批量选课成功: {} 门课程", responses.size());
            return responses;
        } catch (Exception e) {
            log.error("批量选课失败: {}", e.getMessage());
            throw new RuntimeException("批量选课失败: " + e.getMessage());
        }
    }

    @Tool(description = "学生退课。根据选课记录ID退课。返回操作结果消息。")
    public String dropCourse(
            @ToolParam(description = "选课记录ID") Long studentCourseId
    ) {
        log.info("AI调用工具: dropCourse, studentCourseId={}", studentCourseId);
        try {
            StudentCourseResponse sc = studentCourseService.getById(studentCourseId);
            String info = String.format("课程:%s, 学生:%s", sc.getCourseName(), sc.getStudentName());

            studentCourseService.dropCourse(studentCourseId);
            log.info("退课成功: {}", info);
            return "成功退课: " + info;
        } catch (Exception e) {
            log.error("退课失败: {}", e.getMessage());
            throw new RuntimeException("退课失败: " + e.getMessage());
        }
    }

    @Tool(description = "查询学生的选课记录。返回选课列表。")
    public List<StudentCourseResponse> queryStudentCourses(
            @ToolParam(description = "学生ID") Long studentId,
            @ToolParam(description = "学期筛选，可选") String semester,
            @ToolParam(description = "状态筛选，可选：SELECTED(已选课)、DROPPED(已退课)、COMPLETED(已完成)") String status
    ) {
        log.info("AI调用工具: queryStudentCourses, studentId={}", studentId);
        try {
            var result = studentCourseService.queryByStudentId(studentId, semester, status, 1, 100);
            List<StudentCourseResponse> courses = result.getList();
            log.info("查询到 {} 条选课记录", courses.size());
            return courses;
        } catch (Exception e) {
            log.error("查询选课记录失败: {}", e.getMessage());
            throw new RuntimeException("查询选课记录失败: " + e.getMessage());
        }
    }

    @Tool(description = "查询某门课程的选课学生列表。返回学生选课记录列表。")
    public List<StudentCourseResponse> queryCourseStudents(
            @ToolParam(description = "课程ID") Long courseId,
            @ToolParam(description = "状态筛选，可选：SELECTED、DROPPED、COMPLETED") String status
    ) {
        log.info("AI调用工具: queryCourseStudents, courseId={}", courseId);
        try {
            var result = studentCourseService.queryByCourseId(courseId, status, 1, 100);
            List<StudentCourseResponse> students = result.getList();
            log.info("查询到 {} 条选课记录", students.size());
            return students;
        } catch (Exception e) {
            log.error("查询选课学生失败: {}", e.getMessage());
            throw new RuntimeException("查询选课学生失败: " + e.getMessage());
        }
    }

    @Tool(description = "检查学生是否已选某门课。返回true表示已选，false表示未选。")
    public boolean hasSelectedCourse(
            @ToolParam(description = "学生ID") Long studentId,
            @ToolParam(description = "课程ID") Long courseId
    ) {
        log.info("AI调用工具: hasSelectedCourse, studentId={}, courseId={}", studentId, courseId);
        try {
            boolean selected = studentCourseService.hasSelectedCourse(studentId, courseId);
            log.info("检查选课状态: {}", selected ? "已选" : "未选");
            return selected;
        } catch (Exception e) {
            log.error("检查选课状态失败: {}", e.getMessage());
            throw new RuntimeException("检查选课状态失败: " + e.getMessage());
        }
    }

    @Tool(description = "获取学生某学期的总学分。返回学分总数。")
    public double getStudentSemesterCredits(
            @ToolParam(description = "学生ID") Long studentId,
            @ToolParam(description = "学期，如：2024-2025-1") String semester
    ) {
        log.info("AI调用工具: getStudentSemesterCredits, studentId={}, semester={}", studentId, semester);
        try {
            Double credits = studentCourseService.getStudentSemesterCredits(studentId, semester);
            log.info("获取学分成功: {}", credits);
            return credits != null ? credits : 0.0;
        } catch (Exception e) {
            log.error("获取学分失败: {}", e.getMessage());
            throw new RuntimeException("获取学分失败: " + e.getMessage());
        }
    }

    @Tool(description = "获取学生选课统计信息。返回选课总数、已完成数、通过数、总学分、平均绩点等。")
    public Map<String, Object> getStudentCourseStatistics(
            @ToolParam(description = "学生ID") Long studentId
    ) {
        log.info("AI调用工具: getStudentCourseStatistics, studentId={}", studentId);
        try {
            Map<String, Object> stats = studentCourseService.getStatistics(studentId);
            log.info("获取选课统计信息成功: {}", stats);
            return stats;
        } catch (Exception e) {
            log.error("获取选课统计信息失败: {}", e.getMessage());
            throw new RuntimeException("获取选课统计信息失败: " + e.getMessage());
        }
    }

    // ==================== AI智能选课工具 ====================

    @Tool(description = "AI智能选课推荐。根据学生的年级、专业、已选学分等信息，推荐合适的课程。返回推荐课程列表及推荐理由。")
    public Map<String, Object> recommendCourses(
            @ToolParam(description = "学生ID") Long studentId,
            @ToolParam(description = "推荐课程类型，可选：REQUIRED(必修课)、ELECTIVE(选修课)、ALL(全部)，默认ALL") String courseType,
            @ToolParam(description = "期望学分数，可选，默认根据学期推荐") Double expectedCredits
    ) {
        log.info("AI调用工具: recommendCourses, studentId={}, courseType={}", studentId, courseType);
        try {
            Map<String, Object> result = new HashMap<>();

            // 获取可选课程
            List<CourseResponse> availableCourses = courseService.getAvailableCourses();

            // 获取学生当前学期已选学分
            List<String> semesters = courseService.getAllSemesters();
            String currentSemester = semesters.isEmpty() ? null : semesters.get(0);
            double currentCredits = 0;
            if (currentSemester != null) {
                currentCredits = studentCourseService.getStudentSemesterCredits(studentId, currentSemester);
            }

            // 获取学生已选课程ID
            List<StudentCourseResponse> selectedCourses = studentCourseService.queryByStudentId(
                    studentId, currentSemester, "SELECTED", 1, 100).getList();
            List<Long> selectedCourseIds = selectedCourses.stream()
                    .map(StudentCourseResponse::getCourseId)
                    .collect(Collectors.toList());

            // 筛选推荐课程
            List<Map<String, Object>> recommendations = availableCourses.stream()
                    .filter(c -> !selectedCourseIds.contains(c.getId())) // 排除已选
                    .filter(c -> {
                        if (courseType != null && !"ALL".equals(courseType)) {
                            return courseType.equals(c.getCourseType());
                        }
                        return true;
                    })
                    .map(c -> {
                        Map<String, Object> rec = new HashMap<>();
                        rec.put("courseId", c.getId());
                        rec.put("courseCode", c.getCourseCode());
                        rec.put("courseName", c.getCourseName());
                        rec.put("credit", c.getCredit());
                        rec.put("teacher", c.getTeacher());
                        rec.put("availableSlots", c.getAvailableSlots());
                        rec.put("courseType", c.getCourseType());

                        // 生成推荐理由
                        StringBuilder reason = new StringBuilder();
                        if (c.getAvailableSlots() <= 5) {
                            reason.append("名额紧张，仅剩").append(c.getAvailableSlots()).append("个名额；");
                        }
                        if ("REQUIRED".equals(c.getCourseType())) {
                            reason.append("必修课程，建议优先选择；");
                        } else if ("ELECTIVE".equals(c.getCourseType())) {
                            reason.append("选修课程，可根据兴趣选择；");
                        }
                        rec.put("recommendReason", reason.toString());
                        return rec;
                    })
                    .collect(Collectors.toList());

            result.put("currentSemester", currentSemester);
            result.put("currentCredits", currentCredits);
            result.put("recommendedCourses", recommendations);
            result.put("totalRecommendations", recommendations.size());

            log.info("AI推荐课程成功: 推荐 {} 门课程", recommendations.size());
            return result;
        } catch (Exception e) {
            log.error("AI推荐课程失败: {}", e.getMessage());
            throw new RuntimeException("AI推荐课程失败: " + e.getMessage());
        }
    }

    @Tool(description = "AI自动选课。根据推荐结果自动为学生选择最合适的课程组合。返回选课结果。")
    public Map<String, Object> autoSelectCourses(
            @ToolParam(description = "学生ID") Long studentId,
            @ToolParam(description = "目标学分数，必填，如：20") Double targetCredits,
            @ToolParam(description = "优先选择必修课，可选，默认true") Boolean preferRequired,
            @ToolParam(description = "最多选课数量，可选，默认6门") Integer maxCourses
    ) {
        log.info("AI调用工具: autoSelectCourses, studentId={}, targetCredits={}", studentId, targetCredits);
        try {
            Map<String, Object> result = new HashMap<>();

            // 获取可选课程
            List<CourseResponse> availableCourses = courseService.getAvailableCourses();

            // 获取学生当前学期已选学分和课程
            List<String> semesters = courseService.getAllSemesters();
            String currentSemester = semesters.isEmpty() ? null : semesters.get(0);
            double currentCredits = 0;
            if (currentSemester != null) {
                currentCredits = studentCourseService.getStudentSemesterCredits(studentId, currentSemester);
            }

            List<StudentCourseResponse> selectedCourses = studentCourseService.queryByStudentId(
                    studentId, currentSemester, "SELECTED", 1, 100).getList();
            List<Long> selectedCourseIds = selectedCourses.stream()
                    .map(StudentCourseResponse::getCourseId)
                    .collect(Collectors.toList());

            // 筛选可选课程
            List<CourseResponse> selectableCourses = availableCourses.stream()
                    .filter(c -> !selectedCourseIds.contains(c.getId()))
                    .filter(c -> c.getAvailableSlots() > 0)
                    .collect(Collectors.toList());

            // 按优先级排序
            boolean preferReq = preferRequired != null ? preferRequired : true;
            int maxCount = maxCourses != null ? maxCourses : 6;
            selectableCourses.sort((a, b) -> {
                if (preferReq) {
                    int typeCompare = getCourseTypePriority(a.getCourseType()) - getCourseTypePriority(b.getCourseType());
                    if (typeCompare != 0) return typeCompare;
                }
                return a.getAvailableSlots().compareTo(b.getAvailableSlots());
            });

            // 选择课程直到达到目标学分
            List<StudentCourseResponse> selected = new java.util.ArrayList<>();
            double totalNewCredits = 0;
            int count = 0;

            for (CourseResponse course : selectableCourses) {
                if (totalNewCredits + currentCredits >= targetCredits) break;
                if (count >= maxCount) break;

                try {
                    StudentCourseResponse sc = studentCourseService.selectCourse(
                            new StudentCourseRequest() {{
                                setStudentId(studentId);
                                setCourseId(course.getId());
                                setSelectType("NORMAL");
                            }}
                    );
                    selected.add(sc);
                    totalNewCredits += course.getCredit().doubleValue();
                    count++;
                } catch (Exception e) {
                    log.warn("自动选课失败，跳过: courseId={}, error={}", course.getId(), e.getMessage());
                }
            }

            result.put("selectedCourses", selected);
            result.put("selectedCount", selected.size());
            result.put("newCredits", totalNewCredits);
            result.put("totalCredits", currentCredits + totalNewCredits);
            result.put("targetCredits", targetCredits);
            result.put("reachedTarget", currentCredits + totalNewCredits >= targetCredits);

            log.info("AI自动选课完成: 选了 {} 门课，新增 {} 学分", selected.size(), totalNewCredits);
            return result;
        } catch (Exception e) {
            log.error("AI自动选课失败: {}", e.getMessage());
            throw new RuntimeException("AI自动选课失败: " + e.getMessage());
        }
    }

    private int getCourseTypePriority(String courseType) {
        if ("REQUIRED".equals(courseType)) return 1;
        if ("PUBLIC".equals(courseType)) return 2;
        if ("ELECTIVE".equals(courseType)) return 3;
        return 4;
    }
}

package org.dylan.tools;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dylan.dto.request.StudentQueryRequest;
import org.dylan.dto.request.StudentRequest;
import org.dylan.dto.response.StudentResponse;
import org.dylan.service.StudentService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI工具类 - 提供学生管理相关的工具函数
 * 使用Spring AI的@Tool注解，让AI可以自动调用这些方法
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StudentTools {

    private final StudentService studentService;

    @Tool(description = "创建新学生记录。返回创建的学生完整信息，包含自动生成的ID。")
    public StudentResponse createStudent(
            @ToolParam(description = "学号，必填，唯一标识") String studentNo,
            @ToolParam(description = "姓名，必填") String name,
            @ToolParam(description = "班级，必填，如：三年级一班") String className,
            @ToolParam(description = "年级，必填，如：三年级") String grade,
            @ToolParam(description = "性别，可选，MALE或FEMALE") String gender,
            @ToolParam(description = "联系电话，可选") String phone,
            @ToolParam(description = "电子邮箱，可选") String email,
            @ToolParam(description = "专业，可选") String major,
            @ToolParam(description = "院系，可选") String department,
            @ToolParam(description = "家庭住址，可选") String address,
            @ToolParam(description = "出生日期，可选，格式：yyyy-MM-dd") String birthDate,
            @ToolParam(description = "入学日期，可选，格式：yyyy-MM-dd") String enrollmentDate,
            @ToolParam(description = "备注，可选") String remark
    ) {
        log.info("AI调用工具: createStudent, studentNo={}, name={}", studentNo, name);
        try {
            StudentRequest request = new StudentRequest();
            request.setStudentNo(studentNo);
            request.setName(name);
            request.setClassName(className);
            request.setGrade(grade);
            request.setGender(gender);
            request.setPhone(phone);
            request.setEmail(email);
            request.setMajor(major);
            request.setDepartment(department);
            request.setAddress(address);
            request.setRemark(remark);

            if (birthDate != null && !birthDate.isEmpty()) {
                request.setBirthDate(LocalDate.parse(birthDate));
            }
            if (enrollmentDate != null && !enrollmentDate.isEmpty()) {
                request.setEnrollmentDate(LocalDate.parse(enrollmentDate));
            }

            StudentResponse response = studentService.create(request);
            log.info("创建学生成功: id={}, studentNo={}", response.getId(), response.getStudentNo());
            return response;
        } catch (Exception e) {
            log.error("创建学生失败: {}", e.getMessage());
            throw new RuntimeException("创建学生失败: " + e.getMessage());
        }
    }

    @Tool(description = "更新学生信息。根据学生ID更新指定字段，只更新提供的非空字段。返回更新后的学生信息。")
    public StudentResponse updateStudent(
            @ToolParam(description = "学生ID，必填") Long id,
            @ToolParam(description = "学号，可选") String studentNo,
            @ToolParam(description = "姓名，可选") String name,
            @ToolParam(description = "班级，可选") String className,
            @ToolParam(description = "年级，可选") String grade,
            @ToolParam(description = "性别，可选，MALE或FEMALE") String gender,
            @ToolParam(description = "联系电话，可选") String phone,
            @ToolParam(description = "电子邮箱，可选") String email,
            @ToolParam(description = "专业，可选") String major,
            @ToolParam(description = "院系，可选") String department,
            @ToolParam(description = "家庭住址，可选") String address,
            @ToolParam(description = "在校状态，可选：STUDYING(在读)、SUSPENSION(休学)、GRADUATED(毕业)") String status,
            @ToolParam(description = "出生日期，可选，格式：yyyy-MM-dd") String birthDate,
            @ToolParam(description = "入学日期，可选，格式：yyyy-MM-dd") String enrollmentDate,
            @ToolParam(description = "备注，可选") String remark
    ) {
        log.info("AI调用工具: updateStudent, id={}", id);
        try {
            StudentRequest request = new StudentRequest();
            request.setStudentNo(studentNo);
            request.setName(name);
            request.setClassName(className);
            request.setGrade(grade);
            request.setGender(gender);
            request.setPhone(phone);
            request.setEmail(email);
            request.setMajor(major);
            request.setDepartment(department);
            request.setAddress(address);
            request.setStatus(status);
            request.setRemark(remark);

            if (birthDate != null && !birthDate.isEmpty()) {
                request.setBirthDate(LocalDate.parse(birthDate));
            }
            if (enrollmentDate != null && !enrollmentDate.isEmpty()) {
                request.setEnrollmentDate(LocalDate.parse(enrollmentDate));
            }

            StudentResponse response = studentService.update(id, request);
            log.info("更新学生成功: id={}", response.getId());
            return response;
        } catch (Exception e) {
            log.error("更新学生失败: {}", e.getMessage());
            throw new RuntimeException("更新学生失败: " + e.getMessage());
        }
    }

    @Tool(description = "删除学生。根据学生ID删除学生记录，此操作不可恢复。返回操作结果消息。")
    public String deleteStudent(
            @ToolParam(description = "学生ID") Long id
    ) {
        log.info("AI调用工具: deleteStudent, id={}", id);
        try {
            // 先获取学生信息用于确认
            StudentResponse student = studentService.getById(id);
            String studentInfo = String.format("%s(学号:%s)", student.getName(), student.getStudentNo());

            studentService.delete(id);
            log.info("删除学生成功: {}", studentInfo);
            return "成功删除学生: " + studentInfo;
        } catch (Exception e) {
            log.error("删除学生失败: {}", e.getMessage());
            throw new RuntimeException("删除学生失败: " + e.getMessage());
        }
    }

    @Tool(description = "根据学号删除学生。通过学号查找并删除学生记录。返回操作结果消息。")
    public String deleteStudentByNo(
            @ToolParam(description = "学号") String studentNo
    ) {
        log.info("AI调用工具: deleteStudentByNo, studentNo={}", studentNo);
        try {
            StudentResponse student = studentService.getByStudentNo(studentNo);
            Long id = student.getId();
            String studentInfo = String.format("%s(学号:%s)", student.getName(), student.getStudentNo());

            studentService.delete(id);
            log.info("根据学号删除学生成功: {}", studentInfo);
            return "成功删除学生: " + studentInfo;
        } catch (Exception e) {
            log.error("根据学号删除学生失败: {}", e.getMessage());
            throw new RuntimeException("删除学生失败: " + e.getMessage());
        }
    }

    @Tool(description = "查询学生列表。支持按关键字、年级、班级、状态等条件筛选。返回学生列表。")
    public List<StudentResponse> queryStudents(
            @ToolParam(description = "搜索关键字，可选，可匹配姓名、学号、电话等") String keyword,
            @ToolParam(description = "年级筛选，可选") String grade,
            @ToolParam(description = "班级筛选，可选") String className,
            @ToolParam(description = "状态筛选，可选：STUDYING、SUSPENSION、GRADUATED") String status,
            @ToolParam(description = "页码，默认1") Integer page,
            @ToolParam(description = "每页数量，默认10，最大100") Integer size
    ) {
        log.info("AI调用工具: queryStudents, keyword={}, grade={}, className={}", keyword, grade, className);
        try {
            StudentQueryRequest request = new StudentQueryRequest();
            request.setKeyword(keyword != null ? keyword : "");
            request.setGrade(grade);
            request.setClassName(className);
            request.setStatus(status);
            request.setPageNum(page != null ? page : 1);
            request.setPageSize(size != null ? Math.min(size, 100) : 10);

            var result = studentService.query(request);
            List<StudentResponse> students = result.getList();
            log.info("查询到 {} 条学生记录", students.size());
            return students;
        } catch (Exception e) {
            log.error("查询学生失败: {}", e.getMessage());
            throw new RuntimeException("查询学生失败: " + e.getMessage());
        }
    }

    @Tool(description = "根据ID获取单个学生的详细信息。返回学生的完整信息。")
    public StudentResponse getStudentById(
            @ToolParam(description = "学生ID") Long id
    ) {
        log.info("AI调用工具: getStudentById, id={}", id);
        try {
            StudentResponse response = studentService.getById(id);
            log.info("查询学生成功: {}", response.getName());
            return response;
        } catch (Exception e) {
            log.error("查询学生失败: {}", e.getMessage());
            throw new RuntimeException("查询学生失败: " + e.getMessage());
        }
    }

    @Tool(description = "根据学号获取单个学生的详细信息。返回学生的完整信息。")
    public StudentResponse getStudentByNo(
            @ToolParam(description = "学号") String studentNo
    ) {
        log.info("AI调用工具: getStudentByNo, studentNo={}", studentNo);
        try {
            StudentResponse response = studentService.getByStudentNo(studentNo);
            log.info("查询学生成功: {}", response.getName());
            return response;
        } catch (Exception e) {
            log.error("查询学生失败: {}", e.getMessage());
            throw new RuntimeException("查询学生失败: " + e.getMessage());
        }
    }

    @Tool(description = "获取学生统计信息。返回总数、按年级分布、按班级分布、按状态分布等统计数据。")
    public Map<String, Object> getStatistics() {
        log.info("AI调用工具: getStatistics");
        try {
            Map<String, Object> stats = studentService.getStatistics();
            log.info("获取统计信息成功: 总数={}", stats.get("total"));
            return stats;
        } catch (Exception e) {
            log.error("获取统计信息失败: {}", e.getMessage());
            throw new RuntimeException("获取统计信息失败: " + e.getMessage());
        }
    }

    @Tool(description = "获取所有年级列表。返回系统中存在的所有年级。")
    public List<String> getAllGrades() {
        log.info("AI调用工具: getAllGrades");
        try {
            List<String> grades = studentService.getAllGrades();
            log.info("获取年级列表成功: {}", grades);
            return grades;
        } catch (Exception e) {
            log.error("获取年级列表失败: {}", e.getMessage());
            throw new RuntimeException("获取年级列表失败: " + e.getMessage());
        }
    }

    @Tool(description = "获取所有班级列表。返回系统中存在的所有班级。")
    public List<String> getAllClasses() {
        log.info("AI调用工具: getAllClasses");
        try {
            List<String> classes = studentService.getAllClasses();
            log.info("获取班级列表成功: {}", classes);
            return classes;
        } catch (Exception e) {
            log.error("获取班级列表失败: {}", e.getMessage());
            throw new RuntimeException("获取班级列表失败: " + e.getMessage());
        }
    }
}

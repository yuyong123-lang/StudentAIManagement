package org.dylan.service;

import org.dylan.common.result.PageResult;
import org.dylan.dto.request.CourseRequest;
import org.dylan.dto.response.CourseResponse;
import org.dylan.entity.Course;

import java.util.List;
import java.util.Map;

/**
 * 课程服务接口
 */
public interface CourseService {

    /**
     * 创建课程
     */
    CourseResponse create(CourseRequest request);

    /**
     * 更新课程
     */
    CourseResponse update(Long id, CourseRequest request);

    /**
     * 删除课程
     */
    void delete(Long id);

    /**
     * 根据ID查询
     */
    CourseResponse getById(Long id);

    /**
     * 根据课程代码查询
     */
    CourseResponse getByCourseCode(String courseCode);

    /**
     * 分页查询
     */
    PageResult<CourseResponse> query(String keyword, String courseType, String department,
                                      String semester, String status, int page, int size);

    /**
     * 获取所有院系
     */
    List<String> getAllDepartments();

    /**
     * 获取所有学期
     */
    List<String> getAllSemesters();

    /**
     * 获取所有教师
     */
    List<String> getAllTeachers();

    /**
     * 获取开放选课的课程
     */
    List<CourseResponse> getAvailableCourses();

    /**
     * 获取统计信息
     */
    Map<String, Object> getStatistics();

    /**
     * 更新课程选课人数
     */
    void updateCurrentStudents(Long courseId);

    /**
     * 获取原始实体
     */
    Course getEntityById(Long id);

    /**
     * 保存实体
     */
    Course saveEntity(Course course);
}

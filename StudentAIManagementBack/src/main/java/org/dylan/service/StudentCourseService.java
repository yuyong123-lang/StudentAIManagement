package org.dylan.service;

import org.dylan.common.result.PageResult;
import org.dylan.dto.request.StudentCourseRequest;
import org.dylan.dto.response.StudentCourseResponse;
import org.dylan.entity.StudentCourse;

import java.util.List;
import java.util.Map;

/**
 * 学生选课服务接口
 */
public interface StudentCourseService {

    /**
     * 学生选课
     */
    StudentCourseResponse selectCourse(StudentCourseRequest request);

    /**
     * 批量选课
     */
    List<StudentCourseResponse> batchSelectCourse(Long studentId, List<Long> courseIds, String selectType);

    /**
     * 学生退课
     */
    void dropCourse(Long id);

    /**
     * 根据学生ID和课程ID退课
     */
    void dropCourseByStudentAndCourse(Long studentId, Long courseId);

    /**
     * 根据ID查询
     */
    StudentCourseResponse getById(Long id);

    /**
     * 根据学生ID查询选课记录
     */
    PageResult<StudentCourseResponse> queryByStudentId(Long studentId, String semester,
                                                        String status, int page, int size);

    /**
     * 根据课程ID查询选课学生
     */
    PageResult<StudentCourseResponse> queryByCourseId(Long courseId, String status,
                                                       int page, int size);

    /**
     * 多条件查询
     */
    PageResult<StudentCourseResponse> query(Long studentId, Long courseId, String semester,
                                             String status, String keyword, int page, int size);

    /**
     * 检查学生是否已选某门课
     */
    boolean hasSelectedCourse(Long studentId, Long courseId);

    /**
     * 获取学生某学期的选课列表
     */
    List<StudentCourseResponse> getStudentSemesterCourses(Long studentId, String semester);

    /**
     * 获取学生某学期的总学分
     */
    Double getStudentSemesterCredits(Long studentId, String semester);

    /**
     * 更新成绩
     */
    StudentCourseResponse updateScore(Long id, Double usualScore, Double examScore);

    /**
     * 获取统计信息
     */
    Map<String, Object> getStatistics(Long studentId);

    /**
     * 获取原始实体
     */
    StudentCourse getEntityById(Long id);
}

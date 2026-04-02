package org.dylan.repository;

import org.dylan.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 课程数据访问层
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    /**
     * 根据课程代码查询
     */
    Optional<Course> findByCourseCode(String courseCode);

    /**
     * 检查课程代码是否存在
     */
    boolean existsByCourseCode(String courseCode);

    /**
     * 根据课程名称模糊查询
     */
    Page<Course> findByCourseNameContaining(String courseName, Pageable pageable);

    /**
     * 根据院系查询
     */
    List<Course> findByDepartment(String department);

    /**
     * 根据院系分页查询
     */
    Page<Course> findByDepartment(String department, Pageable pageable);

    /**
     * 根据教师查询
     */
    List<Course> findByTeacher(String teacher);

    /**
     * 根据学期查询
     */
    List<Course> findBySemester(String semester);

    /**
     * 根据学期分页查询
     */
    Page<Course> findBySemester(String semester, Pageable pageable);

    /**
     * 根据课程类型查询
     */
    List<Course> findByCourseType(String courseType);

    /**
     * 根据状态查询
     */
    List<Course> findByStatus(String status);

    /**
     * 根据状态分页查询
     */
    Page<Course> findByStatus(String status, Pageable pageable);

    /**
     * 查询开放选课的课程
     */
    @Query("SELECT c FROM Course c WHERE c.status = 'OPEN' AND c.currentStudents < c.maxStudents")
    List<Course> findAvailableCourses();

    /**
     * 多条件查询课程
     * 同时处理 null 和空字符串
     */
    @Query("SELECT c FROM Course c WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR c.courseCode LIKE %:keyword% OR c.courseName LIKE %:keyword% OR c.teacher LIKE %:keyword%) AND " +
           "(:courseType IS NULL OR :courseType = '' OR c.courseType = :courseType) AND " +
           "(:department IS NULL OR :department = '' OR c.department = :department) AND " +
           "(:semester IS NULL OR :semester = '' OR c.semester = :semester) AND " +
           "(:status IS NULL OR :status = '' OR c.status = :status)")
    Page<Course> searchCourses(@Param("keyword") String keyword,
                               @Param("courseType") String courseType,
                               @Param("department") String department,
                               @Param("semester") String semester,
                               @Param("status") String status,
                               Pageable pageable);

    /**
     * 获取所有院系列表
     */
    @Query("SELECT DISTINCT c.department FROM Course c WHERE c.department IS NOT NULL ORDER BY c.department")
    List<String> findAllDepartments();

    /**
     * 获取所有学期列表
     */
    @Query("SELECT DISTINCT c.semester FROM Course c WHERE c.semester IS NOT NULL ORDER BY c.semester DESC")
    List<String> findAllSemesters();

    /**
     * 获取所有教师列表
     */
    @Query("SELECT DISTINCT c.teacher FROM Course c WHERE c.teacher IS NOT NULL ORDER BY c.teacher")
    List<String> findAllTeachers();

    /**
     * 统计课程数量
     */
    long countByStatus(String status);

    /**
     * 统计某学期的课程数量
     */
    long countBySemester(String semester);
}

package org.dylan.repository;

import org.dylan.entity.StudentCourse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 学生选课数据访问层
 */
@Repository
public interface StudentCourseRepository extends JpaRepository<StudentCourse, Long> {

    /**
     * 根据学生ID查询所有选课记录
     */
    List<StudentCourse> findByStudentId(Long studentId);

    /**
     * 根据学生ID分页查询选课记录
     */
    Page<StudentCourse> findByStudentId(Long studentId, Pageable pageable);

    /**
     * 根据课程ID查询所有选课学生
     */
    List<StudentCourse> findByCourseId(Long courseId);

    /**
     * 根据课程ID分页查询选课学生
     */
    Page<StudentCourse> findByCourseId(Long courseId, Pageable pageable);

    /**
     * 根据学生ID和课程ID查询
     */
    Optional<StudentCourse> findByStudentIdAndCourseId(Long studentId, Long courseId);

    /**
     * 检查学生是否已选某门课
     */
    @Query("SELECT COUNT(sc) > 0 FROM StudentCourse sc WHERE sc.student.id = :studentId AND sc.course.id = :courseId AND sc.status = 'SELECTED'")
    boolean existsByStudentIdAndCourseIdAndStatusSelected(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    /**
     * 根据学生ID和学期查询选课记录
     */
    @Query("SELECT sc FROM StudentCourse sc WHERE sc.student.id = :studentId AND sc.semester = :semester")
    List<StudentCourse> findByStudentIdAndSemester(@Param("studentId") Long studentId, @Param("semester") String semester);

    /**
     * 根据学生ID和状态查询
     */
    List<StudentCourse> findByStudentIdAndStatus(Long studentId, String status);

    /**
     * 根据课程ID和状态查询
     */
    List<StudentCourse> findByCourseIdAndStatus(Long courseId, String status);

    /**
     * 统计某门课程的已选人数
     */
    @Query("SELECT COUNT(sc) FROM StudentCourse sc WHERE sc.course.id = :courseId AND sc.status = 'SELECTED'")
    long countByCourseIdAndStatusSelected(@Param("courseId") Long courseId);

    /**
     * 统计某学生某学期的选课数量
     */
    @Query("SELECT COUNT(sc) FROM StudentCourse sc WHERE sc.student.id = :studentId AND sc.semester = :semester AND sc.status = 'SELECTED'")
    long countByStudentIdAndSemesterAndStatusSelected(@Param("studentId") Long studentId, @Param("semester") String semester);

    /**
     * 统计某学生某学期的总学分
     */
    @Query("SELECT SUM(sc.course.credit) FROM StudentCourse sc WHERE sc.student.id = :studentId AND sc.semester = :semester AND sc.status = 'SELECTED'")
    Double sumCreditByStudentIdAndSemester(@Param("studentId") Long studentId, @Param("semester") String semester);

    /**
     * 更新课程当前选课人数
     */
    @Modifying
    @Query("UPDATE Course c SET c.currentStudents = (SELECT COUNT(sc) FROM StudentCourse sc WHERE sc.course.id = c.id AND sc.status = 'SELECTED') WHERE c.id = :courseId")
    void updateCourseCurrentStudents(@Param("courseId") Long courseId);

    /**
     * 多条件查询选课记录
     * 同时处理 null 和空字符串
     */
    @Query("SELECT sc FROM StudentCourse sc JOIN FETCH sc.course c JOIN FETCH sc.student s WHERE " +
           "(:studentId IS NULL OR s.id = :studentId) AND " +
           "(:courseId IS NULL OR c.id = :courseId) AND " +
           "(:semester IS NULL OR :semester = '' OR sc.semester = :semester) AND " +
           "(:status IS NULL OR :status = '' OR sc.status = :status) AND " +
           "(:keyword IS NULL OR :keyword = '' OR s.studentNo LIKE %:keyword% OR s.name LIKE %:keyword% OR c.courseCode LIKE %:keyword% OR c.courseName LIKE %:keyword%)")
    Page<StudentCourse> searchStudentCourses(@Param("studentId") Long studentId,
                                             @Param("courseId") Long courseId,
                                             @Param("semester") String semester,
                                             @Param("status") String status,
                                             @Param("keyword") String keyword,
                                             Pageable pageable);

    /**
     * 获取学生某学期的所有选课ID
     */
    @Query("SELECT sc.course.id FROM StudentCourse sc WHERE sc.student.id = :studentId AND sc.semester = :semester AND sc.status = 'SELECTED'")
    List<Long> findCourseIdsByStudentIdAndSemester(@Param("studentId") Long studentId, @Param("semester") String semester);

    /**
     * 检查学生是否已完成某门课程（用于判断是否需要重修）
     */
    @Query("SELECT COUNT(sc) > 0 FROM StudentCourse sc WHERE sc.student.id = :studentId AND sc.course.id = :courseId AND sc.status = 'COMPLETED' AND sc.isPassed = false")
    boolean hasFailedCourse(@Param("studentId") Long studentId, @Param("courseId") Long courseId);
}

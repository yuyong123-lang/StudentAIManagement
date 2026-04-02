package org.dylan.repository;

import org.dylan.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 学生数据访问层
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * 根据学号查询
     */
    Optional<Student> findByStudentNo(String studentNo);

    /**
     * 检查学号是否存在
     */
    boolean existsByStudentNo(String studentNo);

    /**
     * 根据班级查询
     */
    List<Student> findByClassName(String className);

    /**
     * 根据年级查询
     */
    List<Student> findByGrade(String grade);

    /**
     * 根据状态查询
     */
    List<Student> findByStatus(String status);

    /**
     * 根据班级ID查询
     */
    List<Student> findByClassId(Long classId);

    /**
     * 多条件分页查询
     * 同时处理 null 和空字符串
     */
    @Query("SELECT s FROM Student s WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR s.name LIKE %:keyword% OR s.studentNo LIKE %:keyword%) AND " +
           "(:className IS NULL OR :className = '' OR s.className = :className) AND " +
           "(:grade IS NULL OR :grade = '' OR s.grade = :grade) AND " +
           "(:status IS NULL OR :status = '' OR s.status = :status) AND " +
           "(:classId IS NULL OR s.classId = :classId)")
    Page<Student> search(@Param("keyword") String keyword,
                         @Param("className") String className,
                         @Param("grade") String grade,
                         @Param("status") String status,
                         @Param("classId") Long classId,
                         Pageable pageable);

    /**
     * 统计各年级学生数量
     */
    @Query("SELECT s.grade, COUNT(s) FROM Student s GROUP BY s.grade")
    List<Object[]> countByGrade();

    /**
     * 统计各班级学生数量
     */
    @Query("SELECT s.className, COUNT(s) FROM Student s GROUP BY s.className")
    List<Object[]> countByClassName();
}

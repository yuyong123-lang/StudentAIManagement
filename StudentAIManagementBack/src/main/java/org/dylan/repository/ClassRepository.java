package org.dylan.repository;

import org.dylan.entity.ClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassRepository extends JpaRepository<ClassEntity, Long> {

    List<ClassEntity> findByGradeIdOrderBySortOrderAsc(Long gradeId);

    List<ClassEntity> findByGradeIdAndStatusOrderBySortOrderAsc(Long gradeId, String status);

    List<ClassEntity> findBySchoolIdOrderBySortOrderAsc(Long schoolId);

    @Query("SELECT c FROM ClassEntity c WHERE c.grade.id = :gradeId AND c.status = 'ACTIVE' ORDER BY c.sortOrder ASC")
    List<ClassEntity> findActiveByGradeId(Long gradeId);

    @Query("SELECT c FROM ClassEntity c WHERE c.school.id = :schoolId AND c.status = 'ACTIVE' ORDER BY c.sortOrder ASC")
    List<ClassEntity> findActiveBySchoolId(Long schoolId);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.classId = :classId")
    long countStudentsByClassId(Long classId);

    @Modifying
    @Query("UPDATE ClassEntity c SET c.currentCount = (SELECT COUNT(s) FROM Student s WHERE s.classId = c.id) WHERE c.id = :classId")
    void updateStudentCount(Long classId);

    boolean existsByGradeIdAndName(Long gradeId, String name);
}

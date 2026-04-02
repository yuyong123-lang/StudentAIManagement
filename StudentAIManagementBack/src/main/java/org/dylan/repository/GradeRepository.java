package org.dylan.repository;

import org.dylan.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {

    List<Grade> findBySchoolIdOrderBySortOrderAsc(Long schoolId);

    List<Grade> findBySchoolIdAndStatusOrderBySortOrderAsc(Long schoolId, String status);

    @Query("SELECT g FROM Grade g WHERE g.school.id = :schoolId AND g.status = 'ACTIVE' ORDER BY g.sortOrder ASC")
    List<Grade> findActiveBySchoolId(Long schoolId);

    @Query("SELECT COUNT(c) FROM ClassEntity c WHERE c.grade.id = :gradeId")
    long countClassesByGradeId(Long gradeId);

    boolean existsBySchoolIdAndName(Long schoolId, String name);
}

package org.dylan.repository;

import org.dylan.entity.School;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolRepository extends JpaRepository<School, Long> {

    Optional<School> findByCode(String code);

    boolean existsByCode(String code);

    List<School> findByStatusOrderBySortOrderAsc(String status);

    @Query("SELECT s FROM School s WHERE s.status = 'ACTIVE' ORDER BY s.sortOrder ASC")
    List<School> findAllActive();

    @Query("SELECT COUNT(g) FROM Grade g WHERE g.school.id = :schoolId")
    long countGradesBySchoolId(Long schoolId);
}

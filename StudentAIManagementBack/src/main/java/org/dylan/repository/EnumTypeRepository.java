package org.dylan.repository;

import org.dylan.entity.EnumType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnumTypeRepository extends JpaRepository<EnumType, Long> {

    Optional<EnumType> findByTypeCode(String typeCode);

    boolean existsByTypeCode(String typeCode);

    List<EnumType> findByStatusOrderBySortOrderAsc(String status);

    @Query("SELECT t FROM EnumType t WHERE t.status = 'ACTIVE' ORDER BY t.sortOrder ASC")
    List<EnumType> findAllActive();

    @Query("SELECT t FROM EnumType t LEFT JOIN FETCH t.values WHERE t.typeCode = :typeCode")
    Optional<EnumType> findByTypeCodeWithValues(String typeCode);
}

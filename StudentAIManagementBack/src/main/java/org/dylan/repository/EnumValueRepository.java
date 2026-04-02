package org.dylan.repository;

import org.dylan.entity.EnumValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnumValueRepository extends JpaRepository<EnumValue, Long> {

    List<EnumValue> findByEnumTypeIdOrderBySortOrderAsc(Long typeId);

    List<EnumValue> findByEnumTypeIdAndStatusOrderBySortOrderAsc(Long typeId, String status);

    @Query("SELECT v FROM EnumValue v WHERE v.enumType.typeCode = :typeCode AND v.status = 'ACTIVE' ORDER BY v.sortOrder ASC")
    List<EnumValue> findActiveByTypeCode(String typeCode);

    @Query("SELECT v FROM EnumValue v WHERE v.enumType.typeCode = :typeCode AND v.isDefault = true AND v.status = 'ACTIVE'")
    Optional<EnumValue> findDefaultValue(String typeCode);

    boolean existsByEnumTypeIdAndValueCode(Long typeId, String valueCode);

    Optional<EnumValue> findByEnumTypeTypeCodeAndValueCode(String typeCode, String valueCode);
}

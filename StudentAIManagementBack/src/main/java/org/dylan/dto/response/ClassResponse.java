package org.dylan.dto.response;

import lombok.Data;
import org.dylan.entity.ClassEntity;

import java.time.LocalDateTime;

/**
 * 班级响应DTO
 */
@Data
public class ClassResponse {

    private Long id;
    private Long gradeId;
    private String gradeName;
    private Long schoolId;
    private String schoolName;
    private String name;
    private String code;
    private String classroom;
    private Integer capacity;
    private Integer currentCount;
    private String headTeacher;
    private String description;
    private String status;
    private Integer sortOrder;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static ClassResponse from(ClassEntity classEntity) {
        if (classEntity == null) return null;
        ClassResponse response = new ClassResponse();
        response.setId(classEntity.getId());
        response.setGradeId(classEntity.getGrade() != null ? classEntity.getGrade().getId() : null);
        response.setGradeName(classEntity.getGrade() != null ? classEntity.getGrade().getName() : null);
        response.setSchoolId(classEntity.getSchool() != null ? classEntity.getSchool().getId() : null);
        response.setSchoolName(classEntity.getSchool() != null ? classEntity.getSchool().getName() : null);
        response.setName(classEntity.getName());
        response.setCode(classEntity.getCode());
        response.setClassroom(classEntity.getClassroom());
        response.setCapacity(classEntity.getCapacity());
        response.setCurrentCount(classEntity.getCurrentCount());
        response.setHeadTeacher(classEntity.getHeadTeacher());
        response.setDescription(classEntity.getDescription());
        response.setStatus(classEntity.getStatus());
        response.setSortOrder(classEntity.getSortOrder());
        response.setCreateTime(classEntity.getCreateTime());
        response.setUpdateTime(classEntity.getUpdateTime());
        return response;
    }
}

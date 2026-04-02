package org.dylan.dto.response;

import lombok.Data;
import org.dylan.entity.Grade;

import java.time.LocalDateTime;

/**
 * 年级响应DTO
 */
@Data
public class GradeResponse {

    private Long id;
    private Long schoolId;
    private String schoolName;
    private String name;
    private String code;
    private Integer level;
    private String year;
    private String description;
    private String status;
    private Integer sortOrder;
    private Long classCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static GradeResponse from(Grade grade) {
        if (grade == null) return null;
        GradeResponse response = new GradeResponse();
        response.setId(grade.getId());
        response.setSchoolId(grade.getSchool() != null ? grade.getSchool().getId() : null);
        response.setSchoolName(grade.getSchool() != null ? grade.getSchool().getName() : null);
        response.setName(grade.getName());
        response.setCode(grade.getCode());
        response.setLevel(grade.getLevel());
        response.setYear(grade.getYear());
        response.setDescription(grade.getDescription());
        response.setStatus(grade.getStatus());
        response.setSortOrder(grade.getSortOrder());
        response.setCreateTime(grade.getCreateTime());
        response.setUpdateTime(grade.getUpdateTime());
        return response;
    }
}

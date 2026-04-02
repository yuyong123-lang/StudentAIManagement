package org.dylan.dto.response;

import lombok.Data;
import org.dylan.entity.School;

import java.time.LocalDateTime;

/**
 * 学校响应DTO
 */
@Data
public class SchoolResponse {

    private Long id;
    private String name;
    private String code;
    private String type;
    private String address;
    private String contactPhone;
    private String description;
    private String status;
    private Integer sortOrder;
    private Long gradeCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static SchoolResponse from(School school) {
        if (school == null) return null;
        SchoolResponse response = new SchoolResponse();
        response.setId(school.getId());
        response.setName(school.getName());
        response.setCode(school.getCode());
        response.setType(school.getType());
        response.setAddress(school.getAddress());
        response.setContactPhone(school.getContactPhone());
        response.setDescription(school.getDescription());
        response.setStatus(school.getStatus());
        response.setSortOrder(school.getSortOrder());
        response.setCreateTime(school.getCreateTime());
        response.setUpdateTime(school.getUpdateTime());
        return response;
    }
}

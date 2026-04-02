package org.dylan.dto.response;

import lombok.Data;

import java.util.List;

/**
 * 组织树响应DTO
 */
@Data
public class OrgTreeResponse {

    private Long id;
    private String label;
    private String type; // school, grade, class
    private Long parentId;
    private String code;
    private String status;
    private Integer sortOrder;
    private Integer studentCount;
    private List<OrgTreeResponse> children;

    // 扩展信息
    private String description;
    private String headTeacher;
    private Integer capacity;
    private Integer currentCount;
}

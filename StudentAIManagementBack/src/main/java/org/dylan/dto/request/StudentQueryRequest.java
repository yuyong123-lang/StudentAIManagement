package org.dylan.dto.request;

import lombok.Data;

/**
 * 学生查询请求DTO
 */
@Data
public class StudentQueryRequest {

    /**
     * 关键词 (姓名/学号)
     */
    private String keyword;

    /**
     * 班级
     */
    private String className;

    /**
     * 年级
     */
    private String grade;

    /**
     * 状态
     */
    private String status;

    /**
     * 班级ID
     */
    private Long classId;

    /**
     * 页码 (从1开始)
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}

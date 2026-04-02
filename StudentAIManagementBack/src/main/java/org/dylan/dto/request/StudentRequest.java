package org.dylan.dto.request;

import lombok.Data;

import java.time.LocalDate;

/**
 * 学生创建/更新请求DTO
 */
@Data
public class StudentRequest {

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 姓名
     */
    private String name;

    /**
     * 性别
     */
    private String gender;

    /**
     * 出生日期
     */
    private LocalDate birthDate;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 电子邮箱
     */
    private String email;

    /**
     * 班级
     */
    private String className;

    /**
     * 年级
     */
    private String grade;

    /**
     * 班级ID
     */
    private Long classId;

    /**
     * 专业
     */
    private String major;

    /**
     * 院系
     */
    private String department;

    /**
     * 家庭住址
     */
    private String address;

    /**
     * 在校状态
     */
    private String status;

    /**
     * 入学日期
     */
    private LocalDate enrollmentDate;

    /**
     * 备注
     */
    private String remark;
}

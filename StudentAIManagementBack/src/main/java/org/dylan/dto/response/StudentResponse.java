package org.dylan.dto.response;

import lombok.Data;
import org.dylan.entity.Student;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生响应DTO
 */
@Data
public class StudentResponse {

    private Long id;
    private String studentNo;
    private String name;
    private String gender;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private String className;
    private String grade;
    private Long classId;
    private String major;
    private String department;
    private String address;
    private String status;
    private LocalDate enrollmentDate;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /**
     * 从实体转换
     */
    public static StudentResponse from(Student student) {
        if (student == null) {
            return null;
        }
        StudentResponse response = new StudentResponse();
        response.setId(student.getId());
        response.setStudentNo(student.getStudentNo());
        response.setName(student.getName());
        response.setGender(student.getGender());
        response.setBirthDate(student.getBirthDate());
        response.setPhone(student.getPhone());
        response.setEmail(student.getEmail());
        response.setClassName(student.getClassName());
        response.setGrade(student.getGrade());
        response.setClassId(student.getClassId());
        response.setMajor(student.getMajor());
        response.setDepartment(student.getDepartment());
        response.setAddress(student.getAddress());
        response.setStatus(student.getStatus());
        response.setEnrollmentDate(student.getEnrollmentDate());
        response.setRemark(student.getRemark());
        response.setCreateTime(student.getCreateTime());
        response.setUpdateTime(student.getUpdateTime());
        return response;
    }
}

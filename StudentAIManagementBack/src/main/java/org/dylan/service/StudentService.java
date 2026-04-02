package org.dylan.service;

import org.dylan.common.result.PageResult;
import org.dylan.dto.request.StudentQueryRequest;
import org.dylan.dto.request.StudentRequest;
import org.dylan.dto.response.StudentResponse;
import org.dylan.entity.Student;

import java.util.List;
import java.util.Map;

/**
 * 学生服务接口
 */
public interface StudentService {

    /**
     * 创建学生
     */
    StudentResponse create(StudentRequest request);

    /**
     * 更新学生
     */
    StudentResponse update(Long id, StudentRequest request);

    /**
     * 删除学生
     */
    void delete(Long id);

    /**
     * 根据ID查询
     */
    StudentResponse getById(Long id);

    /**
     * 根据学号查询
     */
    StudentResponse getByStudentNo(String studentNo);

    /**
     * 分页查询
     */
    PageResult<StudentResponse> query(StudentQueryRequest request);

    /**
     * 获取所有年级
     */
    List<String> getAllGrades();

    /**
     * 获取所有班级
     */
    List<String> getAllClasses();

    /**
     * 统计信息
     */
    Map<String, Object> getStatistics();

    /**
     * 批量创建学生
     */
    List<StudentResponse> batchCreate(List<StudentRequest> requests);

    /**
     * 获取原始实体 (供AI服务使用)
     */
    Student getEntityById(Long id);

    /**
     * 保存实体 (供AI服务使用)
     */
    Student saveEntity(Student student);
}

package org.dylan.service;

import org.dylan.dto.request.CourseScheduleRequest;
import org.dylan.dto.response.CourseScheduleResponse;
import org.dylan.entity.CourseSchedule;

import java.util.List;

/**
 * 课程安排服务接口
 */
public interface CourseScheduleService {

    /**
     * 创建课程安排
     */
    CourseScheduleResponse create(CourseScheduleRequest request);

    /**
     * 批量创建课程安排
     */
    List<CourseScheduleResponse> batchCreate(Long courseId, List<CourseScheduleRequest> requests);

    /**
     * 更新课程安排
     */
    CourseScheduleResponse update(Long id, CourseScheduleRequest request);

    /**
     * 删除课程安排
     */
    void delete(Long id);

    /**
     * 根据课程ID查询所有安排
     */
    List<CourseScheduleResponse> getByCourseId(Long courseId);

    /**
     * 根据ID查询
     */
    CourseScheduleResponse getById(Long id);

    /**
     * 检查教室是否被占用
     */
    boolean isClassroomOccupied(String classroom, Integer dayOfWeek, Integer startSection,
                                 Integer endSection, Long excludeId);

    /**
     * 获取所有教学楼
     */
    List<String> getAllBuildings();

    /**
     * 获取所有教室
     */
    List<String> getAllClassrooms();

    /**
     * 获取原始实体
     */
    CourseSchedule getEntityById(Long id);
}

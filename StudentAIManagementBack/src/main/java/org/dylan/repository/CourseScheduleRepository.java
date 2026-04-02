package org.dylan.repository;

import org.dylan.entity.CourseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 课程安排/课表数据访问层
 */
@Repository
public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, Long> {

    /**
     * 根据课程ID查询所有安排
     */
    List<CourseSchedule> findByCourseId(Long courseId);

    /**
     * 根据星期几查询
     */
    List<CourseSchedule> findByDayOfWeek(Integer dayOfWeek);

    /**
     * 根据教室查询
     */
    List<CourseSchedule> findByClassroom(String classroom);

    /**
     * 根据教学楼查询
     */
    List<CourseSchedule> findByBuilding(String building);

    /**
     * 根据课程ID删除所有安排
     */
    void deleteByCourseId(Long courseId);

    /**
     * 检查某个时间段教室是否被占用（排除指定ID）
     */
    @Query("SELECT COUNT(s) > 0 FROM CourseSchedule s WHERE " +
           "s.classroom = :classroom AND " +
           "s.dayOfWeek = :dayOfWeek AND " +
           "s.id != :excludeId AND " +
           "((s.startSection <= :startSection AND s.endSection >= :startSection) OR " +
           "(s.startSection <= :endSection AND s.endSection >= :endSection) OR " +
           "(s.startSection >= :startSection AND s.endSection <= :endSection))")
    boolean isClassroomOccupied(@Param("classroom") String classroom,
                                @Param("dayOfWeek") Integer dayOfWeek,
                                @Param("startSection") Integer startSection,
                                @Param("endSection") Integer endSection,
                                @Param("excludeId") Long excludeId);

    /**
     * 检查某个时间段教室是否被占用（新建时使用）
     */
    @Query("SELECT COUNT(s) > 0 FROM CourseSchedule s WHERE " +
           "s.classroom = :classroom AND " +
           "s.dayOfWeek = :dayOfWeek AND " +
           "((s.startSection <= :startSection AND s.endSection >= :startSection) OR " +
           "(s.startSection <= :endSection AND s.endSection >= :endSection) OR " +
           "(s.startSection >= :startSection AND s.endSection <= :endSection))")
    boolean isClassroomOccupiedForNew(@Param("classroom") String classroom,
                                      @Param("dayOfWeek") Integer dayOfWeek,
                                      @Param("startSection") Integer startSection,
                                      @Param("endSection") Integer endSection);

    /**
     * 获取所有教学楼列表
     */
    @Query("SELECT DISTINCT s.building FROM CourseSchedule s WHERE s.building IS NOT NULL ORDER BY s.building")
    List<String> findAllBuildings();

    /**
     * 获取所有教室列表
     */
    @Query("SELECT DISTINCT s.classroom FROM CourseSchedule s WHERE s.classroom IS NOT NULL ORDER BY s.classroom")
    List<String> findAllClassrooms();
}

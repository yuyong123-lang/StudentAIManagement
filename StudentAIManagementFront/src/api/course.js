import api from './index'

// ==================== 课程管理 ====================

// 获取课程列表（分页查询）
export const getCourseList = (params) => {
  return api.get('/courses', { params })
}

// 根据ID获取课程
export const getCourseById = (id) => {
  return api.get(`/courses/${id}`)
}

// 根据课程代码获取课程
export const getCourseByCode = (courseCode) => {
  return api.get(`/courses/code/${courseCode}`)
}

// 创建课程
export const createCourse = (data) => {
  return api.post('/courses', data)
}

// 更新课程
export const updateCourse = (id, data) => {
  return api.put(`/courses/${id}`, data)
}

// 删除课程
export const deleteCourse = (id) => {
  return api.delete(`/courses/${id}`)
}

// 获取可选课程列表
export const getAvailableCourses = () => {
  return api.get('/courses/available')
}

// 获取所有院系
export const getAllDepartments = () => {
  return api.get('/courses/departments')
}

// 获取所有学期
export const getAllSemesters = () => {
  return api.get('/courses/semesters')
}

// 获取所有教师
export const getAllTeachers = () => {
  return api.get('/courses/teachers')
}

// 获取课程统计信息
export const getCourseStatistics = () => {
  return api.get('/courses/statistics')
}

// ==================== 课程安排 ====================

// 获取课程的所有安排
export const getCourseSchedules = (courseId) => {
  return api.get(`/courses/${courseId}/schedules`)
}

// 创建课程安排
export const createCourseSchedule = (courseId, data) => {
  return api.post(`/courses/${courseId}/schedules`, data)
}

// 批量设置课程安排
export const batchCreateSchedules = (courseId, data) => {
  return api.post(`/courses/${courseId}/schedules/batch`, data)
}

// 更新课程安排
export const updateCourseSchedule = (scheduleId, data) => {
  return api.put(`/courses/schedules/${scheduleId}`, data)
}

// 删除课程安排
export const deleteCourseSchedule = (scheduleId) => {
  return api.delete(`/courses/schedules/${scheduleId}`)
}

// 检查教室是否被占用
export const checkClassroomOccupied = (params) => {
  return api.get('/courses/schedules/check-occupied', { params })
}

// 获取所有教学楼
export const getAllBuildings = () => {
  return api.get('/courses/buildings')
}

// 获取所有教室
export const getAllClassrooms = () => {
  return api.get('/courses/classrooms')
}

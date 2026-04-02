import api from './index'

// ==================== 学生选课 ====================

// 学生选课
export const selectCourse = (data) => {
  return api.post('/student-courses', data)
}

// 批量选课
export const batchSelectCourse = (studentId, courseIds, selectType = 'NORMAL') => {
  return api.post('/student-courses/batch', courseIds, {
    params: { studentId, selectType }
  })
}

// 学生退课
export const dropCourse = (id) => {
  return api.delete(`/student-courses/${id}`)
}

// 根据学生ID和课程ID退课
export const dropCourseByStudentAndCourse = (studentId, courseId) => {
  return api.delete('/student-courses/by-student-course', {
    params: { studentId, courseId }
  })
}

// 根据ID查询选课记录
export const getStudentCourseById = (id) => {
  return api.get(`/student-courses/${id}`)
}

// 根据学生ID查询选课记录
export const queryByStudentId = (studentId, params) => {
  return api.get(`/student-courses/student/${studentId}`, { params })
}

// 根据课程ID查询选课学生
export const queryByCourseId = (courseId, params) => {
  return api.get(`/student-courses/course/${courseId}`, { params })
}

// 多条件查询选课记录
export const queryStudentCourses = (params) => {
  return api.get('/student-courses', { params })
}

// 检查学生是否已选某门课
export const checkSelected = (studentId, courseId) => {
  return api.get('/student-courses/check-selected', {
    params: { studentId, courseId }
  })
}

// 获取学生某学期的选课列表
export const getStudentSemesterCourses = (studentId, semester) => {
  return api.get(`/student-courses/student/${studentId}/semester/${semester}`)
}

// 获取学生某学期的总学分
export const getStudentSemesterCredits = (studentId, semester) => {
  return api.get(`/student-courses/student/${studentId}/semester/${semester}/credits`)
}

// 更新成绩
export const updateScore = (id, usualScore, examScore) => {
  return api.put(`/student-courses/${id}/score`, null, {
    params: { usualScore, examScore }
  })
}

// 获取学生选课统计信息
export const getStudentCourseStatistics = (studentId) => {
  return api.get(`/student-courses/student/${studentId}/statistics`)
}

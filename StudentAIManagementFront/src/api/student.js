import api from './index'

// 获取学生列表（分页查询）
export const getStudentList = (params) => {
  return api.get('/students', { params })
}

// 根据ID获取学生
export const getStudentById = (id) => {
  return api.get(`/students/${id}`)
}

// 根据学号获取学生
export const getStudentByNo = (studentNo) => {
  return api.get(`/students/no/${studentNo}`)
}

// 创建学生
export const createStudent = (data) => {
  return api.post('/students', data)
}

// 更新学生
export const updateStudent = (id, data) => {
  return api.put(`/students/${id}`, data)
}

// 删除学生
export const deleteStudent = (id) => {
  return api.delete(`/students/${id}`)
}

// 批量创建学生
export const batchCreateStudents = (dataList) => {
  return api.post('/students/batch', dataList)
}

// 获取所有年级
export const getAllGrades = () => {
  return api.get('/students/grades')
}

// 获取所有班级
export const getAllClasses = () => {
  return api.get('/students/classes')
}

// 获取统计信息
export const getStatistics = () => {
  return api.get('/students/statistics')
}

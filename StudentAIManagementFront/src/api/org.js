import api from './index'

// 获取组织树
export const getOrgTree = () => api.get('/org/tree')

// ==================== 学校 ====================
export const getSchoolList = () => api.get('/schools')
export const getSchoolActiveList = () => api.get('/schools/active')
export const getSchoolById = (id) => api.get(`/schools/${id}`)
export const createSchool = (data) => api.post('/schools', data)
export const updateSchool = (id, data) => api.put(`/schools/${id}`, data)
export const deleteSchool = (id) => api.delete(`/schools/${id}`)

// ==================== 年级 ====================
export const getGradeList = () => api.get('/grades')
export const getGradesBySchool = (schoolId) => api.get(`/grades/by-school/${schoolId}`)
export const getActiveGradesBySchool = (schoolId) => api.get(`/grades/by-school/${schoolId}/active`)
export const getGradeById = (id) => api.get(`/grades/${id}`)
export const createGrade = (data) => api.post('/grades', data)
export const updateGrade = (id, data) => api.put(`/grades/${id}`, data)
export const deleteGrade = (id) => api.delete(`/grades/${id}`)

// ==================== 班级 ====================
export const getClassList = () => api.get('/classes')
export const getClassesByGrade = (gradeId) => api.get(`/classes/by-grade/${gradeId}`)
export const getActiveClassesByGrade = (gradeId) => api.get(`/classes/by-grade/${gradeId}/active`)
export const getClassesBySchool = (schoolId) => api.get(`/classes/by-school/${schoolId}`)
export const getClassById = (id) => api.get(`/classes/${id}`)
export const createClass = (data) => api.post('/classes', data)
export const updateClass = (id, data) => api.put(`/classes/${id}`, data)
export const deleteClass = (id) => api.delete(`/classes/${id}`)

import api from './index'

// ==================== 枚举类型 ====================

// 获取所有枚举类型
export const getEnumTypes = () => api.get('/enums/types')

// 获取活跃的枚举类型
export const getActiveEnumTypes = () => api.get('/enums/types/active')

// 根据代码获取枚举类型
export const getEnumTypeByCode = (typeCode) => api.get(`/enums/types/${typeCode}`)

// 根据ID获取枚举类型
export const getEnumTypeById = (id) => api.get(`/enums/types/id/${id}`)

// 创建枚举类型
export const createEnumType = (data) => api.post('/enums/types', data)

// 更新枚举类型
export const updateEnumType = (id, data) => api.put(`/enums/types/${id}`, data)

// 删除枚举类型
export const deleteEnumType = (id) => api.delete(`/enums/types/${id}`)

// ==================== 枚举值 ====================

// 根据类型代码获取枚举值列表
export const getEnumValues = (typeCode) => api.get(`/enums/values/${typeCode}`)

// 根据类型代码和值代码获取枚举值
export const getEnumValueByCode = (typeCode, valueCode) => api.get(`/enums/values/${typeCode}/${valueCode}`)

// 根据ID获取枚举值
export const getEnumValueById = (id) => api.get(`/enums/values/id/${id}`)

// 创建枚举值
export const createEnumValue = (data) => api.post('/enums/values', data)

// 更新枚举值
export const updateEnumValue = (id, data) => api.put(`/enums/values/${id}`, data)

// 删除枚举值
export const deleteEnumValue = (id) => api.delete(`/enums/values/${id}`)

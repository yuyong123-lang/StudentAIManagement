<template>
  <div class="enum-management">
    <!-- 页面头部 -->
    <header class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <span class="title-icon">◈</span>
          枚举管理
        </h1>
        <p class="page-subtitle">管理系统中的枚举类型和值</p>
      </div>
      <div class="header-actions">
        <button class="nexus-btn primary" @click="handleAddType">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="12" y1="5" x2="12" y2="19"/>
            <line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
          <span>添加枚举类型</span>
        </button>
      </div>
    </header>

    <div class="main-content">
      <!-- 左侧枚举类型列表 -->
      <aside class="type-panel">
        <div class="panel-header">
          <h3>枚举类型</h3>
        </div>
        <div class="type-list">
          <div
            v-for="type in enumTypes"
            :key="type.id"
            :class="['type-item', { active: selectedType?.id === type.id }]"
            @click="selectType(type)"
          >
            <div class="type-info">
              <span class="type-name">{{ type.typeName }}</span>
              <span class="type-code">{{ type.typeCode }}</span>
            </div>
            <span class="type-badge" v-if="type.isSystem">系统</span>
          </div>
          <div v-if="enumTypes.length === 0" class="empty-list">
            暂无枚举类型
          </div>
        </div>
      </aside>

      <!-- 右侧枚举值列表 -->
      <main class="value-panel">
        <div v-if="!selectedType" class="empty-detail">
          <div class="empty-icon">◇</div>
          <p>请选择一个枚举类型</p>
        </div>
        <div v-else class="value-content">
          <div class="value-header">
            <div class="header-info">
              <h2>{{ selectedType.typeName }}</h2>
              <span class="type-code-label">代码: {{ selectedType.typeCode }}</span>
            </div>
            <button class="nexus-btn primary" @click="handleAddValue">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="5" x2="12" y2="19"/>
                <line x1="5" y1="12" x2="19" y2="12"/>
              </svg>
              添加枚举值
            </button>
          </div>

          <div class="value-table">
            <table class="nexus-table">
              <thead>
                <tr>
                  <th>排序</th>
                  <th>代码</th>
                  <th>名称</th>
                  <th>描述</th>
                  <th>颜色</th>
                  <th>默认</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(value, index) in enumValues" :key="value.id">
                  <td>{{ value.sortOrder || index + 1 }}</td>
                  <td><code class="value-code">{{ value.valueCode }}</code></td>
                  <td>
                    <span class="value-name" :style="{ color: value.color || '#fff' }">
                      {{ value.valueName }}
                    </span>
                  </td>
                  <td>{{ value.valueDesc || '-' }}</td>
                  <td>
                    <div class="color-preview" :style="{ backgroundColor: value.color || '#666' }"></div>
                  </td>
                  <td>
                    <span v-if="value.isDefault" class="default-badge">默认</span>
                    <span v-else>-</span>
                  </td>
                  <td>
                    <span class="status-badge" :class="value.status === 'ACTIVE' ? 'active' : 'inactive'">
                      {{ value.status === 'ACTIVE' ? '启用' : '禁用' }}
                    </span>
                  </td>
                  <td>
                    <div class="action-btns">
                      <button class="action-btn edit" @click="handleEditValue(value)" title="编辑">✎</button>
                      <button
                        class="action-btn delete"
                        @click="handleDeleteValue(value)"
                        :disabled="value.isSystem"
                        title="删除"
                      >✕</button>
                    </div>
                  </td>
                </tr>
                <tr v-if="enumValues.length === 0">
                  <td colspan="8" class="empty-cell">暂无枚举值</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </main>
    </div>

    <!-- 枚举类型对话框 -->
    <teleport to="body">
      <transition name="modal">
        <div class="nexus-modal-overlay" v-if="typeDialogVisible" @click.self="typeDialogVisible = false">
          <div class="nexus-modal">
            <div class="modal-header">
              <h3 class="modal-title">{{ isEditType ? '编辑枚举类型' : '添加枚举类型' }}</h3>
              <button class="modal-close" @click="typeDialogVisible = false">✕</button>
            </div>
            <div class="modal-body">
              <form class="nexus-form" @submit.prevent="submitType">
                <div class="form-item">
                  <label>类型代码 <span class="required">*</span></label>
                  <input v-model="typeForm.typeCode" placeholder="如：STUDENT_STATUS" :disabled="isEditType" />
                </div>
                <div class="form-item">
                  <label>类型名称 <span class="required">*</span></label>
                  <input v-model="typeForm.typeName" placeholder="如：学生状态" />
                </div>
                <div class="form-item full">
                  <label>描述</label>
                  <textarea v-model="typeForm.description" rows="2" placeholder="类型描述"></textarea>
                </div>
                <div class="form-item">
                  <label>状态</label>
                  <select v-model="typeForm.status">
                    <option value="ACTIVE">启用</option>
                    <option value="INACTIVE">禁用</option>
                  </select>
                </div>
                <div class="form-item">
                  <label>排序</label>
                  <input v-model.number="typeForm.sortOrder" type="number" />
                </div>
              </form>
            </div>
            <div class="modal-footer">
              <button class="nexus-btn secondary" @click="typeDialogVisible = false">取消</button>
              <button class="nexus-btn primary" @click="submitType" :disabled="submitLoading">
                {{ submitLoading ? '保存中...' : '确定' }}
              </button>
            </div>
          </div>
        </div>
      </transition>
    </teleport>

    <!-- 枚举值对话框 -->
    <teleport to="body">
      <transition name="modal">
        <div class="nexus-modal-overlay" v-if="valueDialogVisible" @click.self="valueDialogVisible = false">
          <div class="nexus-modal">
            <div class="modal-header">
              <h3 class="modal-title">{{ isEditValue ? '编辑枚举值' : '添加枚举值' }}</h3>
              <button class="modal-close" @click="valueDialogVisible = false">✕</button>
            </div>
            <div class="modal-body">
              <form class="nexus-form" @submit.prevent="submitValue">
                <div class="form-grid">
                  <div class="form-item">
                    <label>值代码 <span class="required">*</span></label>
                    <input v-model="valueForm.valueCode" placeholder="如：STUDYING" :disabled="isEditValue" />
                  </div>
                  <div class="form-item">
                    <label>值名称 <span class="required">*</span></label>
                    <input v-model="valueForm.valueName" placeholder="如：在读" />
                  </div>
                  <div class="form-item full">
                    <label>描述</label>
                    <input v-model="valueForm.valueDesc" placeholder="值描述" />
                  </div>
                  <div class="form-item">
                    <label>颜色</label>
                    <div class="color-picker">
                      <input type="color" v-model="valueForm.color" />
                      <input v-model="valueForm.color" placeholder="#4ade80" />
                    </div>
                  </div>
                  <div class="form-item">
                    <label>图标</label>
                    <input v-model="valueForm.icon" placeholder="图标名称" />
                  </div>
                  <div class="form-item">
                    <label>状态</label>
                    <select v-model="valueForm.status">
                      <option value="ACTIVE">启用</option>
                      <option value="INACTIVE">禁用</option>
                    </select>
                  </div>
                  <div class="form-item">
                    <label>排序</label>
                    <input v-model.number="valueForm.sortOrder" type="number" />
                  </div>
                  <div class="form-item checkbox">
                    <label>
                      <input type="checkbox" v-model="valueForm.isDefault" />
                      设为默认值
                    </label>
                  </div>
                </div>
              </form>
            </div>
            <div class="modal-footer">
              <button class="nexus-btn secondary" @click="valueDialogVisible = false">取消</button>
              <button class="nexus-btn primary" @click="submitValue" :disabled="submitLoading">
                {{ submitLoading ? '保存中...' : '确定' }}
              </button>
            </div>
          </div>
        </div>
      </transition>
    </teleport>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getEnumTypes,
  createEnumType,
  updateEnumType,
  deleteEnumType,
  getEnumValues,
  createEnumValue,
  updateEnumValue,
  deleteEnumValue
} from '@/api/enum'

// 数据状态
const enumTypes = ref([])
const selectedType = ref(null)
const enumValues = ref([])
const submitLoading = ref(false)

// 枚举类型对话框
const typeDialogVisible = ref(false)
const isEditType = ref(false)
const typeForm = reactive({
  id: null,
  typeCode: '',
  typeName: '',
  description: '',
  status: 'ACTIVE',
  sortOrder: 0
})

// 枚举值对话框
const valueDialogVisible = ref(false)
const isEditValue = ref(false)
const valueForm = reactive({
  id: null,
  typeCode: '',
  valueCode: '',
  valueName: '',
  valueDesc: '',
  color: '#4ade80',
  icon: '',
  isDefault: false,
  status: 'ACTIVE',
  sortOrder: 0
})

// 加载枚举类型列表
const loadEnumTypes = async () => {
  try {
    const response = await getEnumTypes()
    enumTypes.value = response.data || response || []
    // 默认选中第一个
    if (enumTypes.value.length > 0 && !selectedType.value) {
      selectType(enumTypes.value[0])
    }
  } catch (error) {
    console.error('加载枚举类型失败:', error)
    ElMessage.error('加载枚举类型失败')
  }
}

// 选择枚举类型
const selectType = async (type) => {
  selectedType.value = type
  await loadEnumValues(type.typeCode)
}

// 加载枚举值列表
const loadEnumValues = async (typeCode) => {
  try {
    const response = await getEnumValues(typeCode)
    enumValues.value = response.data || response || []
  } catch (error) {
    console.error('加载枚举值失败:', error)
    enumValues.value = []
  }
}

// 添加枚举类型
const handleAddType = () => {
  isEditType.value = false
  Object.assign(typeForm, {
    id: null,
    typeCode: '',
    typeName: '',
    description: '',
    status: 'ACTIVE',
    sortOrder: 0
  })
  typeDialogVisible.value = true
}

// 提交枚举类型
const submitType = async () => {
  if (!typeForm.typeCode || !typeForm.typeName) {
    ElMessage.warning('请填写类型代码和名称')
    return
  }

  submitLoading.value = true
  try {
    const data = { ...typeForm }
    if (isEditType.value) {
      await updateEnumType(typeForm.id, data)
      ElMessage.success('更新成功')
    } else {
      await createEnumType(data)
      ElMessage.success('创建成功')
    }
    typeDialogVisible.value = false
    loadEnumTypes()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

// 添加枚举值
const handleAddValue = () => {
  if (!selectedType.value) return
  isEditValue.value = false
  Object.assign(valueForm, {
    id: null,
    typeCode: selectedType.value.typeCode,
    valueCode: '',
    valueName: '',
    valueDesc: '',
    color: '#4ade80',
    icon: '',
    isDefault: false,
    status: 'ACTIVE',
    sortOrder: enumValues.value.length + 1
  })
  valueDialogVisible.value = true
}

// 编辑枚举值
const handleEditValue = (value) => {
  isEditValue.value = true
  Object.assign(valueForm, {
    id: value.id,
    typeCode: selectedType.value.typeCode,
    valueCode: value.valueCode,
    valueName: value.valueName,
    valueDesc: value.valueDesc || '',
    color: value.color || '#4ade80',
    icon: value.icon || '',
    isDefault: value.isDefault,
    status: value.status,
    sortOrder: value.sortOrder
  })
  valueDialogVisible.value = true
}

// 提交枚举值
const submitValue = async () => {
  if (!valueForm.valueCode || !valueForm.valueName) {
    ElMessage.warning('请填写值代码和名称')
    return
  }

  submitLoading.value = true
  try {
    const data = { ...valueForm, typeCode: selectedType.value.typeCode }
    if (isEditValue.value) {
      await updateEnumValue(valueForm.id, data)
      ElMessage.success('更新成功')
    } else {
      await createEnumValue(data)
      ElMessage.success('创建成功')
    }
    valueDialogVisible.value = false
    loadEnumValues(selectedType.value.typeCode)
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

// 删除枚举值
const handleDeleteValue = async (value) => {
  if (value.isSystem) {
    ElMessage.warning('系统内置枚举值无法删除')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除枚举值"${value.valueName}"吗？`, '提示', { type: 'warning' })
    await deleteEnumValue(value.id)
    ElMessage.success('删除成功')
    loadEnumValues(selectedType.value.typeCode)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}

onMounted(() => {
  loadEnumTypes()
})
</script>

<style scoped>
.enum-management {
  max-width: 1600px;
  margin: 0 auto;
  height: calc(100vh - 100px);
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
  display: flex;
  gap: 20px;
  min-height: 0;
}

/* 类型面板 */
.type-panel {
  width: 320px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  padding: 16px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.panel-header h3 {
  margin: 0;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.type-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.type-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-radius: 10px;
  cursor: pointer;
  margin-bottom: 4px;
  transition: all 0.2s ease;
}

.type-item:hover {
  background: rgba(255, 255, 255, 0.05);
}

.type-item.active {
  background: rgba(0, 240, 255, 0.15);
  border: 1px solid rgba(0, 240, 255, 0.3);
}

.type-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.type-name {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.type-code {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
  font-family: monospace;
}

.type-badge {
  padding: 2px 8px;
  background: rgba(96, 165, 250, 0.2);
  color: #60a5fa;
  font-size: 10px;
  border-radius: 4px;
}

.empty-list {
  text-align: center;
  padding: 40px;
  color: rgba(255, 255, 255, 0.4);
}

/* 值面板 */
.value-panel {
  flex: 1;
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.empty-detail {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.3);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.value-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.value-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.header-info h2 {
  margin: 0 0 6px 0;
  font-size: 18px;
  color: #fff;
}

.type-code-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  font-family: monospace;
}

.value-table {
  flex: 1;
  overflow: auto;
  padding: 0 24px 24px;
}

.nexus-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.nexus-table th {
  padding: 14px 12px;
  text-align: left;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.5);
  font-size: 11px;
  text-transform: uppercase;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.nexus-table td {
  padding: 14px 12px;
  color: rgba(255, 255, 255, 0.8);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.value-code {
  padding: 4px 8px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
  font-size: 12px;
  font-family: monospace;
  color: #00f0ff;
}

.color-preview {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  border: 2px solid rgba(255, 255, 255, 0.2);
}

.default-badge {
  padding: 2px 8px;
  background: rgba(74, 222, 128, 0.2);
  color: #4ade80;
  font-size: 11px;
  border-radius: 4px;
}

.status-badge {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 11px;
}

.status-badge.active {
  background: rgba(74, 222, 128, 0.2);
  color: #4ade80;
}

.status-badge.inactive {
  background: rgba(248, 113, 113, 0.2);
  color: #f87171;
}

.action-btns {
  display: flex;
  gap: 6px;
}

.action-btn {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  font-size: 12px;
}

.action-btn:hover:not(:disabled) {
  background: rgba(0, 240, 255, 0.15);
  color: #00f0ff;
}

.action-btn.delete:hover:not(:disabled) {
  background: rgba(248, 113, 113, 0.15);
  color: #f87171;
}

.action-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.empty-cell {
  text-align: center;
  padding: 40px;
  color: rgba(255, 255, 255, 0.4);
}

/* 颜色选择器 */
.color-picker {
  display: flex;
  gap: 8px;
  align-items: center;
}

.color-picker input[type="color"] {
  width: 40px;
  height: 36px;
  padding: 2px;
  border-radius: 6px;
  cursor: pointer;
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 12px;
  color: #fff;
}

.title-icon {
  color: #00f0ff;
  text-shadow: 0 0 20px rgba(0, 240, 255, 0.5);
}

.page-subtitle {
  margin: 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

.header-actions {
  display: flex;
  gap: 12px;
}

/* 按钮样式 */
.nexus-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  font-family: inherit;
}

.nexus-btn svg {
  width: 16px;
  height: 16px;
}

.nexus-btn.primary {
  background: linear-gradient(135deg, #00f0ff, #7c3aed);
  color: #fff;
  box-shadow: 0 4px 15px rgba(0, 240, 255, 0.3);
}

.nexus-btn.secondary {
  background: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(255, 255, 255, 0.15);
}

/* 表单样式 */
.nexus-form .form-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-item.full {
  grid-column: 1 / -1;
}

.form-item.checkbox {
  flex-direction: row;
  align-items: center;
}

.form-item.checkbox label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.form-item.checkbox input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
}

.form-item label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
}

.form-item .required {
  color: #f87171;
}

.form-item input,
.form-item select,
.form-item textarea {
  padding: 12px 14px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: #fff;
  font-size: 13px;
}

.form-item input:focus,
.form-item select:focus,
.form-item textarea:focus {
  outline: none;
  border-color: rgba(0, 240, 255, 0.5);
}

.form-item input:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.form-item select {
  cursor: pointer;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 24 24' fill='none' stroke='rgba(255,255,255,0.5)' stroke-width='2'%3E%3Cpath d='M6 9l6 6 6-6'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 14px center;
  padding-right: 40px;
}

.form-item select option {
  background: #1a1a2e;
}

/* 模态框 */
.nexus-modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.7);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.nexus-modal {
  width: 100%;
  max-width: 500px;
  max-height: 90vh;
  background: linear-gradient(180deg, rgba(20, 20, 35, 0.98), rgba(15, 15, 25, 0.98));
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.modal-title {
  font-size: 16px;
  margin: 0;
  color: #fff;
}

.modal-close {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.5);
  font-size: 18px;
  cursor: pointer;
}

.modal-close:hover {
  color: #f87171;
}

.modal-body {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}
</style>

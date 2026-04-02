<template>
  <div class="nexus-management">
    <!-- 页面头部 -->
    <header class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <span class="title-icon">◈</span>
          组织架构管理
        </h1>
        <p class="page-subtitle">学校 - 年级 - 班级 树形结构管理</p>
      </div>
      <div class="header-actions">
        <button class="nexus-btn secondary" @click="loadOrgTree">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 12a9 9 0 11-2.636-6.364"/>
            <path d="M21 3v6h-6"/>
          </svg>
          <span>刷新</span>
        </button>
        <button class="nexus-btn primary" @click="handleAddSchool">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="12" y1="5" x2="12" y2="19"/>
            <line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
          <span>添加学校</span>
        </button>
      </div>
    </header>

    <div class="main-content">
      <!-- 左侧树形区域 -->
      <aside class="tree-panel">
        <div class="panel-header">
          <h3>组织架构</h3>
          <div class="nexus-input">
            <input v-model="searchKeyword" placeholder="搜索..." @input="filterTree" />
          </div>
        </div>
        <div class="tree-container">
          <div v-if="loading" class="loading-overlay">
            <div class="loading-spinner">
              <div class="spinner-ring"></div>
              <span>加载中...</span>
            </div>
          </div>
          <div v-else-if="filteredTree.length === 0" class="empty-state">
            <div class="empty-icon">◎</div>
            <p>暂无数据</p>
          </div>
          <div v-else class="tree-view">
            <div class="tree-node-wrapper" v-for="school in filteredTree" :key="school.id">
              <!-- 学校节点 -->
              <div class="tree-node school" :class="{ selected: selectedNode?.id === school.id && selectedNode?.type === 'school' }">
                <div class="node-content" @click="selectNode(school, 'school')">
                  <span class="expand-icon" @click.stop="toggleExpand(school.id)">
                    {{ expandedKeys.includes(school.id) ? '▼' : '▶' }}
                  </span>
                  <span class="node-icon">🏛️</span>
                  <span class="node-label">{{ school.label }}</span>
                  <span class="node-count">{{ school.children?.length || 0 }} 个年级</span>
                </div>
                <div class="node-actions">
                  <button class="action-btn add" @click.stop="handleAddGrade(school)" title="添加年级">+</button>
                  <button class="action-btn edit" @click.stop="handleEditSchool(school)" title="编辑">✎</button>
                  <button class="action-btn delete" @click.stop="handleDeleteSchool(school)" title="删除">✕</button>
                </div>
              </div>
              <!-- 年级节点 -->
              <div v-if="expandedKeys.includes(school.id) && school.children" class="tree-children">
                <div class="tree-node-wrapper" v-for="grade in school.children" :key="grade.id">
                  <div class="tree-node grade" :class="{ selected: selectedNode?.id === grade.id && selectedNode?.type === 'grade' }">
                    <div class="node-content" @click="selectNode(grade, 'grade')">
                      <span class="expand-icon" @click.stop="toggleExpand(grade.id)">
                        {{ expandedKeys.includes(grade.id) ? '▼' : '▶' }}
                      </span>
                      <span class="node-icon">📚</span>
                      <span class="node-label">{{ grade.label }}</span>
                      <span class="node-count">{{ grade.children?.length || 0 }} 个班级</span>
                    </div>
                    <div class="node-actions">
                      <button class="action-btn add" @click.stop="handleAddClass(grade)" title="添加班级">+</button>
                      <button class="action-btn edit" @click.stop="handleEditGrade(grade)" title="编辑">✎</button>
                      <button class="action-btn delete" @click.stop="handleDeleteGrade(grade)" title="删除">✕</button>
                    </div>
                  </div>
                  <!-- 班级节点 -->
                  <div v-if="expandedKeys.includes(grade.id) && grade.children" class="tree-children">
                    <div class="tree-node class"
                         v-for="cls in grade.children"
                         :key="cls.id"
                         :class="{ selected: selectedNode?.id === cls.id && selectedNode?.type === 'class' }">
                      <div class="node-content" @click="selectNode(cls, 'class')">
                        <span class="expand-icon placeholder"></span>
                        <span class="node-icon">👥</span>
                        <span class="node-label">{{ cls.label }}</span>
                        <span class="node-count">{{ cls.studentCount || 0 }} 人</span>
                      </div>
                      <div class="node-actions">
                        <button class="action-btn edit" @click.stop="handleEditClass(cls)" title="编辑">✎</button>
                        <button class="action-btn delete" @click.stop="handleDeleteClass(cls)" title="删除">✕</button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </aside>

      <!-- 右侧详情区域 -->
      <main class="detail-panel">
        <div v-if="!selectedNode" class="empty-detail">
          <div class="empty-icon">◇</div>
          <p>请选择一个节点查看详情</p>
        </div>
        <div v-else class="detail-content">
          <div class="detail-header">
            <div class="node-type-badge" :class="selectedNode.type">
              {{ getTypeLabel(selectedNode.type) }}
            </div>
            <h2>{{ selectedNode.label }}</h2>
          </div>
          <div class="detail-body">
            <div class="info-grid">
              <div class="info-item">
                <label>代码</label>
                <span>{{ selectedNode.code || '-' }}</span>
              </div>
              <div class="info-item">
                <label>状态</label>
                <span class="status-badge" :class="selectedNode.status === 'ACTIVE' ? 'active' : 'inactive'">
                  {{ selectedNode.status === 'ACTIVE' ? '启用' : '禁用' }}
                </span>
              </div>
              <div class="info-item">
                <label>排序</label>
                <span>{{ selectedNode.sortOrder || 0 }}</span>
              </div>
              <div class="info-item">
                <label>描述</label>
                <span>{{ selectedNode.description || '-' }}</span>
              </div>
              <template v-if="selectedNode.type === 'class'">
                <div class="info-item">
                  <label>班主任</label>
                  <span>{{ selectedNode.headTeacher || '-' }}</span>
                </div>
                <div class="info-item">
                  <label>教室</label>
                  <span>{{ selectedNode.classroom || '-' }}</span>
                </div>
                <div class="info-item">
                  <label>容量</label>
                  <span>{{ selectedNode.capacity || 50 }}</span>
                </div>
                <div class="info-item">
                  <label>当前人数</label>
                  <span class="highlight">{{ selectedNode.currentCount || 0 }}</span>
                </div>
              </template>
            </div>
          </div>
          <div class="detail-actions">
            <button class="nexus-btn secondary" @click="handleEdit">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
              </svg>
              编辑
            </button>
            <button v-if="selectedNode.type !== 'class'" class="nexus-btn primary" @click="handleAddChild">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="5" x2="12" y2="19"/>
                <line x1="5" y1="12" x2="19" y2="12"/>
              </svg>
              添加下级
            </button>
            <button class="nexus-btn danger" @click="handleDelete">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M3 6h18"/>
                <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
              </svg>
              删除
            </button>
          </div>
        </div>
      </main>
    </div>

    <!-- 对话框 -->
    <teleport to="body">
      <transition name="modal">
        <div class="nexus-modal-overlay" v-if="dialogVisible" @click.self="dialogVisible = false">
          <div class="nexus-modal">
            <div class="modal-header">
              <h3 class="modal-title">{{ dialogTitle }}</h3>
              <button class="modal-close" @click="dialogVisible = false">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="18" y1="6" x2="6" y2="18"/>
                  <line x1="6" y1="6" x2="18" y2="18"/>
                </svg>
              </button>
            </div>
            <div class="modal-body">
              <form class="nexus-form" @submit.prevent="handleSubmit">
                <div class="form-grid">
                  <!-- 学校表单 -->
                  <template v-if="formType === 'school'">
                    <div class="form-item">
                      <label>学校名称 <span class="required">*</span></label>
                      <input v-model="form.name" placeholder="请输入学校名称" />
                    </div>
                    <div class="form-item">
                      <label>学校代码</label>
                      <input v-model="form.code" placeholder="请输入学校代码" />
                    </div>
                    <div class="form-item">
                      <label>学校类型</label>
                      <select v-model="form.type">
                        <option value="">请选择</option>
                        <option value="PRIMARY">小学</option>
                        <option value="MIDDLE">初中</option>
                        <option value="HIGH">高中</option>
                        <option value="UNIVERSITY">大学</option>
                      </select>
                    </div>
                    <div class="form-item">
                      <label>联系电话</label>
                      <input v-model="form.contactPhone" placeholder="请输入联系电话" />
                    </div>
                    <div class="form-item full">
                      <label>地址</label>
                      <input v-model="form.address" placeholder="请输入地址" />
                    </div>
                  </template>

                  <!-- 年级表单 -->
                  <template v-else-if="formType === 'grade'">
                    <div class="form-item full">
                      <label>所属学校 <span class="required">*</span></label>
                      <select v-model="form.schoolId" required>
                        <option value="">请选择学校</option>
                        <option v-for="s in schools" :key="s.id" :value="s.id">{{ s.label }}</option>
                      </select>
                    </div>
                    <div class="form-item">
                      <label>年级名称 <span class="required">*</span></label>
                      <input v-model="form.name" placeholder="如：2024级" />
                    </div>
                    <div class="form-item">
                      <label>年级代码</label>
                      <input v-model="form.code" placeholder="请输入年级代码" />
                    </div>
                    <div class="form-item">
                      <label>年级级别</label>
                      <input v-model.number="form.level" type="number" placeholder="如：1表示一年级" />
                    </div>
                    <div class="form-item">
                      <label>学年起始年</label>
                      <input v-model="form.year" placeholder="如：2024" />
                    </div>
                  </template>

                  <!-- 班级表单 -->
                  <template v-else-if="formType === 'class'">
                    <div class="form-item full">
                      <label>所属年级 <span class="required">*</span></label>
                      <select v-model="form.gradeId" required>
                        <option value="">请选择年级</option>
                        <option v-for="g in allGrades" :key="g.id" :value="g.id">{{ g.schoolName }} - {{ g.label }}</option>
                      </select>
                    </div>
                    <div class="form-item">
                      <label>班级名称 <span class="required">*</span></label>
                      <input v-model="form.name" placeholder="如：计算机1班" />
                    </div>
                    <div class="form-item">
                      <label>班级代码</label>
                      <input v-model="form.code" placeholder="请输入班级代码" />
                    </div>
                    <div class="form-item">
                      <label>教室位置</label>
                      <input v-model="form.classroom" placeholder="请输入教室位置" />
                    </div>
                    <div class="form-item">
                      <label>班主任</label>
                      <input v-model="form.headTeacher" placeholder="请输入班主任姓名" />
                    </div>
                    <div class="form-item">
                      <label>班级容量</label>
                      <input v-model.number="form.capacity" type="number" placeholder="默认50人" />
                    </div>
                  </template>

                  <div class="form-item">
                    <label>状态</label>
                    <select v-model="form.status">
                      <option value="ACTIVE">启用</option>
                      <option value="INACTIVE">禁用</option>
                    </select>
                  </div>
                  <div class="form-item">
                    <label>排序</label>
                    <input v-model.number="form.sortOrder" type="number" placeholder="数字越小越靠前" />
                  </div>
                  <div class="form-item full">
                    <label>描述</label>
                    <textarea v-model="form.description" rows="2" placeholder="备注信息"></textarea>
                  </div>
                </div>
              </form>
            </div>
            <div class="modal-footer">
              <button class="nexus-btn secondary" @click="dialogVisible = false">取消</button>
              <button class="nexus-btn primary" @click="handleSubmit" :disabled="submitLoading">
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getOrgTree,
  getSchoolList,
  createSchool,
  updateSchool,
  deleteSchool,
  getGradeList,
  createGrade,
  updateGrade,
  deleteGrade,
  getClassList,
  createClass,
  updateClass,
  deleteClass
} from '@/api/org'

// 数据状态
const loading = ref(false)
const submitLoading = ref(false)
const orgTree = ref([])
const schools = ref([])
const allGrades = ref([])
const expandedKeys = ref([])
const selectedNode = ref(null)
const searchKeyword = ref('')

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formType = ref('school')
const isEdit = ref(false)

const form = reactive({
  id: null,
  name: '',
  code: '',
  type: '',
  address: '',
  contactPhone: '',
  description: '',
  status: 'ACTIVE',
  sortOrder: 0,
  schoolId: null,
  level: null,
  year: '',
  gradeId: null,
  classroom: '',
  capacity: 50,
  headTeacher: ''
})

// 过滤后的树
const filteredTree = computed(() => {
  if (!searchKeyword.value) return orgTree.value
  return filterNodes(orgTree.value, searchKeyword.value.toLowerCase())
})

const filterNodes = (nodes, keyword) => {
  return nodes.reduce((acc, node) => {
    const match = node.label.toLowerCase().includes(keyword)
    const children = node.children ? filterNodes(node.children, keyword) : []
    if (match || children.length > 0) {
      acc.push({ ...node, children })
    }
    return acc
  }, [])
}

// 加载组织树
const loadOrgTree = async () => {
  loading.value = true
  try {
    const response = await getOrgTree()
    const result = response.data || response
    orgTree.value = result.children || []
    // 默认展开第一个学校
    if (orgTree.value.length > 0) {
      expandedKeys.value = [orgTree.value[0].id]
    }
  } catch (error) {
    console.error('加载组织树失败:', error)
    ElMessage.error('加载组织树失败')
  } finally {
    loading.value = false
  }
}

// 加载学校和年级列表（用于表单选择）
const loadFormData = async () => {
  try {
    const [schoolRes, gradeRes] = await Promise.all([
      getSchoolList(),
      getGradeList()
    ])
    schools.value = (schoolRes.data || schoolRes || []).map(s => ({
      id: s.id,
      label: s.name
    }))
    allGrades.value = (gradeRes.data || gradeRes || []).map(g => ({
      id: g.id,
      label: g.name,
      schoolName: g.schoolName
    }))
  } catch (error) {
    console.error('加载表单数据失败:', error)
  }
}

const toggleExpand = (id) => {
  const index = expandedKeys.value.indexOf(id)
  if (index > -1) {
    expandedKeys.value.splice(index, 1)
  } else {
    expandedKeys.value.push(id)
  }
}

const selectNode = (node, type) => {
  selectedNode.value = { ...node, type }
}

const getTypeLabel = (type) => {
  const labels = { school: '学校', grade: '年级', class: '班级' }
  return labels[type] || type
}

const filterTree = () => {
  if (searchKeyword.value) {
    expandedKeys.value = getAllIds(orgTree.value)
  }
}

const getAllIds = (nodes) => {
  let ids = []
  nodes.forEach(node => {
    if (node.id) ids.push(node.id)
    if (node.children) ids = ids.concat(getAllIds(node.children))
  })
  return ids
}

// 添加学校
const handleAddSchool = () => {
  isEdit.value = false
  formType.value = 'school'
  dialogTitle.value = '添加学校'
  resetForm()
  dialogVisible.value = true
}

// 添加年级
const handleAddGrade = (school) => {
  isEdit.value = false
  formType.value = 'grade'
  dialogTitle.value = '添加年级'
  resetForm()
  form.schoolId = school.id
  dialogVisible.value = true
}

// 添加班级
const handleAddClass = (grade) => {
  isEdit.value = false
  formType.value = 'class'
  dialogTitle.value = '添加班级'
  resetForm()
  form.gradeId = grade.id
  dialogVisible.value = true
}

// 编辑
const handleEditSchool = (school) => {
  isEdit.value = true
  formType.value = 'school'
  dialogTitle.value = '编辑学校'
  resetForm()
  form.id = school.id
  form.name = school.label
  form.code = school.code || ''
  form.status = school.status || 'ACTIVE'
  form.sortOrder = school.sortOrder || 0
  form.description = school.description || ''
  dialogVisible.value = true
}

const handleEditGrade = (grade) => {
  isEdit.value = true
  formType.value = 'grade'
  dialogTitle.value = '编辑年级'
  resetForm()
  form.id = grade.id
  form.name = grade.label
  form.code = grade.code || ''
  form.status = grade.status || 'ACTIVE'
  form.sortOrder = grade.sortOrder || 0
  form.description = grade.description || ''
  form.schoolId = grade.parentId
  dialogVisible.value = true
}

const handleEditClass = (cls) => {
  isEdit.value = true
  formType.value = 'class'
  dialogTitle.value = '编辑班级'
  resetForm()
  form.id = cls.id
  form.name = cls.label
  form.code = cls.code || ''
  form.status = cls.status || 'ACTIVE'
  form.sortOrder = cls.sortOrder || 0
  form.description = cls.description || ''
  form.gradeId = cls.parentId
  form.classroom = cls.classroom || ''
  form.capacity = cls.capacity || 50
  form.headTeacher = cls.headTeacher || ''
  dialogVisible.value = true
}

// 详情面板操作
const handleEdit = () => {
  if (!selectedNode.value) return
  if (selectedNode.value.type === 'school') handleEditSchool(selectedNode.value)
  else if (selectedNode.value.type === 'grade') handleEditGrade(selectedNode.value)
  else if (selectedNode.value.type === 'class') handleEditClass(selectedNode.value)
}

const handleAddChild = () => {
  if (!selectedNode.value) return
  if (selectedNode.value.type === 'school') handleAddGrade(selectedNode.value)
  else if (selectedNode.value.type === 'grade') handleAddClass(selectedNode.value)
}

const handleDelete = () => {
  if (!selectedNode.value) return
  if (selectedNode.value.type === 'school') handleDeleteSchool(selectedNode.value)
  else if (selectedNode.value.type === 'grade') handleDeleteGrade(selectedNode.value)
  else if (selectedNode.value.type === 'class') handleDeleteClass(selectedNode.value)
}

// 删除
const handleDeleteSchool = async (school) => {
  try {
    await ElMessageBox.confirm(`确定要删除学校"${school.label}"吗？`, '提示', { type: 'warning' })
    await deleteSchool(school.id)
    ElMessage.success('删除成功')
    selectedNode.value = null
    loadOrgTree()
    loadFormData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}

const handleDeleteGrade = async (grade) => {
  try {
    await ElMessageBox.confirm(`确定要删除年级"${grade.label}"吗？`, '提示', { type: 'warning' })
    await deleteGrade(grade.id)
    ElMessage.success('删除成功')
    selectedNode.value = null
    loadOrgTree()
    loadFormData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}

const handleDeleteClass = async (cls) => {
  try {
    await ElMessageBox.confirm(`确定要删除班级"${cls.label}"吗？`, '提示', { type: 'warning' })
    await deleteClass(cls.id)
    ElMessage.success('删除成功')
    selectedNode.value = null
    loadOrgTree()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!form.name) {
    ElMessage.warning('请填写名称')
    return
  }

  submitLoading.value = true
  try {
    let apiCall
    const data = { ...form }

    if (formType.value === 'school') {
      if (isEdit.value) apiCall = updateSchool(form.id, data)
      else apiCall = createSchool(data)
    } else if (formType.value === 'grade') {
      if (!form.schoolId) {
        ElMessage.warning('请选择所属学校')
        submitLoading.value = false
        return
      }
      if (isEdit.value) apiCall = updateGrade(form.id, data)
      else apiCall = createGrade(data)
    } else {
      if (!form.gradeId) {
        ElMessage.warning('请选择所属年级')
        submitLoading.value = false
        return
      }
      if (isEdit.value) apiCall = updateClass(form.id, data)
      else apiCall = createClass(data)
    }

    await apiCall
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    loadOrgTree()
    loadFormData()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

const resetForm = () => {
  Object.assign(form, {
    id: null,
    name: '',
    code: '',
    type: '',
    address: '',
    contactPhone: '',
    description: '',
    status: 'ACTIVE',
    sortOrder: 0,
    schoolId: null,
    level: null,
    year: '',
    gradeId: null,
    classroom: '',
    capacity: 50,
    headTeacher: ''
  })
}

onMounted(() => {
  loadOrgTree()
  loadFormData()
})
</script>

<style scoped>
.nexus-management {
  max-width: 1600px;
  margin: 0 auto;
  height: calc(100vh - 140px);
  display: flex;
  flex-direction: column;
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.page-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 12px;
  color: #fff;
}

.title-icon {
  color: var(--accent-cyan, #00f0ff);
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

.nexus-btn.primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 240, 255, 0.4);
}

.nexus-btn.secondary {
  background: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.nexus-btn.secondary:hover {
  background: rgba(255, 255, 255, 0.12);
  border-color: rgba(0, 240, 255, 0.3);
}

.nexus-btn.danger {
  background: rgba(248, 113, 113, 0.15);
  color: #f87171;
  border: 1px solid rgba(248, 113, 113, 0.3);
}

.nexus-btn.danger:hover {
  background: rgba(248, 113, 113, 0.25);
}

/* 主内容区域 */
.main-content {
  flex: 1;
  display: flex;
  gap: 20px;
  min-height: 0;
}

/* 树形面板 */
.tree-panel {
  width: 400px;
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
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.8);
}

.nexus-input input {
  width: 100%;
  padding: 10px 14px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 13px;
  transition: all 0.3s ease;
}

.nexus-input input::placeholder {
  color: rgba(255, 255, 255, 0.3);
}

.nexus-input input:focus {
  outline: none;
  border-color: rgba(0, 240, 255, 0.5);
  box-shadow: 0 0 0 3px rgba(0, 240, 255, 0.1);
}

.tree-container {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.loading-overlay {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 200px;
}

.loading-spinner {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
}

.spinner-ring {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(0, 240, 255, 0.2);
  border-top-color: #00f0ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  color: rgba(255, 255, 255, 0.4);
}

.empty-state .empty-icon {
  font-size: 36px;
  margin-bottom: 12px;
}

/* 树节点样式 */
.tree-node-wrapper {
  margin-bottom: 2px;
}

.tree-node {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-bottom: 4px;
}

.tree-node:hover {
  background: rgba(255, 255, 255, 0.05);
}

.tree-node.selected {
  background: rgba(0, 240, 255, 0.15);
  border: 1px solid rgba(0, 240, 255, 0.3);
}

.node-content {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.expand-icon {
  width: 16px;
  font-size: 10px;
  color: rgba(255, 255, 255, 0.4);
  cursor: pointer;
  transition: transform 0.2s ease;
  flex-shrink: 0;
}

.expand-icon.placeholder {
  visibility: hidden;
}

.node-icon {
  font-size: 14px;
  flex-shrink: 0;
}

.node-label {
  flex: 1;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.node-count {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
  flex-shrink: 0;
}

.node-actions {
  display: none;
  gap: 4px;
}

.tree-node:hover .node-actions {
  display: flex;
}

.action-btn {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  border: none;
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.action-btn.add:hover {
  background: rgba(74, 222, 128, 0.2);
  color: #4ade80;
}

.action-btn.edit:hover {
  background: rgba(0, 240, 255, 0.2);
  color: #00f0ff;
}

.action-btn.delete:hover {
  background: rgba(248, 113, 113, 0.2);
  color: #f87171;
}

.tree-children {
  margin-left: 24px;
  padding-left: 12px;
  border-left: 1px dashed rgba(255, 255, 255, 0.1);
}

/* 详情面板 */
.detail-panel {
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

.empty-detail .empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.detail-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.detail-header {
  padding: 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.node-type-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
  margin-bottom: 12px;
}

.node-type-badge.school {
  background: rgba(96, 165, 250, 0.2);
  color: #60a5fa;
}

.node-type-badge.grade {
  background: rgba(167, 139, 250, 0.2);
  color: #a78bfa;
}

.node-type-badge.class {
  background: rgba(74, 222, 128, 0.2);
  color: #4ade80;
}

.detail-header h2 {
  margin: 0;
  font-size: 20px;
  color: #fff;
}

.detail-body {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.info-item label {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-item span {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.info-item .highlight {
  color: #00f0ff;
  font-family: 'Orbitron', sans-serif;
}

.status-badge {
  display: inline-flex;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  width: fit-content;
}

.status-badge.active {
  background: rgba(74, 222, 128, 0.2);
  color: #4ade80;
}

.status-badge.inactive {
  background: rgba(248, 113, 113, 0.2);
  color: #f87171;
}

.detail-actions {
  padding: 20px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  display: flex;
  gap: 12px;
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

.form-item label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  font-weight: 500;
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
  font-family: inherit;
  transition: all 0.3s ease;
}

.form-item input::placeholder,
.form-item textarea::placeholder {
  color: rgba(255, 255, 255, 0.3);
}

.form-item input:focus,
.form-item select:focus,
.form-item textarea:focus {
  outline: none;
  border-color: rgba(0, 240, 255, 0.5);
  box-shadow: 0 0 0 3px rgba(0, 240, 255, 0.1);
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
  color: #fff;
}

.form-item textarea {
  resize: vertical;
  min-height: 60px;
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
  max-width: 600px;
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
  font-family: 'Orbitron', sans-serif;
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  color: #fff;
}

.modal-close {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.modal-close svg {
  width: 18px;
  height: 18px;
}

.modal-close:hover {
  background: rgba(248, 113, 113, 0.15);
  border-color: rgba(248, 113, 113, 0.3);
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

/* 模态框动画 */
.modal-enter-active,
.modal-leave-active {
  transition: all 0.3s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-from .nexus-modal,
.modal-leave-to .nexus-modal {
  transform: scale(0.95) translateY(20px);
}

/* 滚动条 */
::-webkit-scrollbar {
  width: 6px;
}

::-webkit-scrollbar-track {
  background: transparent;
}

::-webkit-scrollbar-thumb {
  background: rgba(0, 240, 255, 0.3);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 240, 255, 0.5);
}
</style>

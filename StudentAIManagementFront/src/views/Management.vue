<template>
  <div class="nexus-management">
    <!-- 页面头部 -->
    <header class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <span class="title-icon">◈</span>
          学生管理
        </h1>
        <p class="page-subtitle">学生信息数据管理与查询</p>
      </div>
      <div class="header-actions">
        <button class="nexus-btn secondary" @click="fetchStudentList">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 12a9 9 0 11-2.636-6.364"/>
            <path d="M21 3v6h-6"/>
          </svg>
          <span>刷新</span>
        </button>
        <button class="nexus-btn primary" @click="handleAdd">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="12" y1="5" x2="12" y2="19"/>
            <line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
          <span>新增学生</span>
        </button>
      </div>
    </header>

    <!-- 搜索面板 -->
    <section class="search-panel">
      <div class="search-grid">
        <div class="search-item">
          <label>关键词</label>
          <div class="nexus-input">
            <input
              v-model="searchParams.keyword"
              placeholder="姓名 / 学号"
              @keyup.enter="handleSearch"
            />
          </div>
        </div>
        <div class="search-item">
          <label>年级</label>
          <div class="nexus-select">
            <select v-model="searchParams.grade">
              <option value="">全部年级</option>
              <option v-for="g in grades" :key="g" :value="g">{{ g }}</option>
            </select>
          </div>
        </div>
        <div class="search-item">
          <label>班级</label>
          <div class="nexus-select">
            <select v-model="searchParams.className">
              <option value="">全部班级</option>
              <option v-for="c in classes" :key="c" :value="c">{{ c }}</option>
            </select>
          </div>
        </div>
        <div class="search-item">
          <label>状态</label>
          <div class="nexus-select">
            <select v-model="searchParams.status">
              <option value="">全部状态</option>
              <option value="STUDYING">在读</option>
              <option value="SUSPENSION">休学</option>
              <option value="GRADUATED">毕业</option>
            </select>
          </div>
        </div>
        <div class="search-actions">
          <button class="nexus-btn ghost" @click="resetSearch">重置</button>
          <button class="nexus-btn primary" @click="handleSearch">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="11" cy="11" r="8"/>
              <path d="m21 21-4.35-4.35"/>
            </svg>
            <span>搜索</span>
          </button>
        </div>
      </div>
    </section>

    <!-- 数据表格 -->
    <section class="data-section">
      <div class="table-container" :class="{ loading: loading }">
        <!-- 加载动画 -->
        <div class="loading-overlay" v-if="loading">
          <div class="loading-spinner">
            <div class="spinner-ring"></div>
            <span>数据加载中...</span>
          </div>
        </div>

        <!-- 表格 -->
        <table class="nexus-table">
          <thead>
            <tr>
              <th class="col-id">ID</th>
              <th class="col-no">学号</th>
              <th class="col-name">姓名</th>
              <th class="col-gender">性别</th>
              <th class="col-grade">年级</th>
              <th class="col-class">班级</th>
              <th class="col-major">专业</th>
              <th class="col-phone">电话</th>
              <th class="col-status">状态</th>
              <th class="col-actions">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(row, index) in tableData" :key="row.id" :style="{ '--delay': index * 0.03 + 's' }">
              <td class="col-id"><span class="cell-id">#{{ row.id }}</span></td>
              <td class="col-no"><span class="cell-code">{{ row.studentNo }}</span></td>
              <td class="col-name">
                <div class="cell-user">
                  <div class="user-avatar" :class="row.gender?.toLowerCase()">
                    {{ row.name?.charAt(0) }}
                  </div>
                  <span class="user-name">{{ row.name }}</span>
                </div>
              </td>
              <td class="col-gender">{{ row.gender === 'MALE' ? '男' : row.gender === 'FEMALE' ? '女' : '-' }}</td>
              <td class="col-grade">{{ row.grade }}</td>
              <td class="col-class">{{ row.className }}</td>
              <td class="col-major">{{ row.major }}</td>
              <td class="col-phone">{{ row.phone || '-' }}</td>
              <td class="col-status">
                <span class="status-badge" :class="getStatusClass(row.status)">
                  <span class="status-dot"></span>
                  {{ getStatusLabel(row.status) }}
                </span>
              </td>
              <td class="col-actions">
                <div class="action-btns">
                  <button class="action-btn edit" @click="handleEdit(row)" title="编辑">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                    </svg>
                  </button>
                  <button class="action-btn delete" @click="handleDelete(row)" title="删除">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M3 6h18"/>
                      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                    </svg>
                  </button>
                </div>
              </td>
            </tr>
            <tr v-if="tableData.length === 0 && !loading">
              <td colspan="10" class="empty-cell">
                <div class="empty-state">
                  <div class="empty-icon">◎</div>
                  <p>暂无数据</p>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页 -->
      <div class="pagination-bar">
        <div class="pagination-info">
          共 <span class="highlight">{{ total }}</span> 条记录
        </div>
        <div class="pagination-controls">
          <select class="page-size-select" v-model="pageSize" @change="fetchStudentList">
            <option :value="10">10条/页</option>
            <option :value="20">20条/页</option>
            <option :value="50">50条/页</option>
            <option :value="100">100条/页</option>
          </select>
          <div class="page-buttons">
            <button class="page-btn" :disabled="pageNum <= 1" @click="changePage(pageNum - 1)">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M15 18l-6-6 6-6"/>
              </svg>
            </button>
            <span class="page-current">{{ pageNum }} / {{ totalPages }}</span>
            <button class="page-btn" :disabled="pageNum >= totalPages" @click="changePage(pageNum + 1)">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M9 18l6-6-6-6"/>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </section>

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
                  <div class="form-item">
                    <label>学号 <span class="required">*</span></label>
                    <input v-model="form.studentNo" placeholder="请输入学号" />
                  </div>
                  <div class="form-item">
                    <label>姓名 <span class="required">*</span></label>
                    <input v-model="form.name" placeholder="请输入姓名" />
                  </div>
                  <div class="form-item">
                    <label>性别</label>
                    <select v-model="form.gender">
                      <option value="">请选择</option>
                      <option value="MALE">男</option>
                      <option value="FEMALE">女</option>
                    </select>
                  </div>
                  <div class="form-item">
                    <label>出生日期</label>
                    <input v-model="form.birthDate" type="date" />
                  </div>
                  <div class="form-item">
                    <label>年级 <span class="required">*</span></label>
                    <input v-model="form.grade" placeholder="如：2024级" />
                  </div>
                  <div class="form-item">
                    <label>班级 <span class="required">*</span></label>
                    <input v-model="form.className" placeholder="如：计算机1班" />
                  </div>
                  <div class="form-item">
                    <label>专业</label>
                    <input v-model="form.major" placeholder="请输入专业" />
                  </div>
                  <div class="form-item">
                    <label>院系</label>
                    <input v-model="form.department" placeholder="请输入院系" />
                  </div>
                  <div class="form-item">
                    <label>联系电话</label>
                    <input v-model="form.phone" placeholder="请输入电话" />
                  </div>
                  <div class="form-item">
                    <label>邮箱</label>
                    <input v-model="form.email" type="email" placeholder="请输入邮箱" />
                  </div>
                  <div class="form-item">
                    <label>入学日期</label>
                    <input v-model="form.enrollmentDate" type="date" />
                  </div>
                  <div class="form-item">
                    <label>状态</label>
                    <select v-model="form.status">
                      <option value="STUDYING">在读</option>
                      <option value="SUSPENSION">休学</option>
                      <option value="GRADUATED">毕业</option>
                    </select>
                  </div>
                </div>
                <div class="form-item full">
                  <label>家庭住址</label>
                  <input v-model="form.address" placeholder="请输入家庭住址" />
                </div>
                <div class="form-item full">
                  <label>备注</label>
                  <textarea v-model="form.remark" rows="2" placeholder="备注信息"></textarea>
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
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getStudentList,
  createStudent,
  updateStudent,
  deleteStudent,
  getAllGrades,
  getAllClasses
} from '@/api/student'
import { getGradeList, getActiveClassesByGrade } from '@/api/org'
import { getEnumValues } from '@/api/enum'

// 数据状态
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const grades = ref([])
const classes = ref([])
const statusOptions = ref([])

const totalPages = computed(() => Math.ceil(total.value / pageSize.value) || 1)

// 搜索参数
const searchParams = reactive({
  keyword: '',
  grade: '',
  className: '',
  status: ''
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增学生')

// 表单数据
const form = reactive({
  id: null,
  studentNo: '',
  name: '',
  gender: '',
  birthDate: null,
  phone: '',
  email: '',
  className: '',
  grade: '',
  classId: null,
  major: '',
  department: '',
  address: '',
  status: 'STUDYING',
  enrollmentDate: null,
  remark: ''
})

// 表单中的班级列表（根据选择的年级动态加载）
const formClasses = ref([])

// 获取学生列表
const fetchStudentList = async () => {
  loading.value = true
  try {
    const params = {
      keyword: searchParams.keyword || undefined,
      grade: searchParams.grade || undefined,
      className: searchParams.className || undefined,
      status: searchParams.status || undefined,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    Object.keys(params).forEach(key => {
      if (params[key] === undefined || params[key] === '') {
        delete params[key]
      }
    })

    const response = await getStudentList(params)
    const result = response.data || response
    tableData.value = result.list || result.content || []
    total.value = result.total || 0
  } catch (error) {
    console.error('获取学生列表失败:', error)
    ElMessage.error('获取学生列表失败')
  } finally {
    loading.value = false
  }
}

// 获取年级和班级列表（从组织架构API）
const fetchFilters = async () => {
  try {
    // 从组织架构获取年级列表
    const gradeRes = await getGradeList()
    grades.value = (gradeRes.data || gradeRes || []).map(g => ({
      id: g.id,
      name: g.name,
      schoolName: g.schoolName
    }))

    // 获取所有班级（用于筛选）
    const allClasses = []
    for (const grade of grades.value) {
      try {
        const classRes = await getActiveClassesByGrade(grade.id)
        const gradeClasses = (classRes.data || classRes || []).map(c => ({
          id: c.id,
          name: c.name,
          gradeId: grade.id,
          gradeName: grade.name
        }))
        allClasses.push(...gradeClasses)
      } catch (e) {
        console.error(`获取年级${grade.id}的班级失败:`, e)
      }
    }
    classes.value = allClasses
  } catch (error) {
    console.error('获取筛选数据失败:', error)
  }
}

// 获取状态枚举
const fetchStatusOptions = async () => {
  try {
    const res = await getEnumValues('STUDENT_STATUS')
    statusOptions.value = res.data || res || []
  } catch (error) {
    console.error('获取状态枚举失败:', error)
    // 使用默认值
    statusOptions.value = [
      { valueCode: 'STUDYING', valueName: '在读', color: '#4ade80' },
      { valueCode: 'SUSPENSION', valueName: '休学', color: '#fbbf24' },
      { valueCode: 'GRADUATED', valueName: '毕业', color: '#60a5fa' }
    ]
  }
}

const handleSearch = () => {
  pageNum.value = 1
  fetchStudentList()
}

const resetSearch = () => {
  searchParams.keyword = ''
  searchParams.grade = ''
  searchParams.className = ''
  searchParams.status = ''
  pageNum.value = 1
  fetchStudentList()
}

const changePage = (page) => {
  pageNum.value = page
  fetchStudentList()
}

const handleAdd = () => {
  dialogTitle.value = '新增学生'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑学生'
  Object.assign(form, {
    ...row,
    birthDate: row.birthDate || null,
    enrollmentDate: row.enrollmentDate || null
  })
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除学生 "${row.name}" 吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deleteStudent(row.id)
      ElMessage.success('删除成功')
      fetchStudentList()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  if (!form.studentNo || !form.name || !form.grade || !form.className) {
    ElMessage.warning('请填写必填项')
    return
  }

  submitLoading.value = true
  try {
    const data = { ...form }
    if (form.id) {
      await updateStudent(form.id, data)
      ElMessage.success('更新成功')
    } else {
      await createStudent(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchStudentList()
    fetchFilters()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '保存失败')
  } finally {
    submitLoading.value = false
  }
}

const resetForm = () => {
  Object.assign(form, {
    id: null,
    studentNo: '',
    name: '',
    gender: '',
    birthDate: null,
    phone: '',
    email: '',
    className: '',
    grade: '',
    major: '',
    department: '',
    address: '',
    status: 'STUDYING',
    enrollmentDate: null,
    remark: ''
  })
}

const getStatusClass = (status) => {
  return {
    'STUDYING': 'active',
    'SUSPENSION': 'warning',
    'GRADUATED': 'completed'
  }[status] || 'default'
}

const getStatusLabel = (status) => {
  return {
    'STUDYING': '在读',
    'SUSPENSION': '休学',
    'GRADUATED': '毕业'
  }[status] || status
}

onMounted(() => {
  fetchStudentList()
  fetchFilters()
})
</script>

<style scoped>
.nexus-management {
  max-width: 1600px;
  margin: 0 auto;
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

.nexus-btn.ghost {
  background: transparent;
  color: rgba(255, 255, 255, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.nexus-btn.ghost:hover {
  color: #fff;
  border-color: rgba(255, 255, 255, 0.3);
}

/* 搜索面板 */
.search-panel {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 24px;
}

.search-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: flex-end;
}

.search-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 150px;
}

.search-item label {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.search-actions {
  display: flex;
  gap: 8px;
  margin-left: auto;
}

/* 输入框样式 */
.nexus-input input,
.nexus-select select {
  width: 100%;
  padding: 10px 14px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 13px;
  font-family: inherit;
  transition: all 0.3s ease;
}

.nexus-input input::placeholder {
  color: rgba(255, 255, 255, 0.3);
}

.nexus-input input:focus,
.nexus-select select:focus {
  outline: none;
  border-color: rgba(0, 240, 255, 0.5);
  box-shadow: 0 0 0 3px rgba(0, 240, 255, 0.1);
}

.nexus-select select {
  cursor: pointer;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 24 24' fill='none' stroke='rgba(255,255,255,0.5)' stroke-width='2'%3E%3Cpath d='M6 9l6 6 6-6'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 12px center;
  padding-right: 36px;
}

.nexus-select select option {
  background: #1a1a2e;
  color: #fff;
}

/* 数据区域 */
.data-section {
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 16px;
  overflow: hidden;
}

.table-container {
  position: relative;
  overflow-x: auto;
}

.loading-overlay {
  position: absolute;
  inset: 0;
  background: rgba(10, 10, 15, 0.8);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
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

/* 表格样式 */
.nexus-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.nexus-table thead {
  background: rgba(255, 255, 255, 0.03);
}

.nexus-table th {
  padding: 14px 16px;
  text-align: left;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.5);
  text-transform: uppercase;
  font-size: 11px;
  letter-spacing: 0.5px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  white-space: nowrap;
}

.nexus-table td {
  padding: 14px 16px;
  color: rgba(255, 255, 255, 0.8);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  vertical-align: middle;
}

.nexus-table tbody tr {
  animation: rowFadeIn 0.3s ease forwards;
  animation-delay: var(--delay);
  opacity: 0;
}

@keyframes rowFadeIn {
  to { opacity: 1; }
}

.nexus-table tbody tr:hover {
  background: rgba(255, 255, 255, 0.03);
}

/* 单元格样式 */
.cell-id {
  font-family: 'Orbitron', sans-serif;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
}

.cell-code {
  font-family: 'Orbitron', sans-serif;
  font-size: 12px;
  color: #00f0ff;
  background: rgba(0, 240, 255, 0.1);
  padding: 4px 8px;
  border-radius: 4px;
}

.cell-user {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 12px;
}

.user-avatar.male {
  background: linear-gradient(135deg, rgba(0, 240, 255, 0.2), rgba(0, 240, 255, 0.1));
  color: #00f0ff;
}

.user-avatar.female {
  background: linear-gradient(135deg, rgba(236, 72, 153, 0.2), rgba(236, 72, 153, 0.1));
  color: #ec4899;
}

.user-name {
  font-weight: 500;
}

/* 状态徽章 */
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 500;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.status-badge.active {
  background: rgba(74, 222, 128, 0.15);
  color: #4ade80;
}

.status-badge.active .status-dot {
  background: #4ade80;
  box-shadow: 0 0 8px #4ade80;
}

.status-badge.warning {
  background: rgba(251, 191, 36, 0.15);
  color: #fbbf24;
}

.status-badge.warning .status-dot {
  background: #fbbf24;
  box-shadow: 0 0 8px #fbbf24;
}

.status-badge.completed {
  background: rgba(96, 165, 250, 0.15);
  color: #60a5fa;
}

.status-badge.completed .status-dot {
  background: #60a5fa;
  box-shadow: 0 0 8px #60a5fa;
}

/* 操作按钮 */
.action-btns {
  display: flex;
  gap: 6px;
}

.action-btn {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.action-btn svg {
  width: 14px;
  height: 14px;
}

.action-btn.edit:hover {
  background: rgba(0, 240, 255, 0.15);
  border-color: rgba(0, 240, 255, 0.3);
  color: #00f0ff;
}

.action-btn.delete:hover {
  background: rgba(248, 113, 113, 0.15);
  border-color: rgba(248, 113, 113, 0.3);
  color: #f87171;
}

/* 空状态 */
.empty-cell {
  padding: 60px !important;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: rgba(255, 255, 255, 0.3);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
  animation: spin 4s linear infinite;
}

.empty-state p {
  margin: 0;
  font-size: 14px;
}

/* 分页 */
.pagination-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.pagination-info {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

.pagination-info .highlight {
  color: #00f0ff;
  font-family: 'Orbitron', sans-serif;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-size-select {
  padding: 8px 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.8);
  font-size: 12px;
  cursor: pointer;
}

.page-size-select option {
  background: #1a1a2e;
}

.page-buttons {
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-btn {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.page-btn svg {
  width: 16px;
  height: 16px;
}

.page-btn:hover:not(:disabled) {
  background: rgba(0, 240, 255, 0.15);
  border-color: rgba(0, 240, 255, 0.3);
  color: #00f0ff;
}

.page-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.page-current {
  font-family: 'Orbitron', sans-serif;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  min-width: 60px;
  text-align: center;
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
  max-width: 700px;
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

.form-item label .required {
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
}

.form-item textarea {
  resize: vertical;
  min-height: 60px;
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

/* 响应式 */
@media (max-width: 1200px) {
  .nexus-table th,
  .nexus-table td {
    padding: 12px;
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 16px;
  }

  .search-grid {
    flex-direction: column;
  }

  .search-item {
    width: 100%;
  }

  .search-actions {
    width: 100%;
    justify-content: flex-end;
  }

  .nexus-form .form-grid {
    grid-template-columns: 1fr;
  }

  .pagination-bar {
    flex-direction: column;
    gap: 12px;
  }
}
</style>

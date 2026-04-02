<template>
  <div class="nexus-management">
    <!-- 页面头部 -->
    <header class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <span class="title-icon">◈</span>
          课程管理
        </h1>
        <p class="page-subtitle">课程信息数据管理与查询</p>
      </div>
      <div class="header-actions">
        <button class="nexus-btn secondary" @click="fetchCourseList">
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
          <span>新增课程</span>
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
              placeholder="课程代码 / 名称 / 教师"
              @keyup.enter="handleSearch"
            />
          </div>
        </div>
        <div class="search-item">
          <label>课程类型</label>
          <div class="nexus-select">
            <select v-model="searchParams.courseType">
              <option value="">全部类型</option>
              <option value="REQUIRED">必修</option>
              <option value="ELECTIVE">选修</option>
              <option value="PUBLIC">公共课</option>
            </select>
          </div>
        </div>
        <div class="search-item">
          <label>院系</label>
          <div class="nexus-select">
            <select v-model="searchParams.department">
              <option value="">全部院系</option>
              <option v-for="d in departments" :key="d" :value="d">{{ d }}</option>
            </select>
          </div>
        </div>
        <div class="search-item">
          <label>学期</label>
          <div class="nexus-select">
            <select v-model="searchParams.semester">
              <option value="">全部学期</option>
              <option v-for="s in semesters" :key="s" :value="s">{{ s }}</option>
            </select>
          </div>
        </div>
        <div class="search-item">
          <label>状态</label>
          <div class="nexus-select">
            <select v-model="searchParams.status">
              <option value="">全部状态</option>
              <option value="OPEN">开放选课</option>
              <option value="CLOSED">已关闭</option>
              <option value="FINISHED">已结束</option>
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
              <th class="col-code">课程代码</th>
              <th class="col-name">课程名称</th>
              <th class="col-credit">学分</th>
              <th class="col-hours">学时</th>
              <th class="col-type">类型</th>
              <th class="col-teacher">教师</th>
              <th class="col-semester">学期</th>
              <th class="col-enrollment">选课情况</th>
              <th class="col-status">状态</th>
              <th class="col-actions">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(row, index) in tableData" :key="row.id" :style="{ '--delay': index * 0.03 + 's' }">
              <td class="col-id"><span class="cell-id">#{{ row.id }}</span></td>
              <td class="col-code"><span class="cell-code">{{ row.courseCode }}</span></td>
              <td class="col-name">{{ row.courseName }}</td>
              <td class="col-credit">{{ row.credit }}</td>
              <td class="col-hours">{{ row.hours }}</td>
              <td class="col-type">
                <span class="nexus-tag" :class="getCourseTypeClass(row.courseType)">
                  {{ getCourseTypeLabel(row.courseType) }}
                </span>
              </td>
              <td class="col-teacher">{{ row.teacher || '-' }}</td>
              <td class="col-semester">{{ row.semester || '-' }}</td>
              <td class="col-enrollment">
                <div class="enrollment-cell">
                  <span class="enrollment-text">{{ row.currentStudents || 0 }}/{{ row.maxStudents || 0 }}</span>
                  <div class="enrollment-progress">
                    <div class="progress-bar" :style="{ width: getCoursePercentage(row) + '%' }"></div>
                  </div>
                </div>
              </td>
              <td class="col-status">
                <span class="status-badge" :class="getStatusClass(row.status)">
                  <span class="status-dot"></span>
                  {{ getStatusLabel(row.status) }}
                </span>
              </td>
              <td class="col-actions">
                <div class="action-btns">
                  <button class="action-btn schedule" @click="handleViewSchedule(row)" title="课表">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                      <line x1="16" y1="2" x2="16" y2="6"/>
                      <line x1="8" y1="2" x2="8" y2="6"/>
                      <line x1="3" y1="10" x2="21" y2="10"/>
                    </svg>
                  </button>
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
              <td colspan="11" class="empty-cell">
                <div class="empty-state">
                  <div class="empty-icon">◎</div>
                  <p>暂无课程数据</p>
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
          <select class="page-size-select" v-model="pageSize" @change="fetchCourseList">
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

    <!-- 新增/编辑对话框 -->
    <teleport to="body">
      <transition name="modal">
        <div class="nexus-modal-overlay" v-if="dialogVisible" @click.self="dialogVisible = false">
          <div class="nexus-modal nexus-modal--lg">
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
                    <label>课程代码 <span class="required">*</span></label>
                    <input v-model="form.courseCode" placeholder="如：CS101" />
                  </div>
                  <div class="form-item">
                    <label>课程名称 <span class="required">*</span></label>
                    <input v-model="form.courseName" placeholder="请输入课程名称" />
                  </div>
                  <div class="form-item">
                    <label>学分 <span class="required">*</span></label>
                    <input v-model.number="form.credit" type="number" step="0.5" min="0.5" max="10" placeholder="0.5-10" />
                  </div>
                  <div class="form-item">
                    <label>学时 <span class="required">*</span></label>
                    <input v-model.number="form.hours" type="number" step="8" min="8" max="200" placeholder="8-200" />
                  </div>
                  <div class="form-item">
                    <label>课程类型 <span class="required">*</span></label>
                    <select v-model="form.courseType">
                      <option value="REQUIRED">必修</option>
                      <option value="ELECTIVE">选修</option>
                      <option value="PUBLIC">公共课</option>
                    </select>
                  </div>
                  <div class="form-item">
                    <label>授课教师</label>
                    <input v-model="form.teacher" placeholder="请输入授课教师" />
                  </div>
                  <div class="form-item">
                    <label>开课院系</label>
                    <input v-model="form.department" placeholder="请输入开课院系" />
                  </div>
                  <div class="form-item">
                    <label>学期</label>
                    <input v-model="form.semester" placeholder="如：2024-2025-1" />
                  </div>
                  <div class="form-item">
                    <label>最大人数</label>
                    <input v-model.number="form.maxStudents" type="number" min="1" max="500" placeholder="1-500" />
                  </div>
                  <div class="form-item">
                    <label>课程状态</label>
                    <select v-model="form.status">
                      <option value="OPEN">开放选课</option>
                      <option value="CLOSED">已关闭</option>
                      <option value="FINISHED">已结束</option>
                    </select>
                  </div>
                  <div class="form-item">
                    <label>年级要求</label>
                    <input v-model="form.gradeRequirement" placeholder="如：一年级,二年级" />
                  </div>
                  <div class="form-item">
                    <label>专业要求</label>
                    <input v-model="form.majorRequirement" placeholder="如：计算机,软件工程" />
                  </div>
                </div>
                <div class="form-item full">
                  <label>课程描述</label>
                  <textarea v-model="form.description" rows="3" placeholder="课程描述"></textarea>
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

    <!-- 课程安排对话框 -->
    <teleport to="body">
      <transition name="modal">
        <div class="nexus-modal-overlay" v-if="scheduleDialogVisible" @click.self="scheduleDialogVisible = false">
          <div class="nexus-modal nexus-modal--lg">
            <div class="modal-header">
              <h3 class="modal-title">课程时间安排</h3>
              <button class="modal-close" @click="scheduleDialogVisible = false">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="18" y1="6" x2="6" y2="18"/>
                  <line x1="6" y1="6" x2="18" y2="18"/>
                </svg>
              </button>
            </div>
            <div class="modal-body">
              <div class="schedule-header">
                <button class="nexus-btn primary" @click="handleAddSchedule">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="12" y1="5" x2="12" y2="19"/>
                    <line x1="5" y1="12" x2="19" y2="12"/>
                  </svg>
                  <span>添加安排</span>
                </button>
              </div>

              <table class="nexus-table" v-if="schedules.length > 0">
                <thead>
                  <tr>
                    <th>星期</th>
                    <th>节次</th>
                    <th>教室</th>
                    <th>教学楼</th>
                    <th>周次</th>
                    <th>备注</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(item, index) in schedules" :key="item.id" :style="{ '--delay': index * 0.03 + 's' }">
                    <td>{{ getDayOfWeekName(item.dayOfWeek) }}</td>
                    <td>第{{ item.startSection }}-{{ item.endSection }}节</td>
                    <td>{{ item.classroom || '-' }}</td>
                    <td>{{ item.building || '-' }}</td>
                    <td>
                      {{ item.startWeek }}-{{ item.endWeek }}周
                      <span v-if="item.weekType === 'ODD'" class="nexus-tag nexus-tag--warning">单周</span>
                      <span v-else-if="item.weekType === 'EVEN'" class="nexus-tag nexus-tag--info">双周</span>
                    </td>
                    <td>{{ item.remark || '-' }}</td>
                    <td>
                      <div class="action-btns">
                        <button class="action-btn edit" @click="handleEditSchedule(item)" title="编辑">
                          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                            <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                          </svg>
                        </button>
                        <button class="action-btn delete" @click="handleDeleteSchedule(item)" title="删除">
                          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M3 6h18"/>
                            <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                          </svg>
                        </button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
              <div v-else class="empty-state" style="padding: 40px;">
                <div class="empty-icon">◎</div>
                <p>暂无课程安排</p>
              </div>
            </div>
          </div>
        </div>
      </transition>
    </teleport>

    <!-- 添加/编辑课程安排对话框 -->
    <teleport to="body">
      <transition name="modal">
        <div class="nexus-modal-overlay" v-if="scheduleFormVisible" @click.self="scheduleFormVisible = false">
          <div class="nexus-modal">
            <div class="modal-header">
              <h3 class="modal-title">{{ scheduleFormTitle }}</h3>
              <button class="modal-close" @click="scheduleFormVisible = false">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="18" y1="6" x2="6" y2="18"/>
                  <line x1="6" y1="6" x2="18" y2="18"/>
                </svg>
              </button>
            </div>
            <div class="modal-body">
              <form class="nexus-form" @submit.prevent="handleSubmitSchedule">
                <div class="form-grid">
                  <div class="form-item">
                    <label>星期 <span class="required">*</span></label>
                    <select v-model="scheduleForm.dayOfWeek">
                      <option :value="1">周一</option>
                      <option :value="2">周二</option>
                      <option :value="3">周三</option>
                      <option :value="4">周四</option>
                      <option :value="5">周五</option>
                      <option :value="6">周六</option>
                      <option :value="7">周日</option>
                    </select>
                  </div>
                  <div class="form-item">
                    <label>单双周</label>
                    <select v-model="scheduleForm.weekType">
                      <option value="ALL">每周</option>
                      <option value="ODD">单周</option>
                      <option value="EVEN">双周</option>
                    </select>
                  </div>
                  <div class="form-item">
                    <label>开始节次 <span class="required">*</span></label>
                    <input v-model.number="scheduleForm.startSection" type="number" min="1" max="12" />
                  </div>
                  <div class="form-item">
                    <label>结束节次 <span class="required">*</span></label>
                    <input v-model.number="scheduleForm.endSection" type="number" min="1" max="12" />
                  </div>
                  <div class="form-item">
                    <label>教室</label>
                    <input v-model="scheduleForm.classroom" placeholder="如：A101" />
                  </div>
                  <div class="form-item">
                    <label>教学楼</label>
                    <input v-model="scheduleForm.building" placeholder="如：教学楼A" />
                  </div>
                  <div class="form-item">
                    <label>开始周次</label>
                    <input v-model.number="scheduleForm.startWeek" type="number" min="1" max="25" />
                  </div>
                  <div class="form-item">
                    <label>结束周次</label>
                    <input v-model.number="scheduleForm.endWeek" type="number" min="1" max="25" />
                  </div>
                </div>
                <div class="form-item full">
                  <label>备注</label>
                  <textarea v-model="scheduleForm.remark" rows="2"></textarea>
                </div>
              </form>
            </div>
            <div class="modal-footer">
              <button class="nexus-btn secondary" @click="scheduleFormVisible = false">取消</button>
              <button class="nexus-btn primary" @click="handleSubmitSchedule" :disabled="scheduleSubmitLoading">
                {{ scheduleSubmitLoading ? '保存中...' : '确定' }}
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
  getCourseList,
  getCourseById,
  createCourse,
  updateCourse,
  deleteCourse,
  getAllDepartments,
  getAllSemesters,
  getCourseSchedules,
  createCourseSchedule,
  updateCourseSchedule,
  deleteCourseSchedule
} from '@/api/course'

// 数据状态
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const departments = ref([])
const semesters = ref([])

const totalPages = computed(() => Math.ceil(total.value / pageSize.value) || 1)

// 搜索参数
const searchParams = reactive({
  keyword: '',
  courseType: '',
  department: '',
  semester: '',
  status: ''
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增课程')

// 表单数据
const form = reactive({
  id: null,
  courseCode: '',
  courseName: '',
  description: '',
  credit: 2,
  hours: 32,
  courseType: 'ELECTIVE',
  department: '',
  teacher: '',
  maxStudents: 100,
  semester: '',
  gradeRequirement: '',
  majorRequirement: '',
  status: 'OPEN',
  remark: ''
})

// 课程安排相关
const scheduleDialogVisible = ref(false)
const scheduleFormVisible = ref(false)
const scheduleFormTitle = ref('添加安排')
const scheduleLoading = ref(false)
const scheduleSubmitLoading = ref(false)
const schedules = ref([])
const currentCourseId = ref(null)

const scheduleForm = reactive({
  id: null,
  courseId: null,
  dayOfWeek: 1,
  startSection: 1,
  endSection: 2,
  classroom: '',
  building: '',
  startWeek: 1,
  endWeek: 16,
  weekType: 'ALL',
  remark: ''
})

// 获取课程列表
const fetchCourseList = async () => {
  loading.value = true
  try {
    const params = {
      keyword: searchParams.keyword || undefined,
      courseType: searchParams.courseType || undefined,
      department: searchParams.department || undefined,
      semester: searchParams.semester || undefined,
      status: searchParams.status || undefined,
      page: pageNum.value,
      size: pageSize.value
    }
    const { data } = await getCourseList(params)
    tableData.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('获取课程列表失败:', error)
    ElMessage.error('获取课程列表失败')
  } finally {
    loading.value = false
  }
}

// 获取筛选条件
const fetchFilters = async () => {
  try {
    const [deptRes, semRes] = await Promise.all([
      getAllDepartments(),
      getAllSemesters()
    ])
    departments.value = deptRes.data || []
    semesters.value = semRes.data || []
  } catch (error) {
    console.error('获取筛选条件失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  pageNum.value = 1
  fetchCourseList()
}

// 重置搜索
const resetSearch = () => {
  Object.assign(searchParams, {
    keyword: '',
    courseType: '',
    department: '',
    semester: '',
    status: ''
  })
  handleSearch()
}

const changePage = (page) => {
  pageNum.value = page
  fetchCourseList()
}

// 新增
const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增课程'
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑课程'
  Object.assign(form, {
    ...row
  })
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除课程 "${row.courseName}" 吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deleteCourse(row.id)
      ElMessage.success('删除成功')
      fetchCourseList()
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 提交表单
const handleSubmit = async () => {
  if (!form.courseCode || !form.courseName || !form.credit) {
    ElMessage.warning('请填写必填项')
    return
  }

  submitLoading.value = true
  try {
    const data = { ...form }
    if (form.id) {
      await updateCourse(form.id, data)
      ElMessage.success('更新成功')
    } else {
      await createCourse(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchCourseList()
    fetchFilters()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error(error.response?.data?.message || '保存失败')
  } finally {
    submitLoading.value = false
  }
}

// 重置表单
const resetForm = () => {
  Object.assign(form, {
    id: null,
    courseCode: '',
    courseName: '',
    description: '',
    credit: 2,
    hours: 32,
    courseType: 'ELECTIVE',
    department: '',
    teacher: '',
    maxStudents: 100,
    semester: '',
    gradeRequirement: '',
    majorRequirement: '',
    status: 'OPEN',
    remark: ''
  })
}

// 查看课程安排
const handleViewSchedule = async (row) => {
  currentCourseId.value = row.id
  scheduleDialogVisible.value = true
  await fetchSchedules()
}

// 获取课程安排
const fetchSchedules = async () => {
  scheduleLoading.value = true
  try {
    const { data } = await getCourseSchedules(currentCourseId.value)
    schedules.value = data || []
  } catch (error) {
    console.error('获取课程安排失败:', error)
    ElMessage.error('获取课程安排失败')
  } finally {
    scheduleLoading.value = false
  }
}

// 添加课程安排
const handleAddSchedule = () => {
  scheduleFormTitle.value = '添加安排'
  resetScheduleForm()
  scheduleFormVisible.value = true
}

// 编辑课程安排
const handleEditSchedule = (row) => {
  scheduleFormTitle.value = '编辑安排'
  Object.assign(scheduleForm, {
    ...row
  })
  scheduleFormVisible.value = true
}

// 删除课程安排
const handleDeleteSchedule = (row) => {
  ElMessageBox.confirm('确定要删除该安排吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deleteCourseSchedule(row.id)
      ElMessage.success('删除成功')
      fetchSchedules()
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 提交课程安排
const handleSubmitSchedule = async () => {
  if (!scheduleForm.dayOfWeek || !scheduleForm.startSection || !scheduleForm.endSection) {
    ElMessage.warning('请填写必填项')
    return
  }

  scheduleSubmitLoading.value = true
  try {
    const data = {
      ...scheduleForm,
      courseId: currentCourseId.value
    }
    if (scheduleForm.id) {
      await updateCourseSchedule(scheduleForm.id, data)
      ElMessage.success('更新成功')
    } else {
      await createCourseSchedule(currentCourseId.value, data)
      ElMessage.success('添加成功')
    }
    scheduleFormVisible.value = false
    fetchSchedules()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error(error.response?.data?.message || '保存失败')
  } finally {
    scheduleSubmitLoading.value = false
  }
}

// 重置课程安排表单
const resetScheduleForm = () => {
  Object.assign(scheduleForm, {
    id: null,
    courseId: null,
    dayOfWeek: 1,
    startSection: 1,
    endSection: 2,
    classroom: '',
    building: '',
    startWeek: 1,
    endWeek: 16,
    weekType: 'ALL',
    remark: ''
  })
}

// 辅助函数
const getCourseTypeClass = (type) => {
  return {
    'REQUIRED': 'nexus-tag--danger',
    'ELECTIVE': 'nexus-tag--success',
    'PUBLIC': 'nexus-tag--info'
  }[type] || 'nexus-tag--default'
}

const getCourseTypeLabel = (type) => {
  return {
    'REQUIRED': '必修',
    'ELECTIVE': '选修',
    'PUBLIC': '公共课'
  }[type] || type
}

const getStatusClass = (status) => {
  return {
    'OPEN': 'active',
    'CLOSED': 'warning',
    'FINISHED': 'completed'
  }[status] || 'default'
}

const getStatusLabel = (status) => {
  return {
    'OPEN': '开放选课',
    'CLOSED': '已关闭',
    'FINISHED': '已结束'
  }[status] || status
}

const getCoursePercentage = (row) => {
  if (!row.maxStudents) return 0
  return Math.round(((row.currentStudents || 0) / row.maxStudents) * 100)
}

const getDayOfWeekName = (day) => {
  return ['周一', '周二', '周三', '周四', '周五', '周六', '周日'][day - 1] || '-'
}

// 初始化
onMounted(() => {
  fetchCourseList()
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

/* 标签样式 */
.nexus-tag {
  display: inline-flex;
  align-items: center;
  padding: 2px 8px;
  font-size: 11px;
  font-weight: 500;
  border-radius: 4px;
  border: 1px solid transparent;
}

.nexus-tag--default {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.7);
}

.nexus-tag--success {
  background: rgba(74, 222, 128, 0.15);
  color: #4ade80;
  border-color: rgba(74, 222, 128, 0.3);
}

.nexus-tag--danger {
  background: rgba(248, 113, 113, 0.15);
  color: #f87171;
  border-color: rgba(248, 113, 113, 0.3);
}

.nexus-tag--info {
  background: rgba(96, 165, 250, 0.15);
  color: #60a5fa;
  border-color: rgba(96, 165, 250, 0.3);
}

.nexus-tag--warning {
  background: rgba(251, 191, 36, 0.15);
  color: #fbbf24;
  border-color: rgba(251, 191, 36, 0.3);
}

/* 选课情况 */
.enrollment-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.enrollment-text {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
}

.enrollment-progress {
  width: 60px;
  height: 4px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.enrollment-progress .progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #00f0ff, #7c3aed);
  border-radius: 2px;
  transition: width 0.5s ease;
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

.action-btn.edit:hover,
.action-btn.schedule:hover {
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
  max-width: 600px;
  max-height: 90vh;
  background: linear-gradient(180deg, rgba(20, 20, 35, 0.98), rgba(15, 15, 25, 0.98));
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.nexus-modal--lg {
  max-width: 800px;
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

/* 课表安排头部 */
.schedule-header {
  margin-bottom: 20px;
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

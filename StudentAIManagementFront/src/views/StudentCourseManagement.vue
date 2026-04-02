<template>
  <div class="nexus-management">
    <!-- 页面头部 -->
    <header class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <span class="title-icon">◈</span>
          学生选课管理
        </h1>
        <p class="page-subtitle">为学生分配课程与管理选课信息</p>
      </div>
    </header>

    <!-- 双栏布局 -->
    <div class="split-layout">
      <!-- 左侧：学生列表 -->
      <aside class="aside-panel">
        <div class="panel-card">
          <div class="panel-header">
            <h3 class="panel-title">学生列表</h3>
            <button class="nexus-btn-icon" @click="fetchStudentList" title="刷新">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 12a9 9 0 11-2.636-6.364"/>
                <path d="M21 3v6h-6"/>
              </svg>
            </button>
          </div>

          <!-- 搜索框 -->
          <div class="search-box">
            <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="11" cy="11" r="8"/>
              <path d="m21 21-4.35-4.35"/>
            </svg>
            <input
              v-model="studentKeyword"
              placeholder="搜索学生姓名/学号"
              @keyup.enter="searchStudents"
            />
          </div>

          <!-- 学生列表 -->
          <div class="student-list" v-loading="studentLoading">
            <div
              v-for="student in studentList"
              :key="student.id"
              class="student-item"
              :class="{ active: selectedStudent?.id === student.id }"
              @click="handleStudentChange(student)"
            >
              <div class="student-avatar" :class="student.gender?.toLowerCase()">
                {{ student.name?.charAt(0) }}
              </div>
              <div class="student-info">
                <div class="student-name">{{ student.name }}</div>
                <div class="student-meta">
                  <span class="student-no">{{ student.studentNo }}</span>
                  <span class="student-class">{{ student.className }}</span>
                </div>
              </div>
            </div>

            <div v-if="studentList.length === 0 && !studentLoading" class="empty-list">
              <span>暂无学生数据</span>
            </div>
          </div>

          <!-- 分页 -->
          <div class="list-pagination" v-if="studentTotal > studentSize">
            <button class="page-btn-sm" :disabled="studentPage <= 1" @click="studentPage--; fetchStudentList()">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M15 18l-6-6 6-6"/>
              </svg>
            </button>
            <span class="page-text">{{ studentPage }} / {{ Math.ceil(studentTotal / studentSize) }}</span>
            <button class="page-btn-sm" :disabled="studentPage >= Math.ceil(studentTotal / studentSize)" @click="studentPage++; fetchStudentList()">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M9 18l6-6-6-6"/>
              </svg>
            </button>
          </div>
        </div>
      </aside>

      <!-- 右侧：选课管理 -->
      <main class="main-panel">
        <!-- 未选择学生 -->
        <div class="empty-panel" v-if="!selectedStudent">
          <div class="empty-icon">◎</div>
          <h3>请选择学生</h3>
          <p>从左侧列表中选择一个学生以管理其选课信息</p>
        </div>

        <!-- 已选择学生 -->
        <template v-else>
          <!-- 学生信息卡片 -->
          <div class="info-card">
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">姓名</span>
                <span class="info-value">{{ selectedStudent.name }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">学号</span>
                <span class="info-value">{{ selectedStudent.studentNo }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">班级</span>
                <span class="info-value">{{ selectedStudent.className }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">年级</span>
                <span class="info-value">{{ selectedStudent.grade }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">专业</span>
                <span class="info-value">{{ selectedStudent.major || '-' }}</span>
              </div>
            </div>

            <!-- 统计信息 -->
            <div class="stats-row">
              <div class="stat-item">
                <span class="stat-value">{{ studentStats.totalCourses || 0 }}</span>
                <span class="stat-label">已选课程</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ studentStats.totalCredits || 0 }}</span>
                <span class="stat-label">总学分</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ studentStats.avgGradePoint || 0 }}</span>
                <span class="stat-label">平均绩点</span>
              </div>
            </div>
          </div>

          <!-- 标签页 -->
          <div class="tabs-panel">
            <div class="tabs-nav">
              <button
                class="tab-btn"
                :class="{ active: activeTab === 'selected' }"
                @click="activeTab = 'selected'"
              >
                已选课程
              </button>
              <button
                class="tab-btn"
                :class="{ active: activeTab === 'available' }"
                @click="activeTab = 'available'"
              >
                可选课程
              </button>
              <button
                class="tab-btn"
                :class="{ active: activeTab === 'schedule' }"
                @click="activeTab = 'schedule'"
              >
                我的课表
              </button>
            </div>

            <!-- 已选课程 -->
            <div class="tab-content" v-show="activeTab === 'selected'">
              <div class="tab-header">
                <div class="nexus-select" style="width: 200px;">
                  <select v-model="selectedSemester" @change="fetchStudentCourses">
                    <option value="">全部学期</option>
                    <option v-for="s in semesters" :key="s" :value="s">{{ s }}</option>
                  </select>
                </div>
                <button class="nexus-btn primary" @click="openSelectCourseDialog">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="12" y1="5" x2="12" y2="19"/>
                    <line x1="5" y1="12" x2="19" y2="12"/>
                  </svg>
                  <span>选课</span>
                </button>
              </div>

              <table class="nexus-table">
                <thead>
                  <tr>
                    <th>课程代码</th>
                    <th>课程名称</th>
                    <th>学分</th>
                    <th>类型</th>
                    <th>教师</th>
                    <th>选课类型</th>
                    <th>选课时间</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(row, index) in selectedCourses" :key="row.id" :style="{ '--delay': index * 0.03 + 's' }">
                    <td><span class="cell-code">{{ row.courseCode }}</span></td>
                    <td>{{ row.courseName }}</td>
                    <td>{{ row.credit }}</td>
                    <td>
                      <span class="nexus-tag" :class="getCourseTypeClass(row.courseType)">
                        {{ getCourseTypeLabel(row.courseType) }}
                      </span>
                    </td>
                    <td>{{ row.teacher || '-' }}</td>
                    <td>{{ getSelectTypeLabel(row.selectType) }}</td>
                    <td>{{ formatDateTime(row.selectTime) }}</td>
                    <td>
                      <button class="action-btn delete" @click="handleDropCourse(row)" title="退课">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                          <path d="M3 6h18"/>
                          <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                        </svg>
                      </button>
                    </td>
                  </tr>
                  <tr v-if="selectedCourses.length === 0 && !courseLoading">
                    <td colspan="8" class="empty-cell">
                      <div class="empty-state">
                        <div class="empty-icon-sm">◎</div>
                        <p>暂无已选课程</p>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>

            <!-- 可选课程 -->
            <div class="tab-content" v-show="activeTab === 'available'">
              <div class="tab-header">
                <div class="nexus-input" style="width: 200px;">
                  <input v-model="courseKeyword" placeholder="搜索课程" @keyup.enter="searchAvailableCourses" />
                </div>
                <div class="nexus-select" style="width: 120px;">
                  <select v-model="availableCourseType" @change="searchAvailableCourses">
                    <option value="">全部类型</option>
                    <option value="REQUIRED">必修</option>
                    <option value="ELECTIVE">选修</option>
                    <option value="PUBLIC">公共课</option>
                  </select>
                </div>
                <button class="nexus-btn primary" @click="searchAvailableCourses">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <circle cx="11" cy="11" r="8"/>
                    <path d="m21 21-4.35-4.35"/>
                  </svg>
                  <span>搜索</span>
                </button>
              </div>

              <table class="nexus-table">
                <thead>
                  <tr>
                    <th>课程代码</th>
                    <th>课程名称</th>
                    <th>学分</th>
                    <th>类型</th>
                    <th>教师</th>
                    <th>剩余名额</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(row, index) in availableCourses" :key="row.id" :style="{ '--delay': index * 0.03 + 's' }">
                    <td><span class="cell-code">{{ row.courseCode }}</span></td>
                    <td>{{ row.courseName }}</td>
                    <td>{{ row.credit }}</td>
                    <td>
                      <span class="nexus-tag" :class="getCourseTypeClass(row.courseType)">
                        {{ getCourseTypeLabel(row.courseType) }}
                      </span>
                    </td>
                    <td>{{ row.teacher || '-' }}</td>
                    <td>
                      <span :class="{ 'warning-text': row.availableSlots <= 5 }">
                        {{ row.availableSlots }}
                      </span>
                    </td>
                    <td>
                      <button
                        class="nexus-btn-sm"
                        :class="isCourseSelected(row.id) ? 'disabled' : 'primary'"
                        @click="handleSelectCourse(row)"
                        :disabled="isCourseSelected(row.id)"
                      >
                        {{ isCourseSelected(row.id) ? '已选' : '选课' }}
                      </button>
                    </td>
                  </tr>
                  <tr v-if="availableCourses.length === 0 && !availableLoading">
                    <td colspan="7" class="empty-cell">
                      <div class="empty-state">
                        <div class="empty-icon-sm">◎</div>
                        <p>暂无可选课程</p>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>

            <!-- 我的课表 -->
            <div class="tab-content" v-show="activeTab === 'schedule'">
              <div class="tab-header">
                <div class="nexus-select" style="width: 200px;">
                  <select v-model="scheduleSemester" @change="fetchScheduleData">
                    <option value="">选择学期</option>
                    <option v-for="s in semesters" :key="s" :value="s">{{ s }}</option>
                  </select>
                </div>
              </div>

              <table class="schedule-table">
                <thead>
                  <tr>
                    <th class="time-col">时间</th>
                    <th v-for="day in days" :key="day">{{ day }}</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="section in sections" :key="section.label">
                    <td class="time-col">{{ section.label }}</td>
                    <td v-for="day in days" :key="day" class="schedule-cell">
                      <div v-if="getScheduleItem(section, day)" class="course-block">
                        <div class="course-name">{{ getScheduleItem(section, day).courseName }}</div>
                        <div class="course-room">{{ getScheduleItem(section, day).classroom }}</div>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </template>
      </main>
    </div>

    <!-- 选课对话框 -->
    <teleport to="body">
      <transition name="modal">
        <div class="nexus-modal-overlay" v-if="selectCourseDialogVisible" @click.self="selectCourseDialogVisible = false">
          <div class="nexus-modal nexus-modal--lg">
            <div class="modal-header">
              <h3 class="modal-title">选择课程</h3>
              <button class="modal-close" @click="selectCourseDialogVisible = false">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="18" y1="6" x2="6" y2="18"/>
                  <line x1="6" y1="6" x2="18" y2="18"/>
                </svg>
              </button>
            </div>
            <div class="modal-body">
              <div class="dialog-search">
                <div class="nexus-input" style="flex: 1;">
                  <input v-model="dialogCourseKeyword" placeholder="搜索课程" @keyup.enter="searchDialogCourses" />
                </div>
                <div class="nexus-select" style="width: 120px;">
                  <select v-model="dialogCourseType" @change="searchDialogCourses">
                    <option value="">全部类型</option>
                    <option value="REQUIRED">必修</option>
                    <option value="ELECTIVE">选修</option>
                    <option value="PUBLIC">公共课</option>
                  </select>
                </div>
                <button class="nexus-btn primary" @click="searchDialogCourses">搜索</button>
              </div>

              <table class="nexus-table selectable">
                <thead>
                  <tr>
                    <th class="col-check">
                      <input type="checkbox" @change="toggleSelectAll" :checked="isAllSelected" />
                    </th>
                    <th>课程代码</th>
                    <th>课程名称</th>
                    <th>学分</th>
                    <th>类型</th>
                    <th>教师</th>
                    <th>剩余名额</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="row in dialogCourses" :key="row.id" :class="{ selected: selectedCourseIds.includes(row.id) }">
                    <td class="col-check">
                      <input type="checkbox" :value="row.id" v-model="selectedCourseIds" />
                    </td>
                    <td><span class="cell-code">{{ row.courseCode }}</span></td>
                    <td>{{ row.courseName }}</td>
                    <td>{{ row.credit }}</td>
                    <td>
                      <span class="nexus-tag" :class="getCourseTypeClass(row.courseType)">
                        {{ getCourseTypeLabel(row.courseType) }}
                      </span>
                    </td>
                    <td>{{ row.teacher || '-' }}</td>
                    <td>
                      <span :class="{ 'warning-text': row.availableSlots <= 5 }">
                        {{ row.availableSlots }}
                      </span>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div class="modal-footer">
              <button class="nexus-btn secondary" @click="selectCourseDialogVisible = false">取消</button>
              <button
                class="nexus-btn primary"
                @click="handleBatchSelect"
                :disabled="selectedCourseIds.length === 0"
                :loading="batchLoading"
              >
                确认选课 ({{ selectedCourseIds.length }}门)
              </button>
            </div>
          </div>
        </div>
      </transition>
    </teleport>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStudentList } from '@/api/student'
import {
  getAvailableCourses,
  getCourseList,
  getAllSemesters
} from '@/api/course'
import {
  selectCourse,
  batchSelectCourse,
  dropCourse,
  queryByStudentId,
  getStudentCourseStatistics,
  getStudentSemesterCourses
} from '@/api/studentCourse'

// 学生列表
const studentLoading = ref(false)
const studentList = ref([])
const studentKeyword = ref('')
const studentPage = ref(1)
const studentSize = ref(20)
const studentTotal = ref(0)
const selectedStudent = ref(null)

// 选课数据
const courseLoading = ref(false)
const selectedCourses = ref([])
const availableLoading = ref(false)
const availableCourses = ref([])
const studentStats = ref({})
const activeTab = ref('selected')
const selectedSemester = ref('')
const semesters = ref([])

// 可选课程搜索
const courseKeyword = ref('')
const availableCourseType = ref('')

// 课表
const scheduleSemester = ref('')
const scheduleData = ref([])
const days = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
const sections = [
  { label: '第1-2节', start: 1, end: 2 },
  { label: '第3-4节', start: 3, end: 4 },
  { label: '第5-6节', start: 5, end: 6 },
  { label: '第7-8节', start: 7, end: 8 },
  { label: '第9-10节', start: 9, end: 10 }
]

// 选课对话框
const selectCourseDialogVisible = ref(false)
const dialogCourses = ref([])
const dialogLoading = ref(false)
const dialogCourseKeyword = ref('')
const dialogCourseType = ref('')
const selectedCourseIds = ref([])
const batchLoading = ref(false)

// 获取学生列表
const fetchStudentList = async () => {
  studentLoading.value = true
  try {
    const params = {
      keyword: studentKeyword.value || undefined,
      page: studentPage.value,
      size: studentSize.value,
      status: 'STUDYING'
    }
    const { data } = await getStudentList(params)
    studentList.value = data.list || []
    studentTotal.value = data.total || 0
  } catch (error) {
    console.error('获取学生列表失败:', error)
  } finally {
    studentLoading.value = false
  }
}

// 搜索学生
const searchStudents = () => {
  studentPage.value = 1
  fetchStudentList()
}

// 选择学生
const handleStudentChange = async (student) => {
  selectedStudent.value = student
  if (student) {
    await Promise.all([
      fetchStudentCourses(),
      fetchStudentStats(),
      fetchSemesters()
    ])
  }
}

// 获取学期列表
const fetchSemesters = async () => {
  try {
    const { data } = await getAllSemesters()
    semesters.value = data || []
    if (semesters.value.length > 0) {
      selectedSemester.value = semesters.value[0]
      scheduleSemester.value = semesters.value[0]
    }
  } catch (error) {
    console.error('获取学期列表失败:', error)
  }
}

// 获取学生已选课程
const fetchStudentCourses = async () => {
  if (!selectedStudent.value) return

  courseLoading.value = true
  try {
    const params = {
      semester: selectedSemester.value || undefined,
      status: 'SELECTED'
    }
    const { data } = await queryByStudentId(selectedStudent.value.id, params)
    selectedCourses.value = data.list || []
  } catch (error) {
    console.error('获取选课列表失败:', error)
  } finally {
    courseLoading.value = false
  }
}

// 获取学生统计信息
const fetchStudentStats = async () => {
  if (!selectedStudent.value) return

  try {
    const { data } = await getStudentCourseStatistics(selectedStudent.value.id)
    studentStats.value = data || {}
  } catch (error) {
    console.error('获取统计信息失败:', error)
  }
}

// 搜索可选课程
const searchAvailableCourses = async () => {
  availableLoading.value = true
  try {
    const params = {
      keyword: courseKeyword.value || undefined,
      courseType: availableCourseType.value || undefined,
      status: 'OPEN',
      page: 1,
      size: 100
    }
    const { data } = await getCourseList(params)
    availableCourses.value = data.list || []
  } catch (error) {
    console.error('获取可选课程失败:', error)
  } finally {
    availableLoading.value = false
  }
}

// 检查课程是否已选
const isCourseSelected = (courseId) => {
  return selectedCourses.value.some(c => c.courseId === courseId)
}

// 选课
const handleSelectCourse = async (course) => {
  if (isCourseSelected(course.id)) {
    ElMessage.warning('该课程已选')
    return
  }

  try {
    await selectCourse({
      studentId: selectedStudent.value.id,
      courseId: course.id,
      selectType: 'NORMAL'
    })
    ElMessage.success('选课成功')
    fetchStudentCourses()
    fetchStudentStats()
  } catch (error) {
    console.error('选课失败:', error)
    ElMessage.error(error.response?.data?.message || '选课失败')
  }
}

// 退课
const handleDropCourse = (row) => {
  ElMessageBox.confirm(`确定要退选课程 "${row.courseName}" 吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await dropCourse(row.id)
      ElMessage.success('退课成功')
      fetchStudentCourses()
      fetchStudentStats()
    } catch (error) {
      console.error('退课失败:', error)
      ElMessage.error('退课失败')
    }
  }).catch(() => {})
}

// 打开选课对话框
const openSelectCourseDialog = () => {
  selectCourseDialogVisible.value = true
  selectedCourseIds.value = []
  searchDialogCourses()
}

// 搜索对话框中的课程
const searchDialogCourses = async () => {
  dialogLoading.value = true
  try {
    const params = {
      keyword: dialogCourseKeyword.value || undefined,
      courseType: dialogCourseType.value || undefined,
      status: 'OPEN',
      page: 1,
      size: 100
    }
    const { data } = await getCourseList(params)
    dialogCourses.value = (data.list || []).filter(c => !isCourseSelected(c.id))
  } catch (error) {
    console.error('搜索课程失败:', error)
  } finally {
    dialogLoading.value = false
  }
}

// 全选/取消全选
const isAllSelected = computed(() => {
  return dialogCourses.value.length > 0 && selectedCourseIds.value.length === dialogCourses.value.length
})

const toggleSelectAll = () => {
  if (isAllSelected.value) {
    selectedCourseIds.value = []
  } else {
    selectedCourseIds.value = dialogCourses.value.map(c => c.id)
  }
}

// 批量选课
const handleBatchSelect = async () => {
  if (selectedCourseIds.value.length === 0) {
    ElMessage.warning('请选择课程')
    return
  }

  batchLoading.value = true
  try {
    await batchSelectCourse(selectedStudent.value.id, selectedCourseIds.value, 'NORMAL')
    ElMessage.success('选课成功')
    selectCourseDialogVisible.value = false
    selectedCourseIds.value = []
    fetchStudentCourses()
    fetchStudentStats()
  } catch (error) {
    console.error('批量选课失败:', error)
    ElMessage.error(error.response?.data?.message || '选课失败')
  } finally {
    batchLoading.value = false
  }
}

// 获取课表数据
const fetchScheduleData = async () => {
  if (!selectedStudent.value || !scheduleSemester.value) return

  try {
    const { data } = await getStudentSemesterCourses(selectedStudent.value.id, scheduleSemester.value)
    scheduleData.value = data || []
  } catch (error) {
    console.error('获取课表失败:', error)
  }
}

// 获取课表单元格数据
const getScheduleItem = (section, day) => {
  const dayIndex = days.indexOf(day) + 1
  return scheduleData.value.find(item =>
    item.dayOfWeek === dayIndex &&
    section.start >= item.startSection &&
    section.end <= item.endSection
  )
}

// 格式化日期时间
const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  return datetime.replace('T', ' ').substring(0, 16)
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

const getSelectTypeLabel = (type) => {
  return {
    'NORMAL': '正常',
    'RETAKE': '重修',
    'AUDIT': '旁听'
  }[type] || type
}

// 监听学期变化
watch(selectedSemester, () => {
  fetchStudentCourses()
})

watch(scheduleSemester, () => {
  fetchScheduleData()
})

// 初始化
onMounted(() => {
  fetchStudentList()
})
</script>

<style scoped>
.nexus-management {
  max-width: 1600px;
  margin: 0 auto;
}

/* 页面头部 */
.page-header {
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

/* 双栏布局 */
.split-layout {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 24px;
}

/* 左侧面板 */
.aside-panel {
  min-width: 0;
}

.panel-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  overflow: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.panel-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 14px;
  font-weight: 600;
  margin: 0;
  color: #fff;
}

.nexus-btn-icon {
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

.nexus-btn-icon:hover {
  background: rgba(0, 240, 255, 0.15);
  border-color: rgba(0, 240, 255, 0.3);
  color: #00f0ff;
}

.nexus-btn-icon svg {
  width: 16px;
  height: 16px;
}

/* 搜索框 */
.search-box {
  position: relative;
  padding: 12px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.search-box .search-icon {
  position: absolute;
  left: 28px;
  top: 50%;
  transform: translateY(-50%);
  width: 16px;
  height: 16px;
  color: rgba(255, 255, 255, 0.4);
}

.search-box input {
  width: 100%;
  padding: 10px 12px 10px 36px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 13px;
  transition: all 0.3s ease;
}

.search-box input::placeholder {
  color: rgba(255, 255, 255, 0.3);
}

.search-box input:focus {
  outline: none;
  border-color: rgba(0, 240, 255, 0.5);
}

/* 学生列表 */
.student-list {
  max-height: 400px;
  overflow-y: auto;
}

.student-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  cursor: pointer;
  transition: all 0.2s ease;
  border-bottom: 1px solid rgba(255, 255, 255, 0.03);
}

.student-item:hover {
  background: rgba(255, 255, 255, 0.03);
}

.student-item.active {
  background: rgba(0, 240, 255, 0.1);
  border-left: 3px solid #00f0ff;
}

.student-avatar {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 13px;
  flex-shrink: 0;
}

.student-avatar.male {
  background: linear-gradient(135deg, rgba(0, 240, 255, 0.2), rgba(0, 240, 255, 0.1));
  color: #00f0ff;
}

.student-avatar.female {
  background: linear-gradient(135deg, rgba(236, 72, 153, 0.2), rgba(236, 72, 153, 0.1));
  color: #ec4899;
}

.student-info {
  flex: 1;
  min-width: 0;
}

.student-name {
  font-weight: 500;
  color: #fff;
  margin-bottom: 2px;
}

.student-meta {
  display: flex;
  gap: 8px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
}

.empty-list {
  padding: 40px 20px;
  text-align: center;
  color: rgba(255, 255, 255, 0.4);
  font-size: 13px;
}

/* 列表分页 */
.list-pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.page-btn-sm {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.page-btn-sm svg {
  width: 14px;
  height: 14px;
}

.page-btn-sm:hover:not(:disabled) {
  background: rgba(0, 240, 255, 0.15);
  border-color: rgba(0, 240, 255, 0.3);
  color: #00f0ff;
}

.page-btn-sm:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.page-text {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
}

/* 主面板 */
.main-panel {
  min-width: 0;
}

.empty-panel {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 80px 40px;
  text-align: center;
}

.empty-panel .empty-icon {
  font-size: 64px;
  color: rgba(255, 255, 255, 0.2);
  margin-bottom: 16px;
  animation: spin 4s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-panel h3 {
  font-size: 18px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.6);
  margin: 0 0 8px 0;
}

.empty-panel p {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.4);
  margin: 0;
}

/* 信息卡片 */
.info-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 16px;
}

.info-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
  text-transform: uppercase;
}

.info-value {
  font-size: 14px;
  font-weight: 500;
  color: #fff;
}

/* 统计行 */
.stats-row {
  display: flex;
  gap: 40px;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-family: 'Orbitron', sans-serif;
  font-size: 24px;
  font-weight: 600;
  background: linear-gradient(135deg, #00f0ff, #7c3aed);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stat-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

/* 标签页 */
.tabs-panel {
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 16px;
  overflow: hidden;
}

.tabs-nav {
  display: flex;
  gap: 4px;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.02);
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.tab-btn {
  padding: 10px 20px;
  font-size: 13px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.5);
  background: transparent;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.tab-btn:hover {
  color: rgba(255, 255, 255, 0.8);
  background: rgba(255, 255, 255, 0.05);
}

.tab-btn.active {
  color: #00f0ff;
  background: rgba(0, 240, 255, 0.1);
}

.tab-content {
  padding: 20px;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.tab-header {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

/* 输入框和选择框 */
.nexus-input input,
.nexus-select select {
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

.nexus-input input:focus,
.nexus-select select:focus {
  outline: none;
  border-color: rgba(0, 240, 255, 0.5);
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

/* 按钮 */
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
}

.nexus-btn.primary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

.nexus-btn-sm {
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  border: none;
}

.nexus-btn-sm.primary {
  background: linear-gradient(135deg, #00f0ff, #7c3aed);
  color: #fff;
}

.nexus-btn-sm.primary:hover {
  box-shadow: 0 2px 10px rgba(0, 240, 255, 0.4);
}

.nexus-btn-sm.disabled {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.4);
  cursor: not-allowed;
}

/* 表格样式 */
.nexus-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.nexus-table th {
  padding: 12px 14px;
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
  padding: 12px 14px;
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
  background: rgba(255, 255, 255, 0.02);
}

.nexus-table.selectable tbody tr.selected {
  background: rgba(0, 240, 255, 0.08);
}

.nexus-table .col-check {
  width: 40px;
  text-align: center;
}

.nexus-table .col-check input {
  width: 16px;
  height: 16px;
  cursor: pointer;
}

.cell-code {
  font-family: 'Orbitron', sans-serif;
  font-size: 12px;
  color: #00f0ff;
  background: rgba(0, 240, 255, 0.1);
  padding: 4px 8px;
  border-radius: 4px;
}

/* 标签 */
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

.warning-text {
  color: #fbbf24;
  font-weight: bold;
}

/* 操作按钮 */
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

.action-btn.delete:hover {
  background: rgba(248, 113, 113, 0.15);
  border-color: rgba(248, 113, 113, 0.3);
  color: #f87171;
}

/* 空状态 */
.empty-cell {
  padding: 40px !important;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: rgba(255, 255, 255, 0.3);
}

.empty-icon-sm {
  font-size: 32px;
  margin-bottom: 8px;
  animation: spin 4s linear infinite;
}

.empty-state p {
  margin: 0;
  font-size: 13px;
}

/* 课表 */
.schedule-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 12px;
}

.schedule-table th {
  background: rgba(255, 255, 255, 0.03);
  padding: 12px 8px;
  font-size: 11px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.08);
  text-transform: uppercase;
}

.schedule-table td {
  padding: 8px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  vertical-align: top;
  min-width: 100px;
  height: 60px;
}

.schedule-table .time-col {
  background: rgba(255, 255, 255, 0.02);
  font-weight: 500;
  color: rgba(255, 255, 255, 0.6);
  text-align: center;
  min-width: 80px;
}

.schedule-cell {
  background: rgba(255, 255, 255, 0.01);
}

.course-block {
  background: rgba(0, 240, 255, 0.1);
  border: 1px solid rgba(0, 240, 255, 0.2);
  border-radius: 6px;
  padding: 6px 8px;
  height: 100%;
}

.course-block .course-name {
  font-weight: 500;
  color: #00f0ff;
  font-size: 11px;
  margin-bottom: 2px;
}

.course-block .course-room {
  color: rgba(255, 255, 255, 0.5);
  font-size: 10px;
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

.dialog-search {
  display: flex;
  gap: 12px;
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
  .split-layout {
    grid-template-columns: 280px 1fr;
  }
}

@media (max-width: 992px) {
  .split-layout {
    grid-template-columns: 1fr;
  }

  .aside-panel {
    order: 2;
  }

  .main-panel {
    order: 1;
  }

  .student-list {
    max-height: 300px;
  }

  .stats-row {
    flex-wrap: wrap;
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .info-grid {
    flex-direction: column;
    gap: 12px;
  }

  .tab-header {
    flex-direction: column;
  }

  .tabs-nav {
    overflow-x: auto;
  }
}
</style>

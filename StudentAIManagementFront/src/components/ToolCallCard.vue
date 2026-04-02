<template>
  <div class="tool-call-card" :class="statusClass">
    <!-- 头部状态栏 -->
    <div class="tool-header">
      <div class="tool-icon">
        <el-icon v-if="isPending" class="is-loading"><Loading /></el-icon>
        <el-icon v-else-if="isSuccess"><CircleCheck /></el-icon>
        <el-icon v-else-if="isFailed"><CircleClose /></el-icon>
        <el-icon v-else><Setting /></el-icon>
      </div>
      <span class="tool-name">{{ displayName }}</span>
      <el-tag v-if="isPending" type="warning" size="small">执行中</el-tag>
      <el-tag v-else-if="isSuccess" type="success" size="small">成功</el-tag>
      <el-tag v-else-if="isFailed" type="danger" size="small">失败</el-tag>
      <span v-if="durationMs" class="tool-duration">{{ durationMs }}ms</span>
    </div>

    <!-- 调用参数（简洁显示） -->
    <div v-if="parsedArgs && Object.keys(parsedArgs).length > 0" class="tool-args-summary">
      <span class="args-label">参数：</span>
      <span class="args-content">{{ argsSummary }}</span>
    </div>

    <!-- 结果摘要 -->
    <div v-if="isSuccess && resultSummary" class="tool-result-summary">
      <el-icon><DataAnalysis /></el-icon>
      <span>{{ resultSummary }}</span>
    </div>

    <!-- 错误信息 -->
    <div v-if="errorMessage" class="tool-error">
      <el-icon><WarningFilled /></el-icon>
      <span>{{ errorMessage }}</span>
    </div>

    <!-- 详情折叠区 -->
    <div v-if="hasDetails" class="tool-details-toggle">
      <el-button
        text
        size="small"
        @click="showDetails = !showDetails"
      >
        <el-icon :class="{ 'is-expanded': showDetails }"><ArrowDown /></el-icon>
        {{ showDetails ? '收起详情' : '查看详情' }}
      </el-button>
    </div>

    <el-collapse-transition>
      <div v-show="showDetails" class="tool-details">
        <!-- 参数详情 -->
        <div v-if="parsedArgs && Object.keys(parsedArgs).length > 0" class="detail-section">
          <div class="detail-label">调用参数</div>
          <div class="detail-content">
            <div v-for="(value, key) in parsedArgs" :key="key" class="param-item">
              <span class="param-key">{{ formatParamKey(key) }}:</span>
              <span class="param-value">{{ formatParamValue(value) }}</span>
            </div>
          </div>
        </div>

        <!-- 结果详情 -->
        <div v-if="result" class="detail-section">
          <div class="detail-label">返回结果</div>
          <div class="detail-content result-content">
            <!-- 如果是解析后的结果列表 -->
            <template v-if="parsedResult && parsedResult.length > 0">
              <div v-for="(item, index) in parsedResult.slice(0, 10)" :key="index" class="result-item">
                {{ formatResultItem(item) }}
              </div>
              <div v-if="parsedResult.length > 10" class="result-more">
                ... 还有 {{ parsedResult.length - 10 }} 条数据
              </div>
            </template>
            <!-- 否则显示原始 JSON -->
            <pre v-else class="raw-result">{{ formattedResult }}</pre>
          </div>
        </div>
      </div>
    </el-collapse-transition>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Setting, CircleCheck, CircleClose, Loading, ArrowDown, DataAnalysis, WarningFilled } from '@element-plus/icons-vue'

const props = defineProps({
  toolName: {
    type: String,
    required: true
  },
  args: {
    type: [Object, String],
    default: null
  },
  result: {
    type: [Object, String],
    default: null
  },
  status: {
    type: String,
    default: 'pending'
  },
  errorMessage: {
    type: String,
    default: null
  },
  durationMs: {
    type: Number,
    default: null
  }
})

const showDetails = ref(false)

const statusClass = computed(() => {
  if (isPending.value) return 'status-pending'
  if (isSuccess.value) return 'status-success'
  if (isFailed.value) return 'status-failed'
  return ''
})

const isPending = computed(() => !props.status || props.status === 'pending')
const isSuccess = computed(() => props.status === 'SUCCESS')
const isFailed = computed(() => props.status === 'FAILED')

// 工具名称映射
const displayName = computed(() => {
  const nameMap = {
    createStudent: '创建学生',
    updateStudent: '更新学生',
    deleteStudent: '删除学生',
    deleteStudentByNo: '按学号删除学生',
    queryStudents: '查询学生列表',
    getStudentById: '获取学生详情',
    getStudentByNo: '按学号查询学生',
    getStatistics: '获取统计信息',
    getAllGrades: '获取年级列表',
    getAllClasses: '获取班级列表',
    createCourse: '创建课程',
    updateCourse: '更新课程',
    deleteCourse: '删除课程',
    queryCourses: '查询课程列表',
    getCourseById: '获取课程详情',
    getCourseByCode: '按代码查询课程',
    getAvailableCourses: '获取可选课程',
    addCourseSchedule: '添加课程安排',
    getCourseSchedules: '获取课程安排',
    selectCourse: '学生选课',
    batchSelectCourse: '批量选课',
    dropCourse: '学生退课',
    queryStudentCourses: '查询选课记录',
    queryCourseStudents: '查询选课学生',
    hasSelectedCourse: '检查选课状态',
    getStudentSemesterCredits: '获取学分统计',
    getStudentCourseStatistics: '获取课程统计',
    recommendCourses: '推荐课程',
    autoSelectCourses: '自动选课'
  }
  return nameMap[props.toolName] || props.toolName
})

// 解析参数
const parsedArgs = computed(() => {
  if (!props.args) return null
  try {
    return typeof props.args === 'string' ? JSON.parse(props.args) : props.args
  } catch {
    return null
  }
})

// 参数摘要
const argsSummary = computed(() => {
  const args = parsedArgs.value
  if (!args) return ''

  const parts = []
  if (args.keyword) parts.push(`关键词: "${args.keyword}"`)
  if (args.name) parts.push(`姓名: "${args.name}"`)
  if (args.studentNo) parts.push(`学号: "${args.studentNo}"`)
  if (args.courseCode) parts.push(`课程代码: "${args.courseCode}"`)
  if (args.grade) parts.push(`年级: ${args.grade}`)
  if (args.className) parts.push(`班级: ${args.className}`)
  if (args.status) parts.push(`状态: ${args.status}`)
  if (args.page) parts.push(`第${args.page}页`)
  if (args.size) parts.push(`每页${args.size}条`)

  return parts.join(' | ') || JSON.stringify(args)
})

// 解析结果
const parsedResult = computed(() => {
  if (!props.result) return null
  try {
    let data = typeof props.result === 'string' ? JSON.parse(props.result) : props.result

    // 如果是数组，直接返回
    if (Array.isArray(data)) return data

    // 如果是对象且有 content 字段（分页数据）
    if (data && data.content && Array.isArray(data.content)) return data.content

    return null
  } catch {
    return null
  }
})

// 结果摘要
const resultSummary = computed(() => {
  const data = parsedResult.value
  if (!data) return ''

  if (Array.isArray(data)) {
    if (data.length === 0) return '查询结果为空'
    return `查询到 ${data.length} 条记录`
  }

  return null
})

// 格式化原始结果
const formattedResult = computed(() => {
  if (!props.result) return ''
  try {
    const obj = typeof props.result === 'string' ? JSON.parse(props.result) : props.result
    return JSON.stringify(obj, null, 2)
  } catch {
    return String(props.result)
  }
})

// 是否有详情可展开
const hasDetails = computed(() => {
  return (parsedArgs.value && Object.keys(parsedArgs.value).length > 0) || props.result
})

// 格式化参数键名
const formatParamKey = (key) => {
  const keyMap = {
    keyword: '关键词',
    name: '姓名',
    studentNo: '学号',
    studentId: '学生ID',
    courseCode: '课程代码',
    courseId: '课程ID',
    grade: '年级',
    className: '班级',
    status: '状态',
    page: '页码',
    size: '每页条数',
    gender: '性别',
    phone: '电话',
    email: '邮箱',
    major: '专业',
    department: '院系',
    credit: '学分',
    courseType: '课程类型',
    semester: '学期'
  }
  return keyMap[key] || key
}

// 格式化参数值
const formatParamValue = (value) => {
  if (value === null || value === '') return '(空)'
  if (typeof value === 'boolean') return value ? '是' : '否'
  return String(value)
}

// 格式化结果项
const formatResultItem = (item) => {
  if (typeof item === 'object' && item !== null) {
    // 尝试提取关键信息
    const parts = []
    if (item.name) parts.push(item.name)
    if (item.studentNo) parts.push(`学号: ${item.studentNo}`)
    if (item.courseName) parts.push(item.courseName)
    if (item.courseCode) parts.push(`(${item.courseCode})`)
    if (item.className) parts.push(item.className)
    if (item.grade) parts.push(item.grade)
    if (item.credit) parts.push(`${item.credit}学分`)

    if (parts.length > 0) {
      return parts.join(' | ')
    }
  }
  return JSON.stringify(item)
}
</script>

<style scoped>
/* NEXUS Design System - Tool Call Card */
.tool-call-card {
  border-radius: var(--nexus-radius-lg, 16px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(255, 255, 255, 0.03);
  backdrop-filter: blur(20px);
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  min-width: 0;
  max-width: 100%;
  position: relative;
}

.tool-call-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(0, 240, 255, 0.3), transparent);
}

.tool-call-card.status-success {
  border-color: rgba(74, 222, 128, 0.3);
  background: linear-gradient(135deg, rgba(74, 222, 128, 0.05) 0%, rgba(255, 255, 255, 0.03) 100%);
}

.tool-call-card.status-success::before {
  background: linear-gradient(90deg, transparent, rgba(74, 222, 128, 0.5), transparent);
}

.tool-call-card.status-failed {
  border-color: rgba(248, 113, 113, 0.3);
  background: linear-gradient(135deg, rgba(248, 113, 113, 0.05) 0%, rgba(255, 255, 255, 0.03) 100%);
}

.tool-call-card.status-failed::before {
  background: linear-gradient(90deg, transparent, rgba(248, 113, 113, 0.5), transparent);
}

.tool-call-card.status-pending {
  border-color: rgba(0, 240, 255, 0.3);
  background: linear-gradient(135deg, rgba(0, 240, 255, 0.05) 0%, rgba(255, 255, 255, 0.03) 100%);
}

.tool-call-card.status-pending::before {
  background: linear-gradient(90deg, transparent, rgba(0, 240, 255, 0.5), transparent);
}

.tool-header {
  display: flex;
  align-items: center;
  padding: 14px 18px;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  background: rgba(255, 255, 255, 0.02);
}

.tool-icon {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.status-success .tool-icon {
  color: #4ade80;
  filter: drop-shadow(0 0 8px rgba(74, 222, 128, 0.5));
}

.status-failed .tool-icon {
  color: #f87171;
  filter: drop-shadow(0 0 8px rgba(248, 113, 113, 0.5));
}

.status-pending .tool-icon {
  color: #00f0ff;
  filter: drop-shadow(0 0 8px rgba(0, 240, 255, 0.5));
}

.tool-name {
  flex: 1;
  font-size: 14px;
  font-weight: 600;
  color: #ffffff;
  font-family: var(--nexus-font-display, 'Orbitron', sans-serif);
  letter-spacing: 0.5px;
}

.tool-duration {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
  font-family: var(--nexus-font-mono, 'JetBrains Mono', monospace);
  background: rgba(255, 255, 255, 0.05);
  padding: 2px 8px;
  border-radius: 4px;
}

/* 状态标签覆盖 Element Plus 默认样式 */
:deep(.el-tag) {
  font-family: var(--nexus-font-body, 'DM Sans', sans-serif);
  border-radius: 9999px;
  font-size: 11px;
  font-weight: 500;
  padding: 2px 10px;
  border: 1px solid transparent;
}

:deep(.el-tag.el-tag--success) {
  background: rgba(74, 222, 128, 0.15);
  border-color: rgba(74, 222, 128, 0.3);
  color: #4ade80;
}

:deep(.el-tag.el-tag--danger) {
  background: rgba(248, 113, 113, 0.15);
  border-color: rgba(248, 113, 113, 0.3);
  color: #f87171;
}

:deep(.el-tag.el-tag--warning) {
  background: rgba(0, 240, 255, 0.15);
  border-color: rgba(0, 240, 255, 0.3);
  color: #00f0ff;
}

/* 参数摘要 */
.tool-args-summary {
  padding: 10px 18px;
  background: rgba(255, 255, 255, 0.02);
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  word-break: break-word;
  overflow-wrap: break-word;
}

.args-label {
  color: rgba(255, 255, 255, 0.4);
  margin-right: 6px;
}

.args-content {
  color: rgba(255, 255, 255, 0.8);
  word-break: break-word;
  overflow-wrap: break-word;
}

/* 结果摘要 */
.tool-result-summary {
  padding: 12px 18px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #4ade80;
  background: rgba(74, 222, 128, 0.08);
  border-bottom: 1px solid rgba(74, 222, 128, 0.15);
}

.tool-result-summary .el-icon {
  filter: drop-shadow(0 0 6px rgba(74, 222, 128, 0.4));
}

/* 错误信息 */
.tool-error {
  padding: 12px 18px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #f87171;
  background: rgba(248, 113, 113, 0.08);
  border-bottom: 1px solid rgba(248, 113, 113, 0.15);
}

.tool-error .el-icon {
  filter: drop-shadow(0 0 6px rgba(248, 113, 113, 0.4));
}

/* 详情展开按钮 */
.tool-details-toggle {
  padding: 10px 18px;
  text-align: center;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  background: rgba(255, 255, 255, 0.01);
}

.tool-details-toggle :deep(.el-button) {
  color: rgba(255, 255, 255, 0.5);
  font-size: 12px;
  transition: all 0.3s ease;
}

.tool-details-toggle :deep(.el-button:hover) {
  color: #00f0ff;
}

.tool-details-toggle .el-icon {
  transition: transform 0.3s ease;
  margin-right: 6px;
}

.tool-details-toggle .el-icon.is-expanded {
  transform: rotate(180deg);
}

/* 详情内容 */
.tool-details {
  padding: 14px 18px;
  background: rgba(0, 0, 0, 0.2);
}

.detail-section {
  margin-bottom: 14px;
}

.detail-section:last-child {
  margin-bottom: 0;
}

.detail-label {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
  margin-bottom: 10px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 1px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-label::before {
  content: '';
  width: 6px;
  height: 6px;
  background: #00f0ff;
  border-radius: 50%;
  box-shadow: 0 0 8px rgba(0, 240, 255, 0.5);
}

.detail-content {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 10px;
  padding: 12px 14px;
  font-size: 13px;
  overflow: hidden;
  word-break: break-word;
}

/* 参数项 */
.param-item {
  display: flex;
  padding: 6px 0;
  border-bottom: 1px dashed rgba(255, 255, 255, 0.08);
}

.param-item:last-child {
  border-bottom: none;
}

.param-key {
  color: rgba(255, 255, 255, 0.4);
  min-width: 90px;
  font-size: 12px;
}

.param-value {
  color: rgba(255, 255, 255, 0.85);
  flex: 1;
  word-break: break-word;
  overflow-wrap: break-word;
  min-width: 0;
  font-family: var(--nexus-font-mono, 'JetBrains Mono', monospace);
  font-size: 12px;
}

/* 结果内容 */
.result-content {
  max-height: 300px;
  overflow-y: auto;
}

.result-content::-webkit-scrollbar {
  width: 4px;
}

.result-content::-webkit-scrollbar-track {
  background: transparent;
}

.result-content::-webkit-scrollbar-thumb {
  background: rgba(0, 240, 255, 0.3);
  border-radius: 2px;
}

.result-item {
  padding: 10px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.5;
  word-break: break-word;
  overflow-wrap: break-word;
  font-size: 12px;
}

.result-item:last-child {
  border-bottom: none;
}

.result-more {
  padding: 10px 0;
  color: rgba(255, 255, 255, 0.4);
  text-align: center;
  font-size: 11px;
}

.raw-result {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-all;
  color: rgba(255, 255, 255, 0.6);
  font-family: var(--nexus-font-mono, 'JetBrains Mono', monospace);
  font-size: 11px;
  line-height: 1.7;
  background: rgba(0, 0, 0, 0.2);
  padding: 12px;
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.05);
}

/* 加载动画 */
.is-loading {
  animation: nexusSpin 1s linear infinite;
}

@keyframes nexusSpin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>

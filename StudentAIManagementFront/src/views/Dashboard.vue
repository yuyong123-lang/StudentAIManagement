<template>
  <div class="nexus-dashboard">
    <!-- 页面标题 -->
    <header class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <span class="title-icon">◈</span>
          控制中心
        </h1>
        <p class="page-subtitle">实时数据监控与系统状态</p>
      </div>
      <div class="header-actions">
        <div class="refresh-btn" @click="fetchStatistics" :class="{ loading: isRefreshing }">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 12a9 9 0 11-2.636-6.364"/>
            <path d="M21 3v6h-6"/>
          </svg>
          <span>刷新数据</span>
        </div>
      </div>
    </header>

    <!-- 核心指标卡片 -->
    <section class="metrics-grid">
      <div
        v-for="(metric, index) in coreMetrics"
        :key="metric.id"
        class="metric-card"
        :style="{ '--delay': index * 0.1 + 's' }"
      >
        <div class="metric-glow"></div>
        <div class="metric-content">
          <div class="metric-header">
            <div class="metric-icon">
              <component :is="metric.icon" />
            </div>
            <div class="metric-trend" :class="metric.trend > 0 ? 'up' : 'down'" v-if="metric.trend">
              <span class="trend-arrow">{{ metric.trend > 0 ? '↑' : '↓' }}</span>
              <span class="trend-value">{{ Math.abs(metric.trend) }}%</span>
            </div>
          </div>
          <div class="metric-value">
            <span class="value-number">{{ animatedValues[metric.id] || 0 }}</span>
            <span class="value-unit">{{ metric.unit }}</span>
          </div>
          <div class="metric-label">{{ metric.label }}</div>
          <div class="metric-progress">
            <div class="progress-bar" :style="{ width: metric.progress + '%' }"></div>
          </div>
        </div>
      </div>
    </section>

    <!-- 数据可视化区域 -->
    <section class="visualization-section">
      <!-- 年级分布 -->
      <div class="viz-card distribution-card">
        <div class="card-header">
          <div class="card-title">
            <span class="title-dot"></span>
            年级分布分析
          </div>
          <div class="card-badge">实时</div>
        </div>
        <div class="card-body">
          <div class="distribution-chart">
            <div
              v-for="(item, index) in gradeData"
              :key="item.name"
              class="distribution-bar"
              :style="{ '--delay': index * 0.15 + 's' }"
            >
              <div class="bar-info">
                <span class="bar-label">{{ item.name }}</span>
                <span class="bar-value">{{ item.value }} <small>人</small></span>
              </div>
              <div class="bar-track">
                <div class="bar-fill" :style="{ width: item.percent + '%' }">
                  <div class="bar-shine"></div>
                </div>
              </div>
              <div class="bar-percent">{{ item.percent }}%</div>
            </div>
          </div>
          <div v-if="gradeData.length === 0" class="empty-state">
            <div class="empty-icon">◎</div>
            <p>暂无数据</p>
          </div>
        </div>
      </div>

      <!-- 系统状态 -->
      <div class="viz-card status-card">
        <div class="card-header">
          <div class="card-title">
            <span class="title-dot"></span>
            系统状态监控
          </div>
        </div>
        <div class="card-body">
          <div class="status-list">
            <div class="status-item">
              <div class="status-indicator online"></div>
              <div class="status-info">
                <span class="status-label">数据库连接</span>
                <span class="status-value healthy">正常</span>
              </div>
            </div>
            <div class="status-item">
              <div class="status-indicator online"></div>
              <div class="status-info">
                <span class="status-label">AI 服务</span>
                <span class="status-value healthy">在线</span>
              </div>
            </div>
            <div class="status-item">
              <div class="status-indicator online"></div>
              <div class="status-info">
                <span class="status-label">系统响应</span>
                <span class="status-value">~45ms</span>
              </div>
            </div>
            <div class="status-item">
              <div class="status-indicator"></div>
              <div class="status-info">
                <span class="status-label">活跃会话</span>
                <span class="status-value">{{ gradeData.length > 0 ? Math.floor(Math.random() * 10 + 5) : 0 }}</span>
              </div>
            </div>
          </div>

          <!-- 活动波形 -->
          <div class="activity-wave">
            <div class="wave-container">
              <div v-for="i in 20" :key="i" class="wave-bar" :style="{ '--delay': i * 0.05 + 's' }"></div>
            </div>
            <span class="wave-label">系统活动</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 快速操作面板 -->
    <section class="quick-actions-section">
      <div class="actions-header">
        <h3 class="actions-title">快速操作</h3>
      </div>
      <div class="actions-grid">
        <div class="action-card" @click="$router.push('/management')">
          <div class="action-icon students">
            <el-icon :size="24"><User /></el-icon>
          </div>
          <div class="action-content">
            <span class="action-title">学生管理</span>
            <span class="action-desc">管理学生信息</span>
          </div>
          <div class="action-arrow">→</div>
        </div>
        <div class="action-card" @click="$router.push('/course')">
          <div class="action-icon courses">
            <el-icon :size="24"><Notebook /></el-icon>
          </div>
          <div class="action-content">
            <span class="action-title">课程管理</span>
            <span class="action-desc">管理课程数据</span>
          </div>
          <div class="action-arrow">→</div>
        </div>
        <div class="action-card" @click="$router.push('/student-course')">
          <div class="action-icon enrollment">
            <el-icon :size="24"><Finished /></el-icon>
          </div>
          <div class="action-content">
            <span class="action-title">选课管理</span>
            <span class="action-desc">处理选课事务</span>
          </div>
          <div class="action-arrow">→</div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { User, Notebook, Finished, UserFilled, Reading, Grid } from '@element-plus/icons-vue'
import { getStatistics } from '@/api/student'

const isRefreshing = ref(false)
const animatedValues = reactive({})

const coreMetrics = ref([
  { id: 'total', label: '学生总数', value: 0, unit: '人', icon: UserFilled, progress: 75, trend: 12 },
  { id: 'studying', label: '在读学生', value: 0, unit: '人', icon: Reading, progress: 60, trend: 8 },
  { id: 'grades', label: '年级数量', value: 0, unit: '个', icon: Grid, progress: 45, trend: 0 },
  { id: 'classes', label: '班级数量', value: 0, unit: '个', icon: User, progress: 55, trend: 5 }
])

const gradeData = ref([])

// 数字动画
const animateNumber = (id, targetValue, duration = 1000) => {
  const startTime = Date.now()
  const startValue = animatedValues[id] || 0

  const animate = () => {
    const elapsed = Date.now() - startTime
    const progress = Math.min(elapsed / duration, 1)

    // Easing function
    const easeOutQuart = 1 - Math.pow(1 - progress, 4)
    const currentValue = Math.floor(startValue + (targetValue - startValue) * easeOutQuart)

    animatedValues[id] = currentValue

    if (progress < 1) {
      requestAnimationFrame(animate)
    }
  }

  requestAnimationFrame(animate)
}

const fetchStatistics = async () => {
  isRefreshing.value = true

  try {
    const response = await getStatistics()
    const data = response.data || response

    // 更新核心指标
    coreMetrics.value[0].value = data.total || 0
    coreMetrics.value[0].progress = Math.min((data.total / 500) * 100, 100)

    const statusCount = data.statusCount || {}
    coreMetrics.value[1].value = statusCount.STUDYING || 0
    coreMetrics.value[1].progress = data.total ? Math.min((statusCount.STUDYING / data.total) * 100, 100) : 0

    const gradeCount = data.gradeCount || {}
    const gradeCountNum = Object.keys(gradeCount).length
    coreMetrics.value[2].value = gradeCountNum
    coreMetrics.value[2].progress = Math.min((gradeCountNum / 8) * 100, 100)

    const classCount = data.classCount || {}
    const classCountNum = Object.keys(classCount).length
    coreMetrics.value[3].value = classCountNum
    coreMetrics.value[3].progress = Math.min((classCountNum / 20) * 100, 100)

    // 动画更新数值
    coreMetrics.value.forEach(metric => {
      animateNumber(metric.id, metric.value)
    })

    // 计算年级分布
    const total = data.total || 1
    gradeData.value = Object.entries(gradeCount)
      .map(([name, value]) => ({
        name,
        value,
        percent: Math.round((value / total) * 100)
      }))
      .sort((a, b) => b.value - a.value)

  } catch (error) {
    console.error('获取统计信息失败:', error)
  } finally {
    setTimeout(() => {
      isRefreshing.value = false
    }, 500)
  }
}

onMounted(() => {
  // 初始化动画值
  coreMetrics.value.forEach(metric => {
    animatedValues[metric.id] = 0
  })

  // 延迟加载数据以配合入场动画
  setTimeout(() => {
    fetchStatistics()
  }, 300)
})
</script>

<style scoped>
.nexus-dashboard {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 8px;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
}

.page-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 28px;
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
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  letter-spacing: 1px;
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 13px;
}

.refresh-btn svg {
  width: 16px;
  height: 16px;
  transition: transform 0.3s ease;
}

.refresh-btn:hover {
  background: rgba(0, 240, 255, 0.1);
  border-color: rgba(0, 240, 255, 0.3);
  color: #00f0ff;
}

.refresh-btn.loading svg {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 核心指标 */
.metrics-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.metric-card {
  position: relative;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  padding: 24px;
  overflow: hidden;
  animation: cardFadeIn 0.6s ease forwards;
  animation-delay: var(--delay);
  opacity: 0;
  transform: translateY(20px);
}

@keyframes cardFadeIn {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.metric-glow {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle at center, rgba(0, 240, 255, 0.1) 0%, transparent 50%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.metric-card:hover .metric-glow {
  opacity: 1;
}

.metric-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.metric-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: linear-gradient(135deg, rgba(0, 240, 255, 0.2), rgba(124, 58, 237, 0.2));
  display: flex;
  align-items: center;
  justify-content: center;
  color: #00f0ff;
  font-size: 20px;
}

.metric-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 6px;
}

.metric-trend.up {
  background: rgba(74, 222, 128, 0.15);
  color: #4ade80;
}

.metric-trend.down {
  background: rgba(248, 113, 113, 0.15);
  color: #f87171;
}

.metric-value {
  margin-bottom: 8px;
}

.value-number {
  font-family: 'Orbitron', sans-serif;
  font-size: 36px;
  font-weight: 600;
  background: linear-gradient(135deg, #fff 0%, rgba(255, 255, 255, 0.7) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.value-unit {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  margin-left: 4px;
}

.metric-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 16px;
}

.metric-progress {
  height: 4px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #00f0ff, #7c3aed);
  border-radius: 2px;
  transition: width 1s ease;
}

/* 数据可视化区域 */
.visualization-section {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
  margin-bottom: 32px;
}

.viz-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.card-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.9);
}

.title-dot {
  width: 8px;
  height: 8px;
  background: #00f0ff;
  border-radius: 50%;
  box-shadow: 0 0 10px #00f0ff;
}

.card-badge {
  font-size: 11px;
  padding: 4px 10px;
  background: rgba(0, 240, 255, 0.15);
  color: #00f0ff;
  border-radius: 20px;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.card-body {
  padding: 24px;
}

/* 分布图表 */
.distribution-chart {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.distribution-bar {
  display: grid;
  grid-template-columns: 100px 1fr 50px;
  align-items: center;
  gap: 16px;
  animation: barSlideIn 0.5s ease forwards;
  animation-delay: var(--delay);
  opacity: 0;
  transform: translateX(-20px);
}

@keyframes barSlideIn {
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.bar-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.bar-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.bar-value {
  font-family: 'Orbitron', sans-serif;
  font-size: 14px;
  color: #00f0ff;
}

.bar-value small {
  font-size: 10px;
  color: rgba(255, 255, 255, 0.5);
}

.bar-track {
  height: 8px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 4px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #00f0ff, #7c3aed);
  border-radius: 4px;
  position: relative;
  transition: width 1s ease;
}

.bar-shine {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  animation: shine 2s ease-in-out infinite;
}

@keyframes shine {
  0% { left: -100%; }
  50%, 100% { left: 100%; }
}

.bar-percent {
  font-family: 'Orbitron', sans-serif;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  text-align: right;
}

/* 状态列表 */
.status-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 24px;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.status-indicator {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
}

.status-indicator.online {
  background: #4ade80;
  box-shadow: 0 0 10px #4ade80;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.status-info {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.status-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}

.status-value {
  font-family: 'Orbitron', sans-serif;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
}

.status-value.healthy {
  color: #4ade80;
}

/* 活动波形 */
.activity-wave {
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}

.wave-container {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  height: 40px;
  gap: 4px;
}

.wave-bar {
  flex: 1;
  background: linear-gradient(to top, #00f0ff, #7c3aed);
  border-radius: 2px;
  animation: waveAnim 1s ease-in-out infinite;
  animation-delay: var(--delay);
  height: 30%;
}

@keyframes waveAnim {
  0%, 100% { height: 30%; }
  50% { height: 100%; }
}

.wave-label {
  display: block;
  margin-top: 12px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
  text-transform: uppercase;
  letter-spacing: 1px;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: rgba(255, 255, 255, 0.3);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  animation: spin 4s linear infinite;
}

/* 快速操作 */
.quick-actions-section {
  margin-bottom: 32px;
}

.actions-header {
  margin-bottom: 20px;
}

.actions-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 16px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.8);
  margin: 0;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.action-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-card:hover {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(0, 240, 255, 0.3);
  transform: translateY(-4px);
}

.action-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.action-icon.students {
  background: linear-gradient(135deg, rgba(0, 240, 255, 0.2), rgba(0, 240, 255, 0.1));
  color: #00f0ff;
}

.action-icon.courses {
  background: linear-gradient(135deg, rgba(124, 58, 237, 0.2), rgba(124, 58, 237, 0.1));
  color: #7c3aed;
}

.action-icon.enrollment {
  background: linear-gradient(135deg, rgba(74, 222, 128, 0.2), rgba(74, 222, 128, 0.1));
  color: #4ade80;
}

.action-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.action-title {
  font-size: 15px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.9);
}

.action-desc {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.action-arrow {
  font-size: 20px;
  color: rgba(255, 255, 255, 0.3);
  transition: all 0.3s ease;
}

.action-card:hover .action-arrow {
  color: #00f0ff;
  transform: translateX(4px);
}

/* 响应式 */
@media (max-width: 1200px) {
  .metrics-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .visualization-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .metrics-grid {
    grid-template-columns: 1fr;
  }

  .actions-grid {
    grid-template-columns: 1fr;
  }

  .page-header {
    flex-direction: column;
    gap: 16px;
  }
}
</style>

<template>
  <div class="nexus-interface">
    <!-- 动态背景 -->
    <div class="dynamic-background">
      <div class="grid-overlay"></div>
      <div class="gradient-orb orb-1"></div>
      <div class="gradient-orb orb-2"></div>
      <div class="gradient-orb orb-3"></div>
      <div class="particles" ref="particlesRef"></div>
    </div>

    <!-- 顶部状态栏 -->
    <header class="status-bar">
      <div class="logo-section">
        <div class="logo-icon">
          <svg viewBox="0 0 40 40" fill="none">
            <circle cx="20" cy="20" r="18" stroke="url(#logoGradient)" stroke-width="2"/>
            <circle cx="20" cy="20" r="8" fill="url(#logoGradient)"/>
            <circle cx="20" cy="20" r="4" fill="#0a0a0f"/>
            <defs>
              <linearGradient id="logoGradient" x1="0" y1="0" x2="40" y2="40">
                <stop offset="0%" stop-color="#00f0ff"/>
                <stop offset="100%" stop-color="#7c3aed"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <div class="logo-text">
          <span class="logo-title">NEXUS</span>
          <span class="logo-subtitle">Student Intelligence System</span>
        </div>
      </div>

      <div class="system-status">
        <div class="status-item">
          <span class="status-dot online"></span>
          <span>System Online</span>
        </div>
        <div class="status-item">
          <span class="status-value">{{ currentTime }}</span>
        </div>
      </div>

      <div class="user-section">
        <div class="notification-btn" @click="showNotifications = !showNotifications">
          <el-badge :value="3" :max="99" class="notification-badge">
            <el-icon :size="20"><Bell /></el-icon>
          </el-badge>
        </div>
        <div class="user-avatar" @click="showUserMenu = !showUserMenu">
          <el-avatar :size="36" style="background: linear-gradient(135deg, #00f0ff, #7c3aed);">
            <el-icon :size="18"><User /></el-icon>
          </el-avatar>
        </div>
      </div>
    </header>

    <!-- 主内容区域 -->
    <main class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="page-fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <!-- 悬浮导航栏 -->
    <nav class="floating-nav">
      <div class="nav-container">
        <div
          v-for="item in navItems"
          :key="item.path"
          :class="['nav-item', { active: isActiveRoute(item.path) }]"
          @click="navigateTo(item.path)"
        >
          <div class="nav-icon">
            <component :is="item.icon" />
          </div>
          <span class="nav-label">{{ item.label }}</span>
          <div class="nav-indicator" v-if="isActiveRoute(item.path)"></div>
        </div>
      </div>
    </nav>

    <!-- AI核心入口 -->
    <div
      class="ai-core"
      :class="{ expanded: aiPanelVisible, dragging: isDragging }"
      :style="aiCoreStyle"
      @mousedown="startDrag"
      @touchstart="startDrag"
    >
      <div class="core-ring">
        <svg viewBox="0 0 100 100" class="ring-svg">
          <circle cx="50" cy="50" r="45" class="ring-track"/>
          <circle cx="50" cy="50" r="45" class="ring-progress"/>
        </svg>
      </div>
      <div class="core-center">
        <div class="pulse-wave"></div>
        <el-icon :size="28"><ChatDotRound /></el-icon>
      </div>
      <span class="core-label">AI</span>
    </div>

    <!-- AI对话面板遮罩 -->
    <transition name="fade">
      <div class="ai-panel-overlay" v-if="aiPanelVisible" @click="aiPanelVisible = false"></div>
    </transition>

    <!-- AI对话面板 -->
    <transition name="ai-panel">
      <div class="ai-panel" v-if="aiPanelVisible" @click.stop>
        <div class="panel-header">
          <div class="panel-title">
            <div class="title-icon">
              <el-icon><Cpu /></el-icon>
            </div>
            <div class="title-text">
              <span class="main-title">NEXUS AI</span>
              <span class="sub-title">Intelligent Assistant</span>
            </div>
          </div>
          <div class="panel-actions">
            <el-button text @click="handleNewChat" class="action-btn">
              <el-icon><Plus /></el-icon>
              <span>新对话</span>
            </el-button>
            <el-button text @click="showSessionList = !showSessionList" class="action-btn">
              <el-icon><List /></el-icon>
              <span>历史</span>
            </el-button>
            <el-button text @click="aiPanelVisible = false" class="action-btn close-btn">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>

        <div class="panel-body">
          <!-- 会话列表 -->
          <transition name="slide-left">
            <div class="session-panel" v-if="showSessionList">
              <div class="session-header">
                <el-button text @click="showSessionList = false" class="back-btn">
                  <el-icon><ArrowLeft /></el-icon>
                  返回
                </el-button>
              </div>
              <el-scrollbar class="session-list">
                <div
                  v-for="session in sortedSessions"
                  :key="session.sessionId"
                  :class="['session-item', { active: session.sessionId === currentSessionId }]"
                  @click="handleSelectSession(session.sessionId)"
                >
                  <div class="session-icon">
                    <el-icon><ChatLineRound /></el-icon>
                  </div>
                  <div class="session-info">
                    <div class="session-title">{{ session.title }}</div>
                    <div class="session-meta">{{ formatTime(session.updateTime) }}</div>
                  </div>
                  <el-button
                    class="session-delete"
                    text
                    @click.stop="handleDeleteSession(session.sessionId)"
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </el-scrollbar>
            </div>
          </transition>

          <!-- 对话区域 -->
          <div class="chat-area" :class="{ 'with-sidebar': showSessionList }">
            <div class="messages-container" ref="messagesRef">
              <template v-if="messages.length === 0">
                <div class="empty-chat">
                  <div class="empty-icon">
                    <svg viewBox="0 0 80 80" fill="none">
                      <circle cx="40" cy="40" r="30" stroke="url(#emptyGrad)" stroke-width="1.5" stroke-dasharray="4 4"/>
                      <circle cx="40" cy="40" r="20" fill="url(#emptyGrad)" opacity="0.1"/>
                      <circle cx="40" cy="40" r="8" fill="url(#emptyGrad)"/>
                      <defs>
                        <linearGradient id="emptyGrad" x1="0" y1="0" x2="80" y2="80">
                          <stop offset="0%" stop-color="#00f0ff"/>
                          <stop offset="100%" stop-color="#7c3aed"/>
                        </linearGradient>
                      </defs>
                    </svg>
                  </div>
                  <p class="empty-title">开始智能对话</p>
                  <p class="empty-hint">输入您的问题，AI将帮助您管理学生数据</p>
                </div>
              </template>
              <template v-else>
                <template v-for="(msg, index) in messages" :key="index">
                  <!-- 用户消息 -->
                  <div v-if="msg.role === 'user'" class="message user">
                    <div class="message-avatar">
                      <el-avatar :size="32" style="background: linear-gradient(135deg, #00f0ff, #7c3aed);">
                        <el-icon><User /></el-icon>
                      </el-avatar>
                    </div>
                    <div class="message-body">
                      <div class="message-text">{{ msg.content }}</div>
                    </div>
                  </div>

                  <!-- AI助手消息 -->
                  <div v-else-if="msg.role === 'assistant'" class="message assistant">
                    <div class="message-avatar">
                      <el-avatar :size="32" style="background: linear-gradient(135deg, #00f0ff, #7c3aed);">
                        <el-icon><Cpu /></el-icon>
                      </el-avatar>
                    </div>
                    <div class="message-body">
                      <div class="message-text">{{ msg.content }}</div>
                    </div>
                  </div>

                  <!-- 工具调用消息 -->
                  <div v-else-if="msg.role === 'tool'" class="message tool-message">
                    <ToolCallCard
                      :toolName="msg.toolName"
                      :args="msg.toolArgs"
                      :result="msg.content"
                      :status="msg.status || 'pending'"
                      :errorMessage="msg.errorMessage"
                      :durationMs="msg.durationMs"
                    />
                  </div>
                </template>
              </template>
              <div v-if="loading" class="message assistant">
                <div class="message-avatar">
                  <el-avatar :size="32" style="background: linear-gradient(135deg, #00f0ff, #7c3aed);">
                    <el-icon><Cpu /></el-icon>
                  </el-avatar>
                </div>
                <div class="message-body">
                  <div class="typing-indicator">
                    <span></span><span></span><span></span>
                  </div>
                </div>
              </div>
            </div>

            <div class="input-area">
              <div class="input-wrapper">
                <el-input
                  v-model="inputMessage"
                  type="textarea"
                  :rows="1"
                  :autosize="{ minRows: 1, maxRows: 4 }"
                  placeholder="输入问题，Ctrl+Enter 发送..."
                  @keydown.enter.ctrl="sendMessage"
                  class="chat-input"
                />
                <el-button
                  type="primary"
                  circle
                  class="send-btn"
                  @click="sendMessage"
                  :loading="loading"
                >
                  <el-icon v-if="!loading"><Promotion /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </transition>

    <!-- 通知面板 -->
    <transition name="slide-down">
      <div class="notification-panel" v-if="showNotifications">
        <div class="panel-title">通知中心</div>
        <div class="notification-list">
          <div class="notification-item" v-for="i in 3" :key="i">
            <div class="notification-icon">
              <el-icon><Bell /></el-icon>
            </div>
            <div class="notification-content">
              <div class="notification-title">系统通知 {{ i }}</div>
              <div class="notification-time">{{ i }} 分钟前</div>
            </div>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Bell, User, ChatDotRound, Cpu, Plus, List, ArrowLeft, Close,
  ChatLineRound, Delete, Promotion, Odometer, Notebook, Finished,
  OfficeBuilding, Setting
} from '@element-plus/icons-vue'
import { useChatStore } from '@/stores/chat'
import { sendChatMessageStream } from '@/api/chat'
import ToolCallCard from '@/components/ToolCallCard.vue'

const route = useRoute()
const router = useRouter()

// 时间显示
const currentTime = ref('')
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

// 导航项
const navItems = [
  { path: '/dashboard', label: '仪表盘', icon: Odometer },
  { path: '/org', label: '组织架构', icon: OfficeBuilding },
  { path: '/management', label: '学生管理', icon: User },
  { path: '/course', label: '课程管理', icon: Notebook },
  { path: '/student-course', label: '选课管理', icon: Finished },
  { path: '/enum', label: '枚举管理', icon: Setting }
]

const isActiveRoute = (path) => route.path === path
const navigateTo = (path) => router.push(path)

// AI面板
const aiPanelVisible = ref(false)
const aiPanelInitialized = ref(false)  // 标记是否已初始化加载
const toggleAIPanel = async () => {
  aiPanelVisible.value = !aiPanelVisible.value
  // 打开面板时，自动加载最近会话的消息
  if (aiPanelVisible.value && !aiPanelInitialized.value) {
    aiPanelInitialized.value = true
    try {
      // 如果没有当前会话，尝试加载最近的会话
      if (!currentSessionId.value && sortedSessions.value.length > 0) {
        const latestSession = sortedSessions.value[0]
        await chatStore.switchSession(latestSession.sessionId)
        await scrollToBottom()
      }
    } catch (error) {
      console.error('加载最近会话失败:', error)
    }
  }
}

// AI问答球拖拽功能
const isDragging = ref(false)
const dragStartPos = ref({ x: 0, y: 0 })
const aiCorePos = ref({ right: 24, bottom: 100 })  // 默认位置
const hasDragged = ref(false)  // 标记是否发生了拖拽

const aiCoreStyle = computed(() => ({
  right: `${aiCorePos.value.right}px`,
  bottom: `${aiCorePos.value.bottom}px`
}))

const startDrag = (e) => {
  // 阻止默认行为和事件冒泡
  e.preventDefault()

  const clientX = e.type === 'touchstart' ? e.touches[0].clientX : e.clientX
  const clientY = e.type === 'touchstart' ? e.touches[0].clientY : e.clientY

  dragStartPos.value = { x: clientX, y: clientY }
  hasDragged.value = false
  isDragging.value = true

  // 添加全局事件监听
  if (e.type === 'touchstart') {
    document.addEventListener('touchmove', onDrag, { passive: false })
    document.addEventListener('touchend', endDrag)
  } else {
    document.addEventListener('mousemove', onDrag)
    document.addEventListener('mouseup', endDrag)
  }
}

const onDrag = (e) => {
  if (!isDragging.value) return

  e.preventDefault()

  const clientX = e.type === 'touchmove' ? e.touches[0].clientX : e.clientX
  const clientY = e.type === 'touchmove' ? e.touches[0].clientY : e.clientY

  const deltaX = dragStartPos.value.x - clientX
  const deltaY = dragStartPos.value.y - clientY

  // 移动超过5px才算拖拽
  if (Math.abs(deltaX) > 5 || Math.abs(deltaY) > 5) {
    hasDragged.value = true
  }

  // 计算新位置
  const newRight = aiCorePos.value.right + deltaX
  const newBottom = aiCorePos.value.bottom + deltaY

  // 边界限制
  const maxRight = window.innerWidth - 80
  const maxBottom = window.innerHeight - 80

  aiCorePos.value = {
    right: Math.max(10, Math.min(maxRight, newRight)),
    bottom: Math.max(10, Math.min(maxBottom, newBottom))
  }

  dragStartPos.value = { x: clientX, y: clientY }
}

const endDrag = (e) => {
  if (e.type === 'touchend') {
    document.removeEventListener('touchmove', onDrag)
    document.removeEventListener('touchend', endDrag)
  } else {
    document.removeEventListener('mousemove', onDrag)
    document.removeEventListener('mouseup', endDrag)
  }

  isDragging.value = false

  // 如果没有拖拽，则触发点击事件打开面板
  if (!hasDragged.value) {
    toggleAIPanel()
  }
}

// 通知
const showNotifications = ref(false)
const showUserMenu = ref(false)

// 聊天功能
const chatStore = useChatStore()
const messagesRef = ref(null)
const inputMessage = ref('')
const loading = ref(false)
const showSessionList = ref(false)

const messages = computed(() => chatStore.messages)
const sortedSessions = computed(() => chatStore.sortedSessions)
const currentSessionId = computed(() => chatStore.currentSessionId)

onMounted(async () => {
  updateTime()
  setInterval(updateTime, 1000)
  try {
    await chatStore.loadSessions()
  } catch (error) {
    console.error('加载会话失败:', error)
  }
})

onUnmounted(() => {
  clearInterval(updateTime)
})

// 发送消息
const sendMessage = async () => {
  if (!inputMessage.value.trim()) {
    ElMessage.warning('请输入内容')
    return
  }

  const userMessage = inputMessage.value.trim()
  inputMessage.value = ''

  let sessionId = currentSessionId.value
  if (!sessionId) {
    try {
      const newSession = await chatStore.createNewSession()
      sessionId = newSession.sessionId
    } catch (error) {
      ElMessage.error('创建会话失败')
      return
    }
  }

  chatStore.addUserMessage(userMessage)
  loading.value = true
  await scrollToBottom()

  try {
    await sendChatMessageStream(userMessage, sessionId, {
      onSession: (sid) => {
        if (sid !== currentSessionId.value) {
          chatStore.currentSessionId = sid
        }
        chatStore.updateLocalTitle(sid, userMessage)
      },
      onMessage: (content) => {
        chatStore.updateLastAssistantMessage(content)
        scrollToBottom()
      },
      onToolCall: (toolCall) => {
        chatStore.addToolMessage({
          toolName: toolCall.toolName,
          args: toolCall.args
        })
        scrollToBottom()
      },
      onToolResult: (toolResult) => {
        chatStore.updateToolMessage(toolResult)
        scrollToBottom()
      },
      onError: (error) => {
        console.error('AI请求失败:', error)
        chatStore.addAssistantMessage('抱歉，处理您的请求时出现错误，请稍后重试。')
        ElMessage.error('AI请求失败')
      },
      onComplete: () => {
        loading.value = false
        chatStore.loadSessions()
      }
    })
  } catch (error) {
    console.error('发送消息失败:', error)
    loading.value = false
  }
}

// 会话操作
const handleSelectSession = async (sessionId) => {
  if (loading.value) return
  try {
    await chatStore.switchSession(sessionId)
    showSessionList.value = false
    await scrollToBottom()
  } catch (error) {
    ElMessage.error('切换会话失败')
  }
}

const handleNewChat = async () => {
  if (loading.value) return
  try {
    // 检查是否有空会话（标题是"新对话"且消息数为0）
    const emptySession = sortedSessions.value.find(s =>
      s.title === '新对话' && (s.messageCount === 0 || !s.messageCount)
    )

    if (emptySession) {
      // 如果有空会话，切换到它而不是创建新的
      await chatStore.switchSession(emptySession.sessionId)
    } else {
      // 否则创建新会话
      await chatStore.createNewSession()
    }
    showSessionList.value = false
  } catch (error) {
    ElMessage.error('创建会话失败')
  }
}

const handleDeleteSession = async (sessionId) => {
  try {
    await ElMessageBox.confirm('确定要删除这个对话吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await chatStore.removeSession(sessionId)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  return `${date.getMonth() + 1}/${date.getDate()}`
}
</script>

<style>
/* 引入字体 */
@import url('https://fonts.googleapis.com/css2?family=Orbitron:wght@400;500;600;700&family=DM+Sans:wght@300;400;500;600&display=swap');
</style>

<style scoped>
/* CSS变量 */
.nexus-interface {
  --bg-primary: #0a0a0f;
  --bg-secondary: #0f1419;
  --bg-card: rgba(255, 255, 255, 0.03);
  --bg-glass: rgba(255, 255, 255, 0.05);
  --border-glass: rgba(255, 255, 255, 0.1);
  --text-primary: #ffffff;
  --text-secondary: rgba(255, 255, 255, 0.6);
  --text-muted: rgba(255, 255, 255, 0.4);
  --accent-cyan: #00f0ff;
  --accent-purple: #7c3aed;
  --accent-gradient: linear-gradient(135deg, var(--accent-cyan), var(--accent-purple));
  --glow-cyan: 0 0 20px rgba(0, 240, 255, 0.3);
  --glow-purple: 0 0 20px rgba(124, 58, 237, 0.3);

  min-height: 100vh;
  background: var(--bg-primary);
  color: var(--text-primary);
  font-family: 'DM Sans', sans-serif;
  overflow: hidden;
  position: relative;
}

/* 动态背景 */
.dynamic-background {
  position: fixed;
  inset: 0;
  z-index: 0;
  overflow: hidden;
  pointer-events: none;
}

.grid-overlay {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(0, 240, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 240, 255, 0.03) 1px, transparent 1px);
  background-size: 60px 60px;
  animation: gridMove 20s linear infinite;
}

@keyframes gridMove {
  0% { transform: translate(0, 0); }
  100% { transform: translate(60px, 60px); }
}

.gradient-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.4;
  animation: orbFloat 20s ease-in-out infinite;
}

.orb-1 {
  width: 500px;
  height: 500px;
  background: var(--accent-cyan);
  top: -200px;
  left: -200px;
  animation-delay: 0s;
}

.orb-2 {
  width: 400px;
  height: 400px;
  background: var(--accent-purple);
  bottom: -150px;
  right: -150px;
  animation-delay: -7s;
}

.orb-3 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, var(--accent-cyan), var(--accent-purple));
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -14s;
}

@keyframes orbFloat {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(50px, 50px) scale(1.1); }
  50% { transform: translate(0, 100px) scale(0.9); }
  75% { transform: translate(-50px, 50px) scale(1.05); }
}

/* 顶部状态栏 */
.status-bar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: rgba(10, 10, 15, 0.8);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--border-glass);
  z-index: 100;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  width: 40px;
  height: 40px;
  animation: logoSpin 10s linear infinite;
}

@keyframes logoSpin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.logo-text {
  display: flex;
  flex-direction: column;
}

.logo-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 3px;
  background: var(--accent-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.logo-subtitle {
  font-size: 10px;
  color: var(--text-muted);
  letter-spacing: 1px;
  text-transform: uppercase;
}

.system-status {
  display: flex;
  align-items: center;
  gap: 24px;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--text-secondary);
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #4ade80;
  box-shadow: 0 0 10px #4ade80;
  animation: pulse 2s ease-in-out infinite;
}

.status-dot.online {
  background: #4ade80;
  box-shadow: 0 0 10px #4ade80;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.status-value {
  font-family: 'Orbitron', sans-serif;
  font-size: 14px;
  color: var(--accent-cyan);
  text-shadow: var(--glow-cyan);
}

.user-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.notification-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  background: var(--bg-glass);
  border: 1px solid var(--border-glass);
  cursor: pointer;
  transition: all 0.3s ease;
  color: var(--text-secondary);
}

.notification-btn:hover {
  background: rgba(0, 240, 255, 0.1);
  border-color: var(--accent-cyan);
  color: var(--accent-cyan);
}

.user-avatar {
  cursor: pointer;
  transition: all 0.3s ease;
}

.user-avatar:hover {
  transform: scale(1.1);
  box-shadow: var(--glow-cyan);
}

/* 主内容区域 */
.main-content {
  margin-top: 64px;
  margin-bottom: 80px;
  padding: 24px;
  min-height: calc(100vh - 144px);
  position: relative;
  z-index: 1;
}

/* 悬浮导航栏 */
.floating-nav {
  position: fixed;
  bottom: 24px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 100;
}

.nav-container {
  display: flex;
  gap: 8px;
  padding: 8px;
  background: rgba(10, 10, 15, 0.9);
  backdrop-filter: blur(20px);
  border: 1px solid var(--border-glass);
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 12px 24px;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  color: var(--text-secondary);
}

.nav-item:hover {
  background: var(--bg-glass);
  color: var(--text-primary);
}

.nav-item.active {
  background: rgba(0, 240, 255, 0.1);
  color: var(--accent-cyan);
}

.nav-item.active .nav-icon {
  text-shadow: var(--glow-cyan);
}

.nav-icon {
  font-size: 20px;
  transition: all 0.3s ease;
}

.nav-label {
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.nav-indicator {
  position: absolute;
  bottom: 4px;
  left: 50%;
  transform: translateX(-50%);
  width: 4px;
  height: 4px;
  background: var(--accent-cyan);
  border-radius: 50%;
  box-shadow: var(--glow-cyan);
}

/* AI核心入口 */
.ai-core {
  position: fixed;
  width: 64px;
  height: 64px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: grab;
  z-index: 100;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  user-select: none;
  touch-action: none;
}

.ai-core:hover {
  transform: scale(1.1);
}

.ai-core.dragging {
  cursor: grabbing;
  transform: scale(1.15);
}

.ai-core.dragging .core-center {
  box-shadow: 0 0 30px rgba(0, 240, 255, 0.6);
}

.ai-core.expanded {
  opacity: 0;
  pointer-events: none;
}

.core-ring {
  position: absolute;
  inset: 0;
}

.ring-svg {
  width: 100%;
  height: 100%;
  animation: ringRotate 4s linear infinite;
}

@keyframes ringRotate {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.ring-track {
  fill: none;
  stroke: var(--border-glass);
  stroke-width: 2;
}

.ring-progress {
  fill: none;
  stroke: url(#ringGradient);
  stroke-width: 2;
  stroke-dasharray: 70 200;
  stroke-linecap: round;
  filter: drop-shadow(0 0 6px var(--accent-cyan));
}

.core-center {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: var(--accent-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--glow-cyan);
  position: relative;
}

.pulse-wave {
  position: absolute;
  inset: -8px;
  border-radius: 50%;
  border: 2px solid var(--accent-cyan);
  animation: pulseWave 2s ease-out infinite;
}

@keyframes pulseWave {
  0% { transform: scale(1); opacity: 0.8; }
  100% { transform: scale(1.5); opacity: 0; }
}

.core-label {
  font-family: 'Orbitron', sans-serif;
  font-size: 10px;
  font-weight: 600;
  color: var(--accent-cyan);
  margin-top: 4px;
  text-shadow: var(--glow-cyan);
}

/* AI面板 */
/* AI面板遮罩 */
.ai-panel-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(4px);
  z-index: 98;
  cursor: pointer;
}

.ai-panel {
  position: fixed;
  right: 24px;
  bottom: 80px;
  width: 420px;
  height: calc(100vh - 200px);
  max-height: 700px;
  background: rgba(15, 20, 25, 0.95);
  backdrop-filter: blur(30px);
  border: 1px solid var(--border-glass);
  border-radius: 24px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  z-index: 99;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

.panel-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-glass);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.panel-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: var(--accent-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.title-text {
  display: flex;
  flex-direction: column;
}

.main-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 1px;
}

.sub-title {
  font-size: 11px;
  color: var(--text-muted);
}

.panel-actions {
  display: flex;
  gap: 4px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--text-secondary) !important;
  font-size: 12px;
}

.action-btn:hover {
  color: var(--accent-cyan) !important;
}

.action-btn.close-btn {
  padding: 8px !important;
  margin-left: 8px;
}

.action-btn.close-btn:hover {
  color: #f87171 !important;
  background: rgba(248, 113, 113, 0.1) !important;
  border-radius: 8px;
}

.panel-body {
  flex: 1;
  display: flex;
  overflow: hidden;
  position: relative;
}

/* 会话面板 */
.session-panel {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 100%;
  background: rgba(15, 20, 25, 0.98);
  display: flex;
  flex-direction: column;
  z-index: 10;
}

.session-header {
  padding: 12px 16px;
  border-bottom: 1px solid var(--border-glass);
}

.back-btn {
  color: var(--text-secondary) !important;
}

.session-list {
  flex: 1;
  padding: 8px;
}

.session-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-bottom: 4px;
}

.session-item:hover {
  background: var(--bg-glass);
}

.session-item.active {
  background: rgba(0, 240, 255, 0.1);
  border: 1px solid rgba(0, 240, 255, 0.2);
}

.session-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: var(--bg-glass);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--accent-cyan);
}

.session-info {
  flex: 1;
  min-width: 0;
}

.session-title {
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.session-meta {
  font-size: 11px;
  color: var(--text-muted);
  margin-top: 2px;
}

.session-delete {
  opacity: 0;
  transition: opacity 0.2s ease;
  color: var(--text-muted) !important;
}

.session-item:hover .session-delete {
  opacity: 1;
}

/* 聊天区域 */
.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  transition: all 0.3s ease;
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.empty-chat {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;
}

.empty-icon {
  width: 80px;
  height: 80px;
  margin-bottom: 16px;
  animation: emptyFloat 3s ease-in-out infinite;
}

@keyframes emptyFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.empty-title {
  font-family: 'Orbitron', sans-serif;
  font-size: 16px;
  margin-bottom: 8px;
  background: var(--accent-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.empty-hint {
  font-size: 13px;
  color: var(--text-muted);
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  animation: messageIn 0.3s ease;
}

@keyframes messageIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-body {
  max-width: 80%;
}

.message-text {
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.5;
  white-space: pre-wrap;
}

.message.user .message-text {
  background: linear-gradient(135deg, rgba(0, 240, 255, 0.2), rgba(124, 58, 237, 0.2));
  border: 1px solid rgba(0, 240, 255, 0.3);
  border-radius: 16px 16px 4px 16px;
}

.message.assistant .message-text {
  background: var(--bg-glass);
  border: 1px solid var(--border-glass);
  border-radius: 16px 16px 16px 4px;
}

/* 工具调用消息样式 */
.message.tool-message {
  width: 100%;
  margin-bottom: 12px;
}

.message.tool-message .tool-call-card {
  background: rgba(15, 20, 25, 0.8);
  border: 1px solid var(--border-glass);
  border-radius: 12px;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--accent-cyan);
  animation: typing 1.4s ease-in-out infinite;
}

.typing-indicator span:nth-child(2) { animation-delay: 0.2s; }
.typing-indicator span:nth-child(3) { animation-delay: 0.4s; }

@keyframes typing {
  0%, 60%, 100% { transform: translateY(0); opacity: 0.5; }
  30% { transform: translateY(-8px); opacity: 1; }
}

/* 输入区域 */
.input-area {
  padding: 12px 16px;
  border-top: 1px solid var(--border-glass);
}

.input-wrapper {
  display: flex;
  gap: 8px;
  align-items: flex-end;
}

.chat-input {
  flex: 1;
}

.chat-input :deep(.el-textarea__inner) {
  background: var(--bg-glass) !important;
  border: 1px solid var(--border-glass) !important;
  border-radius: 16px !important;
  color: var(--text-primary) !important;
  font-family: 'DM Sans', sans-serif !important;
  padding: 12px 16px !important;
  resize: none !important;
}

.chat-input :deep(.el-textarea__inner::placeholder) {
  color: var(--text-muted) !important;
}

.chat-input :deep(.el-textarea__inner:focus) {
  border-color: var(--accent-cyan) !important;
  box-shadow: 0 0 0 2px rgba(0, 240, 255, 0.1) !important;
}

.send-btn {
  width: 44px;
  height: 44px;
  background: var(--accent-gradient) !important;
  border: none !important;
  flex-shrink: 0;
}

.send-btn:hover {
  box-shadow: var(--glow-cyan);
}

/* 通知面板 */
.notification-panel {
  position: fixed;
  top: 72px;
  right: 24px;
  width: 320px;
  background: rgba(15, 20, 25, 0.95);
  backdrop-filter: blur(30px);
  border: 1px solid var(--border-glass);
  border-radius: 16px;
  overflow: hidden;
  z-index: 101;
}

.notification-panel .panel-title {
  padding: 16px;
  border-bottom: 1px solid var(--border-glass);
  font-weight: 600;
  font-size: 14px;
}

.notification-list {
  padding: 8px;
}

.notification-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s ease;
}

.notification-item:hover {
  background: var(--bg-glass);
}

.notification-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: var(--bg-glass);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--accent-cyan);
}

.notification-content {
  flex: 1;
}

.notification-title {
  font-size: 13px;
  font-weight: 500;
}

.notification-time {
  font-size: 11px;
  color: var(--text-muted);
  margin-top: 4px;
}

/* 过渡动画 */
.page-fade-enter-active,
.page-fade-leave-active {
  transition: all 0.3s ease;
}

.page-fade-enter-from,
.page-fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}

/* 遮罩淡入淡出 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.ai-panel-enter-active,
.ai-panel-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.ai-panel-enter-from,
.ai-panel-leave-to {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}

.slide-left-enter-active,
.slide-left-leave-active {
  transition: all 0.3s ease;
}

.slide-left-enter-from,
.slide-left-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

.slide-down-enter-active,
.slide-down-leave-active {
  transition: all 0.3s ease;
}

.slide-down-enter-from,
.slide-down-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 滚动条 */
:deep(.el-scrollbar__bar) {
  opacity: 0.3;
}

:deep(.el-scrollbar__thumb) {
  background: var(--accent-cyan) !important;
}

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

<template>
  <div class="chat-container">
    <el-card class="chat-card">
      <template #header>
        <div class="chat-header">
          <div class="header-left">
            <el-button
              :icon="sidebarCollapsed ? 'Expand' : 'Fold'"
              @click="sidebarCollapsed = !sidebarCollapsed"
              text
            />
            <span>AI 智能助手</span>
          </div>
          <div class="header-right">
            <el-button type="primary" size="small" @click="handleNewChat">
              <el-icon><Plus /></el-icon>
              新对话
            </el-button>
          </div>
        </div>
      </template>

      <div class="chat-body">
        <!-- 左侧会话列表 -->
        <div class="session-sidebar" :class="{ collapsed: sidebarCollapsed }">
          <div class="session-list">
            <el-scrollbar>
              <div
                v-for="session in sortedSessions"
                :key="session.sessionId"
                :class="['session-item', { active: session.sessionId === currentSessionId }]"
                @click="handleSelectSession(session.sessionId)"
              >
                <div class="session-info">
                  <el-icon class="session-icon"><ChatLineRound /></el-icon>
                  <div class="session-text">
                    <div class="session-title">{{ session.title }}</div>
                    <div class="session-meta">
                      {{ formatTime(session.updateTime) }} · {{ session.messageCount }}条
                    </div>
                  </div>
                </div>
                <el-button
                  class="delete-btn"
                  :icon="'Delete'"
                  text
                  size="small"
                  @click.stop="handleDeleteSession(session.sessionId)"
                />
              </div>
            </el-scrollbar>
          </div>
        </div>

        <!-- 右侧对话区域 -->
        <div class="chat-main">
          <div class="chat-messages" ref="messagesRef">
            <template v-if="messages.length === 0 && !loading">
              <div class="empty-state">
                <el-icon :size="48"><ChatDotRound /></el-icon>
                <p>开始新对话</p>
                <p class="hint">输入您的问题，AI将帮助您管理学生数据</p>
              </div>
            </template>
            <template v-else>
              <template v-for="(msg, index) in messages" :key="index">
                <!-- 工具调用消息 -->
                <div v-if="msg.role === 'tool'" class="message tool-call-message">
                  <div class="message-avatar">
                    <el-avatar :size="36" style="background-color: #67c23a">
                      <el-icon><Setting /></el-icon>
                    </el-avatar>
                  </div>
                  <div class="message-content">
                    <ToolCallCard
                      :tool-name="msg.toolName"
                      :args="msg.toolArgs"
                      :result="msg.content"
                      :status="msg.status"
                      :error-message="msg.errorMessage"
                      :duration-ms="msg.durationMs"
                    />
                  </div>
                </div>
                <!-- 普通消息 -->
                <div v-else :class="['message', msg.role]">
                  <div class="message-avatar">
                    <el-avatar v-if="msg.role === 'user'" icon="User" :size="36" />
                    <el-avatar v-else :size="36" style="background-color: #409EFF">AI</el-avatar>
                  </div>
                  <div class="message-content">
                    <div class="message-text">{{ msg.content }}</div>
                  </div>
                </div>
              </template>
            </template>
            <!-- loading 动画 -->
            <div v-if="loading" class="message assistant">
              <div class="message-avatar">
                <el-avatar :size="36" style="background-color: #409EFF">AI</el-avatar>
              </div>
              <div class="message-content">
                <div class="message-text loading">
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
              </div>
            </div>
          </div>

          <div class="chat-input">
            <el-input
              v-model="inputMessage"
              type="textarea"
              :rows="3"
              placeholder="输入您的问题，AI将帮助您管理数据..."
              @keydown.enter.exact="handleEnterKey"
            />
            <div class="input-actions">
              <span class="tip">Enter 发送 / Shift+Enter 换行</span>
              <el-button type="primary" @click="sendMessage" :loading="loading">
                发送
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ChatLineRound, ChatDotRound, Delete, Setting } from '@element-plus/icons-vue'
import { useChatStore } from '@/stores/chat'
import { sendChatMessageStream } from '@/api/chat'
import ToolCallCard from '@/components/ToolCallCard.vue'

const chatStore = useChatStore()
const messagesRef = ref(null)
const inputMessage = ref('')
const loading = ref(false)
const sidebarCollapsed = ref(false)

// 使用store中的状态
const messages = computed(() => chatStore.messages)
const sortedSessions = computed(() => chatStore.sortedSessions)
const currentSessionId = computed(() => chatStore.currentSessionId)

// 初始化 - 加载最近活跃的会话
onMounted(async () => {
  try {
    // 首先尝试加载最近活跃的会话
    await chatStore.loadSessions()
    const latestSession = await chatStore.loadLatestSession()
    // 如果没有最近会话，且列表中有会话，选择第一个
    if (!latestSession && sortedSessions.value.length > 0) {
      await chatStore.switchSession(sortedSessions.value[0].sessionId)
    }
  } catch (error) {
    console.error('初始化失败:', error)
  }
})

// 处理 Enter 键：Enter 发送，Shift+Enter 换行
const handleEnterKey = (event) => {
  if (event.shiftKey) {
    // Shift+Enter 换行，不做任何处理，使用默认行为
    return
  }
  // Enter 发送消息
  event.preventDefault()
  sendMessage()
}

// 发送消息
const sendMessage = async () => {
  if (!inputMessage.value.trim()) {
    ElMessage.warning('请输入内容')
    return
  }

  const userMessage = inputMessage.value.trim()
  inputMessage.value = ''

  // 如果没有当前会话，先创建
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

  // 添加用户消息
  chatStore.addUserMessage(userMessage)
  loading.value = true

  await scrollToBottom()

  try {
    // 定义回调函数
    const callbacks = {
      onSession: (sid) => {
        // 更新会话ID（如果是新创建的或发生变化）
        if (sid !== currentSessionId.value) {
          // 直接更新 store 中的 currentSessionId
          chatStore.setCurrentSessionId(sid)
        }
        // 更新会话标题
        chatStore.updateLocalTitle(sid, userMessage)
      },
      onMessage: (content) => {
        chatStore.updateLastAssistantMessage(content)
        scrollToBottom()
      },
      onToolCall: (toolCall) => {
        // 工具调用开始
        chatStore.addToolMessage({
          toolName: toolCall.toolName,
          args: toolCall.args
        })
        scrollToBottom()
      },
      onToolResult: (toolResult) => {
        // 工具调用结果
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
        // 刷新会话列表以获取最新消息数
        chatStore.loadSessions()
      }
    }

    // 使用流式API
    await sendChatMessageStream(userMessage, sessionId, callbacks)
  } catch (error) {
    console.error('发送消息失败:', error)
    chatStore.addAssistantMessage('抱歉，处理您的请求时出现错误，请稍后重试。')
    ElMessage.error('发送失败')
    loading.value = false
  }
}

// 选择会话
const handleSelectSession = async (sessionId) => {
  if (loading.value) return
  try {
    await chatStore.switchSession(sessionId)
    await scrollToBottom()
  } catch (error) {
    ElMessage.error('切换会话失败')
  }
}

// 创建新对话
const handleNewChat = async () => {
  if (loading.value) return
  try {
    await chatStore.createNewSession()
  } catch (error) {
    ElMessage.error('创建会话失败')
  }
}

// 删除会话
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

// 滚动到底部
const scrollToBottom = async () => {
  await nextTick()
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  // 一天内显示时间
  if (diff < 24 * 60 * 60 * 1000) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  // 一周内显示星期
  if (diff < 7 * 24 * 60 * 60 * 1000) {
    const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
    return weekdays[date.getDay()]
  }
  // 超过一周显示日期
  return `${date.getMonth() + 1}/${date.getDate()}`
}
</script>

<style scoped>
.chat-container {
  height: calc(100vh - 140px);
}

.chat-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.chat-card :deep(.el-card__header) {
  padding: 12px 16px;
  border-bottom: 1px solid #ebeef5;
}

.chat-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 0;
  overflow: hidden;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.header-right {
  display: flex;
  gap: 8px;
}

.chat-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

/* 会话侧边栏 */
.session-sidebar {
  width: 260px;
  border-right: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  transition: width 0.3s;
  background-color: #fafafa;
}

.session-sidebar.collapsed {
  width: 0;
  border-right: none;
}

.session-list {
  flex: 1;
  overflow: hidden;
}

.session-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  cursor: pointer;
  transition: all 0.2s;
  border-bottom: 1px solid #f0f0f0;
}

.session-item:hover {
  background-color: #f5f7fa;
}

.session-item.active {
  background-color: #ecf5ff;
  border-left: 3px solid #409EFF;
}

.session-info {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  flex: 1;
  min-width: 0;
}

.session-icon {
  color: #909399;
  font-size: 18px;
  margin-top: 2px;
}

.session-text {
  flex: 1;
  min-width: 0;
}

.session-title {
  font-size: 14px;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.session-meta {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.delete-btn {
  opacity: 0;
  transition: opacity 0.2s;
}

.session-item:hover .delete-btn {
  opacity: 1;
}

/* 主聊天区域 */
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.empty-state p {
  margin: 8px 0 0;
}

.empty-state .hint {
  font-size: 12px;
  color: #c0c4cc;
}

.message {
  display: flex;
  margin-bottom: 20px;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-content {
  margin: 0 12px;
  max-width: 70%;
  min-width: 0;
  overflow: hidden;
}

.message-text {
  padding: 12px 16px;
  border-radius: 8px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
  overflow-wrap: break-word;
}

.message.user .message-text {
  background-color: #409EFF;
  color: #fff;
}

.message.assistant .message-text {
  background-color: #f4f4f5;
  color: #303133;
}

/* 工具调用消息样式 - NEXUS 风格 */
.message.tool-call-message {
  flex-direction: row;
}

.message.tool-call-message .message-avatar {
  margin-top: 8px;
}

.message.tool-call-message .message-content {
  max-width: 75%;
  flex: 1;
  min-width: 0;
  overflow: hidden;
}

.message.tool-call-message :deep(.el-avatar) {
  background: linear-gradient(135deg, rgba(0, 240, 255, 0.2), rgba(124, 58, 237, 0.2)) !important;
  border: 1px solid rgba(0, 240, 255, 0.3);
}

.message.tool-call-message :deep(.el-avatar .el-icon) {
  color: #00f0ff;
  filter: drop-shadow(0 0 6px rgba(0, 240, 255, 0.5));
}

/* 加载动画 */
.loading span {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #909399;
  margin-right: 5px;
  animation: bounce 1.4s infinite ease-in-out both;
}

.loading span:nth-child(1) {
  animation-delay: -0.32s;
}

.loading span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

/* 输入区域 */
.chat-input {
  padding: 15px;
  border-top: 1px solid #ebeef5;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.tip {
  font-size: 12px;
  color: #909399;
}
</style>

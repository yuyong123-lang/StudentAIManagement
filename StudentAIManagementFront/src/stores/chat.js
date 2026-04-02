import {defineStore} from 'pinia'
import {computed, ref} from 'vue'
import {
  createSession,
  deleteSession,
  getLatestActiveSession,
  getSessionMessages,
  getSessions,
  updateSessionTitle
} from '@/api/chat'

export const useChatStore = defineStore('chat', () => {
  // 状态
  const sessions = ref([])
  const currentSessionId = ref(null)
  const messages = ref([])  // 包含普通消息和工具调用消息
  const loading = ref(false)
  const sessionsLoading = ref(false)

  // 计算属性
  const currentSession = computed(() => {
    return sessions.value.find(s => s.sessionId === currentSessionId.value)
  })

  const sortedSessions = computed(() => {
    return [...sessions.value].sort((a, b) => {
      // 优先按 updateTime 排序（最近活动的在前）
      const timeA = new Date(a.updateTime || a.createTime)
      const timeB = new Date(b.updateTime || b.createTime)
      return timeB - timeA
    })
  })

  // 加载会话列表
  async function loadSessions() {
    sessionsLoading.value = true
    try {
      const response = await getSessions()
      sessions.value = response.data || []
    } catch (error) {
      console.error('加载会话列表失败:', error)
      throw error
    } finally {
      sessionsLoading.value = false
    }
  }

  // 加载最近活跃的会话
  async function loadLatestSession() {
    try {
      const response = await getLatestActiveSession()
      const latestSession = response.data
      if (latestSession) {
        currentSessionId.value = latestSession.sessionId
        await loadMessages(latestSession.sessionId)
        return latestSession
      }
      return null
    } catch (error) {
      console.error('加载最近会话失败:', error)
      return null
    }
  }

  // 创建新会话
  async function createNewSession() {
    try {
      const response = await createSession()
      const newSession = response.data
      sessions.value.unshift(newSession)
      currentSessionId.value = newSession.sessionId
      messages.value = []
      return newSession
    } catch (error) {
      console.error('创建会话失败:', error)
      throw error
    }
  }

  // 切换会话
  async function switchSession(sessionId) {
    if (currentSessionId.value === sessionId) return

    currentSessionId.value = sessionId
    messages.value = []

    // 加载会话消息
    await loadMessages(sessionId)
  }

  // 加载会话消息（包含普通消息和工具调用消息）
  async function loadMessages(sessionId) {
    if (!sessionId) return
    try {
      const response = await getSessionMessages(sessionId)
      messages.value = (response.data || [])
        // 过滤掉旧的 tool_result 记录（只保留 tool_call，因为 tool_call 会被更新状态）
        // 新数据统一使用 tool，不需要过滤
        .filter(msg => msg.role !== 'tool_result')
        .map(msg => ({
          id: msg.id,
          // 统一将 tool_call 转换为 tool，以便模板正确显示
          // 新数据已经是 tool，直接使用
          role: msg.role === 'tool_call' ? 'tool' : msg.role,
          content: msg.content,
          createTime: msg.createTime,
          // 工具调用相关字段
          toolName: msg.toolName,
          toolArgs: msg.toolArgs,  // 映射为 toolArgs 供 ToolCallCard 使用
          args: msg.toolArgs,      // 同时保留 args 字段兼容
          status: msg.status,
          errorMessage: msg.errorMessage,
          durationMs: msg.durationMs
        }))
    } catch (error) {
      console.error('加载消息失败:', error)
      throw error
    }
  }

  // 添加用户消息
  function addUserMessage(content) {
    const newMessage = {
      id: Date.now(),
      role: 'user',
      content,
      createTime: new Date().toISOString()
    }
    messages.value = [...messages.value, newMessage]
  }

  // 添加AI消息
  function addAssistantMessage(content) {
    const newMessage = {
      id: Date.now(),
      role: 'assistant',
      content,
      createTime: new Date().toISOString()
    }
    messages.value = [...messages.value, newMessage]
  }

  // 更新最后一条AI消息（流式响应时使用）
  function updateLastAssistantMessage(content) {
    const lastIndex = messages.value.length - 1
    if (lastIndex >= 0 && messages.value[lastIndex].role === 'assistant') {
      // 使用 splice 触发响应式更新
      const updatedMessage = {
        ...messages.value[lastIndex],
        content: messages.value[lastIndex].content + content
      }
      messages.value.splice(lastIndex, 1, updatedMessage)
    } else {
      // 如果最后一条不是AI消息，创建新的
      const newMessage = {
        id: Date.now(),
        role: 'assistant',
        content,
        createTime: new Date().toISOString()
      }
      messages.value = [...messages.value, newMessage]
    }
  }

  // 添加工具调用消息
  function addToolMessage(toolCall) {
    console.log('addToolMessage 被调用:', toolCall)
    const newMessage = {
      id: Date.now(),
      role: 'tool',
      toolName: toolCall.toolName,
      toolArgs: toolCall.args,
      content: '',
      status: 'pending',
      createTime: new Date().toISOString()
    }
    console.log('新工具消息:', newMessage)
    messages.value = [...messages.value, newMessage]
    console.log('当前消息列表长度:', messages.value.length)
  }

  // 更新工具调用消息结果
  function updateToolMessage(toolResult) {
    // 查找最后一个匹配的pending工具调用消息
    const pendingIndex = messages.value.findIndex(m =>
      m.role === 'tool' && m.toolName === toolResult.toolName && m.status === 'pending'
    )

    if (pendingIndex !== -1) {
      // 使用 splice 触发响应式更新
      const updatedMessage = {
        ...messages.value[pendingIndex],
        status: toolResult.status || 'SUCCESS',
        toolArgs: toolResult.args,
        content: toolResult.result || '',
        durationMs: toolResult.durationMs,
        errorMessage: toolResult.errorMessage
      }
      messages.value.splice(pendingIndex, 1, updatedMessage)
    } else {
      // 如果没有找到pending的，添加新的
      const newMessage = {
        id: Date.now(),
        role: 'tool',
        toolName: toolResult.toolName,
        toolArgs: toolResult.args,
        content: toolResult.result || '',
        status: toolResult.status || 'SUCCESS',
        durationMs: toolResult.durationMs,
        errorMessage: toolResult.errorMessage,
        createTime: new Date().toISOString()
      }
      messages.value = [...messages.value, newMessage]
    }
  }

  // 删除会话
  async function removeSession(sessionId) {
    try {
      await deleteSession(sessionId)
      sessions.value = sessions.value.filter(s => s.sessionId !== sessionId)

      // 如果删除的是当前会话，切换到其他会话或清空
      if (currentSessionId.value === sessionId) {
        if (sessions.value.length > 0) {
          await switchSession(sessions.value[0].sessionId)
        } else {
          currentSessionId.value = null
          messages.value = []
        }
      }
    } catch (error) {
      console.error('删除会话失败:', error)
      throw error
    }
  }

  // 更新会话标题
  async function updateTitle(sessionId, title) {
    try {
      await updateSessionTitle(sessionId, title)
      const session = sessions.value.find(s => s.sessionId === sessionId)
      if (session) {
        session.title = title
      }
    } catch (error) {
      console.error('更新会话标题失败:', error)
      throw error
    }
  }

  // 更新本地会话标题（根据第一条消息）
  function updateLocalTitle(sessionId, title) {
    const session = sessions.value.find(s => s.sessionId === sessionId)
    if (session && session.title === '新对话') {
      const truncatedTitle = title.length > 30 ? title.substring(0, 30) + '...' : title
      session.title = truncatedTitle
    }
  }

  // 清空当前会话消息（仅本地）
  function clearCurrentMessages() {
    messages.value = []
  }

  // 设置当前会话ID
  function setCurrentSessionId(sessionId) {
    currentSessionId.value = sessionId
  }

  return {
    // 状态
    sessions,
    currentSessionId,
    messages,
    loading,
    sessionsLoading,
    // 计算属性
    currentSession,
    sortedSessions,
    // 方法
    loadSessions,
    loadLatestSession,
    createNewSession,
    switchSession,
    loadMessages,
    addUserMessage,
    addAssistantMessage,
    updateLastAssistantMessage,
    addToolMessage,
    updateToolMessage,
    removeSession,
    updateTitle,
    setCurrentSessionId,
    updateLocalTitle,
    clearCurrentMessages
  }
})

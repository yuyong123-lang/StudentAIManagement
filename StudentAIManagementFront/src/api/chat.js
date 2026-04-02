import api from './index'

// ========== 会话管理API ==========

// 获取所有会话列表
export const getSessions = () => {
  return api.get('/chat/sessions')
}

// 获取活跃会话列表
export const getActiveSessions = () => {
  return api.get('/chat/sessions/active')
}

// 获取最近活跃的会话
export const getLatestActiveSession = () => {
  return api.get('/chat/sessions/latest')
}

// 创建新会话
export const createSession = () => {
  return api.post('/chat/sessions')
}

// 获取会话详情
export const getSession = (sessionId) => {
  return api.get(`/chat/sessions/${sessionId}`)
}

// 获取会话消息列表（包含普通消息和工具调用消息）
export const getSessionMessages = (sessionId) => {
  return api.get(`/chat/sessions/${sessionId}/messages`)
}

// 删除会话
export const deleteSession = (sessionId) => {
  return api.delete(`/chat/sessions/${sessionId}`)
}

// 归档会话
export const archiveSession = (sessionId) => {
  return api.put(`/chat/sessions/${sessionId}/archive`)
}

// 更新会话标题
export const updateSessionTitle = (sessionId, title) => {
  return api.put(`/chat/sessions/${sessionId}/title`, { title })
}

// ========== 对话API ==========

// 流式聊天 (SSE)
export const sendChatMessageStream = async (message, sessionId, callbacks) => {
  console.log('=== sendChatMessageStream 被调用 ===')
  console.log('callbacks 参数:', callbacks)
  console.log('callbacks.onToolCall 存在:', !!callbacks?.onToolCall)
  if (callbacks?.onToolCall) {
    console.log('onToolCall 函数源码:', callbacks.onToolCall.toString().substring(0, 300))
  }

  const { onSession, onMessage, onToolCall, onToolResult, onError, onComplete } = callbacks || {}

  try {
    // 使用 stream 端点，支持工具调用事件推送
    let url = `/api/chat/stream?message=${encodeURIComponent(message)}`
    if (sessionId) {
      url += `&sessionId=${encodeURIComponent(sessionId)}`
    }

    console.log('SSE 请求 URL:', url)

    const response = await fetch(url, {
      method: 'GET',
      headers: {
        'Accept': 'text/event-stream'
      }
    })

    console.log('SSE 响应状态:', response.status)

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    // SSE 事件状态
    let currentEventType = 'message'
    let currentData = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) {
        // 处理最后一个事件
        if (currentData && currentData.trim()) {
          console.log('SSE 最终事件:', currentEventType, currentData.substring(0, 100))
          handleSSEEvent(currentEventType, currentData, { onSession, onMessage, onToolCall, onToolResult, onError })
        }
        console.log('SSE 流结束')
        if (onComplete) onComplete()
        break
      }

      buffer += decoder.decode(value, { stream: true })
      console.log('SSE 收到数据:', buffer.substring(0, 200))

      // 按双换行符分割事件（SSE 标准分隔符）
      const events = buffer.split('\n\n')
      buffer = events.pop() || '' // 保留最后一个不完整的事件

      for (const event of events) {
        if (!event.trim()) continue

        const lines = event.split('\n')
        currentEventType = 'message'
        currentData = ''

        for (const line of lines) {
          if (line.startsWith('event:')) {
            currentEventType = line.substring(6).trim()
          } else if (line.startsWith('data:')) {
            // 累积多行 data
            const dataLine = line.substring(5)
            currentData += (currentData ? '\n' : '') + dataLine
          }
        }

        // 只处理有有效数据的事件
        if (currentData && currentData.trim()) {
          console.log('SSE 解析事件:', currentEventType, currentData.substring(0, 100))
          handleSSEEvent(currentEventType, currentData, { onSession, onMessage, onToolCall, onToolResult, onError })
        }
      }
    }
  } catch (error) {
    console.error('SSE 错误:', error)
    if (onError) onError(error)
  }
}

// 处理SSE事件
function handleSSEEvent(eventType, data, callbacks) {
  const { onSession, onMessage, onToolCall, onToolResult, onError } = callbacks

  console.log('handleSSEEvent:', eventType, 'callbacks:', {
    hasOnToolCall: !!onToolCall,
    hasOnToolResult: !!onToolResult
  })

  // 防御性检查：如果 data 看起来像 session 事件，强制作为 session 处理
  if (data.startsWith('{"sessionId"') || data.startsWith('{"sessionId":')) {
    console.log('检测到 session 数据格式，强制作为 session 事件处理')
    if (onSession) {
      try {
        const parsed = JSON.parse(data)
        onSession(parsed.sessionId)
      } catch (e) {
        console.error('解析 session 数据失败:', e)
      }
    }
    return
  }

  // 防御性检查：如果 data 看起来像 tool 相关事件
  if (data.includes('"toolName"') && data.includes('"isStart"')) {
    console.log('检测到 tool 数据格式')
    try {
      const parsed = JSON.parse(data)
      if (parsed.isStart && onToolCall) {
        onToolCall(parsed)
      } else if (!parsed.isStart && onToolResult) {
        onToolResult(parsed)
      }
    } catch (e) {
      console.error('解析 tool 数据失败:', e)
    }
    return
  }

  try {
    switch (eventType) {
      case 'session':
        if (onSession) {
          const parsed = JSON.parse(data)
          onSession(parsed.sessionId)
        }
        break
      case 'message':
        if (onMessage) {
          // 消息内容可能包含转义字符，需要处理
          const unescaped = data
            .replace(/\\n/g, '\n')
            .replace(/\\r/g, '\r')
            .replace(/\\t/g, '\t')
            .replace(/\\"/g, '"')
            .replace(/\\\\/g, '\\')
          onMessage(unescaped)
        }
        break
      case 'tool_call':
        console.log('处理 tool_call 事件, onToolCall:', !!onToolCall)
        console.log('onToolCall 函数:', onToolCall ? onToolCall.toString().substring(0, 200) : 'null')
        if (onToolCall) {
          try {
            const parsed = JSON.parse(data)
            console.log('调用 onToolCall 前:', parsed)
            const result = onToolCall(parsed)
            console.log('调用 onToolCall 返回值:', result)
            console.log('调用 onToolCall 后: 成功')
          } catch (e) {
            console.error('onToolCall 回调执行错误:', e)
          }
        }
        break
      case 'tool_result':
        console.log('处理 tool_result 事件, onToolResult:', !!onToolResult)
        console.log('onToolResult 函数:', onToolResult ? onToolResult.toString().substring(0, 200) : 'null')
        if (onToolResult) {
          try {
            const parsed = JSON.parse(data)
            console.log('调用 onToolResult 前:', parsed)
            const result = onToolResult(parsed)
            console.log('调用 onToolResult 返回值:', result)
            console.log('调用 onToolResult 后: 成功')
          } catch (e) {
            console.error('onToolResult 回调执行错误:', e)
          }
        }
        break
      case 'error':
        if (onError) {
          const parsed = JSON.parse(data)
          onError(new Error(parsed.error || 'Unknown error'))
        }
        break
      case 'done':
        // 完成事件，通常不需要处理
        break
      default:
        // 默认当作消息处理
        if (onMessage) {
          onMessage(data)
        }
    }
  } catch (e) {
    console.error('解析SSE事件失败:', e, eventType, data)
  }
}
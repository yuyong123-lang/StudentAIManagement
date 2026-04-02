package org.dylan.controller;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * AI测试控制器 - 用于测试OpenAI连接
 */
@RestController
@RequestMapping("/api/test/ai")
public class AiTestController {

    private final ChatModel chatModel;

    public AiTestController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * 简单对话测试
     * 访问: http://localhost:8080/api/test/ai/chat?message=你好
     */
    @GetMapping("/chat")
    public Map<String, Object> testChat(@RequestParam(defaultValue = "你好，请介绍一下你自己") String message) {
        long startTime = System.currentTimeMillis();
        String response = chatModel.call(message);
        long endTime = System.currentTimeMillis();

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("userMessage", message);
        result.put("aiResponse", response);
        result.put("costTime", (endTime - startTime) + "ms");
        return result;
    }

    /**
     * 带系统提示的对话测试
     * 访问: http://localhost:8080/api/test/ai/chat-system?message=介绍Java
     */
    @GetMapping("/chat-system")
    public Map<String, Object> testChatWithSystem(@RequestParam(defaultValue = "请用一句话介绍Java编程语言") String message) {
        long startTime = System.currentTimeMillis();
        String response = chatModel.call(message);
        long endTime = System.currentTimeMillis();

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("userMessage", message);
        result.put("aiResponse", response);
        result.put("costTime", (endTime - startTime) + "ms");
        return result;
    }
}

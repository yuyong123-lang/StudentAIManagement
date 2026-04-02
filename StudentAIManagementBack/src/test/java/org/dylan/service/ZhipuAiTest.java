package org.dylan.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ZhipuAiTest {

    @Autowired
    private ChatModel chatModel;

    /**
     * 测试智谱AI连接 - 简单消息
     */
    @Test
    void testSimpleChat() {
        String message = "你好，请介绍一下你自己";
        String response = chatModel.call(message);
        System.out.println("========================================");
        System.out.println("用户消息: " + message);
        System.out.println("AI回复: " + response);
        System.out.println("========================================");
    }

    /**
     * 测试智谱AI连接 - 带选项的消息
     */
    @Test
    void testChatWithOptions() {
        String message = "请用一句话介绍Java编程语言";

        ZhiPuAiChatOptions options = ZhiPuAiChatOptions.builder()
                .model("glm-4-flash")
                .temperature(0.5)
                .build();

        Prompt prompt = new Prompt(message, options);
        String response = chatModel.call(prompt).getResult().getOutput().getText();

        System.out.println("========================================");
        System.out.println("用户消息: " + message);
        System.out.println("AI回复: " + response);
        System.out.println("========================================");
    }

    /**
     * 测试学生管理相关对话
     */
    @Test
    void testStudentManagementChat() {
        String message = "我想查询所有学生信息，请问你能帮我做什么？";

        String response = chatModel.call(message);
        System.out.println("========================================");
        System.out.println("用户消息: " + message);
        System.out.println("AI回复: " + response);
        System.out.println("========================================");
    }
}

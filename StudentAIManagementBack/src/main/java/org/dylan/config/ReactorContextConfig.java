package org.dylan.config;

import lombok.extern.slf4j.Slf4j;
import org.dylan.aspect.ToolCallAspect;
import org.springframework.context.annotation.Configuration;
import reactor.core.scheduler.Schedulers;

import jakarta.annotation.PostConstruct;

/**
 * Reactor Context 传播配置
 *
 * 解决流式响应中线程切换导致的 ThreadLocal 丢失问题
 * 通过 Schedulers.onScheduleHook 在任务调度时自动传递 sessionId
 */
@Slf4j
@Configuration
public class ReactorContextConfig {

    private static final String HOOK_KEY = "sessionIdPropagation";

    @PostConstruct
    public void init() {
        log.info("========== 初始化 Reactor SessionId 传播钩子 ==========");

        // 注册调度钩子：在任务被调度到其他线程时，自动传递 ThreadLocal 中的 sessionId
        Schedulers.onScheduleHook(HOOK_KEY, runnable -> {
            // 捕获当前线程的 sessionId
            String sessionId = ToolCallAspect.getSessionId();
            String currentThread = Thread.currentThread().getName();

            if (sessionId == null) {
                // 没有 sessionId，直接执行
                log.trace("onScheduleHook: 无 sessionId，线程: {}", currentThread);
                return runnable;
            }

            log.debug("onScheduleHook: 捕获 sessionId={}, 线程: {}", sessionId, currentThread);

            // 返回一个包装的 Runnable，在执行时设置 sessionId
            // 注意：这里不清理 sessionId，由 doFinally 统一清理
            return () -> {
                String newThread = Thread.currentThread().getName();
                String previousSessionId = ToolCallAspect.getSessionId();
                try {
                    // 在新线程中设置 sessionId
                    ToolCallAspect.setSessionId(sessionId);
                    log.debug("onScheduleHook: 传播 sessionId={} 到线程: {}", sessionId, newThread);
                    // 执行原始任务
                    runnable.run();
                } finally {
                    // 只恢复之前的值，不清理当前 sessionId
                    // 这样后续任务（如工具调用）仍然可以获取到 sessionId
                    if (previousSessionId != null) {
                        ToolCallAspect.setSessionId(previousSessionId);
                    }
                    // 不调用 clearSessionId()，让 doFinally 来清理
                }
            };
        });

        log.info("Reactor SessionId 传播钩子注册完成");
    }
}

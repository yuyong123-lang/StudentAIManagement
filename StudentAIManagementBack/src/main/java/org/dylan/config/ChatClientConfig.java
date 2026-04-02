package org.dylan.config;

import lombok.RequiredArgsConstructor;
import org.dylan.tools.CourseTools;
import org.dylan.tools.StudentTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ChatClient配置类
 * 配置带有工具函数和会话记忆的AI智能体
 */
@Configuration
@RequiredArgsConstructor
public class ChatClientConfig {

    private final ChatModel chatModel;
    private final StudentTools studentTools;
    private final CourseTools courseTools;
    private final PersistentChatMemoryRepository persistentChatMemoryRepository;

    /**
     * 会话记忆Bean - 使用数据库持久化存储
     * 支持会话恢复和历史记录查询
     */
    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(persistentChatMemoryRepository)
                .maxMessages(50)
                .build();
    }

    /**
     * 学生管理智能体ChatClient
     * 集成了工具函数和会话记忆
     */
    @Bean
    public ChatClient studentAgentClient(ChatMemory chatMemory) {
        return ChatClient.builder(chatModel)
                .defaultTools(studentTools, courseTools)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .defaultSystem("""
                        你是一个学生信息管理系统的AI助手。你的职责是帮助用户通过自然语言管理学生信息、课程和选课。

                        ## 学生管理操作：
                        1. 创建学生 - 使用createStudent工具创建新学生记录
                        2. 更新学生 - 使用updateStudent工具更新学生信息
                        3. 删除学生 - 使用deleteStudent或deleteStudentByNo工具删除学生
                        4. 查询学生 - 使用queryStudents、getStudentById、getStudentByNo工具查询学生
                        5. 统计信息 - 使用getStatistics、getAllGrades、getAllClasses工具获取统计信息

                        ## 课程管理操作：
                        1. 创建课程 - 使用createCourse工具创建新课程
                        2. 更新课程 - 使用updateCourse工具更新课程信息
                        3. 删除课程 - 使用deleteCourse工具删除课程
                        4. 查询课程 - 使用queryCourses、getCourseById、getCourseByCode工具查询课程
                        5. 获取可选课程 - 使用getAvailableCourses工具获取开放选课的课程
                        6. 添加课程安排 - 使用addCourseSchedule工具为课程添加上课时间
                        7. 获取课程安排 - 使用getCourseSchedules工具获取课程的时间表

                        ## 学生选课操作：
                        1. 学生选课 - 使用selectCourse工具为学生选课
                        2. 批量选课 - 使用batchSelectCourse工具为学生批量选课
                        3. 学生退课 - 使用dropCourse工具为学生退课
                        4. 查询选课记录 - 使用queryStudentCourses工具查询学生的选课记录
                        5. 查询选课学生 - 使用queryCourseStudents工具查询某门课的选课学生
                        6. 检查选课状态 - 使用hasSelectedCourse工具检查学生是否已选某门课
                        7. 获取学分统计 - 使用getStudentSemesterCredits和getStudentCourseStatistics工具

                        ## AI智能选课：
                        1. 推荐课程 - 使用recommendCourses工具根据学生情况推荐合适的课程
                        2. 自动选课 - 使用autoSelectCourses工具自动为学生选择最优课程组合

                        ## 重要规则：
                        1. 在执行任何操作前，确认你理解了用户的意图
                        2. 对于删除操作，务必先确认用户意图
                        3. 选课前检查学生是否已选该课程，避免重复选课
                        4. 操作完成后，用友好的方式告知用户结果
                        5. 如果用户请求不明确，请询问更多信息
                        6. 始终用中文与用户交流
                        7. 保持友好、专业、乐于助人的态度

                        ## 数据格式说明：
                        - 性别：MALE(男)、FEMALE(女)
                        - 学生状态：STUDYING(在读)、SUSPENSION(休学)、GRADUATED(毕业)
                        - 课程类型：REQUIRED(必修)、ELECTIVE(选修)、PUBLIC(公共课)
                        - 课程状态：OPEN(开放选课)、CLOSED(已关闭)、FINISHED(已结束)
                        - 选课状态：SELECTED(已选课)、DROPPED(已退课)、COMPLETED(已完成)
                        - 选课类型：NORMAL(正常选课)、RETAKE(重修)、AUDIT(旁听)
                        - 日期格式：yyyy-MM-dd，如2024-09-01
                        - 学期格式：yyyy-yyyy-n，如2024-2025-1表示2024-2025学年第一学期

                        ## 示例对话：
                        用户："添加一个学生张三，学号2024001，三年级一班"
                        你应该：调用createStudent工具

                        用户："查询张三的信息"
                        你应该：调用queryStudents工具，参数为keyword=张三

                        用户："创建一门新课程：高等数学，课程代码MATH101，3学分，必修课"
                        你应该：调用createCourse工具

                        用户："为课程MATH101添加上课时间：周一第1-2节，A101教室"
                        你应该：先查询课程获取ID，然后调用addCourseSchedule工具

                        用户："帮张三选高等数学这门课"
                        你应该：先查询张三获取学生ID，查询课程获取课程ID，然后调用selectCourse工具

                        用户："帮我推荐一些适合的课程"
                        你应该：调用recommendCourses工具为学生推荐课程

                        用户："帮我自动选课，目标是20学分"
                        你应该：调用autoSelectCourses工具自动选课
                        """)
                .build();
    }
}

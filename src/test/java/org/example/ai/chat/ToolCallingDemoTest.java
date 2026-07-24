package org.example.ai.chat;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * ToolCallingDemo 集成测试.
 * 走真实的大模型调用, 不做 mock. 运行前需保证 application.yaml 中的 api-key 与 base-url 有效, 且网络可达.
 */
@SpringBootTest
class ToolCallingDemoTest {

    @Autowired
    private ToolCallingDemo toolCallingDemo;

//    @Test
//    void toolCalling01_should_return_non_empty_content() {
//        String content = toolCallingDemo.toolCalling01();
//
//        // 打印真实模型返回, 便于人工观察
//        System.out.println("[toolCalling01] model response = " + content);
//
//        // 只做最基础的可用性断言: 模型必须有返回, 且不为空白
//        assertThat(content).isNotBlank();
//    }

}

package org.example.ai.chat;

import org.example.ai.chat.tools.DateTimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.stereotype.Service;

@Service
public class ToolCallingDemo {

    private final ChatClient chatClient;
    // 聊天记忆, 按 conversationId 存取历史消息
    private final ChatMemory chatMemory;
    // 需要聊天记忆的场景使用这个 advisor
    private final MessageChatMemoryAdvisor memoryAdvisor;

    public ToolCallingDemo(ChatClient.Builder chatClientBuilder) {
        this.chatMemory = MessageWindowChatMemory.builder().build();
        this.memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        // 不把 memoryAdvisor 放进 defaultAdvisors, 避免非记忆场景 conversationId 缺失导致报错
        this.chatClient = chatClientBuilder.build();
    }

    public String toolCalling01() {
        return chatClient
                .prompt("Can you set an alarm 10 minutes from now?")
                .tools(new DateTimeTools())
                .call()
                .content();

    }


}

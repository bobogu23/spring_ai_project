package org.example.ai.chat;

import java.util.List;
import java.util.Map;
import org.example.ai.chat.tools.DateTimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.content.Media;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import reactor.core.publisher.Flux;

@Service
public class PromptService {

    private final ChatClient chatClient;
    // 聊天记忆, 按 conversationId 存取历史消息
    private final ChatMemory chatMemory;
    // 需要聊天记忆的场景使用这个 advisor
    private final MessageChatMemoryAdvisor memoryAdvisor;

    public PromptService(ChatClient.Builder chatClientBuilder) {
        this.chatMemory = MessageWindowChatMemory.builder().build();
        this.memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        // 不把 memoryAdvisor 放进 defaultAdvisors, 避免非记忆场景 conversationId 缺失导致报错
        this.chatClient = chatClientBuilder.build();
    }

    public String userAndSystemPrompt() {
        String userText = """
                Tell me about three famous pirates from the Golden Age of Piracy and why they did.
                Write at least a sentence for each pirate.
                """;

        Message userMessage = new UserMessage(userText);

        String systemText = """
                You are a helpful AI assistant that helps people find information.
                Your name is {name}
                You should reply to the user's request with your name and also in the style of a {voice}.
                """;

        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(systemText);
        Message systemMessage = systemPromptTemplate.createMessage(Map.of("name", "fgk", "voice", "pirate"));

        Prompt prompt = new Prompt(List.of(userMessage, systemMessage));

        return chatClient.prompt(prompt).call().content();

    }

    public String seePic() {
        var imageResource = new ClassPathResource("/banana.png");

        var userMessage = UserMessage.builder()
                .text("解释你在这张图看到了什么?") // content
                .media(new Media(MimeTypeUtils.IMAGE_PNG, imageResource)) // media
                .build();

        // 智谱视觉多模态模型, 只有 glm-4v 系列才支持图片输入
        var visionOptions = OpenAiChatOptions.builder()
                .model("glm-4v-flash")
                .build();

        return chatClient.prompt(new Prompt(userMessage, visionOptions)).call().content();
    }

    public String chat(String prompt) {
        var chatModel = OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder().model("glm-4.5-air")
                        .baseUrl("https://open.bigmodel.cn/api/paas/v4").build())
                .build();
        return chatModel.call(prompt);
    }

    public String chat2(String prompt, String conversationId) {
        // 需要记忆的调用: 挂上 memoryAdvisor 并显式传入 conversationId
        return chatClient.prompt(prompt)
                .advisors(memoryAdvisor)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .tools(new DateTimeTools())
                .call().content();
    }

    public Flux<String> chatStreaming(String prompt, String conversationId) {
        // 流式调用同样需要记忆时, 也要显式挂 advisor 并传 conversationId
        return chatClient.prompt()
                .user(userMessage -> userMessage.text(prompt))
                .advisors(memoryAdvisor)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content();
    }

    public Flux<String> chatStreamingChunk(String prompt, String conversationId) {
        // 流式调用同样需要记忆时, 也要显式挂 advisor 并传 conversationId
        return chatClient.prompt()
                .user(userMessage -> userMessage.text(prompt))
                .advisors(memoryAdvisor)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content()
                .transform(flux -> toChunk(flux, 60));
    }

    private Flux<String> toChunk(Flux<String> tokenFlux, int chunkSize) {
        return Flux.create(sink -> {
            StringBuilder buffer = new StringBuilder();
            tokenFlux.subscribe(
                    token -> {
                        buffer.append(token);
                        if (buffer.length() >= chunkSize) {
                            sink.next(buffer.toString());
                            buffer.setLength(0);
                        }
                    },
                    sink::error,
                    () -> {
                        if (buffer.length() > 0) {
                            sink.next(buffer.toString());
                        }
                        sink.complete();
                    }
            );
        });
    }

    public Flux<String> chatStreamingChunkJson(String prompt) {
        return chatClient.prompt()
                .system(systemMessage -> systemMessage.text(
                        """
                                  Respond in NDJSON format.
                                  Each JSON object should contains around 100 characters.
                                  Sample json object format: {"part":0,"text":"Once in a small town..."}
                                """))
                .user(userMessage -> userMessage.text(prompt))
                .stream()
                .content()
                .transform(this::toJsonChunk);
    }

    private Flux<String> toJsonChunk(Flux<String> tokenFlux) {
        return Flux.create(sink -> {
            StringBuilder buffer = new StringBuilder();
            tokenFlux.subscribe(
                    token -> {
                        buffer.append(token);
                        int idx;
                        if ((idx = buffer.indexOf("\n")) >= 0) {
                            String line = buffer.substring(0, idx);
                            sink.next(line);
                            buffer.delete(0, idx + 1);
                        }
                    },
                    sink::error,
                    () -> {
                        if (buffer.length() > 0) {
                            sink.next(buffer.toString());
                        }
                        sink.complete();
                    }
            );
        });
    }

}

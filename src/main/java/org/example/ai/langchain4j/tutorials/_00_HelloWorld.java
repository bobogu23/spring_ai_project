package org.example.ai.langchain4j.tutorials;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

public class _00_HelloWorld {

    public static void main(String[] args) {
        ChatModel model = OpenAiChatModel.builder().apiKey("7d561f32a0c047b8a0041ee80cf950b1.YUx4vMquBxkEzLEU")
                .modelName("glm-4.5-air").baseUrl("https://open.bigmodel.cn/api/paas/v4")
                .logRequests(true)
                .logResponses(true)
                .build();
        String answer = model.chat("Explain in three lines how to make a beautiful painting");

        System.out.println(answer);
    }

}

package org.example.ai.langchain4j.tutorials;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.model.openai.OpenAiChatModel;
import java.util.HashMap;
import java.util.Map;

public class _01_PromtTemplate {
    public static void main(String[] args) {
        ChatModel model = OpenAiChatModel.builder().apiKey("7d561f32a0c047b8a0041ee80cf950b1.YUx4vMquBxkEzLEU")
                .modelName("glm-4.5-air").baseUrl("https://open.bigmodel.cn/api/paas/v4")
                .build();

        String template = "Tell me a {{adjective}} joke about {{topic}}.";
        PromptTemplate promptTemplate=PromptTemplate.from(template);
        Map<String,Object> variables= new HashMap<>();
        variables.put("adjective","funny");
        variables.put("topic","chickens");
        Prompt prompt = promptTemplate.apply(variables);
        String response = model.chat(prompt.text());
        System.err.println(response);

    }

}

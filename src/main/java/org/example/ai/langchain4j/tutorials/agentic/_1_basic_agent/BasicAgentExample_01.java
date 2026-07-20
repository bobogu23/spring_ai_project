package org.example.ai.langchain4j.tutorials.agentic._1_basic_agent;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;
import java.io.IOException;
import org.example.ai.langchain4j.tutorials.agentic.util.ChatModelProvider;
import org.example.ai.langchain4j.tutorials.agentic.util.StringLoader;

public class BasicAgentExample_01 {

    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) throws IOException {
        CvGenerator cvGenerator = AgenticServices.agentBuilder(CvGenerator.class).chatModel(CHAT_MODEL)
                .outputKey("masterCv").build();
        String lifeStory = StringLoader.loadFromResource("/documents/user_life_story.txt");

        // 5. We call the agent to generate the CV
        String cv = cvGenerator.generateCv(lifeStory);

        // 6. and print the generated CV
        System.out.println("=== CV ===");
        System.out.println(cv);
    }
}

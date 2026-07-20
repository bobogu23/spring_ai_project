package org.example.ai.langchain4j.tutorials.agentic._1_basic_agent;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;
import java.io.IOException;
import org.example.ai.langchain4j.tutorials.agentic.domain.Cv;
import org.example.ai.langchain4j.tutorials.agentic.util.ChatModelProvider;
import org.example.ai.langchain4j.tutorials.agentic.util.StringLoader;

public class BasicAgentStructuredExample_01 {

    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) throws IOException {
        CvGeneratorStructuredOutput cvGenerator = AgenticServices.agentBuilder(CvGeneratorStructuredOutput.class).chatModel(CHAT_MODEL)
                 .build();
        String lifeStory = StringLoader.loadFromResource("/documents/user_life_story.txt");

        // 5. We call the agent to generate the CV
        Cv cv = cvGenerator.generateCv(lifeStory);

        // 6. and print the generated CV
        System.out.println("=== CV OBJECT ===");
        System.out.println(cv);
    }
}

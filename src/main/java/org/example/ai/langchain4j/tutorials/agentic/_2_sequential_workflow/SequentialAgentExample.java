package org.example.ai.langchain4j.tutorials.agentic._2_sequential_workflow;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.model.chat.ChatModel;
import java.io.IOException;
import java.util.Map;
import org.example.ai.langchain4j.tutorials.agentic._1_basic_agent.CvGenerator;
import org.example.ai.langchain4j.tutorials.agentic.util.ChatModelProvider;
import org.example.ai.langchain4j.tutorials.agentic.util.StringLoader;

public class SequentialAgentExample {

    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) throws IOException {
        CvGenerator cvGenerator = AgenticServices.agentBuilder(CvGenerator.class)
                .chatModel(CHAT_MODEL)
                .outputKey("masterCv")
                .build();

        CvTailor cvTailor = AgenticServices.agentBuilder(CvTailor.class)
                .chatModel(CHAT_MODEL)
                .outputKey("tailoredCv")
                .build();

        UntypedAgent tailoredCvGenerator = AgenticServices.sequenceBuilder()
                .subAgents(cvGenerator, cvTailor)
                .outputKey("tailoredCv")
                .build();

        String lifeStory = StringLoader.loadFromResource("/documents/user_life_story.txt");
        String instructions = "Adapt the CV to the job description below." + StringLoader.loadFromResource(
                "/documents/job_description_backend.txt");

        Map<String, Object> arguments = Map.of(
                "lifeStory", lifeStory, // matches the variable name in agent_interfaces/CvGenerator.java
                "instructions", instructions // matches the variable name in agent_interfaces/CvTailor.java
        );

        String tailoredCv = (String) tailoredCvGenerator.invoke(arguments);
        System.out.println("=== TAILORED CV UNTYPED ===");
        System.out.println(tailoredCv);


    }
}

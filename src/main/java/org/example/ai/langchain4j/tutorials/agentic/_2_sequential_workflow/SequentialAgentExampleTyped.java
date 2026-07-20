package org.example.ai.langchain4j.tutorials.agentic._2_sequential_workflow;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.agentic.scope.AgenticScope;
import dev.langchain4j.agentic.scope.ResultWithAgenticScope;
import dev.langchain4j.model.chat.ChatModel;
import java.io.IOException;
import java.util.Map;
import org.example.ai.langchain4j.tutorials.agentic._1_basic_agent.CvGenerator;
import org.example.ai.langchain4j.tutorials.agentic.util.ChatModelProvider;
import org.example.ai.langchain4j.tutorials.agentic.util.StringLoader;

public class SequentialAgentExampleTyped {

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

        String lifeStory = StringLoader.loadFromResource("/documents/user_life_story.txt");
        String instructions = "Adapt the CV to the job description below." + StringLoader.loadFromResource("/documents/job_description_backend.txt");

        SequenceCvGenerator sequenceCvGenerator = AgenticServices.sequenceBuilder(SequenceCvGenerator.class)
                .subAgents(cvGenerator, cvTailor)
                .outputKey("bothCvsAndLifeStory")
                .output(output -> {
                    Map<String, String> bothCvsAndLifeStory = Map.of(
                            "lifeStory", output.readState("lifeStory", ""),
                            "masterCv", output.readState("masterCv", ""),
                            "tailoredCv", output.readState("tailoredCv", "")
                    );
                    return bothCvsAndLifeStory;
                })
                .build();

        ResultWithAgenticScope<Map<String,String>> bothCvsAndScope = sequenceCvGenerator.generateTailoredCv(lifeStory, instructions);
        AgenticScope agenticScope = bothCvsAndScope.agenticScope();
        Map<String,String> bothCvsAndLifeStory = bothCvsAndScope.result();

        System.out.println("=== USER INFO (input) ===");
        String userStory = bothCvsAndLifeStory.get("lifeStory");
        System.out.println(userStory.length() > 100 ? userStory.substring(0, 100) + " [truncated...]" : lifeStory);
        System.out.println("=== MASTER CV TYPED (intermediary variable) ===");
        String masterCv = bothCvsAndLifeStory.get("masterCv");
        System.out.println(masterCv.length() > 100 ? masterCv.substring(0, 100) + " [truncated...]" : masterCv);
        System.out.println("=== TAILORED CV TYPED (output) ===");
        String tailoredCv = bothCvsAndLifeStory.get("tailoredCv");
        System.out.println(tailoredCv.length() > 100 ? tailoredCv.substring(0, 100) + " [truncated...]" : tailoredCv);
        
        System.out.println("=== CONTEXT AS CONVERSATION (all messages in the conversation) ===");
        System.out.println(agenticScope.contextAsConversation());



    }
}

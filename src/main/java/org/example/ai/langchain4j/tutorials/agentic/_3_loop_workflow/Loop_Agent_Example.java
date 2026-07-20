package org.example.ai.langchain4j.tutorials.agentic._3_loop_workflow;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.model.chat.ChatModel;
import java.io.IOException;
import java.util.Map;
import org.example.ai.langchain4j.tutorials.agentic.domain.CvReview;
import org.example.ai.langchain4j.tutorials.agentic.util.ChatModelProvider;
import org.example.ai.langchain4j.tutorials.agentic.util.StringLoader;

public class Loop_Agent_Example {

    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();


    public static void main(String[] args) throws IOException {
        CvReviewer cvReviewer = AgenticServices.agentBuilder(CvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("cvReview")// this gets updated in every iteration with new feedback for the next tailoring
                .build();

        ScoredCvTailor scoredCvTailor = AgenticServices.agentBuilder(ScoredCvTailor.class)
                .chatModel(CHAT_MODEL)
                .outputKey("cv") // this will be updated in every iteration, continuously improving the CV
                .build();

        UntypedAgent reviewedCvGenerator = AgenticServices.loopBuilder().subAgents(cvReviewer, scoredCvTailor)
                .outputKey("cv")
                .exitCondition(agenticScope -> {
                    CvReview review = (CvReview) agenticScope.readState("cvReview");
                    System.out.println(
                            "Checking exit condition with score=" + review.score); // we log intermediary scores
                    return review.score > 0.8;
                })
                .maxIterations(3)
                .build();

        String masterCv = StringLoader.loadFromResource("/documents/master_cv.txt");
        String jobDescription = StringLoader.loadFromResource("/documents/job_description_backend.txt");

        Map<String, Object> arguments = Map.of(
                "cv", masterCv, // start with the master CV, it will be continuously improved
                "jobDescription", jobDescription
        );

        String tailoredCv = (String) reviewedCvGenerator.invoke(arguments);

        System.out.println("=== REVIEWED CV UNTYPED ===");
        System.out.println(tailoredCv);
    }
}

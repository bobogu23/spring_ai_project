package org.example.ai.langchain4j.tutorials.agentic._3_loop_workflow;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.model.chat.ChatModel;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.example.ai.langchain4j.tutorials.agentic.domain.CvReview;
import org.example.ai.langchain4j.tutorials.agentic.util.ChatModelProvider;
import org.example.ai.langchain4j.tutorials.agentic.util.StringLoader;

public class Loop_Agent_Example_States_And_Fail {

    /**
     * Here we build the same loop-agent as in 3a, but this time we should see it fail
     * by trying to tailor the CV to a job description that doesn't fit.
     * We will also return the latest score and feedback, on top of the final CV,
     * which will allow us to check if we obtained a good score and if it's worth handing in this CV.
     * We also show a trick to inspect the intermediary states of the review (it gets overwritten in every loop)
     * by storing them in a list each time the exit condition is checked (ie. after every agent invocation).
     */

    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) throws IOException {
        CvReviewer cvReviewer = AgenticServices.agentBuilder(CvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("cvReview")
                .build();

        ScoredCvTailor scoredCvTailor = AgenticServices.agentBuilder(ScoredCvTailor.class)
                .chatModel(CHAT_MODEL)
                .outputKey("cv") // this will be updated in every iteration, continuously improving the CV
                .build();

        List<CvReview> reviewHistory = new ArrayList<>();

        UntypedAgent reviewedCvGenerator = AgenticServices.loopBuilder().subAgents(cvReviewer, scoredCvTailor)
                .outputKey("cvAndReview")
                .output(agenticScope -> {
                    Map<String, Object> cvAndReview = Map.of(
                            "cv", agenticScope.readState("cv"),
                            "finalReview", agenticScope.readState("cvReview")
                    );
                    return cvAndReview;
                })
                .exitCondition(scope -> {
                    CvReview review = (CvReview) scope.readState("cvReview");
                    reviewHistory.add(review); // capture the score+feedback at every agent invocation
                    System.out.println("Exit check with score=" + review.score);
                    return review.score >= 0.8;
                }).maxIterations(3)
                .build();

        String masterCv = StringLoader.loadFromResource("/documents/master_cv.txt");
        String fluteJobDescription = "We are looking for a passionate flute teacher to join our music academy.";

        Map<String, Object> arguments = Map.of(
                "cv", masterCv, // start with the master CV, it will be continuously improved
                "jobDescription", fluteJobDescription
        );

        Map<String, Object> cvAndReview = (Map<String, Object>) reviewedCvGenerator.invoke(arguments);
        System.out.println("=== REVIEWED CV FOR FLUTE TEACHER ===");
        System.out.println(cvAndReview.get("cv")); // the final CV after the loop

        CvReview review = (CvReview) cvAndReview.get("finalReview");
        System.out.println("=== FINAL REVIEW FOR FLUTE TEACHER ===");
        System.out.println("CV" + (review.score >= 0.8 ? " passes" : " does not pass") + " with score=" + review.score);
        System.out.println("Final feedback: " + review.feedback);

        // in reviewHistory you find the full history of reviews
        System.out.println("=== FULL REVIEW HISTORY FOR FLUTE TEACHER ===");
        System.out.println(reviewHistory);

    }
}

package org.example.ai.langchain4j.tutorials.agentic._5_supervisor_orchestration;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.supervisor.SupervisorAgent;
import dev.langchain4j.agentic.supervisor.SupervisorContextStrategy;
import dev.langchain4j.agentic.supervisor.SupervisorResponseStrategy;
import dev.langchain4j.model.chat.ChatModel;
import java.io.IOException;
import org.example.ai.langchain4j.tutorials.agentic._4_parallel_workflow.HrCVReviewer;
import org.example.ai.langchain4j.tutorials.agentic._4_parallel_workflow.ManagerCvReviewer;
import org.example.ai.langchain4j.tutorials.agentic._4_parallel_workflow.TeamMemberCvReviewer;
import org.example.ai.langchain4j.tutorials.agentic.util.ChatModelProvider;
import org.example.ai.langchain4j.tutorials.agentic.util.StringLoader;

public class SupervisorOrchestration {
    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) throws IOException {

        // 1. Define all sub-agents
        HrCVReviewer hrReviewer = AgenticServices.agentBuilder(HrCVReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("hrReview")
                .build();
        // importantly, if we use the same method names for multiple agents
        // (in this case: 'reviewCv' for all reviewers) we best name our agents, like this:
        // @Agent(name = "managerReviewer", description = "Reviews a CV based on a job description, gives feedback and a score")

        ManagerCvReviewer managerReviewer = AgenticServices.agentBuilder(ManagerCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("managerReview")
                .build();

        TeamMemberCvReviewer teamReviewer = AgenticServices.agentBuilder(TeamMemberCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("teamMemberReview")
                .build();

        InterviewOrganizer interviewOrganizer = AgenticServices.agentBuilder(InterviewOrganizer.class)
                .chatModel(CHAT_MODEL)
                .tools(new OrganizingTools())
                .build();

        EmailAssistant emailAssistant = AgenticServices.agentBuilder(EmailAssistant.class)
                .chatModel(CHAT_MODEL)
                .tools(new OrganizingTools())
                .build();

        // 2. Build the Supervisor agent
        SupervisorAgent hiringSupervisor = AgenticServices.supervisorBuilder()
                .chatModel(CHAT_MODEL)
                .subAgents(hrReviewer, managerReviewer, teamReviewer, interviewOrganizer, emailAssistant)
                .contextGenerationStrategy(SupervisorContextStrategy.CHAT_MEMORY_AND_SUMMARIZATION)
                .responseStrategy(SupervisorResponseStrategy.SUMMARY) // we want a summary of what happened, rather than retrieving a response
                .supervisorContext("Always use the full panel of available reviewers. Always answer in English. When invoking agent, use pure JSON (no backticks, and new lines as backslash+n).") // optional context for the supervisor on how to behave
                .build();
        // Important to know: the supervisor will invoke 1 agent at a time and then review his plan to choose which agent to invoke next
        // It is not possible to have agents executed in parallel by the supervisor
        // If agents are marked as async, the supervisor will override that (no async execution) and issue a warning

        // 3. Load candidate CV & job description
        String jobDescription = StringLoader.loadFromResource("/documents/job_description_backend.txt");
        String candidateCv = StringLoader.loadFromResource("/documents/tailored_cv.txt");
        String candidateContact = StringLoader.loadFromResource("/documents/candidate_contact.txt");
        String hrRequirements = StringLoader.loadFromResource("/documents/hr_requirements.txt");
        String phoneInterviewNotes = StringLoader.loadFromResource("/documents/phone_interview_notes.txt");

        // start a timer
        long start = System.nanoTime();
        // 4. Invoke Supervisor with a natural request
        String result = (String) hiringSupervisor.invoke(
                "Evaluate the following candidate:\n" +
                        "Candidate CV:\n" + candidateCv + "\n\n" +
                        "Candidate Contacts:\n" + candidateContact + "\n\n" +
                        "Job Description:\n" + jobDescription + "\n\n" +
                        "HR Requirements:\n" + hrRequirements + "\n\n" +
                        "Phone Interview Notes:\n" + phoneInterviewNotes
        );
        long end = System.nanoTime();
        double elapsedSeconds = (end - start) / 1_000_000_000.0;
        // in the logs you'll notice a final invocation of agent 'done', this is how the supervisor finishes the invocation series

        System.out.println("=== SUPERVISOR RUN COMPLETED in " + elapsedSeconds + " seconds ===");
        System.out.println(result);
    }
}

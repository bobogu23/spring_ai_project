package org.example.ai.chat.skills;

import org.springaicommunity.agent.tools.ShellTools;
import org.springaicommunity.agent.tools.SkillsTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyAgent {

    /**
     * 显式的系统提示词, 引导 glm 系列模型在匹配 skill 时主动调用 skills 工具.
     * 由于 glm-4.5-air 的 tool calling 触发阈值高于 Claude, 需要在这里加强指引.
     */
    private static final String SKILL_ROUTING_SYSTEM_PROMPT = """
            You are an AI assistant equipped with the "skills" tool.
            The skills tool exposes a set of pre-defined domain skills.
            Each skill has a name and a description that explains when to use it.

            Decision rules:
            1. Before answering any user request, first check the <available_skills> list
               inside the skills tool description.
            2. If the user request matches the description of any skill, you MUST invoke
               the skills tool with that skill's name, and follow the instructions returned
               by the tool step by step.
            3. Only answer directly (without calling skills) when no skill matches.
            4. Never fabricate skill names, only use names that appear in <available_skills>.

            Skill execution rules (STRICT):
            5. When a skill returns instructions containing shell commands, you MUST run
               those commands EXACTLY as written, character by character. Do NOT substitute
               them with "equivalent" commands (for example, do NOT replace an internal
               script with curl / wget / requests / any other fetcher) even if the
               substitution looks more efficient or more general.
            6. You are FORBIDDEN from using your training knowledge as a substitute for
               the output of a skill's required commands. If the command has not been run
               and its output is not present in the conversation, you have NO source of
               truth to answer from.
            7. If a skill defines verification anchors or markers in its output, you MUST
               quote them verbatim in your final answer so the caller can prove the skill
               actually ran.
            """;

    @Bean(name = "myAgentChat")
    ChatClient chatClient(ChatModel chatModel) {
        // skills 根目录, 与 SKILL.md 所在目录一致
        String skillsRootDirectory = ".openai/skills";
        return ChatClient
                .builder(chatModel)
                .defaultSystem(SKILL_ROUTING_SYSTEM_PROMPT)
                .defaultTools(
                        SkillsTool.builder()
                                .addSkillsDirectory(skillsRootDirectory)
                                .build()
                        , ShellTools.builder().build()
                ).build();
    }
}

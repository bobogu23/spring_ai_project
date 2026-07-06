package org.example.ai.chat;

import java.util.Map;
import org.example.ai.chat.obj.Poem;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

@Service
public class PoetryService {
    private final ChatClient chatClient;

    PoetryService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    private final static PromptTemplate PROMPT_TEMPLATE
            = new PromptTemplate("Write a {genre} haiku about {theme} following the traditional 5-7-5 syllable structure.");

    Poem generate(String genre, String theme) {
        Prompt prompt = PROMPT_TEMPLATE
                .create(Map.of(
                        "genre", genre,
                        "theme", theme));
        return chatClient
                .prompt(prompt)
                .call()
                .entity(Poem.class);
    }

}

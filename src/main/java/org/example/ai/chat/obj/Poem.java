package org.example.ai.chat.obj;

import java.util.Map;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;

public record Poem(String title,
                   String content,
                   String genre,
                   String theme) {
}

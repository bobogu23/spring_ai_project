package org.example.ai.chat.rag;

import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.example.ai.chat.mcp.server.McpServerApplication;
import org.example.ai.rag.TravelApp;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ComponentScan(
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = McpServerApplication.class
        )
)
@ActiveProfiles("pgvector")
public class ChatWithRagTest {

    @Autowired
    private TravelApp travelApp;

    @Test
    void doChatWithRag() {
        String chatId = UUID.randomUUID().toString();
        String message ="今天星期几?";
        String answer = travelApp.doChatWithRag(message, chatId);
        Assertions.assertNotNull(answer);
    }
}

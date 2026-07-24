package org.example.ai.chat.rag;

import jakarta.annotation.Resource;
import org.example.ai.chat.mcp.server.McpServerApplication;
import org.example.ai.rag.TravelAppDocumentLoader;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@SpringBootTest
@ComponentScan(
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = McpServerApplication.class
        )
)
public class TravelAppDocumentLoaderTest {

    @Resource
    private TravelAppDocumentLoader travelAppDocumentLoader;

    @Test
    void loadMarkdowns() {
        travelAppDocumentLoader.loadMarkdowns();
    }
}

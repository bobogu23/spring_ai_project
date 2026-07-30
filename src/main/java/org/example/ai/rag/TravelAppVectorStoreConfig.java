package org.example.ai.rag;

import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TravelAppVectorStoreConfig {
    @Resource
    private TravelAppDocumentLoader travelAppDocumentLoader;

    // Spring 按类型注入 EmbeddingModel, 参数名仅用于可读性, 与 Bean 名无关
    @Bean
    public VectorStore travelAppVectorStore(EmbeddingModel embeddingModel) {
        SimpleVectorStore simpleVectorStore =
                SimpleVectorStore.builder(embeddingModel).build();
        List<Document> documentList = travelAppDocumentLoader.loadMarkdowns();
        simpleVectorStore.add(documentList);
        return simpleVectorStore;
    }
}

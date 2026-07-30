package org.example.ai.langchain4j.tutorials;

import static dev.langchain4j.model.openai.OpenAiChatModelName.GPT_4_O_MINI;

import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import java.util.concurrent.CompletableFuture;

public class _02_Streaming {

    public static void main(String[] args) {
        OpenAiStreamingChatModel model = OpenAiStreamingChatModel.builder()
                .modelName("glm-4.5-air").baseUrl("https://open.bigmodel.cn/api/paas/v4")
                .apiKey("7d561f32a0c047b8a0041ee80cf950b1.YUx4vMquBxkEzLEU")
                .build();

        String prompt = "Write a short funny poem about developers and null-pointers, 10 lines maximum";

        CompletableFuture<ChatResponse> futureChatResponse = new CompletableFuture<>();

        model.chat(prompt, new StreamingChatResponseHandler() {

            @Override
            public void onPartialResponse(String partialResponse) {
                System.out.print(partialResponse);
            }

            @Override
            public void onCompleteResponse(ChatResponse completeResponse) {
                System.out.println("\n\nDone streaming");
                futureChatResponse.complete(completeResponse);
            }

            @Override
            public void onError(Throwable error) {
                futureChatResponse.completeExceptionally(error);
            }
        });

        futureChatResponse.join();

    }

}

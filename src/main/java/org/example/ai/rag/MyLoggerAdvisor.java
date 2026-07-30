package org.example.ai.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import reactor.core.publisher.Flux;

/**
 * 自定义日志 Advisor, 在 ChatClient 请求前后打印用户输入与模型输出, 便于排查问题.
 * 同时实现 CallAdvisor 与 StreamAdvisor, 覆盖同步与流式调用.
 */
@Slf4j
public class MyLoggerAdvisor implements CallAdvisor, StreamAdvisor {

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        // 值越小越先执行, 这里放在链路较靠前的位置
        return 0;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        log.info("AI Request: {}", chatClientRequest.prompt().getUserMessage().getText());
        ChatClientResponse response = callAdvisorChain.nextCall(chatClientRequest);
        log.info("AI Response: {}", response.chatResponse() == null
                ? "" : response.chatResponse().getResult().getOutput().getText());
        return response;
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest,
                                                 StreamAdvisorChain streamAdvisorChain) {
        log.info("AI Request(stream): {}", chatClientRequest.prompt().getUserMessage().getText());
        return streamAdvisorChain.nextStream(chatClientRequest)
                .doOnNext(response -> log.info("AI Response(stream): {}",
                        response.chatResponse() == null
                                ? "" : response.chatResponse().getResult().getOutput().getText()));
    }
}

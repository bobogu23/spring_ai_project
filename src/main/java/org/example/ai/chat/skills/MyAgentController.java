package org.example.ai.chat.skills;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/myAgent")
public class MyAgentController {

    @Autowired
    @Qualifier("myAgentChat")
    private ChatClient chatClient;

    @PostMapping("/chat")
    ResponseEntity<ChatbotResponse> chat(@RequestBody ChatbotRequest chatbotRequest) {
        String answer = chatClient
                .prompt()
                .user(chatbotRequest.question)
                .call()
                .content();
        return ResponseEntity.ok(new ChatbotResponse(answer));
    }

    record ChatbotRequest(String question) {

    }

    record ChatbotResponse(String answer) {

    }

}

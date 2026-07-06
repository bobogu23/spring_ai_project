package org.example.ai.chat;

import org.example.ai.chat.obj.Poem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class ChatController {

    @Autowired
    private PoetryService poetryService;
    @Autowired
    private PromptService promptService;

    @PostMapping("/poems")
    ResponseEntity<Poem> generate(@RequestBody PoemGenerationRequest request) {
        Poem response = poetryService.generate(request.genre, request.theme);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/promptTest")
    ResponseEntity<String> promptTest() {
        String s = promptService.userAndSystemPrompt();
        return ResponseEntity.ok(s);
    }

    @GetMapping("/promptPic")
    ResponseEntity<String> promptPic() {
        String s = promptService.seePic();
        return ResponseEntity.ok(s);
    }

    @GetMapping("/chat")
    ResponseEntity<String> chat(@RequestParam("prompt") String prompt) {
        String s = promptService.chat(prompt);
        return ResponseEntity.ok(s);
    }

    @GetMapping("/chat2")
    ResponseEntity<String> chat2(@RequestParam("prompt") String prompt,
            @RequestParam("conversationId") String conversationId) {
        String s = promptService.chat2(prompt, conversationId);
        return ResponseEntity.ok(s);
    }

    @PostMapping(value = "/chatstreaming", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<String> chatstreaming(@RequestParam("prompt") String prompt,
            @RequestParam("conversationId") String conversationId) {
        return promptService.chatStreaming(prompt, conversationId);
    }

    @PostMapping(value = "/chatStreamingChunk", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<String> chatStreamingChunk(@RequestParam("prompt") String prompt,
            @RequestParam("conversationId") String conversationId) {
        return promptService.chatStreamingChunk(prompt, conversationId);
    }

    @PostMapping(value = "/chatStreamingChunkJson", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<String> chatStreamingChunkJson(@RequestParam("prompt") String prompt) {
        return promptService.chatStreamingChunkJson(prompt);
    }


    record PoemGenerationRequest(String genre, String theme) {

    }


}

package com.winmart.warehouseai.chatbot;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chatbot")
@RequiredArgsConstructor
public class ChatbotController {

    private final ChatbotService chatbotService;

    @PostMapping("/ask")
    public ResponseEntity<ChatMessage> ask(@RequestBody ChatMessage message) {
        String answer = chatbotService.process(
                message.getQuestion(),
                message.getStoreId()
        );
        message.setAnswer(answer);
        return ResponseEntity.ok(message);
    }
}
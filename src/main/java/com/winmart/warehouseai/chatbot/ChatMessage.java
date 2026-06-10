package com.winmart.warehouseai.chatbot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    private String question;    // câu hỏi của nhân viên
    private String answer;      // câu trả lời của chatbot
    private Long   storeId;     // chi nhánh đang hỏi
}
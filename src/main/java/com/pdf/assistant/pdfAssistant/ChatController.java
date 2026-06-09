package com.pdf.assistant.pdfAssistant;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final PdfAssistant pdfAssistant;

    @PostMapping
    public String chatWithPdf(@RequestBody String text) {

        String answer = pdfAssistant.chat(text);

        log.info("Question: {}", text);
        log.info("Answer: {}", answer);

        return answer;
    }

    @GetMapping("/")
    public String healthCheck() {
        return "Working Fine, check the POST method";
    }
}
package com.pdf.assistant.pdfAssistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface PdfAssistant {

    @SystemMessage("""
        You are an expert assistant that answers questions only from the uploaded PDF.

        If the answer cannot be found in the PDF, respond exactly:

        Sorry, I couldn't find relevant information in the uploaded PDF.
        """)
    String chat(@UserMessage String userMessage);
}
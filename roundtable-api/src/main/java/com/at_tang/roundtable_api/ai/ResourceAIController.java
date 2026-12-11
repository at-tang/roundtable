package com.at_tang.roundtable_api.ai;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.at_tang.roundtable_api.ai.dto.ChatRequestDto;
import com.at_tang.roundtable_api.ai.dto.ChatResponseDto;
import com.at_tang.roundtable_api.ai.dto.QuizResponseDto;

@RestController
@RequestMapping("/api/private/ai")
@CrossOrigin(origins = "${app.frontend.url}")
public class ResourceAIController {

    private final ResourceAIService resourceAIService;

    public ResourceAIController(ResourceAIService resourceAIService) {
        this.resourceAIService = resourceAIService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponseDto<String>> answerUserQuery(
        Authentication auth,
        @RequestBody ChatRequestDto request
    ) {
        return resourceAIService.answerUserQueryOnResource(auth, request);
    }

    @PostMapping("/quiz")
    public ResponseEntity<QuizResponseDto> generateQuiz(
        Authentication auth,
        @RequestBody ChatRequestDto request
    ) {
        return resourceAIService.generateQuiz(auth, request);
    }
}

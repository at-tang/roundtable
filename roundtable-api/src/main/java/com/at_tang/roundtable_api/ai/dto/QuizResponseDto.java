package com.at_tang.roundtable_api.ai.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class QuizResponseDto {
    /*
    The DTO sent when the user asks the AI to generate a quiz
     */

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class Question {
        private String prompt;
        private List<String> answers;
        private int correctAnswerIndex;
    
    }

    private String title;
    private String description;
    private List<Question> questions;

        
}



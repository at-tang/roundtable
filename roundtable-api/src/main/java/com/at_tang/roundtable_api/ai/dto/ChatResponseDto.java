package com.at_tang.roundtable_api.ai.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ChatResponseDto<T> {
    T response;
    List<String> retrievedExcerpts;
    
}

package com.at_tang.roundtable_api.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatRequestDto {
    Long id; // Refers to id of resource, folder, etc. 
    String question; // Question being asked
    Boolean includeFolder; // Should the query have the entire folder as context, or just the specific resource?
    
}

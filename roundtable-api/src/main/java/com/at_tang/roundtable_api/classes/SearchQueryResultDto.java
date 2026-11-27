package com.at_tang.roundtable_api.classes;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class SearchQueryResultDto<T>{
    private boolean nextPage;
    private int totalEntries = 0;
    private List<T>  elements;
}

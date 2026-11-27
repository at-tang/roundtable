package com.at_tang.roundtable_api.classes;

import java.time.Instant;

public record SearchQueryParamsDto(
    int limit,
    int offset,
    String query,
    Instant time,
    Long id

) {
    
}

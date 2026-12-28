package com.onclass.technology.api.dto;

import com.onclass.technology.model.technology.Technology;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Identificador y nombre de una tecnología")
public record TechnologySummaryResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Java") String name) {

    public static TechnologySummaryResponse from(Technology technology) {
        return new TechnologySummaryResponse(technology.id(), technology.name());
    }
}
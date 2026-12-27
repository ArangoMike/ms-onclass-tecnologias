package com.onclass.technology.api.dto;

import com.onclass.technology.model.technology.Technology;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Tecnología registrada")
public record TechnologyResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Java") String name,
        @Schema(example = "Lenguaje de programación orientado a objetos") String description) {

    public static TechnologyResponse from(Technology technology) {
        return new TechnologyResponse(technology.id(), technology.name(), technology.description());
    }
}
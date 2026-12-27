package com.onclass.technology.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para registrar una tecnología")
public record RegisterTechnologyRequest(
        @Schema(description = "Nombre único, sin distinguir mayúsculas", example = "Java", maxLength = 50,
                requiredMode = Schema.RequiredMode.REQUIRED)
        String name,
        @Schema(description = "Descripción de la tecnología", example = "Lenguaje de programación orientado a objetos",
                maxLength = 90, requiredMode = Schema.RequiredMode.REQUIRED)
        String description) {
}
package com.onclass.technology.model.technology.exception;

import com.onclass.technology.model.technology.Technology;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TechnologyError {

    TECHNOLOGY_NAME_REQUIRED("El nombre de la tecnología es obligatorio"),
    TECHNOLOGY_NAME_TOO_LONG("El nombre de la tecnología no puede superar los %d caracteres"
            .formatted(Technology.NAME_MAX_LENGTH)),
    TECHNOLOGY_DESCRIPTION_REQUIRED("La descripción de la tecnología es obligatoria"),
    TECHNOLOGY_DESCRIPTION_TOO_LONG("La descripción de la tecnología no puede superar los %d caracteres"
            .formatted(Technology.DESCRIPTION_MAX_LENGTH));

    private final String message;
}
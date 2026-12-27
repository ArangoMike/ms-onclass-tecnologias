package com.onclass.technology.model.technology;

import com.onclass.technology.model.technology.exception.InvalidTechnologyException;

public record Technology(Long id, String name, String description) {

    public static final int NAME_MAX_LENGTH = 50;
    public static final int DESCRIPTION_MAX_LENGTH = 90;

    public static Technology create(String name, String description) {
        return new Technology(null, normalizeName(name), normalizeDescription(description));
    }

    private static String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidTechnologyException("TECHNOLOGY_NAME_REQUIRED",
                    "El nombre de la tecnología es obligatorio");
        }
        String normalized = name.strip();
        if (normalized.length() > NAME_MAX_LENGTH) {
            throw new InvalidTechnologyException("TECHNOLOGY_NAME_TOO_LONG",
                    "El nombre de la tecnología no puede superar los %d caracteres".formatted(NAME_MAX_LENGTH));
        }
        return normalized;
    }

    private static String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new InvalidTechnologyException("TECHNOLOGY_DESCRIPTION_REQUIRED",
                    "La descripción de la tecnología es obligatoria");
        }
        String normalized = description.strip();
        if (normalized.length() > DESCRIPTION_MAX_LENGTH) {
            throw new InvalidTechnologyException("TECHNOLOGY_DESCRIPTION_TOO_LONG",
                    "La descripción de la tecnología no puede superar los %d caracteres"
                            .formatted(DESCRIPTION_MAX_LENGTH));
        }
        return normalized;
    }
}

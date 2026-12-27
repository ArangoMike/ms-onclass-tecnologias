package com.onclass.technology.model.technology.exception;

import com.onclass.technology.model.exception.BusinessException;

public class TechnologyAlreadyExistsException extends BusinessException {

    public TechnologyAlreadyExistsException(String name) {
        super("TECHNOLOGY_ALREADY_EXISTS", "Ya existe una tecnología con el nombre '%s'".formatted(name));
    }
}
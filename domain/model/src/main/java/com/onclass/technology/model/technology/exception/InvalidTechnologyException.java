package com.onclass.technology.model.technology.exception;

import com.onclass.technology.model.exception.BusinessException;

public class InvalidTechnologyException extends BusinessException {

    public InvalidTechnologyException(TechnologyError error) {
        super(error.name(), error.getMessage());
    }
}
package com.onclass.technology.model.technology.exception;

import com.onclass.technology.model.exception.BusinessException;

public class InvalidTechnologyException extends BusinessException {

    public InvalidTechnologyException(String code, String message) {
        super(code, message);
    }
}
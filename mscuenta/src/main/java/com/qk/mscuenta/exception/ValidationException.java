package com.qk.mscuenta.exception;

import com.qk.mscuenta.dto.globals.ApiSubError;
import lombok.Getter;

import java.util.List;

@Getter
public class ValidationException extends RuntimeException {
    private final transient List<ApiSubError> subErrors;

    public ValidationException(String message, List<ApiSubError> subErrors) {
        super(message);
        this.subErrors = subErrors;
    }
}

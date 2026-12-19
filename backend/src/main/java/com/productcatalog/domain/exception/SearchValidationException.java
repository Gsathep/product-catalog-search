package com.productcatalog.domain.exception;

import com.productcatalog.domain.model.FieldValidationError;

import java.util.List;

public class SearchValidationException extends RuntimeException {

    private final List<FieldValidationError> fieldErrors;

    public SearchValidationException(String message, List<FieldValidationError> fieldErrors) {
        super(message);
        this.fieldErrors = List.copyOf(fieldErrors);
    }

    public List<FieldValidationError> getFieldErrors() {
        return fieldErrors;
    }
}

package com.shivaxdev.urlshortener.web.util;

import org.springframework.validation.BindingResult;

import java.util.Map;
import java.util.stream.Collectors;

public final class ValidationUtils {

    private ValidationUtils() {}

    public static Map<String, String> validationErrors(BindingResult br) {
        return br.getFieldErrors().stream()
                .collect(Collectors.toMap(
                        e -> e.getField(),
                        e -> e.getDefaultMessage(),
                        (existing, duplicate) -> existing));
    }
}

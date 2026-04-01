package com.shivaxdev.urlshortener.domain.models;

import org.springframework.data.domain.Page;

import java.util.List;

public record PagedResult<T>(
        List<T> data,
        int pageNumber,
        int totalPages,
        long totalElements) {

    public static <T> PagedResult<T> from(Page<T> page) {
        return new PagedResult<>(
                page.getContent(),
                page.getNumber() + 1, // 1-based page numbering
                page.getTotalPages(),
                page.getTotalElements());
    }
}

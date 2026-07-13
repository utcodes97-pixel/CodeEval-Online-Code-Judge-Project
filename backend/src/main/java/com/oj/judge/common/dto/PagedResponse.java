package com.oj.judge.common.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Lightweight, serialization-friendly wrapper around a Spring Data {@link Page}.
 */
public record PagedResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last) {

    public static <T> PagedResponse<T> from(Page<T> page) {
        return new PagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast());
    }

    public static <S, T> PagedResponse<T> from(Page<S> page, List<T> mappedContent) {
        return new PagedResponse<>(
                mappedContent,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast());
    }
}

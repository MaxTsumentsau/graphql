package com.max2ba.graphql.dto;

public record ReviewCreateDto (
        Long productId,
        String author,
        String text,
        Integer rating) {
}

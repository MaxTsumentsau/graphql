package com.max2ba.graphql.dto;

public record ProductUpdateDto(
        String name,
        Double price,
        Long categoryId
) {
}

package com.max2ba.graphql.dto;

public record ProductCreateDto(
        String name,
        Double price,
        Long categoryId) {
}

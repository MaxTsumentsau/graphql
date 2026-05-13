package com.max2ba.graphql.dto;

public record ReviewUpdateDto(
        String author,
        String text,
        Integer rating
) {
}

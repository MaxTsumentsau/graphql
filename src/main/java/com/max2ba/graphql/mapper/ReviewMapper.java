package com.max2ba.graphql.mapper;

import com.max2ba.graphql.dto.ReviewCreateDto;
import com.max2ba.graphql.dto.ReviewUpdateDto;
import com.max2ba.graphql.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ReviewMapper {

    void updateReviewFromDto(ReviewUpdateDto updateDto, @MappingTarget Review review);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    Review toEntity(ReviewCreateDto createDto);
}

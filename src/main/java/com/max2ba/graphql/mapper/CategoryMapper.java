package com.max2ba.graphql.mapper;

import com.max2ba.graphql.dto.CategoryUpdateDto;
import com.max2ba.graphql.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    void updateCategoryFromDto(CategoryUpdateDto updateDto, @MappingTarget Category category);
}

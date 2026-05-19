package com.max2ba.graphql.mapper;

import com.max2ba.graphql.dto.ProductCreateDto;
import com.max2ba.graphql.dto.ProductUpdateDto;
import com.max2ba.graphql.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProductMapper {

    void updateProductFromDto(ProductUpdateDto updateDto, @MappingTarget Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    Product toEntity(ProductCreateDto createDto);
}

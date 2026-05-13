package com.max2ba.graphql.service;

import com.max2ba.graphql.dto.ProductCreateDto;
import com.max2ba.graphql.dto.ProductUpdateDto;
import com.max2ba.graphql.entity.Product;
import com.max2ba.graphql.mapper.ProductMapper;
import com.max2ba.graphql.repository.CategoryRepository;
import com.max2ba.graphql.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    public Product create(ProductCreateDto createDto) {
        var product = productMapper.toEntity(createDto);

        if (createDto.categoryId() != null) {
            var category = categoryRepository.findById(createDto.categoryId())
                    .orElseThrow(() -> new EntityNotFoundException("Category not found"));
            product.setCategory(category);
        }

        return productRepository.save(product);
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public void delete(Long id) {
        var product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));
        productRepository.delete(product);
    }

    public Product update(Long id, ProductUpdateDto updateDto){
        var product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));

        if (updateDto.categoryId() != null) {
            var category = categoryRepository.findById(updateDto.categoryId())
                    .orElseThrow(() -> new EntityNotFoundException("Category not found"));
            product.setCategory(category);
        }

        productMapper.updateProductFromDto(updateDto, product);

        return productRepository.save(product);
    }
}

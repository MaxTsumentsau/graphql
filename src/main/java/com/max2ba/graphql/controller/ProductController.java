package com.max2ba.graphql.controller;

import com.max2ba.graphql.dto.ProductCreateDto;
import com.max2ba.graphql.dto.ProductUpdateDto;
import com.max2ba.graphql.entity.Product;
import com.max2ba.graphql.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productService.getById(id);
    }

    @QueryMapping
    public List<Product> products() {
        return productService.getAll();
    }

    @MutationMapping
    public Product createProduct(@Argument ProductCreateDto input) {
        return productService.create(input);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductUpdateDto input) {
        return productService.update(id, input);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        productService.delete(id);
        return true;
    }
}

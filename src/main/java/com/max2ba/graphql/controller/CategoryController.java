package com.max2ba.graphql.controller;

import com.max2ba.graphql.dto.CategoryUpdateDto;
import com.max2ba.graphql.entity.Category;
import com.max2ba.graphql.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryService.getById(id);
    }

    @QueryMapping
    public List<Category> categories() {
        return categoryService.getAll();
    }

    @MutationMapping
    public Category createCategory(@Argument String title) {
        return categoryService.create(title);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryUpdateDto input) {
        return categoryService.update(id, input);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        categoryService.delete(id);
        return true;
    }
}

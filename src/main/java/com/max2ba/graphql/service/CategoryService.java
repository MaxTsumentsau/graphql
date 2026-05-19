package com.max2ba.graphql.service;

import com.max2ba.graphql.dto.CategoryUpdateDto;
import com.max2ba.graphql.entity.Category;
import com.max2ba.graphql.mapper.CategoryMapper;
import com.max2ba.graphql.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));
    }

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    public Category create(String title) {
        return categoryRepository.save(Category.builder().title(title).build());
    }

    public void delete(Long id) {
        var category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));
        categoryRepository.delete(category);
    }

    public Category update(Long id, CategoryUpdateDto updateDto) {
        var category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));

        categoryMapper.updateCategoryFromDto(updateDto, category);

        return categoryRepository.save(category);
    }
}

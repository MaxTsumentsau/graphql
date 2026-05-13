package com.max2ba.graphql.service;

import com.max2ba.graphql.dto.ReviewCreateDto;
import com.max2ba.graphql.dto.ReviewUpdateDto;
import com.max2ba.graphql.entity.Review;
import com.max2ba.graphql.mapper.ReviewMapper;
import com.max2ba.graphql.repository.ProductRepository;
import com.max2ba.graphql.repository.ReviewRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private final ProductRepository productRepository;

    public Review getById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Review not found"));
    }

    public List<Review> getAll() {
        return reviewRepository.findAll();
    }

    public Review create(ReviewCreateDto createDto) {
        var review = reviewMapper.toEntity(createDto);

        var product = productRepository.findById(createDto.productId())
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));

        review.setProduct(product);

        return reviewRepository.save(review);
    }

    public void delete(Long id) {
        var review = reviewRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Review not found"));
        reviewRepository.delete(review);
    }

    public Review update(Long id, ReviewUpdateDto updateDto) {
        var review = reviewRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Review not found"));

        reviewMapper.updateReviewFromDto(updateDto, review);

        return reviewRepository.save(review);
    }

    public List<Review> getReviewsByProduct(Long productId) {
        productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));

        return reviewRepository.findByProductId(productId);
    }
}
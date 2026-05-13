package com.max2ba.graphql.controller;

import com.max2ba.graphql.dto.ReviewCreateDto;
import com.max2ba.graphql.dto.ReviewUpdateDto;
import com.max2ba.graphql.entity.Review;
import com.max2ba.graphql.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @QueryMapping
    public Review reviewById(@Argument Long id) {
        return reviewService.getById(id);
    }

    @QueryMapping
    public List<Review> reviews() {
        return reviewService.getAll();
    }

    @QueryMapping
    public List<Review> reviewsByProduct(@Argument Long productId) {
        return reviewService.getReviewsByProduct(productId);
    }

    @MutationMapping
    public Review createReview(@Argument ReviewCreateDto input) {
        return reviewService.create(input);
    }

    @MutationMapping
    public Review updateReview(@Argument Long id, @Argument ReviewUpdateDto input) {
        return reviewService.update(id, input);
    }

    @MutationMapping
    public Boolean deleteReview(@Argument Long id) {
        reviewService.delete(id);
        return true;
    }
}

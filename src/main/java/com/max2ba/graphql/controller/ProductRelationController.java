package com.max2ba.graphql.controller;

import com.max2ba.graphql.entity.Product;
import com.max2ba.graphql.entity.Review;
import com.max2ba.graphql.service.CategoryService;
import com.max2ba.graphql.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProductRelationController {

    private final ReviewService reviewService;
    private final CategoryService categoryService;

    @SchemaMapping(typeName = "Product", field = "reviews")
    public List<Review> getReviews(Product product) {
        return reviewService.getReviewsByProduct(product.getId());
    }

    @SchemaMapping(typeName = "Review", field = "product")
    public Product getProduct(Review review) {
        return review.getProduct();
    }
}

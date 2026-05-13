package com.max2ba.graphql.integrational;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.max2ba.graphql.entity.Category;
import com.max2ba.graphql.entity.Product;
import com.max2ba.graphql.entity.Review;
import com.max2ba.graphql.repository.CategoryRepository;
import com.max2ba.graphql.repository.ProductRepository;
import com.max2ba.graphql.repository.ReviewRepository;
import com.max2ba.graphql.util.RandomClassGenerator;
import com.max2ba.graphql.util.TestContainersHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class ReviewControllerTest {

    private static final String ERROR_MESSAGE_WHEN_REVIEW_NOT_FOUND = "Review not found";
    private static final String ERROR_MESSAGE_WHEN_PRODUCT_NOT_FOUND = "Product not found";

    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MockMvc mockMvc;

    @Container
    static PostgreSQLContainer<?> postgres = TestContainersHelper.createPostgresContainer();

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        TestContainersHelper.configurePostgresProperties(postgres, registry);
    }

    @BeforeEach
    void setup() {
        reviewRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void reviewById_shouldReturnReview() throws Exception {
        var product = createSavedProduct();
        var savedReview = createSavedReview(product);

        var query = """
            {
                reviewById(id: "%d") {
                    id
                    text
                    rating
                    author
                }
            }
            """.formatted(savedReview.getId());

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.reviewById.id").value(savedReview.getId().toString()))
                .andExpect(jsonPath("$.data.reviewById.text").value(savedReview.getText()))
                .andExpect(jsonPath("$.data.reviewById.rating").value(savedReview.getRating()))
                .andExpect(jsonPath("$.data.reviewById.author").value(savedReview.getAuthor()));
    }

    @Test
    void reviewById_notFound_shouldReturnError() throws Exception {
        var query = """
            {
                reviewById(id: "999") {
                    id
                    text
                    rating
                }
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors[0].message").value(ERROR_MESSAGE_WHEN_REVIEW_NOT_FOUND));
    }

    @Test
    void reviews_shouldReturnAllReviews() throws Exception {
        var product = createSavedProduct();
        var reviews = new ArrayList<Review>();
        for (int i = 0; i < 3; i++) {
            reviews.add(createSavedReview(product));
        }

        var query = """
            {
                reviews {
                    id
                    text
                    rating
                    author
                }
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.reviews.length()").value(3));
    }

    @Test
    void reviews_emptyList_shouldReturnEmptyArray() throws Exception {
        var query = """
            {
                reviews {
                    id
                    text
                    rating
                }
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.reviews").isArray())
                .andExpect(jsonPath("$.data.reviews.length()").value(0));
    }

    @Test
    void reviewsByProduct_shouldReturnReviewsForProduct() throws Exception {
        var product = createSavedProduct();
        var reviews = new ArrayList<Review>();
        for (int i = 0; i < 2; i++) {
            reviews.add(createSavedReview(product));
        }

        var query = """
            {
                reviewsByProduct(productId: "%d") {
                    id
                    text
                    rating
                    author
                }
            }
            """.formatted(product.getId());

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.reviewsByProduct.length()").value(2));
    }

    @Test
    void reviewsByProduct_productNotFound_shouldReturnError() throws Exception {
        var query = """
            {
                reviewsByProduct(productId: "999") {
                    id
                    text
                    rating
                }
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors[0].message").value(ERROR_MESSAGE_WHEN_PRODUCT_NOT_FOUND));
    }

    @Test
    void reviewWithProduct_shouldReturnReviewWithProductDetails() throws Exception {
        var product = createSavedProduct();
        var savedReview = createSavedReview(product);

        var query = """
            {
                reviewById(id: "%d") {
                    id
                    text
                    rating
                    author
                    product {
                        id
                        name
                        price
                        category {
                            title
                        }
                    }
                }
            }
            """.formatted(savedReview.getId());

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.reviewById.id").value(savedReview.getId().toString()))
                .andExpect(jsonPath("$.data.reviewById.product.id").value(product.getId().toString()))
                .andExpect(jsonPath("$.data.reviewById.product.name").value(product.getName()))
                .andExpect(jsonPath("$.data.reviewById.product.price").value(product.getPrice()))
                .andExpect(jsonPath("$.data.reviewById.product.category.title").value(product.getCategory().getTitle()));
    }

    @Test
    void createReview_shouldSaveAndReturnReview() throws Exception {
        var product = createSavedProduct();
        var randomText = RandomClassGenerator.create(String.class);
        var randomRating = RandomClassGenerator.create(Integer.class);
        var randomAuthor = RandomClassGenerator.create(String.class);

        var query = """
            mutation {
                createReview(input: {
                    productId: "%d"
                    text: "%s"
                    rating: %d
                    author: "%s"
                }) {
                    id
                    text
                    rating
                    author
                }
            }
            """.formatted(product.getId(), randomText, randomRating, randomAuthor);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.createReview.text").value(randomText))
                .andExpect(jsonPath("$.data.createReview.rating").value(randomRating))
                .andExpect(jsonPath("$.data.createReview.author").value(randomAuthor));

        var reviews = reviewRepository.findAll();
        assertThat(reviews).hasSize(1);
        assertThat(reviews.get(0).getText()).isEqualTo(randomText);
        assertThat(reviews.get(0).getRating()).isEqualTo(randomRating);
        assertThat(reviews.get(0).getAuthor()).isEqualTo(randomAuthor);
        assertThat(reviews.get(0).getProduct().getId()).isEqualTo(product.getId());
    }

    @Test
    void createReview_withoutAuthor_shouldSaveWithNullAuthor() throws Exception {
        var product = createSavedProduct();
        var randomText = RandomClassGenerator.create(String.class);
        var randomRating = RandomClassGenerator.create(Integer.class);

        var query = """
            mutation {
                createReview(input: {
                    productId: "%d"
                    text: "%s"
                    rating: %d
                }) {
                    id
                    text
                    rating
                    author
                }
            }
            """.formatted(product.getId(), randomText, randomRating);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.createReview.text").value(randomText))
                .andExpect(jsonPath("$.data.createReview.rating").value(randomRating))
                .andExpect(jsonPath("$.data.createReview.author").isEmpty());

        var savedReview = reviewRepository.findAll().get(0);
        assertThat(savedReview.getAuthor()).isNull();
    }

    @Test
    void createReview_productNotFound_shouldReturnError() throws Exception {
        var randomText = RandomClassGenerator.create(String.class);
        var randomRating = RandomClassGenerator.create(Integer.class);

        var query = """
            mutation {
                createReview(input: {
                    productId: "999"
                    text: "%s"
                    rating: %d
                }) {
                    id
                    text
                }
            }
            """.formatted(randomText, randomRating);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors[0].message").value(ERROR_MESSAGE_WHEN_PRODUCT_NOT_FOUND));
    }

    @Test
    void updateReview_shouldUpdateAndReturnReview() throws Exception {
        var product = createSavedProduct();
        var savedReview = createSavedReview(product);

        var newText = RandomClassGenerator.create(String.class);
        var newRating = RandomClassGenerator.create(Integer.class);
        var newAuthor = RandomClassGenerator.create(String.class);

        var query = """
            mutation {
                updateReview(id: "%d", input: {
                    text: "%s"
                    rating: %d
                    author: "%s"
                }) {
                    id
                    text
                    rating
                    author
                }
            }
            """.formatted(savedReview.getId(), newText, newRating, newAuthor);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.updateReview.id").value(savedReview.getId().toString()))
                .andExpect(jsonPath("$.data.updateReview.text").value(newText))
                .andExpect(jsonPath("$.data.updateReview.rating").value(newRating))
                .andExpect(jsonPath("$.data.updateReview.author").value(newAuthor));

        var updated = reviewRepository.findById(savedReview.getId()).orElseThrow();
        assertThat(updated.getText()).isEqualTo(newText);
        assertThat(updated.getRating()).isEqualTo(newRating);
        assertThat(updated.getAuthor()).isEqualTo(newAuthor);
    }

    @Test
    void updateReview_partialUpdate_shouldUpdateOnlyProvidedFields() throws Exception {
        var product = createSavedProduct();
        var savedReview = createSavedReview(product);
        var originalText = savedReview.getText();
        var originalRating = savedReview.getRating();

        var newText = RandomClassGenerator.create(String.class);

        var query = """
            mutation {
                updateReview(id: "%d", input: {
                    text: "%s"
                }) {
                    id
                    text
                    rating
                }
            }
            """.formatted(savedReview.getId(), newText);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.updateReview.text").value(newText))
                .andExpect(jsonPath("$.data.updateReview.rating").value(originalRating));

        var updated = reviewRepository.findById(savedReview.getId()).orElseThrow();
        assertThat(updated.getText()).isEqualTo(newText);
        assertThat(updated.getRating()).isEqualTo(originalRating);
    }

    @Test
    void updateReview_notFound_shouldReturnError() throws Exception {
        var newText = RandomClassGenerator.create(String.class);

        var query = """
            mutation {
                updateReview(id: "999", input: {
                    text: "%s"
                }) {
                    id
                    text
                }
            }
            """.formatted(newText);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors[0].message").value(ERROR_MESSAGE_WHEN_REVIEW_NOT_FOUND));
    }

    @Test
    void deleteReview_shouldDeleteAndReturnTrue() throws Exception {
        var product = createSavedProduct();
        var savedReview = createSavedReview(product);

        var query = """
            mutation {
                deleteReview(id: "%d")
            }
            """.formatted(savedReview.getId());

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.deleteReview").value(true));

        assertThat(reviewRepository.findById(savedReview.getId())).isEmpty();
    }

    @Test
    void deleteReview_notFound_shouldReturnError() throws Exception {
        var query = """
            mutation {
                deleteReview(id: "999")
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors[0].message").value(ERROR_MESSAGE_WHEN_REVIEW_NOT_FOUND));
    }

    @Test
    void createThenUpdateThenDelete_shouldWorkInSequence() throws Exception {
        var product = createSavedProduct();
        var originalText = RandomClassGenerator.create(String.class);
        var originalRating = 5;

        var createQuery = """
            mutation {
                createReview(input: {
                    productId: "%d"
                    text: "%s"
                    rating: %d
                }) {
                    id
                    text
                    rating
                }
            }
            """.formatted(product.getId(), originalText, originalRating);

        var createResponse = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", createQuery))))
                .andExpect(jsonPath("$.data.createReview.text").value(originalText))
                .andReturn().getResponse().getContentAsString();

        var createdId = objectMapper.readTree(createResponse)
                .path("data").path("createReview").path("id").asLong();

        var newText = RandomClassGenerator.create(String.class);

        var updateQuery = """
            mutation {
                updateReview(id: "%d", input: {
                    text: "%s"
                    rating: 4
                }) {
                    text
                    rating
                }
            }
            """.formatted(createdId, newText);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", updateQuery))))
                .andExpect(jsonPath("$.data.updateReview.text").value(newText))
                .andExpect(jsonPath("$.data.updateReview.rating").value(4));

        var deleteQuery = """
            mutation {
                deleteReview(id: "%d")
            }
            """.formatted(createdId);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", deleteQuery))))
                .andExpect(jsonPath("$.data.deleteReview").value(true));

        assertThat(reviewRepository.findById(createdId)).isEmpty();
    }


    private Product createSavedProduct() {
        Category category = RandomClassGenerator.create(Category.class);
        category = categoryRepository.save(category);

        Product product = RandomClassGenerator.create(Product.class);
        product.setCategory(category);
        product.setReviews(null);

        return productRepository.save(product);
    }

    private Review createSavedReview(Product product) {
        var review = RandomClassGenerator.create(Review.class);
        review.setProduct(product);
        return reviewRepository.save(review);
    }
}

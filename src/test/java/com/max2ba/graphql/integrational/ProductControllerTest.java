package com.max2ba.graphql.integrational;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.max2ba.graphql.entity.Category;
import com.max2ba.graphql.entity.Product;
import com.max2ba.graphql.repository.CategoryRepository;
import com.max2ba.graphql.repository.ProductRepository;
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
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class ProductControllerTest {

    private static final String ERROR_MESSAGE_WHEN_PRODUCT_NOT_FOUND = "Product not found";
    private static final String ERROR_MESSAGE_WHEN_CATEGORY_NOT_FOUND = "Category not found";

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
        productRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    private Category createSavedCategory() {
        var category = RandomClassGenerator.create(Category.class);
        return categoryRepository.save(category);
    }

    private Product createSavedProduct() {
        var category = createSavedCategory();
        var product = RandomClassGenerator.create(Product.class);
        product.setCategory(category);
        product.setReviews(null);
        return productRepository.save(product);
    }

    @Test
    void productById_shouldReturnProduct() throws Exception {
        var savedProduct = createSavedProduct();

        var query = """
            {
                productById(id: "%d") {
                    id
                    name
                    price
                    category {
                        id
                        title
                    }
                }
            }
            """.formatted(savedProduct.getId());

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.productById.id").value(savedProduct.getId().toString()))
                .andExpect(jsonPath("$.data.productById.name").value(savedProduct.getName()))
                .andExpect(jsonPath("$.data.productById.price").value(savedProduct.getPrice()))
                .andExpect(jsonPath("$.data.productById.category.id").value(savedProduct.getCategory().getId().toString()))
                .andExpect(jsonPath("$.data.productById.category.title").value(savedProduct.getCategory().getTitle()));
    }

    @Test
    void productById_notFound_shouldReturnError() throws Exception {
        var query = """
            {
                productById(id: "999") {
                    id
                    name
                    price
                }
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors[0].message").value(ERROR_MESSAGE_WHEN_PRODUCT_NOT_FOUND));
    }

    @Test
    void products_shouldReturnAllProducts() throws Exception {
        var products = new ArrayList<Product>();
        for (int i = 0; i < 3; i++) {
            products.add(createSavedProduct());
        }

        var query = """
            {
                products {
                    id
                    name
                    price
                }
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.products.length()").value(3));
    }

    @Test
    void products_emptyList_shouldReturnEmptyArray() throws Exception {
        var query = """
            {
                products {
                    id
                    name
                    price
                }
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.products").isArray())
                .andExpect(jsonPath("$.data.products.length()").value(0));
    }

    @Test
    void productWithCategoryAndReviews_shouldReturnFullData() throws Exception {
        var savedProduct = createSavedProduct();

        var query = """
            {
                productById(id: "%d") {
                    id
                    name
                    price
                    category {
                        id
                        title
                    }
                    reviews {
                        id
                        text
                        rating
                        author
                    }
                }
            }
            """.formatted(savedProduct.getId());

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.productById.id").value(savedProduct.getId().toString()))
                .andExpect(jsonPath("$.data.productById.name").value(savedProduct.getName()))
                .andExpect(jsonPath("$.data.productById.category.id").value(savedProduct.getCategory().getId().toString()))
                .andExpect(jsonPath("$.data.productById.reviews").isArray());
    }

    @Test
    void createProduct_shouldSaveAndReturnProduct() throws Exception {
        var category = createSavedCategory();
        var randomName = RandomClassGenerator.create(String.class);
        var randomPrice = RandomClassGenerator.create(Double.class);

        var query = """
            mutation {
                createProduct(input: {
                    name: "%s"
                    price: %s
                    categoryId: "%d"
                }) {
                    id
                    name
                    price
                    category {
                        id
                        title
                    }
                }
            }
            """.formatted(randomName, randomPrice, category.getId());

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.createProduct.name").value(randomName))
                .andExpect(jsonPath("$.data.createProduct.price").value(randomPrice))
                .andExpect(jsonPath("$.data.createProduct.category.id").value(category.getId().toString()))
                .andExpect(jsonPath("$.data.createProduct.category.title").value(category.getTitle()));

        var products = productRepository.findAll();
        assertThat(products).hasSize(1);
        assertThat(products.get(0).getName()).isEqualTo(randomName);
        assertThat(products.get(0).getPrice()).isEqualTo(randomPrice);
        assertThat(products.get(0).getCategory().getId()).isEqualTo(category.getId());
    }

    @Test
    void createProduct_withoutCategory_shouldSaveWithNullCategory() throws Exception {
        var randomName = RandomClassGenerator.create(String.class);
        var randomPrice = RandomClassGenerator.create(Double.class);

        var query = """
            mutation {
                createProduct(input: {
                    name: "%s"
                    price: %s
                }) {
                    id
                    name
                    price
                    category {
                        id
                        title
                    }
                }
            }
            """.formatted(randomName, randomPrice);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.createProduct.name").value(randomName))
                .andExpect(jsonPath("$.data.createProduct.price").value(randomPrice))
                .andExpect(jsonPath("$.data.createProduct.category").isEmpty());

        var savedProduct = productRepository.findAll().get(0);
        assertThat(savedProduct.getCategory()).isNull();
    }

    @Test
    void createProduct_categoryNotFound_shouldReturnError() throws Exception {
        var randomName = RandomClassGenerator.create(String.class);
        var randomPrice = RandomClassGenerator.create(Double.class);

        var query = """
            mutation {
                createProduct(input: {
                    name: "%s"
                    price: %s
                    categoryId: "999"
                }) {
                    id
                    name
                }
            }
            """.formatted(randomName, randomPrice);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors[0].message").value(ERROR_MESSAGE_WHEN_CATEGORY_NOT_FOUND));
    }

    @Test
    void updateProduct_shouldUpdateAndReturnProduct() throws Exception {
        var savedProduct = createSavedProduct();
        var newCategory = createSavedCategory();

        var newName = RandomClassGenerator.create(String.class);
        var newPrice = RandomClassGenerator.create(Double.class);

        var query = """
            mutation {
                updateProduct(id: "%d", input: {
                    name: "%s"
                    price: %s
                    categoryId: "%d"
                }) {
                    id
                    name
                    price
                    category {
                        id
                        title
                    }
                }
            }
            """.formatted(savedProduct.getId(), newName, newPrice, newCategory.getId());

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.updateProduct.id").value(savedProduct.getId().toString()))
                .andExpect(jsonPath("$.data.updateProduct.name").value(newName))
                .andExpect(jsonPath("$.data.updateProduct.price").value(newPrice))
                .andExpect(jsonPath("$.data.updateProduct.category.id").value(newCategory.getId().toString()));

        var updated = productRepository.findById(savedProduct.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo(newName);
        assertThat(updated.getPrice()).isEqualTo(newPrice);
        assertThat(updated.getCategory().getId()).isEqualTo(newCategory.getId());
    }

    @Test
    void updateProduct_partialUpdate_shouldUpdateOnlyProvidedFields() throws Exception {
        var savedProduct = createSavedProduct();
        var originalName = savedProduct.getName();
        var originalPrice = savedProduct.getPrice();

        var newName = RandomClassGenerator.create(String.class);

        var query = """
            mutation {
                updateProduct(id: "%d", input: {
                    name: "%s"
                }) {
                    id
                    name
                    price
                }
            }
            """.formatted(savedProduct.getId(), newName);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.updateProduct.name").value(newName))
                .andExpect(jsonPath("$.data.updateProduct.price").value(originalPrice));

        var updated = productRepository.findById(savedProduct.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo(newName);
        assertThat(updated.getPrice()).isEqualTo(originalPrice);
    }

    @Test
    void updateProduct_notFound_shouldReturnError() throws Exception {
        var newName = RandomClassGenerator.create(String.class);

        var query = """
            mutation {
                updateProduct(id: "999", input: {
                    name: "%s"
                }) {
                    id
                    name
                }
            }
            """.formatted(newName);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors[0].message").value(ERROR_MESSAGE_WHEN_PRODUCT_NOT_FOUND));
    }

    @Test
    void deleteProduct_shouldDeleteAndReturnTrue() throws Exception {
        var savedProduct = createSavedProduct();

        var query = """
            mutation {
                deleteProduct(id: "%d")
            }
            """.formatted(savedProduct.getId());

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.deleteProduct").value(true));

        assertThat(productRepository.findById(savedProduct.getId())).isEmpty();
    }

    @Test
    void deleteProduct_notFound_shouldReturnError() throws Exception {
        var query = """
            mutation {
                deleteProduct(id: "999")
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors[0].message").value(ERROR_MESSAGE_WHEN_PRODUCT_NOT_FOUND));
    }

    @Test
    void createThenUpdateThenDelete_shouldWorkInSequence() throws Exception {
        var category = createSavedCategory();
        var originalName = RandomClassGenerator.create(String.class);
        var originalPrice = 100.0;

        var createQuery = """
            mutation {
                createProduct(input: {
                    name: "%s"
                    price: %s
                    categoryId: "%d"
                }) {
                    id
                    name
                    price
                }
            }
            """.formatted(originalName, originalPrice, category.getId());

        var createResponse = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", createQuery))))
                .andExpect(jsonPath("$.data.createProduct.name").value(originalName))
                .andReturn().getResponse().getContentAsString();

        var createdId = objectMapper.readTree(createResponse)
                .path("data").path("createProduct").path("id").asLong();

        var newName = RandomClassGenerator.create(String.class);
        var newPrice = 200.0;

        var updateQuery = """
            mutation {
                updateProduct(id: "%d", input: {
                    name: "%s"
                    price: %s
                }) {
                    name
                    price
                }
            }
            """.formatted(createdId, newName, newPrice);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", updateQuery))))
                .andExpect(jsonPath("$.data.updateProduct.name").value(newName))
                .andExpect(jsonPath("$.data.updateProduct.price").value(newPrice));

        var deleteQuery = """
            mutation {
                deleteProduct(id: "%d")
            }
            """.formatted(createdId);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", deleteQuery))))
                .andExpect(jsonPath("$.data.deleteProduct").value(true));

        assertThat(productRepository.findById(createdId)).isEmpty();
    }
}

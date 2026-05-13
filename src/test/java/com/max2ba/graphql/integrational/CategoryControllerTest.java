package com.max2ba.graphql.integrational;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.max2ba.graphql.entity.Category;
import com.max2ba.graphql.mapper.CategoryMapper;
import com.max2ba.graphql.repository.CategoryRepository;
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
public class CategoryControllerTest {

    private static final String ERROR_MESSAGE_WHEN_CATEGORY_NOT_FOUND = "Category not found";

    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    CategoryMapper categoryMapper;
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
        categoryRepository.deleteAll();
    }

    @Test
    void categoryById_shouldReturnCategory() throws Exception {
        var category = RandomClassGenerator.create(Category.class);
        var savedCategory = categoryRepository.save(category);

        var query = """
            {
                categoryById(id: "%d") {
                    id
                    title
                }
            }
            """.formatted(savedCategory.getId());

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.categoryById.id").value(savedCategory.getId().toString()))
                .andExpect(jsonPath("$.data.categoryById.title").value(savedCategory.getTitle()));
    }

    @Test
    void categoryById_notFound_shouldReturnError() throws Exception {
        var query = """
            {
                categoryById(id: "999") {
                    id
                    title
                }
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors[0].message").value(ERROR_MESSAGE_WHEN_CATEGORY_NOT_FOUND));
    }

    @Test
    void categories_shouldReturnAllCategories() throws Exception {
        var categories = new ArrayList<Category>();
        for (int i = 0; i < 3; i++) {
            var category = RandomClassGenerator.create(Category.class);
            categories.add(categoryRepository.save(category));
        }

        var query = """
            {
                categories {
                    id
                    title
                }
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.categories.length()").value(3));
    }

    @Test
    void categories_emptyList_shouldReturnEmptyArray() throws Exception {
        var query = """
            {
                categories {
                    id
                    title
                }
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.categories").isArray())
                .andExpect(jsonPath("$.data.categories.length()").value(0));
    }

    //MUTATION TESTS

    @Test
    void createCategory_shouldSaveAndReturnCategory() throws Exception {
        var randomTitle = RandomClassGenerator.create(String.class);
        var query = """
            mutation {
                createCategory(title: "%s") {
                    id
                    title
                }
            }
            """.formatted(randomTitle);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.createCategory.title").value(randomTitle));

        var categories = categoryRepository.findAll();
        assertThat(categories).hasSize(1);
        assertThat(categories.get(0).getTitle()).isEqualTo(randomTitle);
    }

    @Test
    void updateCategory_shouldUpdateAndReturnCategory() throws Exception {
        var savedCategory = categoryRepository.save(
                RandomClassGenerator.create(Category.class)
        );

        var newTitle = RandomClassGenerator.create(String.class);
        var query = """
            mutation {
                updateCategory(id: "%d", input: {title: "%s"}) {
                    id
                    title
                }
            }
            """.formatted(savedCategory.getId(), newTitle);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.updateCategory.id").value(savedCategory.getId().toString()))
                .andExpect(jsonPath("$.data.updateCategory.title").value(newTitle));

        var updated = categoryRepository.findById(savedCategory.getId()).orElseThrow();
        assertThat(updated.getTitle()).isEqualTo(newTitle);
    }

    @Test
    void updateCategory_notFound_shouldReturnError() throws Exception {
        var newTitle = RandomClassGenerator.create(String.class);
        var query = """
            mutation {
                updateCategory(id: "999", input: {title: "%s"}) {
                    id
                    title
                }
            }
            """.formatted(newTitle);

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors[0].message").value(ERROR_MESSAGE_WHEN_CATEGORY_NOT_FOUND));
    }

    @Test
    void deleteCategory_shouldDeleteAndReturnTrue() throws Exception {
        var savedCategory = categoryRepository.save(
                RandomClassGenerator.create(Category.class)
        );

        var query = """
            mutation {
                deleteCategory(id: "%d")
            }
            """.formatted(savedCategory.getId());

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.data.deleteCategory").value(true));

        assertThat(categoryRepository.findById(savedCategory.getId())).isEmpty();
    }

    @Test
    void deleteCategory_notFound_shouldReturnError() throws Exception {
        var query = """
            mutation {
                deleteCategory(id: "999")
            }
            """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors[0].message").value(ERROR_MESSAGE_WHEN_CATEGORY_NOT_FOUND));
    }
}

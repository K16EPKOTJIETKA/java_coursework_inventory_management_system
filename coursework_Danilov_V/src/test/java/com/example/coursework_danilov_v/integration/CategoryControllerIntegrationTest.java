package com.example.coursework_danilov_v.integration;

import com.example.coursework_danilov_v.dto.category.CategoryRequest;
import com.example.coursework_danilov_v.dto.category.CategoryResponse;
import com.example.coursework_danilov_v.dto.product.ProductResponse;
import com.example.coursework_danilov_v.service.CategoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class CategoryControllerIntegrationTest {

    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @Autowired
    private WebApplicationContext context;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void create_ShouldReturnCreatedCategory() throws Exception {
        CategoryRequest request = new CategoryRequest();
        request.setName("Електроніка");
        request.setDescription("Гаджети та пристрої");

        CategoryResponse response = new CategoryResponse();
        response.setName("Електроніка");
        response.setDescription("Гаджети та пристрої");

        when(categoryService.createCategory(any(CategoryRequest.class))).thenReturn(response);

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Електроніка"))
                .andExpect(jsonPath("$.description").value("Гаджети та пристрої"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getById_ShouldReturnCategory() throws Exception {
        CategoryResponse response = new CategoryResponse();
        response.setName("Будівництво");

        when(categoryService.getById(1L)).thenReturn(response);

        mockMvc.perform(get("/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Будівництво"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void update_ShouldReturnUpdatedCategory() throws Exception {
        CategoryRequest request = new CategoryRequest();
        request.setName("Оновлена категорія");

        CategoryResponse response = new CategoryResponse();
        response.setName("Оновлена категорія");

        when(categoryService.updateCategory(eq(1L), any(CategoryRequest.class))).thenReturn(response);

        mockMvc.perform(put("/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Оновлена категорія"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getProducts_ShouldReturnProductList() throws Exception {
        ProductResponse product = new ProductResponse();
        product.setId(10L);
        product.setName("Цегла");
        product.setCategoryName("Будівництво");

        when(categoryService.getCategoryProducts(1L)).thenReturn(List.of(product));

        mockMvc.perform(get("/categories/1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].name").value("Цегла"))
                .andExpect(jsonPath("$[0].categoryName").value("Будівництво"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAll_ForbiddenForAdmin() throws Exception {
        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isForbidden());
    }
}
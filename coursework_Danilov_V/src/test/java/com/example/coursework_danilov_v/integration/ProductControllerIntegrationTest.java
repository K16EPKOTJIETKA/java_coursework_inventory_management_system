package com.example.coursework_danilov_v.integration;

import com.example.coursework_danilov_v.dto.product.ProductRequest;
import com.example.coursework_danilov_v.dto.product.ProductResponse;
import com.example.coursework_danilov_v.service.ProductService;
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

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class ProductControllerIntegrationTest {

    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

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
    void create_ShouldReturnCreatedProduct() throws Exception {
        // GIVEN
        ProductRequest request = new ProductRequest();
        request.setName("Gaming Mouse");
        request.setPrice(new BigDecimal("49.99"));
        request.setQuantity(100);
        request.setCategoryId(2L);

        ProductResponse response = new ProductResponse();
        response.setId(1L);
        response.setName("Gaming Mouse");
        response.setPrice(new BigDecimal("49.99"));
        response.setQuantity(100);
        response.setCategoryName("Peripherals");

        when(productService.createProduct(any(ProductRequest.class))).thenReturn(response);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Gaming Mouse"))
                .andExpect(jsonPath("$.categoryName").value("Peripherals"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getById_ShouldReturnProduct() throws Exception {
        ProductResponse response = new ProductResponse();
        response.setId(5L);
        response.setName("Keyboard");

        when(productService.getById(5L)).thenReturn(response);

        mockMvc.perform(get("/products/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("Keyboard"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void update_ShouldReturnUpdatedProduct() throws Exception {
        ProductRequest request = new ProductRequest();
        request.setName("Updated Laptop");
        request.setPrice(new BigDecimal("1200.00"));

        ProductResponse response = new ProductResponse();
        response.setId(1L);
        response.setName("Updated Laptop");

        when(productService.updateProduct(eq(1L), any(ProductRequest.class))).thenReturn(response);

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Laptop"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void delete_ShouldReturnStatusOk() throws Exception {
        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAll_ForbiddenForAdmin() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isForbidden());
    }
}

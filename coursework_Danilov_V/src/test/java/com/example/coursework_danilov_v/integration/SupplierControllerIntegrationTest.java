package com.example.coursework_danilov_v.integration;
import com.example.coursework_danilov_v.dto.product.ProductResponse;
import com.example.coursework_danilov_v.dto.supplier.SupplierRequest;
import com.example.coursework_danilov_v.dto.supplier.SupplierResponse;
import com.example.coursework_danilov_v.service.SupplierService;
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
public class SupplierControllerIntegrationTest {

    private MockMvc mockMvc;

    @MockitoBean
    private SupplierService supplierService;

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
    void create_ShouldReturnCreatedSupplier() throws Exception {
        SupplierRequest request = new SupplierRequest();
        request.setName("ТОВ 'Світ Меблів'");
        request.setPhone("099-111-22-33");
        request.setEmail("svitMebliv@example.com");

        SupplierResponse response = new SupplierResponse();
        response.setId(1L);
        response.setName("ТОВ 'Світ Меблів'");
        response.setPhone("099-111-22-33");
        response.setEmail("svitMebliv@example.com");

        when(supplierService.createSupplier(any(SupplierRequest.class))).thenReturn(response);

        mockMvc.perform(post("/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("ТОВ 'Світ Меблів'"))
                .andExpect(jsonPath("$.phone").value("099-111-22-33"))
                .andExpect(jsonPath("$.email").value("svitMebliv@example.com"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getById_ShouldReturnSupplier() throws Exception {
        SupplierResponse response = new SupplierResponse();
        response.setId(1L);
        response.setName("Постачальник №1");

        when(supplierService.getById(1L)).thenReturn(response);

        mockMvc.perform(get("/suppliers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Постачальник №1"));
    }

    @Test
    @WithMockUser(roles = "USER") // Роль USER не має доступу до контролера
    void getAll_withUserRole_ShouldReturn403() throws Exception {
        mockMvc.perform(get("/suppliers"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void update_ShouldReturnUpdatedSupplier() throws Exception {
        SupplierRequest request = new SupplierRequest();
        request.setName("Нова Назва");
        request.setEmail("newemail@example.com");
        request.setPhone("099-111-22-33");

        SupplierResponse response = new SupplierResponse();
        response.setId(1L);
        response.setName("Нова Назва");
        response.setPhone("099-111-22-33");
        response.setEmail("newemail@example.com");

        when(supplierService.updateSupplier(eq(1L), any(SupplierRequest.class))).thenReturn(response);

        mockMvc.perform(put("/suppliers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Нова Назва"))
                .andExpect(jsonPath("$.phone").value("099-111-22-33"))
                .andExpect(jsonPath("$.email").value("newemail@example.com"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void addProduct_ShouldReturnStatusOk() throws Exception {
        mockMvc.perform(post("/suppliers/1/products/10"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getProducts_ShouldReturnList() throws Exception {
        ProductResponse product1 = new ProductResponse();
        product1.setName("Молоток");
        product1.setDescription("Будівельний молоток");

        ProductResponse product2 = new ProductResponse();
        product2.setName("Викрутка");
        product2.setDescription("Хрестова викрутка");

        List<ProductResponse> products = List.of(product1, product2);

        when(supplierService.getSupplierProducts(1L)).thenReturn(products);

        mockMvc.perform(get("/suppliers/1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Молоток"))
                .andExpect(jsonPath("$[0].description").value("Будівельний молоток"))
                .andExpect(jsonPath("$[1].name").value("Викрутка"))
                .andExpect(jsonPath("$[1].description").value("Хрестова викрутка"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAll_ForbiddenForAdmin() throws Exception {
        mockMvc.perform(get("/sales"))
                .andExpect(status().isForbidden());
    }
}

package com.example.coursework_danilov_v.integration;

import com.example.coursework_danilov_v.dto.order.*;
import com.example.coursework_danilov_v.enums.OrderStatus;
import com.example.coursework_danilov_v.service.OrderService;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class OrderControllerIntegrationTest {


    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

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
    void create_ShouldReturnOrderResponse() throws Exception {
        OrderProductRequest prodReq = new OrderProductRequest();
        prodReq.setProductId(1L);
        prodReq.setQuantity(10);
        prodReq.setPrice(new BigDecimal("100.00"));

        OrderRequest request = new OrderRequest();
        request.setProducts(List.of(prodReq));

        OrderResponse response = new OrderResponse();
        response.setId(1L);
        response.setSupplierName("Tech Supplies Ltd.");
        response.setStatus(OrderStatus.CREATED);

        when(orderService.createOrder(eq(1L), any(OrderRequest.class))).thenReturn(response);

        mockMvc.perform(post("/orders/1/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.supplierName").value("Tech Supplies Ltd."));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void confirm_ShouldReturnStatusOk() throws Exception {
        doNothing().when(orderService).confirmOrder(1L);

        mockMvc.perform(put("/orders/1/confirm"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getById_ShouldReturnOrder() throws Exception {
        OrderResponse response = new OrderResponse();
        response.setId(1L);
        response.setSupplierName("Supplier A");

        when(orderService.getById(1L)).thenReturn(response);

        mockMvc.perform(get("/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supplierName").value("Supplier A"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAll_ForbiddenForAdmin() throws Exception {
        mockMvc.perform(get("/orders"))
                .andExpect(status().isForbidden());
    }
}
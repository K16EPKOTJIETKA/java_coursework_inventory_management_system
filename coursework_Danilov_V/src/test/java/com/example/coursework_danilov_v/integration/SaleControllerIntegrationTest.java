package com.example.coursework_danilov_v.integration;

import com.example.coursework_danilov_v.dto.sale.*;
import com.example.coursework_danilov_v.service.SaleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class SaleControllerIntegrationTest {

    private MockMvc mockMvc;

    @MockitoBean
    private SaleService saleService;

    @Autowired
    private WebApplicationContext context;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void create_ShouldReturnSaleResponse() throws Exception {
        SaleProductRequest prodReq = new SaleProductRequest();
        prodReq.setProductId(1L);
        prodReq.setQuantity(2);
        prodReq.setPrice(new BigDecimal("500.00"));

        SaleRequest request = new SaleRequest();
        request.setProducts(List.of(prodReq));

        SaleResponse response = new SaleResponse();
        response.setId(10L);
        response.setManagerLogin("ivan_manager");

        when(saleService.createSale(any(SaleRequest.class))).thenReturn(response);

        mockMvc.perform(post("/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.managerLogin").value("ivan_manager"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getById_ShouldReturnSale() throws Exception {
        SaleResponse response = new SaleResponse();
        response.setId(1L);
        response.setManagerLogin("admin");

        when(saleService.getById(1L)).thenReturn(response);

        mockMvc.perform(get("/sales/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.managerLogin").value("admin"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getReport_ShouldReturnAnalytics() throws Exception {
        // GIVEN
        SalesReportRequest request = new SalesReportRequest();
        request.setStartDate(LocalDateTime.of(2026, 1, 1, 0, 0));
        request.setEndDate(LocalDateTime.of(2026, 12, 31, 23, 59));

        SalesReportResponse response = new SalesReportResponse();
        response.setTotalRevenue(new BigDecimal("15000.50"));
        response.setTotalSales(5);

        when(saleService.getReport(any(SalesReportRequest.class))).thenReturn(response);

        mockMvc.perform(post("/sales/report")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRevenue").value(15000.50))
                .andExpect(jsonPath("$.totalSales").value(5));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAll_ForbiddenForAdmin() throws Exception {
        mockMvc.perform(get("/sales"))
                .andExpect(status().isForbidden());
    }
}

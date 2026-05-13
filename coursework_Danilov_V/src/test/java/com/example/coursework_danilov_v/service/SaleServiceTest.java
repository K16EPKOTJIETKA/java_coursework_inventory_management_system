package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.dto.sale.*;
import com.example.coursework_danilov_v.model.Product;
import com.example.coursework_danilov_v.model.Sale;
import com.example.coursework_danilov_v.model.SaleProduct;
import com.example.coursework_danilov_v.model.User;
import com.example.coursework_danilov_v.repository.ProductRepository;
import com.example.coursework_danilov_v.repository.SaleProductRepository;
import com.example.coursework_danilov_v.repository.SaleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SaleServiceTest {
    @Mock
    private SaleRepository saleRepository;

    @Mock
    private SecurityService securityService;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SaleProductRepository saleProductRepository;

    @Mock private NotificationService notificationService;

    @InjectMocks
    private SaleService saleService;

    @Test
    void createSale_success() {

        User user = new User();

        Product product = new Product();
        product.setId(1L);
        product.setQuantity(10);
        product.setMinimumAcceptableQuantity(2);
        product.setName("Laptop");

        SaleRequest request = new SaleRequest();

        SaleProductRequest item = new SaleProductRequest();
        item.setProductId(1L);
        item.setQuantity(5);
        item.setPrice(BigDecimal.TEN);

        request.setProducts(List.of(item));

        when(securityService.getCurrentUser()).thenReturn(user);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(saleRepository.save(any(Sale.class))).thenReturn(new Sale());
        when(saleProductRepository.save(any(SaleProduct.class)))
                .thenReturn(new SaleProduct());

        SaleResponse response = saleService.createSale(request);

        assertNotNull(response);
        assertEquals(5, product.getQuantity());

        verify(saleRepository).save(any(Sale.class));
        verify(saleProductRepository).save(any(SaleProduct.class));
    }

    @Test
    void createSale_shouldThrow_whenProductNotFound() {

        SaleRequest request = new SaleRequest();

        SaleProductRequest item = new SaleProductRequest();
        item.setProductId(1L);
        item.setQuantity(1);

        request.setProducts(List.of(item));

        when(securityService.getCurrentUser()).thenReturn(new User());
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> saleService.createSale(request));

        assertEquals("Product not found", ex.getMessage());
    }

    @Test
    void createSale_shouldThrow_whenInvalidQuantity() {

        Product product = new Product();
        product.setQuantity(10);

        SaleRequest request = new SaleRequest();

        SaleProductRequest item = new SaleProductRequest();
        item.setProductId(1L);
        item.setQuantity(0);

        request.setProducts(List.of(item));

        when(securityService.getCurrentUser()).thenReturn(new User());
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> saleService.createSale(request));

        assertEquals("Invalid quantity", ex.getMessage());
    }

    @Test
    void createSale_shouldThrow_whenNotEnoughStock() {

        Product product = new Product();
        product.setQuantity(2);
        product.setName("Laptop");

        SaleRequest request = new SaleRequest();

        SaleProductRequest item = new SaleProductRequest();
        item.setProductId(1L);
        item.setQuantity(5);

        request.setProducts(List.of(item));

        when(securityService.getCurrentUser()).thenReturn(new User());
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> saleService.createSale(request));

        assertTrue(ex.getMessage().contains("Not enough product"));
    }

    @Test
    void createSale_shouldSendNotification_whenOutOfStock() {

        User user = new User();

        Product product = new Product();
        product.setQuantity(5);
        product.setMinimumAcceptableQuantity(2);
        product.setName("Laptop");

        SaleRequest request = new SaleRequest();

        SaleProductRequest item = new SaleProductRequest();
        item.setProductId(1L);
        item.setQuantity(5);

        request.setProducts(List.of(item));

        when(securityService.getCurrentUser()).thenReturn(user);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(saleRepository.save(any())).thenReturn(new Sale());
        when(saleProductRepository.save(any())).thenReturn(new SaleProduct());

        saleService.createSale(request);

        verify(notificationService).createNotification(
                contains("out of stock"), eq(user)
        );
    }

    @Test
    void getAll_success() {

        when(saleRepository.findAll())
                .thenReturn(List.of(new Sale(), new Sale()));

        List<SaleResponse> result = saleService.getAll();

        assertEquals(2, result.size());
    }

    @Test
    void getById_success() {

        when(saleRepository.findById(1L))
                .thenReturn(Optional.of(new Sale()));

        SaleResponse response = saleService.getById(1L);

        assertNotNull(response);
    }

    @Test
    void getById_shouldThrow_whenNotFound() {

        when(saleRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> saleService.getById(1L));

        assertEquals("Sale not found", ex.getMessage());
    }

    @Test
    void getReport_success() {

        Sale sale = new Sale();
        sale.setId(1L);

        SaleProduct item = new SaleProduct();
        item.setQuantity(2);
        item.setSalePrice(BigDecimal.TEN);

        SalesReportRequest request = new SalesReportRequest();
        request.setStartDate(LocalDateTime.now().minusDays(1));
        request.setEndDate(LocalDateTime.now());

        when(saleRepository.findByCreatedAtBetween(any(), any()))
                .thenReturn(List.of(sale));

        when(saleProductRepository.findBySaleId(1L))
                .thenReturn(List.of(item));

        SalesReportResponse response = saleService.getReport(request);

        assertEquals(BigDecimal.valueOf(20), response.getTotalRevenue());
        assertEquals(2, response.getTotalProductsSold());
        assertEquals(1, response.getTotalSales());
    }

    @Test
    void getReport_shouldThrow_whenInvalidDates() {

        SalesReportRequest request = new SalesReportRequest();
        request.setStartDate(LocalDateTime.now());
        request.setEndDate(LocalDateTime.now().minusDays(1));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> saleService.getReport(request));

        assertEquals("Start date cannot be after end date", ex.getMessage());
    }
}

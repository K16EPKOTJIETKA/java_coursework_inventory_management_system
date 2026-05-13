package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.dto.order.OrderProductRequest;
import com.example.coursework_danilov_v.dto.order.OrderRequest;
import com.example.coursework_danilov_v.dto.order.OrderResponse;
import com.example.coursework_danilov_v.enums.OrderStatus;
import com.example.coursework_danilov_v.model.*;
import com.example.coursework_danilov_v.repository.OrderProductRepository;
import com.example.coursework_danilov_v.repository.OrderRepository;
import com.example.coursework_danilov_v.repository.ProductRepository;
import com.example.coursework_danilov_v.repository.SupplierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderProductRepository orderProductRepository;

    @Mock
    private SecurityService securityService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_success() {

        User user = new User();
        user.setId(1L);

        Supplier supplier = new Supplier();
        supplier.setId(2L);

        Product product = new Product();
        product.setId(3L);

        OrderRequest request = new OrderRequest();

        OrderProductRequest item = new OrderProductRequest();
        item.setProductId(3L);
        item.setQuantity(5);
        item.setPrice(BigDecimal.TEN);

        request.setProducts(List.of(item));

        when(securityService.getCurrentUser()).thenReturn(user);
        when(supplierRepository.findById(2L)).thenReturn(Optional.of(supplier));
        when(productRepository.findById(3L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenReturn(new Order());
        when(orderProductRepository.save(any(OrderProduct.class)))
                .thenReturn(new OrderProduct());

        OrderResponse response = orderService.createOrder(2L, request);

        assertNotNull(response);
        verify(orderRepository).save(any(Order.class));
        verify(orderProductRepository).save(any(OrderProduct.class));
    }

    @Test
    void createOrder_shouldThrow_whenSupplierNotFound() {

        OrderRequest request = new OrderRequest();

        when(securityService.getCurrentUser()).thenReturn(new User());
        when(supplierRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> orderService.createOrder(1L, request));

        assertEquals("Supplier not found", ex.getMessage());
    }

    @Test
    void createOrder_shouldThrow_whenProductNotFound() {

        User user = new User();
        Supplier supplier = new Supplier();

        OrderRequest request = new OrderRequest();

        OrderProductRequest item = new OrderProductRequest();
        item.setProductId(10L);
        item.setQuantity(1);

        request.setProducts(List.of(item));

        when(securityService.getCurrentUser()).thenReturn(user);
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(productRepository.findById(10L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> orderService.createOrder(1L, request));

        assertEquals("Product not found", ex.getMessage());
    }

    @Test
    void createOrder_shouldThrow_whenInvalidQuantity() {

        User user = new User();
        Supplier supplier = new Supplier();
        Product product = new Product();

        OrderRequest request = new OrderRequest();

        OrderProductRequest item = new OrderProductRequest();
        item.setProductId(1L);
        item.setQuantity(0);

        request.setProducts(List.of(item));

        when(securityService.getCurrentUser()).thenReturn(user);
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> orderService.createOrder(1L, request));

        assertEquals("Invalid quantity", ex.getMessage());
    }

    @Test
    void confirmOrder_success() {

        User manager = new User();

        Product product = new Product();
        product.setName("Laptop");
        product.setQuantity(10);

        Order order = new Order();
        order.setStatus(OrderStatus.CREATED);
        order.setManager(manager);

        OrderProduct item = new OrderProduct();
        item.setProduct(product);
        item.setQuantity(5);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderProductRepository.findByOrderId(1L))
                .thenReturn(List.of(item));

        orderService.confirmOrder(1L);

        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        assertEquals(15, product.getQuantity());

        verify(productRepository).save(product);
        verify(notificationService).createNotification(
                contains("restocked"), eq(manager)
        );
    }

    @Test
    void confirmOrder_shouldThrow_whenNotFound() {

        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> orderService.confirmOrder(1L));

        assertEquals("Order not found", ex.getMessage());
    }

    @Test
    void confirmOrder_shouldThrow_whenAlreadyConfirmed() {

        Order order = new Order();
        order.setStatus(OrderStatus.CONFIRMED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> orderService.confirmOrder(1L));

        assertEquals("Order already confirmed", ex.getMessage());
    }

    @Test
    void getAll_success() {

        when(orderRepository.findAll())
                .thenReturn(List.of(new Order(), new Order()));

        List<OrderResponse> result = orderService.getAll();

        assertEquals(2, result.size());
    }

    @Test
    void getById_success() {

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(new Order()));

        OrderResponse result = orderService.getById(1L);

        assertNotNull(result);
    }

    @Test
    void getById_shouldThrow_whenNotFound() {

        when(orderRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> orderService.getById(1L));

        assertEquals("Order not found", ex.getMessage());
    }
}

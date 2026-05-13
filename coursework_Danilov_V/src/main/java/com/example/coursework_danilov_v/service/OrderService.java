package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.dto.order.OrderRequest;
import com.example.coursework_danilov_v.dto.order.OrderResponse;
import com.example.coursework_danilov_v.enums.OrderStatus;
import com.example.coursework_danilov_v.mapper.OrderMapper;
import com.example.coursework_danilov_v.model.*;
import com.example.coursework_danilov_v.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final OrderProductRepository orderProductRepository;
    private final SecurityService securityService;
    private final NotificationService notificationService;

    @Transactional
    public OrderResponse createOrder(Long id, OrderRequest request) {

        User currentUser = securityService.getCurrentUser();

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        Order order = new Order();
        order.setManager(currentUser);
        order.setSupplier(supplier);
        order.setStatus(OrderStatus.CREATED);
        Order saved = orderRepository.save(order);

        List<OrderProduct> products = request.getProducts().stream().map(item -> {

            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (item.getQuantity() <= 0) {
                throw new RuntimeException("Invalid quantity");
            }

            OrderProduct orderProduct = new OrderProduct();

            orderProduct.setOrder(saved);
            orderProduct.setProduct(product);
            orderProduct.setQuantity(item.getQuantity());
            orderProduct.setOrderPrice(item.getPrice());

            return orderProductRepository.save(orderProduct);

        }).toList();


        return OrderMapper.toResponse(saved);
    }

    @Transactional
    public void confirmOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() == OrderStatus.CONFIRMED) {
            throw new RuntimeException("Order already confirmed");
        }

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
        List<OrderProduct> items = orderProductRepository.findByOrderId(orderId);

        for (OrderProduct item : items) {

            Product product = item.getProduct();

            int newQuantity = product.getQuantity() + item.getQuantity();
            product.setQuantity(newQuantity);

            productRepository.save(product);

            notificationService.createNotification("Product " + product.getName() + " restocked", order.getManager());
        }
    }

    public List<OrderResponse> getAll() {
        return orderRepository.findAll()
                .stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    public OrderResponse getById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        return OrderMapper.toResponse(order);
    }

}

package com.example.coursework_danilov_v.controller;

import com.example.coursework_danilov_v.dto.order.OrderRequest;
import com.example.coursework_danilov_v.dto.order.OrderResponse;
import com.example.coursework_danilov_v.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@SecurityRequirement(name = "oauth2")
@PreAuthorize("hasRole('MANAGER')")
@Tag(name = "Orders", description = "API для управління замовленнями постачальникам")
public class OrderController {
    private final OrderService orderService;

    @Operation(
            summary = "Створити замовлення",
            description = "Створює нове замовлення постачальнику з переліком продуктів"
    )
    @PostMapping("/{id}/create")
    public OrderResponse create(@PathVariable Long id, @RequestBody OrderRequest request) {
        return orderService.createOrder(id, request);
    }

    @Operation(
            summary = "Підтвердити замовлення",
            description = "Підтверджує замовлення (наприклад, після перевірки або оплати)"
    )
    @PutMapping("/{id}/confirm")
    public void confirm(@PathVariable Long id) {
        orderService.confirmOrder(id);
    }

    @Operation(
            summary = "Отримати замовлення за ID",
            description = "Повертає детальну інформацію про замовлення"
    )
    @GetMapping("/{id}")
    public OrderResponse getById(@PathVariable Long id) {
        return orderService.getById(id);
    }

    @Operation(
            summary = "Отримати всі замовлення",
            description = "Повертає список усіх замовлень"
    )
    @GetMapping
    public List<OrderResponse> getAll() {
        return orderService.getAll();
    }
}

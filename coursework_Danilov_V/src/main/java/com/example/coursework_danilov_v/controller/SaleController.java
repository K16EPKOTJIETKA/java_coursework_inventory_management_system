package com.example.coursework_danilov_v.controller;

import com.example.coursework_danilov_v.dto.sale.SaleRequest;
import com.example.coursework_danilov_v.dto.sale.SaleResponse;
import com.example.coursework_danilov_v.dto.sale.SalesReportRequest;
import com.example.coursework_danilov_v.dto.sale.SalesReportResponse;
import com.example.coursework_danilov_v.service.SaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sales")
@RequiredArgsConstructor
@SecurityRequirement(name = "oauth2")
@PreAuthorize("hasRole('MANAGER')")
@Tag(name = "Sales", description = "API для управління продажами та аналітикою")
public class SaleController {

    private final SaleService saleService;

    @Operation(
            summary = "Створити продаж",
            description = "Створює новий запис продажу з набором продуктів"
    )
    @PostMapping
    public SaleResponse create(@RequestBody SaleRequest request) {
        return saleService.createSale(request);
    }

    @Operation(
            summary = "Отримати всі продажі",
            description = "Повертає список усіх продажів"
    )
    @GetMapping
    public List<SaleResponse> getAll() {
        return saleService.getAll();
    }

    @Operation(
            summary = "Згенерувати звіт",
            description = "Формує аналітичний звіт по продажах за вказаний період"
    )
    @PostMapping("/report")
    public SalesReportResponse getReport(@RequestBody SalesReportRequest request) {
        return saleService.getReport(request);
    }

    @Operation(
            summary = "Отримати продаж за ID",
            description = "Повертає детальну інформацію про продаж"
    )
    @GetMapping("/{id}")
    public SaleResponse getById(@PathVariable Long id) {
        return saleService.getById(id);
    }
}

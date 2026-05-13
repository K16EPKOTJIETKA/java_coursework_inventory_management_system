package com.example.coursework_danilov_v.dto.sale;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Schema(description = "Звіт по продажах")
public class SalesReportResponse {

    @Schema(description = "Загальний дохід", example = "15000.50")
    private BigDecimal totalRevenue;

    @Schema(description = "Кількість проданих товарів", example = "120")
    private Integer totalProductsSold;

    @Schema(description = "Кількість продажів", example = "35")
    private Integer totalSales;

    @Schema(description = "Список продажів")
    private List<SaleResponse> sales;
}

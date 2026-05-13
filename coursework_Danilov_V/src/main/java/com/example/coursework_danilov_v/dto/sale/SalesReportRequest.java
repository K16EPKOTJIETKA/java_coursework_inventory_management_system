package com.example.coursework_danilov_v.dto.sale;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Schema(description = "Запит для генерації звіту по продажах")
public class SalesReportRequest {
    @Schema(description = "Початкова дата", example = "2026-01-01T00:00:00")
    private LocalDateTime startDate;

    @Schema(description = "Кінцева дата", example = "2026-12-31T23:59:59")
    private LocalDateTime endDate;
}

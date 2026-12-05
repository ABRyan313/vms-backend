package com.example.vms.model.dto.dashboard;

import java.math.BigDecimal;

public record MaintenanceStatisticsResponse(long totalRecords,
                                            BigDecimal totalCost,
                                            long currentMonthRecords,
                                            BigDecimal currentMonthCost) {
}

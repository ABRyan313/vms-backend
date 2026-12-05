package com.example.vms.model.dto.dashboard;

public record DashboardSummaryResponse(   VehicleStatisticsResponse vehicles,
                                          DocumentStatisticsResponse documents,
                                          MaintenanceStatisticsResponse maintenance) {
}

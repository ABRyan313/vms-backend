package com.example.vms.model.dto.dashboard;

public record VehicleStatisticsResponse (long total,
                                        long active,
                                        long underMaintenance,
                                        long inactive){
}

package com.example.vms.model.dto.dashboard;

public record DocumentStatisticsResponse(long total,
                                         long valid,
                                         long expiringSoon,
                                         long expired,
                                         long unknown) {
}

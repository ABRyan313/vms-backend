
package com.example.vms.restController;

import com.example.vms.model.dto.dashboard.DashboardSummaryResponse;
import com.example.vms.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes REST endpoints for dashboard statistics.
 */
@Tag(
        name = "Dashboard Resource",
        description = "API for retrieving vehicle management dashboard statistics"
)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Retrieves aggregated vehicle, document and maintenance statistics.
     *
     * @return dashboard summary
     */
    @Operation(
            summary = "Get dashboard summary",
            description = """
                    Retrieves aggregated statistics including:
                    - Total, active, inactive and under-maintenance vehicles.
                    - Valid, expiring soon, expired and unknown documents.
                    - All-time and current-month maintenance records and expenditure.
                    """
    )
    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getSummary() {

        return ResponseEntity.ok(dashboardService.getSummary());
    }
}
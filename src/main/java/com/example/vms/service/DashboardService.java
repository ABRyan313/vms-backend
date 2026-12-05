
package com.example.vms.service;

import com.example.vms.mapper.VehicleDocumentMapper;
import com.example.vms.model.dto.dashboard.DashboardSummaryResponse;
import com.example.vms.model.dto.dashboard.DocumentStatisticsResponse;
import com.example.vms.model.dto.dashboard.MaintenanceStatisticsResponse;
import com.example.vms.model.dto.dashboard.VehicleStatisticsResponse;
import com.example.vms.model.enums.VehicleStatus;
import com.example.vms.persistence.repository.VehicleDocumentRepository;
import com.example.vms.persistence.repository.VehicleMaintenanceRepository;
import com.example.vms.persistence.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Provides aggregated statistics for the VMS dashboard.
 *
 * <p>Combines vehicle, document expiry and maintenance statistics
 * using database-level aggregation queries.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final VehicleRepository vehicleRepository;
    private final VehicleDocumentRepository documentRepository;
    private final VehicleMaintenanceRepository maintenanceRepository;

    @Value("${app.vehicle-document.expiry-warning-days:30}")
    private int expiryWarningDays;

    /**
     * Retrieves the complete dashboard summary.
     *
     * @return aggregated vehicle, document and maintenance statistics
     */
    public DashboardSummaryResponse getSummary() {

        return new DashboardSummaryResponse(
                getVehicleStatistics(),
                getDocumentStatistics(),
                getMaintenanceStatistics()
        );
    }

    /**
     * Calculates vehicle counts grouped by vehicle status.
     *
     * @return vehicle statistics
     */
    private VehicleStatisticsResponse getVehicleStatistics() {

        return new VehicleStatisticsResponse(
                vehicleRepository.count(),
                vehicleRepository.countByStatus(VehicleStatus.ACTIVE),
                vehicleRepository.countByStatus(VehicleStatus.MAINTENANCE),
                vehicleRepository.countByStatus(VehicleStatus.INACTIVE)
        );
    }

    /**
     * Calculates document counts grouped by expiry status.
     *
     * <p>Uses the same expiry boundaries as VehicleDocumentMapper:
     * expired dates are before today, expiring dates include today
     * through the configured warning date, and valid dates are
     * after the warning date.</p>
     *
     * @return document expiry statistics
     */
    private DocumentStatisticsResponse getDocumentStatistics() {

        LocalDate today = LocalDate.now();
        LocalDate warningDate = today.plusDays(expiryWarningDays);

        long unknown = documentRepository.countByExpiryDateIsNull();

        long expired = documentRepository.countByExpiryDateBefore(today);

        long expiringSoon = documentRepository.countByExpiryDateBetween(
                today,
                warningDate
        );

        long valid = documentRepository.countByExpiryDateAfter(warningDate);

        return new DocumentStatisticsResponse(
                documentRepository.count(),
                valid,
                expiringSoon,
                expired,
                unknown
        );
    }

    /**
     * Calculates all-time and current-month maintenance statistics.
     *
     * @return maintenance record counts and expenditure
     */
    private MaintenanceStatisticsResponse getMaintenanceStatistics() {

        YearMonth currentMonth = YearMonth.now();

        LocalDate monthStart = currentMonth.atDay(1);
        LocalDate monthEnd = currentMonth.atEndOfMonth();

        return new MaintenanceStatisticsResponse(
                maintenanceRepository.count(),
                maintenanceRepository.sumAllCost(),
                maintenanceRepository.countByServiceDateBetween(
                        monthStart,
                        monthEnd
                ),
                maintenanceRepository.sumCostBetween(
                        monthStart,
                        monthEnd
                )
        );
    }
}
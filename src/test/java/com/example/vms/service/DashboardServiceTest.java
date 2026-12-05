package com.example.vms.service;

import com.example.vms.model.dto.dashboard.DashboardSummaryResponse;
import com.example.vms.model.enums.VehicleStatus;
import com.example.vms.persistence.repository.VehicleDocumentRepository;
import com.example.vms.persistence.repository.VehicleMaintenanceRepository;
import com.example.vms.persistence.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private VehicleDocumentRepository vehicleDocumentRepository;

    @Mock
    private VehicleMaintenanceRepository vehicleMaintenanceRepository;

    @InjectMocks
    private DashboardService dashboardService;

    private static final int EXPIRY_WARNING_DAYS = 30;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(
                dashboardService,
                "expiryWarningDays",
                EXPIRY_WARNING_DAYS
        );
    }

    @Test
    void getSummary_shouldReturnAggregatedStatistics() {

        // Arrange
        LocalDate today = LocalDate.now();
        LocalDate warningDate = today.plusDays(EXPIRY_WARNING_DAYS);

        YearMonth currentMonth = YearMonth.now();
        LocalDate monthStart = currentMonth.atDay(1);
        LocalDate monthEnd = currentMonth.atEndOfMonth();

        // Vehicle statistics
        when(vehicleRepository.count()).thenReturn(100L);
        when(vehicleRepository.countByStatus(VehicleStatus.ACTIVE))
                .thenReturn(70L);
        when(vehicleRepository.countByStatus(VehicleStatus.MAINTENANCE))
                .thenReturn(20L);
        when(vehicleRepository.countByStatus(VehicleStatus.INACTIVE))
                .thenReturn(10L);

        // Document statistics
        when(vehicleDocumentRepository.count()).thenReturn(80L);
        when(vehicleDocumentRepository.countByExpiryDateIsNull())
                .thenReturn(5L);
        when(vehicleDocumentRepository.countByExpiryDateBefore(today))
                .thenReturn(10L);
        when(vehicleDocumentRepository.countByExpiryDateBetween(
                today, warningDate))
                .thenReturn(15L);
        when(vehicleDocumentRepository.countByExpiryDateAfter(warningDate))
                .thenReturn(50L);

        // Maintenance statistics
        when(vehicleMaintenanceRepository.count())
                .thenReturn(120L);
        when(vehicleMaintenanceRepository.sumAllCost())
                .thenReturn(new BigDecimal("150000.00"));
        when(vehicleMaintenanceRepository.countByServiceDateBetween(
                monthStart, monthEnd))
                .thenReturn(12L);
        when(vehicleMaintenanceRepository.sumCostBetween(
                monthStart, monthEnd))
                .thenReturn(new BigDecimal("25000.00"));

        // Act
        DashboardSummaryResponse response = dashboardService.getSummary();

        // Assert - Vehicle statistics
        assertEquals(100L, response.vehicles().total());
        assertEquals(70L, response.vehicles().active());
        assertEquals(20L, response.vehicles().underMaintenance());
        assertEquals(10L, response.vehicles().inactive());

        // Assert - Document statistics
        assertEquals(80L, response.documents().total());
        assertEquals(50L, response.documents().valid());
        assertEquals(15L, response.documents().expiringSoon());
        assertEquals(10L, response.documents().expired());
        assertEquals(5L, response.documents().unknown());

        // Assert - Maintenance statistics
        assertEquals(120L, response.maintenance().totalRecords());
        assertEquals(
                new BigDecimal("150000.00"),
                response.maintenance().totalCost()
        );
        assertEquals(12L, response.maintenance().currentMonthRecords());
        assertEquals(
                new BigDecimal("25000.00"),
                response.maintenance().currentMonthCost()
        );
    }

    @Test
    void getSummary_shouldReturnZeroStatisticsWhenNoRecordsExist() {

        // Arrange
        when(vehicleRepository.count()).thenReturn(0L);
        when(vehicleRepository.countByStatus(VehicleStatus.ACTIVE))
                .thenReturn(0L);
        when(vehicleRepository.countByStatus(VehicleStatus.MAINTENANCE))
                .thenReturn(0L);
        when(vehicleRepository.countByStatus(VehicleStatus.INACTIVE))
                .thenReturn(0L);

        when(vehicleDocumentRepository.count()).thenReturn(0L);
        when(vehicleDocumentRepository.countByExpiryDateIsNull())
                .thenReturn(0L);
        when(vehicleDocumentRepository.countByExpiryDateBefore(
                LocalDate.now()))
                .thenReturn(0L);
        when(vehicleDocumentRepository.countByExpiryDateBetween(
                LocalDate.now(),
                LocalDate.now().plusDays(EXPIRY_WARNING_DAYS)))
                .thenReturn(0L);
        when(vehicleDocumentRepository.countByExpiryDateAfter(
                LocalDate.now().plusDays(EXPIRY_WARNING_DAYS)))
                .thenReturn(0L);

        when(vehicleMaintenanceRepository.count()).thenReturn(0L);
        when(vehicleMaintenanceRepository.sumAllCost())
                .thenReturn(BigDecimal.ZERO);
        when(vehicleMaintenanceRepository.countByServiceDateBetween(
                YearMonth.now().atDay(1),
                YearMonth.now().atEndOfMonth()))
                .thenReturn(0L);
        when(vehicleMaintenanceRepository.sumCostBetween(
                YearMonth.now().atDay(1),
                YearMonth.now().atEndOfMonth()))
                .thenReturn(BigDecimal.ZERO);

        // Act
        DashboardSummaryResponse response = dashboardService.getSummary();

        // Assert
        assertEquals(0L, response.vehicles().total());
        assertEquals(0L, response.vehicles().active());
        assertEquals(0L, response.vehicles().underMaintenance());
        assertEquals(0L, response.vehicles().inactive());

        assertEquals(0L, response.documents().total());
        assertEquals(0L, response.documents().valid());
        assertEquals(0L, response.documents().expiringSoon());
        assertEquals(0L, response.documents().expired());
        assertEquals(0L, response.documents().unknown());

        assertEquals(0L, response.maintenance().totalRecords());
        assertEquals(BigDecimal.ZERO, response.maintenance().totalCost());
        assertEquals(0L, response.maintenance().currentMonthRecords());
        assertEquals(
                BigDecimal.ZERO,
                response.maintenance().currentMonthCost()
        );
    }

    @Test
    void getSummary_shouldUseConfiguredExpiryWarningDays() {

        // Arrange
        LocalDate today = LocalDate.now();
        LocalDate warningDate = today.plusDays(EXPIRY_WARNING_DAYS);

        when(vehicleRepository.count()).thenReturn(0L);
        when(vehicleRepository.countByStatus(VehicleStatus.ACTIVE))
                .thenReturn(0L);
        when(vehicleRepository.countByStatus(VehicleStatus.MAINTENANCE))
                .thenReturn(0L);
        when(vehicleRepository.countByStatus(VehicleStatus.INACTIVE))
                .thenReturn(0L);

        when(vehicleDocumentRepository.count()).thenReturn(0L);
        when(vehicleDocumentRepository.countByExpiryDateIsNull())
                .thenReturn(0L);
        when(vehicleDocumentRepository.countByExpiryDateBefore(today))
                .thenReturn(0L);
        when(vehicleDocumentRepository.countByExpiryDateBetween(
                today, warningDate))
                .thenReturn(0L);
        when(vehicleDocumentRepository.countByExpiryDateAfter(warningDate))
                .thenReturn(0L);

        when(vehicleMaintenanceRepository.count()).thenReturn(0L);
        when(vehicleMaintenanceRepository.sumAllCost())
                .thenReturn(BigDecimal.ZERO);
        when(vehicleMaintenanceRepository.countByServiceDateBetween(
                YearMonth.now().atDay(1),
                YearMonth.now().atEndOfMonth()))
                .thenReturn(0L);
        when(vehicleMaintenanceRepository.sumCostBetween(
                YearMonth.now().atDay(1),
                YearMonth.now().atEndOfMonth()))
                .thenReturn(BigDecimal.ZERO);

        // Act
        dashboardService.getSummary();

        // Assert
        verify(vehicleDocumentRepository)
                .countByExpiryDateBetween(today, warningDate);

        verify(vehicleDocumentRepository)
                .countByExpiryDateAfter(warningDate);
    }
}
package com.example.vms.persistence.specification;

import com.example.vms.model.enums.DriverStatus;
import com.example.vms.persistence.entity.DriverEntity;
import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class DriverSpecificationTest {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void withFilters_shouldApplyNameLicenseAndStatusPredicates() {
        Root<DriverEntity> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);

        Path<String> namePath = mock(Path.class);
        Path<String> licensePath = mock(Path.class);
        Path<DriverStatus> statusPath = mock(Path.class);
        Expression<String> loweredName = mock(Expression.class);
        Expression<String> loweredLicense = mock(Expression.class);
        Predicate namePredicate = mock(Predicate.class);
        Predicate licensePredicate = mock(Predicate.class);
        Predicate statusPredicate = mock(Predicate.class);
        Predicate combinedPredicate = mock(Predicate.class);

        when(root.<String>get("name")).thenReturn(namePath);
        when(root.<String>get("licenseNumber")).thenReturn(licensePath);
        when(root.<DriverStatus>get("status")).thenReturn(statusPath);
        when(builder.lower(namePath)).thenReturn(loweredName);
        when(builder.lower(licensePath)).thenReturn(loweredLicense);
        when(builder.like(loweredName, "%john%")).thenReturn(namePredicate);
        when(builder.like(loweredLicense, "%dl-1%")).thenReturn(licensePredicate);
        when(builder.equal(statusPath, DriverStatus.ACTIVE)).thenReturn(statusPredicate);
        when(builder.and(namePredicate, licensePredicate, statusPredicate))
                .thenReturn(combinedPredicate);

        Specification<DriverEntity> specification =
                DriverSpecification.withFilters(" John ", " DL-1 ", DriverStatus.ACTIVE);

        assertSame(combinedPredicate, specification.toPredicate(root, query, builder));

        verify(builder).like(loweredName, "%john%");
        verify(builder).like(loweredLicense, "%dl-1%");
        verify(builder).equal(statusPath, DriverStatus.ACTIVE);
    }

    @Test
    void withFilters_shouldReturnConjunctionWhenNoFiltersProvided() {
        Root<DriverEntity> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        Predicate conjunction = mock(Predicate.class);

        when(builder.and()).thenReturn(conjunction);

        Specification<DriverEntity> specification =
                DriverSpecification.withFilters(null, " ", null);

        assertSame(conjunction, specification.toPredicate(root, query, builder));

        verifyNoInteractions(root);
        verify(builder).and();
    }
}

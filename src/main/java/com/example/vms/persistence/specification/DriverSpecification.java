package com.example.vms.persistence.specification;

import com.example.vms.model.enums.DriverStatus;
import com.example.vms.persistence.entity.DriverEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Builds dynamic filtering specifications for drivers.
 */
public final class DriverSpecification {

    private DriverSpecification() {
    }

    public static Specification<DriverEntity> withFilters(
            String name,
            String licenseNumber,
            DriverStatus status
    ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (hasText(name)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        containsPattern(name)
                ));
            }

            if (hasText(licenseNumber)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("licenseNumber")),
                        containsPattern(licenseNumber)
                ));
            }

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String containsPattern(String value) {
        return "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
    }
}

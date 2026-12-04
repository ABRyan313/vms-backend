package com.example.vms.persistence.specification;

import com.example.vms.model.enums.VehicleStatus;
import com.example.vms.persistence.entity.VehicleEntity;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Provides dynamic filtering specifications for vehicles.
 */
public final class VehicleSpecification {
    private VehicleSpecification() {
    }

    /**
     * Builds a dynamic specification using the supplied optional filters.
     *
     * @param vehicleNumber vehicle number filter
     * @param brand vehicle brand filter
     * @param model vehicle model filter
     * @param status vehicle status filter
     * @return combined vehicle filtering specification
     */
    public static Specification<VehicleEntity> withFilters(
            String vehicleNumber,
            String brand,
            String model,
            VehicleStatus status
    ) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (hasText(vehicleNumber)) {
                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(
                                        root.<String>get("vehicleNumber")
                                ),
                                containsPattern(vehicleNumber)
                        )
                );
            }

            if (hasText(brand)) {
                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(
                                        root.<String>get("brand")
                                ),
                                containsPattern(brand)
                        )
                );
            }

            if (hasText(model)) {
                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(
                                        root.<String>get("model")
                                ),
                                containsPattern(model)
                        )
                );
            }

            if (status != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("status"),
                                status
                        )
                );
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String containsPattern(String value) {
        return "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
    }
}

package com.epam.rd.autocode.assessment.appliances.specification;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFilterDto;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Locale;

public final class ApplianceSpecification {

    private ApplianceSpecification() {
    }

    public static Specification<Appliance> fromFilter(ApplianceFilterDto filter) {
        if (filter == null) {
            return Specification.where(null);
        }
        return Specification.where(hasKeyword(filter.getQ()))
                .and(hasCategory(filter.getCategory()))
                .and(hasPowerType(filter.getPowerType()))
                .and(hasManufacturerId(filter.getManufacturerId()))
                .and(priceGreaterThanOrEqual(filter.getMinPrice()))
                .and(priceLessThanOrEqual(filter.getMaxPrice()));
    }

    public static Specification<Appliance> hasKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }
        String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), pattern),
                cb.like(cb.lower(root.get("model")), pattern),
                cb.like(cb.lower(root.get("characteristic")), pattern),
                cb.like(cb.lower(cb.coalesce(root.get("description"), "")), pattern),
                cb.like(cb.lower(root.join("manufacturer").get("name")), pattern)
        );
    }

    public static Specification<Appliance> hasCategory(Category category) {
        if (category == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("category"), category);
    }

    public static Specification<Appliance> hasPowerType(PowerType powerType) {
        if (powerType == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("powerType"), powerType);
    }

    public static Specification<Appliance> hasManufacturerId(Long manufacturerId) {
        if (manufacturerId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("manufacturer").get("id"), manufacturerId);
    }

    public static Specification<Appliance> priceGreaterThanOrEqual(BigDecimal minPrice) {
        if (minPrice == null) {
            return null;
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<Appliance> priceLessThanOrEqual(BigDecimal maxPrice) {
        if (maxPrice == null) {
            return null;
        }
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }
}

package com.productcatalog.domain.model;

import com.productcatalog.domain.service.ProductSearchQueryValidator;

public record Product(
        String id,
        String name,
        String nameKey,
        Category category,
        long priceCents,
        boolean active
) {
    public static Product create(String id, String name, Category category, long priceCents, boolean active) {
        return new Product(
                id,
                name,
                ProductSearchQueryValidator.normalizeNameKey(name),
                category,
                priceCents,
                active
        );
    }
}

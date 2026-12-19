package com.productcatalog.domain.model;

public record ProductSearchItem(
        String id,
        String name,
        Category category,
        long priceCents
) {
}

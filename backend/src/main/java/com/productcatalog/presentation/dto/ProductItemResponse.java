package com.productcatalog.presentation.dto;

import com.productcatalog.domain.model.Category;
import com.productcatalog.domain.model.ProductSearchItem;

public record ProductItemResponse(
        String id,
        String name,
        Category category,
        long priceCents
) {
    public static ProductItemResponse fromDomain(ProductSearchItem item) {
        return new ProductItemResponse(item.id(), item.name(), item.category(), item.priceCents());
    }
}

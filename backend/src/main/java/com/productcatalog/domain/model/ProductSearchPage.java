package com.productcatalog.domain.model;

import java.util.List;

public record ProductSearchPage(
        List<ProductSearchItem> items,
        int page,
        int size,
        long total,
        int totalPages
) {
}

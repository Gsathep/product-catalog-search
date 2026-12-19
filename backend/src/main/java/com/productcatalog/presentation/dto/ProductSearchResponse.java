package com.productcatalog.presentation.dto;

import com.productcatalog.domain.model.ProductSearchPage;

import java.util.List;

public record ProductSearchResponse(
        List<ProductItemResponse> items,
        int page,
        int size,
        long total,
        int totalPages
) {
    public static ProductSearchResponse fromDomain(ProductSearchPage searchPage) {
        List<ProductItemResponse> responseItems = searchPage.items().stream()
                .map(ProductItemResponse::fromDomain)
                .toList();
        return new ProductSearchResponse(
                responseItems,
                searchPage.page(),
                searchPage.size(),
                searchPage.total(),
                searchPage.totalPages()
        );
    }
}

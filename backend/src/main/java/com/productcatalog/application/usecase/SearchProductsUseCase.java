package com.productcatalog.application.usecase;

import com.productcatalog.domain.model.ProductSearchPage;
import com.productcatalog.domain.model.SearchQueryCriteria;
import com.productcatalog.domain.port.ProductSearchPort;
import com.productcatalog.domain.port.ProductSearchPort.SearchResultSlice;
import com.productcatalog.domain.service.ProductSearchQueryValidator;

public class SearchProductsUseCase {

    private final ProductSearchPort productSearchPort;

    public SearchProductsUseCase(ProductSearchPort productSearchPort) {
        this.productSearchPort = productSearchPort;
    }

    public ProductSearchPage execute(String rawQuery, String rawCategory, String rawPage, String rawSize) {
        SearchQueryCriteria criteria = ProductSearchQueryValidator.validateAndNormalize(
                rawQuery,
                rawCategory,
                rawPage,
                rawSize
        );
        SearchResultSlice slice = productSearchPort.searchActiveProducts(criteria);
        int totalPages = ProductSearchQueryValidator.calculateTotalPages(slice.total(), criteria.size());

        return new ProductSearchPage(
                slice.items(),
                criteria.page(),
                criteria.size(),
                slice.total(),
                totalPages
        );
    }
}

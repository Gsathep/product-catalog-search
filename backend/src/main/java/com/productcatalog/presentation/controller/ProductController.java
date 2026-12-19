package com.productcatalog.presentation.controller;

import com.productcatalog.application.usecase.SearchProductsUseCase;
import com.productcatalog.domain.model.ProductSearchPage;
import com.productcatalog.presentation.dto.ProductSearchResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final SearchProductsUseCase searchProductsUseCase;

    public ProductController(SearchProductsUseCase searchProductsUseCase) {
        this.searchProductsUseCase = searchProductsUseCase;
    }

    @GetMapping("/search")
    public ProductSearchResponse search(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "page", required = false) String page,
            @RequestParam(name = "size", required = false) String size
    ) {
        ProductSearchPage result = searchProductsUseCase.execute(q, category, page, size);
        return ProductSearchResponse.fromDomain(result);
    }
}

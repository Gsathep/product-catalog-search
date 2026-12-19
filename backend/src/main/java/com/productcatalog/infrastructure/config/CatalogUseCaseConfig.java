package com.productcatalog.infrastructure.config;

import com.productcatalog.application.usecase.SearchProductsUseCase;
import com.productcatalog.application.usecase.SeedProductsUseCase;
import com.productcatalog.domain.port.ProductCatalogPort;
import com.productcatalog.domain.port.ProductSearchPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CatalogUseCaseConfig {

    @Bean
    public SearchProductsUseCase searchProductsUseCase(ProductSearchPort productSearchPort) {
        return new SearchProductsUseCase(productSearchPort);
    }

    @Bean
    public SeedProductsUseCase seedProductsUseCase(ProductCatalogPort productCatalogPort) {
        return new SeedProductsUseCase(productCatalogPort);
    }
}

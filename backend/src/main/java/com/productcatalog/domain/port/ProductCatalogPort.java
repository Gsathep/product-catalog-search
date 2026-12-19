package com.productcatalog.domain.port;

import com.productcatalog.domain.model.Product;

import java.util.List;

public interface ProductCatalogPort {

    long count();

    boolean existsById(String id);

    void insertBatch(List<Product> products);

    void saveAll(List<Product> products);

    void deleteAll();
}

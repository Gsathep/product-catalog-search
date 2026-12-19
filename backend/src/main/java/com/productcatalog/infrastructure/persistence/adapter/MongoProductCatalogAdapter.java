package com.productcatalog.infrastructure.persistence.adapter;

import com.productcatalog.domain.model.Product;
import com.productcatalog.domain.port.ProductCatalogPort;
import com.productcatalog.infrastructure.persistence.document.ProductDocument;
import com.productcatalog.infrastructure.persistence.repository.SpringDataProductRepository;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MongoProductCatalogAdapter implements ProductCatalogPort {

    private final SpringDataProductRepository springDataRepository;
    private final MongoTemplate mongoTemplate;

    public MongoProductCatalogAdapter(
            SpringDataProductRepository springDataRepository,
            MongoTemplate mongoTemplate
    ) {
        this.springDataRepository = springDataRepository;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public long count() {
        return springDataRepository.count();
    }

    @Override
    public boolean existsById(String id) {
        return springDataRepository.existsById(id);
    }

    @Override
    public void insertBatch(List<Product> products) {
        List<ProductDocument> documents = products.stream()
                .map(ProductDocument::fromDomain)
                .toList();
        mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ProductDocument.class)
                .insert(documents)
                .execute();
    }

    @Override
    public void saveAll(List<Product> products) {
        List<ProductDocument> documents = products.stream()
                .map(ProductDocument::fromDomain)
                .toList();
        springDataRepository.saveAll(documents);
    }

    @Override
    public void deleteAll() {
        springDataRepository.deleteAll();
    }
}

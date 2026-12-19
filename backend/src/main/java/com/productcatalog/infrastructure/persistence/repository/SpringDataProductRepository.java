package com.productcatalog.infrastructure.persistence.repository;

import com.productcatalog.infrastructure.persistence.document.ProductDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SpringDataProductRepository extends MongoRepository<ProductDocument, String> {
}

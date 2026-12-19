package com.productcatalog.infrastructure.config;

import com.productcatalog.infrastructure.persistence.document.ProductDocument;
import jakarta.annotation.PostConstruct;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.stereotype.Component;

@Component
public class MongoIndexConfig {

    public static final String IDX_ACTIVE_NAMEKEY_ID = "idx_active_nameKey_id";
    public static final String IDX_ACTIVE_CATEGORY_NAMEKEY_ID = "idx_active_category_nameKey_id";

    private final MongoTemplate mongoTemplate;

    public MongoIndexConfig(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    // Ensure required search indexes exist even if auto-index-creation is disabled.
    @PostConstruct
    public void ensureProductIndexes() {
        IndexOperations indexOps = mongoTemplate.indexOps(ProductDocument.class);

        indexOps.ensureIndex(new Index()
                .on("active", Sort.Direction.ASC)
                .on("nameKey", Sort.Direction.ASC)
                .on("_id", Sort.Direction.ASC)
                .named(IDX_ACTIVE_NAMEKEY_ID));

        indexOps.ensureIndex(new Index()
                .on("active", Sort.Direction.ASC)
                .on("category", Sort.Direction.ASC)
                .on("nameKey", Sort.Direction.ASC)
                .on("_id", Sort.Direction.ASC)
                .named(IDX_ACTIVE_CATEGORY_NAMEKEY_ID));
    }
}

package com.productcatalog.infrastructure.seed;

import com.productcatalog.application.usecase.SeedProductsUseCase;
import com.productcatalog.application.usecase.SeedProductsUseCase.SeedSummary;
import com.productcatalog.infrastructure.config.MongoIndexConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class ProductDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ProductDataInitializer.class);

    private final SeedProductsUseCase seedProductsUseCase;
    private final MongoIndexConfig mongoIndexConfig;
    private final int generatedCount;

    public ProductDataInitializer(
            SeedProductsUseCase seedProductsUseCase,
            MongoIndexConfig mongoIndexConfig,
            @Value("${app.seed.generated-count:50000}") int generatedCount
    ) {
        this.seedProductsUseCase = seedProductsUseCase;
        this.mongoIndexConfig = mongoIndexConfig;
        this.generatedCount = generatedCount;
    }

    @Override
    public void run(ApplicationArguments args) {
        mongoIndexConfig.ensureProductIndexes();
        SeedSummary summary = seedProductsUseCase.seedIfEmpty(generatedCount);
        if (summary.alreadyPopulated()) {
            if (summary.fixturesInserted() > 0) {
                log.info("Inserted {} missing default fixture(s)", summary.fixturesInserted());
            }
            return;
        }
        log.info("Seeded {} default fixtures and {} generated items (total: {})",
                summary.fixturesInserted(), summary.generatedInserted(), summary.totalCount());
    }
}

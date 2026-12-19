package com.productcatalog.application.usecase;

import com.productcatalog.domain.model.Category;
import com.productcatalog.domain.model.Product;
import com.productcatalog.domain.port.ProductCatalogPort;

import java.util.ArrayList;
import java.util.List;

public class SeedProductsUseCase {

    private static final int BATCH_SIZE = 5000;
    private static final long BASE_PRICE_CENTS = 500L;
    private static final int PRICE_VARIATION_STEPS = 250;
    private static final long PRICE_STEP_CENTS = 50L;

    private final ProductCatalogPort productCatalogPort;

    public SeedProductsUseCase(ProductCatalogPort productCatalogPort) {
        this.productCatalogPort = productCatalogPort;
    }

    public SeedSummary seedIfEmpty(int generatedCount) {
        int safeCount = Math.max(0, generatedCount);

        if (productCatalogPort.count() > 0) {
            int insertedMissing = ensureDefaultFixturesPresent();
            return new SeedSummary(insertedMissing, 0, productCatalogPort.count(), true);
        }

        List<Product> fixtures = defaultFixtures();
        productCatalogPort.insertBatch(fixtures);

        if (safeCount > 0) {
            seedGeneratedItems(safeCount);
        }

        return new SeedSummary(fixtures.size(), safeCount, productCatalogPort.count(), false);
    }

    public static List<Product> defaultFixtures() {
        return List.of(
                Product.create("FIX-001", "Alpha Drill", Category.TOOLS, 10000L, true),
                Product.create("FIX-002", "Alpha Drill", Category.TOOLS, 12000L, true),
                Product.create("FIX-003", "Alpha Driver", Category.TOOLS, 8500L, true),
                Product.create("FIX-004", "Alpha Hidden", Category.TOOLS, 9900L, false),
                Product.create("FIX-005", "A+B Adapter", Category.ELECTRONICS, 1500L, true),
                Product.create("FIX-006", "AB Adapter", Category.ELECTRONICS, 1400L, true),
                Product.create("FIX-007", "Alpha Notebook", Category.OFFICE, 650L, true)
        );
    }

    private int ensureDefaultFixturesPresent() {
        List<Product> missing = new ArrayList<>();
        for (Product fixture : defaultFixtures()) {
            if (!productCatalogPort.existsById(fixture.id())) {
                missing.add(fixture);
            }
        }
        if (!missing.isEmpty()) {
            productCatalogPort.saveAll(missing);
        }
        return missing.size();
    }

    private void seedGeneratedItems(int count) {
        Category[] categories = Category.values();
        List<Product> batch = new ArrayList<>(BATCH_SIZE);

        for (int i = 1; i <= count; i++) {
            Category category = categories[(i - 1) % categories.length];
            String id = String.format("ITEM-%05d", i);
            // Generated names deliberately start with "Item" so fixture prefix queries stay isolated.
            String name = switch (category) {
                case TOOLS -> String.format("Item %05d Workshop Wrench", i);
                case OFFICE -> String.format("Item %05d Desk Organizer", i);
                case ELECTRONICS -> String.format("Item %05d Power Cable", i);
            };
            long priceCents = BASE_PRICE_CENTS + ((i % PRICE_VARIATION_STEPS) * PRICE_STEP_CENTS);
            batch.add(Product.create(id, name, category, priceCents, true));

            if (batch.size() == BATCH_SIZE) {
                productCatalogPort.insertBatch(batch);
                batch.clear();
            }
        }

        if (!batch.isEmpty()) {
            productCatalogPort.insertBatch(batch);
        }
    }

    public record SeedSummary(int fixturesInserted, int generatedInserted, long totalCount, boolean alreadyPopulated) {
    }
}

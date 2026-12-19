package com.productcatalog.integration;

import com.productcatalog.application.usecase.SeedProductsUseCase;
import com.productcatalog.domain.model.Category;
import com.productcatalog.domain.model.Product;
import com.productcatalog.domain.port.ProductCatalogPort;
import com.productcatalog.infrastructure.config.MongoIndexConfig;
import com.productcatalog.infrastructure.persistence.document.ProductDocument;
import org.bson.Document;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MongoDBContainer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductSearchIntegrationTest {

    private static MongoDBContainer mongoContainer;

    @DynamicPropertySource
    static void configureMongoProperties(DynamicPropertyRegistry registry) {
        String externalUri = System.getProperty("mongodb.test.uri");
        if (externalUri == null || externalUri.isBlank()) {
            externalUri = System.getenv("MONGODB_TEST_URI");
        }
        if (externalUri != null && !externalUri.isBlank()) {
            String uri = externalUri;
            registry.add("spring.data.mongodb.uri", () -> uri);
            return;
        }
        if (mongoContainer == null) {
            mongoContainer = new MongoDBContainer("mongo:7.0");
            mongoContainer.start();
        }
        registry.add("spring.data.mongodb.uri", mongoContainer::getReplicaSetUrl);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductCatalogPort productCatalogPort;

    @Autowired
    private SeedProductsUseCase seedProductsUseCase;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private MongoIndexConfig mongoIndexConfig;

    @BeforeEach
    void setUpFixtures() {
        productCatalogPort.deleteAll();
        mongoIndexConfig.ensureProductIndexes();
        productCatalogPort.saveAll(SeedProductsUseCase.defaultFixtures());
    }

    @AfterEach
    void cleanUp() {
        productCatalogPort.deleteAll();
    }

    @Test
    void alphaInToolsReturnsActiveFixturesSortedByNameKeyThenIdExcludingFix004() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", " ALPHA ")
                        .param("category", "TOOLS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.items.length()").value(3))
                .andExpect(jsonPath("$.items[0].id").value("FIX-001"))
                .andExpect(jsonPath("$.items[0].priceCents").value(10000))
                .andExpect(jsonPath("$.items[1].id").value("FIX-002"))
                .andExpect(jsonPath("$.items[1].priceCents").value(12000))
                .andExpect(jsonPath("$.items[2].id").value("FIX-003"))
                .andExpect(jsonPath("$.items[0].active").doesNotExist())
                .andExpect(jsonPath("$.items[0].nameKey").doesNotExist());
    }

    @Test
    void tieBreakerOrdersIdenticalNamesByIdAscending() throws Exception {
        productCatalogPort.saveAll(List.of(Product.create("FIX-000", "Alpha Drill", Category.TOOLS, 9500L, true)));

        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha drill")
                        .param("category", "TOOLS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.items[0].id").value("FIX-000"))
                .andExpect(jsonPath("$.items[1].id").value("FIX-001"))
                .andExpect(jsonPath("$.items[2].id").value("FIX-002"));
    }

    @Test
    void regexCharactersAreTreatedLiterally() throws Exception {
        mockMvc.perform(get("/api/products/search").param("q", "A+B"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id").value("FIX-005"));

        mockMvc.perform(get("/api/products/search").param("q", ".*"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.items.length()").value(0));

        productCatalogPort.saveAll(List.of(
                Product.create("FIX-REGEX", ".* Literal Cable", Category.ELECTRONICS, 2500L, true)
        ));

        mockMvc.perform(get("/api/products/search").param("q", ".*"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].id").value("FIX-REGEX"));
    }

    @Test
    void categoryAndPrefixCombineAndRejectInvalidCategory() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "OFFICE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].id").value("FIX-007"));

        mockMvc.perform(get("/api/products/search")
                        .param("category", "TO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void paginatesInMongoAndReturnsEmptyItemsForOutOfRangePage() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].id").value("FIX-001"))
                .andExpect(jsonPath("$.items[1].id").value("FIX-002"));

        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id").value("FIX-003"));

        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS")
                        .param("page", "2")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.items.length()").value(0));
    }

    @Test
    void compoundIndexesExistAndSearchUsesIndexScan() {
        List<IndexInfo> indexes = mongoTemplate.indexOps(ProductDocument.class).getIndexInfo();
        assertThat(indexes).extracting(IndexInfo::getName)
                .contains(MongoIndexConfig.IDX_ACTIVE_NAMEKEY_ID, MongoIndexConfig.IDX_ACTIVE_CATEGORY_NAMEKEY_ID);

        Document explainCmd = new Document("explain", new Document("find", "products")
                .append("filter", new Document("active", true)
                        .append("category", "TOOLS")
                        .append("nameKey", new Document("$gte", "alpha").append("$lt", "alphb")))
                .append("sort", new Document("nameKey", 1).append("_id", 1))
                .append("limit", 20))
                .append("verbosity", "queryPlanner");

        Document explainResult = mongoTemplate.getDb().runCommand(explainCmd);
        String winningPlanJson = explainResult.toJson();
        assertThat(winningPlanJson).contains("IXSCAN");
        assertThat(winningPlanJson).doesNotContain("\"stage\":\"COLLSCAN\"");
    }

    @Test
    void seederPopulatesFixturesAndGeneratedItemsIdempotently() {
        productCatalogPort.deleteAll();

        seedProductsUseCase.seedIfEmpty(25);
        assertThat(productCatalogPort.count()).isEqualTo(32);

        // Re-running seeder when catalog is already populated does not duplicate rows.
        seedProductsUseCase.seedIfEmpty(25);
        assertThat(productCatalogPort.count()).isEqualTo(32);
    }
}

package com.productcatalog.infrastructure.persistence.document;

import com.productcatalog.domain.model.Category;
import com.productcatalog.domain.model.Product;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "products")
@CompoundIndexes({
        @CompoundIndex(
                name = "idx_active_nameKey_id",
                def = "{'active': 1, 'nameKey': 1, '_id': 1}"
        ),
        @CompoundIndex(
                name = "idx_active_category_nameKey_id",
                def = "{'active': 1, 'category': 1, 'nameKey': 1, '_id': 1}"
        )
})
public class ProductDocument {

    @Id
    private String id;
    private String name;
    private String nameKey;
    private Category category;
    private long priceCents;
    private boolean active;

    public ProductDocument() {
    }

    public ProductDocument(String id, String name, String nameKey, Category category, long priceCents, boolean active) {
        this.id = id;
        this.name = name;
        this.nameKey = nameKey;
        this.category = category;
        this.priceCents = priceCents;
        this.active = active;
    }

    public static ProductDocument fromDomain(Product product) {
        return new ProductDocument(
                product.id(),
                product.name(),
                product.nameKey(),
                product.category(),
                product.priceCents(),
                product.active()
        );
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNameKey() {
        return nameKey;
    }

    public void setNameKey(String nameKey) {
        this.nameKey = nameKey;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public long getPriceCents() {
        return priceCents;
    }

    public void setPriceCents(long priceCents) {
        this.priceCents = priceCents;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

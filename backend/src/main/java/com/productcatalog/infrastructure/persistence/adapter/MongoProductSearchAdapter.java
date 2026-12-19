package com.productcatalog.infrastructure.persistence.adapter;

import com.productcatalog.domain.model.ProductSearchItem;
import com.productcatalog.domain.model.SearchQueryCriteria;
import com.productcatalog.domain.port.ProductSearchPort;
import com.productcatalog.domain.service.ProductSearchQueryValidator;
import com.productcatalog.infrastructure.persistence.document.ProductDocument;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MongoProductSearchAdapter implements ProductSearchPort {

    // Include _id as a deterministic tie-breaker when multiple products share the same nameKey.
    private static final Sort DETERMINISTIC_SORT = Sort.by(
            Sort.Order.asc("nameKey"),
            Sort.Order.asc("_id")
    );

    private final MongoTemplate mongoTemplate;

    public MongoProductSearchAdapter(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public SearchResultSlice searchActiveProducts(SearchQueryCriteria criteria) {
        Criteria filterCriteria = buildFilterCriteria(criteria);

        long total = mongoTemplate.count(new Query(filterCriteria), ProductDocument.class);
        long offset = (long) criteria.page() * criteria.size();
        if (total == 0 || offset >= total) {
            return new SearchResultSlice(List.of(), total);
        }

        Query pageQuery = new Query(filterCriteria)
                .with(DETERMINISTIC_SORT)
                .skip(offset)
                .limit(criteria.size());
        pageQuery.fields().include("_id", "name", "category", "priceCents");

        List<ProductSearchItem> items = mongoTemplate.find(pageQuery, ProductDocument.class)
                .stream()
                .map(doc -> new ProductSearchItem(
                        doc.getId(),
                        doc.getName(),
                        doc.getCategory(),
                        doc.getPriceCents()
                ))
                .toList();

        return new SearchResultSlice(items, total);
    }

    Criteria buildFilterCriteria(SearchQueryCriteria criteria) {
        Criteria filter = Criteria.where("active").is(true);

        if (criteria.category().isPresent()) {
            filter = filter.and("category").is(criteria.category().get());
        }

        if (criteria.namePrefix().isPresent()) {
            // Range bounds match literal prefixes without building regexes from user input.
            String prefix = criteria.namePrefix().get();
            Optional<String> upperBound = ProductSearchQueryValidator.prefixUpperBound(prefix);
            if (upperBound.isPresent()) {
                filter = filter.and("nameKey").gte(prefix).lt(upperBound.get());
            } else {
                filter = filter.and("nameKey").gte(prefix);
            }
        }

        return filter;
    }
}

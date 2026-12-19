package com.productcatalog.domain.model;

import java.util.Optional;

public record SearchQueryCriteria(
        Optional<String> namePrefix,
        Optional<Category> category,
        int page,
        int size
) {
}

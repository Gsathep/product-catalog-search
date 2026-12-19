package com.productcatalog.domain.port;

import com.productcatalog.domain.model.ProductSearchItem;
import com.productcatalog.domain.model.SearchQueryCriteria;

import java.util.List;

public interface ProductSearchPort {

    SearchResultSlice searchActiveProducts(SearchQueryCriteria criteria);

    record SearchResultSlice(List<ProductSearchItem> items, long total) {
    }
}

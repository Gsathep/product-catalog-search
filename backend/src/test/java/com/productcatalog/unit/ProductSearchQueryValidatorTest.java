package com.productcatalog.unit;

import com.productcatalog.domain.exception.SearchValidationException;
import com.productcatalog.domain.model.Category;
import com.productcatalog.domain.model.SearchQueryCriteria;
import com.productcatalog.domain.service.ProductSearchQueryValidator;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductSearchQueryValidatorTest {

    @Test
    void normalizesQueryWithTrimAndLocaleRootLowercase() {
        Locale previousDefault = Locale.getDefault();
        try {
            // Turkish default locale would lowercase 'I' to dotless 'ı' if Locale.ROOT were forgotten.
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            SearchQueryCriteria criteria = ProductSearchQueryValidator.validateAndNormalize(
                    "  ALPHA ITEM  ", null, null, null
            );
            assertThat(criteria.namePrefix()).contains("alpha item");
            assertThat(criteria.category()).isEmpty();
            assertThat(criteria.page()).isZero();
            assertThat(criteria.size()).isEqualTo(20);
        } finally {
            Locale.setDefault(previousDefault);
        }
    }

    @Test
    void preservesRegexMetacharactersLiterally() {
        SearchQueryCriteria wildcard = ProductSearchQueryValidator.validateAndNormalize(".*", null, null, null);
        SearchQueryCriteria plus = ProductSearchQueryValidator.validateAndNormalize(" A+B ", null, null, null);
        SearchQueryCriteria brackets = ProductSearchQueryValidator.validateAndNormalize("[a-z]+(1)?", null, null, null);

        assertThat(wildcard.namePrefix()).contains(".*");
        assertThat(plus.namePrefix()).contains("a+b");
        assertThat(brackets.namePrefix()).contains("[a-z]+(1)?");
    }

    @Test
    void blankQueryMatchesAllActiveProducts() {
        SearchQueryCriteria blank = ProductSearchQueryValidator.validateAndNormalize("   ", "", "", "");
        assertThat(blank.namePrefix()).isEmpty();
        assertThat(blank.category()).isEmpty();
        assertThat(blank.page()).isZero();
        assertThat(blank.size()).isEqualTo(20);
    }

    @Test
    void validatesQueryMaxLengthAfterTrimming() {
        String exactly80WithWhitespace = "  " + "a".repeat(80) + "  ";
        SearchQueryCriteria valid = ProductSearchQueryValidator.validateAndNormalize(
                exactly80WithWhitespace, null, null, null
        );
        assertThat(valid.namePrefix()).contains("a".repeat(80));

        String over80 = "a".repeat(81);
        assertThatThrownBy(() -> ProductSearchQueryValidator.validateAndNormalize(over80, null, null, null))
                .isInstanceOf(SearchValidationException.class)
                .satisfies(ex -> {
                    SearchValidationException sve = (SearchValidationException) ex;
                    assertThat(sve.getFieldErrors()).extracting("field").containsExactly("q");
                });
    }

    @Test
    void validatesCaseSensitiveCategory() {
        SearchQueryCriteria tools = ProductSearchQueryValidator.validateAndNormalize(null, " TOOLS ", null, null);
        assertThat(tools.category()).contains(Category.TOOLS);

        assertThatThrownBy(() -> ProductSearchQueryValidator.validateAndNormalize(null, "tools", null, null))
                .isInstanceOf(SearchValidationException.class);
        assertThatThrownBy(() -> ProductSearchQueryValidator.validateAndNormalize(null, "TO", null, null))
                .isInstanceOf(SearchValidationException.class);
    }

    @Test
    void validatesPageAndSizeBoundsAndNumericFormat() {
        SearchQueryCriteria upperBounds = ProductSearchQueryValidator.validateAndNormalize(null, null, "1000", "100");
        assertThat(upperBounds.page()).isEqualTo(1000);
        assertThat(upperBounds.size()).isEqualTo(100);

        SearchQueryCriteria minSize = ProductSearchQueryValidator.validateAndNormalize(null, null, "0", "1");
        assertThat(minSize.page()).isZero();
        assertThat(minSize.size()).isEqualTo(1);

        assertThatThrownBy(() -> ProductSearchQueryValidator.validateAndNormalize(null, null, "-1", "20"))
                .isInstanceOf(SearchValidationException.class);
        assertThatThrownBy(() -> ProductSearchQueryValidator.validateAndNormalize(null, null, "1001", "20"))
                .isInstanceOf(SearchValidationException.class);
        assertThatThrownBy(() -> ProductSearchQueryValidator.validateAndNormalize(null, null, "0", "0"))
                .isInstanceOf(SearchValidationException.class);
        assertThatThrownBy(() -> ProductSearchQueryValidator.validateAndNormalize(null, null, "0", "101"))
                .isInstanceOf(SearchValidationException.class);
        assertThatThrownBy(() -> ProductSearchQueryValidator.validateAndNormalize(null, null, "0", "abc"))
                .isInstanceOf(SearchValidationException.class);
        assertThatThrownBy(() -> ProductSearchQueryValidator.validateAndNormalize(null, null, "1.5", "20"))
                .isInstanceOf(SearchValidationException.class);
    }

    @Test
    void calculatesTotalPagesIncludingZeroAndExactMultiples() {
        assertThat(ProductSearchQueryValidator.calculateTotalPages(0, 20)).isZero();
        assertThat(ProductSearchQueryValidator.calculateTotalPages(3, 2)).isEqualTo(2);
        assertThat(ProductSearchQueryValidator.calculateTotalPages(40, 20)).isEqualTo(2);
        assertThat(ProductSearchQueryValidator.calculateTotalPages(41, 20)).isEqualTo(3);
    }

    @Test
    void computesPrefixUpperBoundsSafely() {
        assertThat(ProductSearchQueryValidator.prefixUpperBound("alpha")).contains("alphb");
        assertThat(ProductSearchQueryValidator.prefixUpperBound("a+b")).contains("a+c");
        assertThat(ProductSearchQueryValidator.prefixUpperBound(".*")).contains(".+");
        assertThat(ProductSearchQueryValidator.prefixUpperBound("a\uD7FF")).contains("a\uE000");
        assertThat(ProductSearchQueryValidator.prefixUpperBound("")).isEmpty();
        assertThat(ProductSearchQueryValidator.prefixUpperBound(new String(Character.toChars(Character.MAX_CODE_POINT))))
                .isEqualTo(Optional.empty());
    }
}

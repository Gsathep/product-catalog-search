package com.productcatalog.domain.service;

import com.productcatalog.domain.exception.SearchValidationException;
import com.productcatalog.domain.model.Category;
import com.productcatalog.domain.model.FieldValidationError;
import com.productcatalog.domain.model.SearchQueryCriteria;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class ProductSearchQueryValidator {

    public static final int MAX_QUERY_LENGTH = 80;
    public static final int DEFAULT_PAGE = 0;
    public static final int MIN_PAGE = 0;
    public static final int MAX_PAGE = 1000;
    public static final int DEFAULT_SIZE = 20;
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 100;

    private static final int LAST_BMP_BEFORE_SURROGATES = 0xD7FF;
    private static final int FIRST_BMP_AFTER_SURROGATES = 0xE000;

    private ProductSearchQueryValidator() {
    }

    public static String normalizeNameKey(String name) {
        if (name == null) {
            return "";
        }
        // Locale.ROOT prevents locale-specific case folding such as Turkish 'I' -> 'ı'.
        return name.trim().toLowerCase(Locale.ROOT);
    }

    public static SearchQueryCriteria validateAndNormalize(
            String rawQuery,
            String rawCategory,
            String rawPage,
            String rawSize
    ) {
        List<FieldValidationError> errors = new ArrayList<>();

        Optional<String> normalizedQuery = validateQuery(rawQuery, errors);
        Optional<Category> category = validateCategory(rawCategory, errors);
        int page = validateBoundedInt(rawPage, "page", DEFAULT_PAGE, MIN_PAGE, MAX_PAGE, errors);
        int size = validateBoundedInt(rawSize, "size", DEFAULT_SIZE, MIN_SIZE, MAX_SIZE, errors);

        if (!errors.isEmpty()) {
            throw new SearchValidationException("Invalid search parameters", errors);
        }

        return new SearchQueryCriteria(normalizedQuery, category, page, size);
    }

    public static int calculateTotalPages(long total, int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("size must be positive");
        }
        if (total <= 0) {
            return 0;
        }
        return (int) ((total + size - 1) / size);
    }

    // Computes an exclusive upper bound for a lexicographical range query so regex
    // metacharacters are matched literally and MongoDB can use tight index bounds.
    public static Optional<String> prefixUpperBound(String prefix) {
        if (prefix == null || prefix.isEmpty()) {
            return Optional.empty();
        }
        int offset = prefix.length();
        while (offset > 0) {
            int codePoint = prefix.codePointBefore(offset);
            int charCount = Character.charCount(codePoint);
            offset -= charCount;
            if (codePoint < Character.MAX_CODE_POINT) {
                // Skip UTF-16 surrogates so the bound remains a valid Unicode scalar value.
                int nextCodePoint = (codePoint == LAST_BMP_BEFORE_SURROGATES)
                        ? FIRST_BMP_AFTER_SURROGATES
                        : codePoint + 1;
                return Optional.of(prefix.substring(0, offset) + new String(Character.toChars(nextCodePoint)));
            }
        }
        return Optional.empty();
    }

    private static Optional<String> validateQuery(String rawQuery, List<FieldValidationError> errors) {
        if (rawQuery == null) {
            return Optional.empty();
        }
        String trimmed = rawQuery.trim();
        if (trimmed.isEmpty()) {
            return Optional.empty();
        }
        if (trimmed.length() > MAX_QUERY_LENGTH) {
            errors.add(new FieldValidationError(
                    "q",
                    "Query must be at most " + MAX_QUERY_LENGTH + " characters after trimming"
            ));
            return Optional.empty();
        }
        return Optional.of(trimmed.toLowerCase(Locale.ROOT));
    }

    private static Optional<Category> validateCategory(String rawCategory, List<FieldValidationError> errors) {
        if (rawCategory == null) {
            return Optional.empty();
        }
        String trimmed = rawCategory.trim();
        if (trimmed.isEmpty()) {
            return Optional.empty();
        }
        for (Category candidate : Category.values()) {
            if (candidate.name().equals(trimmed)) {
                return Optional.of(candidate);
            }
        }
        errors.add(new FieldValidationError(
                "category",
                "Category must be one of TOOLS, OFFICE, ELECTRONICS (case-sensitive)"
        ));
        return Optional.empty();
    }

    private static int validateBoundedInt(
            String rawValue,
            String fieldName,
            int defaultValue,
            int min,
            int max,
            List<FieldValidationError> errors
    ) {
        if (rawValue == null || rawValue.isEmpty()) {
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(rawValue);
            if (parsed < min || parsed > max) {
                errors.add(new FieldValidationError(
                        fieldName,
                        fieldName + " must be an integer between " + min + " and " + max + " inclusive"
                ));
                return defaultValue;
            }
            return parsed;
        } catch (NumberFormatException ex) {
            errors.add(new FieldValidationError(
                    fieldName,
                    fieldName + " must be a valid integer between " + min + " and " + max + " inclusive"
            ));
            return defaultValue;
        }
    }
}

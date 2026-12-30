package com.alumni.common.util;

import com.alumni.common.exception.BusinessRuleException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Shared pagination and sort-allowlist validation helpers.
 */
public final class PaginationUtils {

    public static final int MAX_PAGE_SIZE = 100;

    private PaginationUtils() {
    }

    public static Map<Long, Long> toCountMap(List<Object[]> groupedRows) {
        return groupedRows.stream().collect(Collectors.toMap(row -> (Long) row[0], row -> (Long) row[1]));
    }

    public static Pageable buildPageable(int page, int size, Sort sort) {
        if (page < 0) {
            throw new BusinessRuleException("Page index must not be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BusinessRuleException("Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
        return PageRequest.of(page, size, sort);
    }

    public static Pageable buildPageable(int page, int size, String sortBy, String sortDir, String defaultSortBy,
            Set<String> allowedSortFields) {
        String resolvedField = (sortBy == null || sortBy.isBlank()) ? defaultSortBy : sortBy.trim();
        if (!allowedSortFields.contains(resolvedField)) {
            throw new BusinessRuleException(
                    "Invalid sortBy field '" + resolvedField + "'. Allowed fields: " + allowedSortFields);
        }

        Sort.Direction direction;
        if (sortDir == null || sortDir.isBlank()) {
            direction = Sort.Direction.ASC;
        } else if ("ASC".equalsIgnoreCase(sortDir.trim())) {
            direction = Sort.Direction.ASC;
        } else if ("DESC".equalsIgnoreCase(sortDir.trim())) {
            direction = Sort.Direction.DESC;
        } else {
            throw new BusinessRuleException("Invalid sortDir '" + sortDir + "'. Allowed values: ASC, DESC");
        }

        return buildPageable(page, size, Sort.by(direction, resolvedField));
    }

    public static Pageable buildDescDefaultPageable(int page, int size, String sortBy, String sortDir,
            String defaultSortBy, Set<String> allowedSortFields) {
        String resolvedDir = (sortDir == null || sortDir.isBlank()) ? "DESC" : sortDir;
        return buildPageable(page, size, sortBy, resolvedDir, defaultSortBy, allowedSortFields);
    }
}

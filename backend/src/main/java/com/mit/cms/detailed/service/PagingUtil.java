package com.mit.cms.detailed.service;

import com.mit.cms.dto.PagedResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PagingUtil {
    private PagingUtil() {}

    public static Pageable buildPageable(int page, int size, String sortBy, String direction) {
        int p = Math.max(0, page);
        int s = (size <= 0) ? 10 : Math.min(size, 200);
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String safeSort = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        return PageRequest.of(p, s, Sort.by(dir, safeSort));
    }

    public static <T> PagedResponse<T> toPaged(Page<T> page) {
        return new PagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getTotalPages(),
                page.getTotalElements(),
                page.getSize()
        );
    }
}

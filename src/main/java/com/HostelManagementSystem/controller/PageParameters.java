package com.HostelManagementSystem.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

final class PageParameters {
    private PageParameters() {}
    static Pageable of(int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("Invalid page or size");
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
    }
}

package com.fmi.cooking.recipes.util;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.fmi.cooking.recipes.dto.PaginatedResponse;

@Component
public class PaginationUtil {
  public <T> PaginatedResponse<T> buildPaginatedResponse(Page<T> page) {
    return new PaginatedResponse<>(page.getContent(), page.getNumber(), page.getTotalPages(), page.getTotalElements(), page.getSize(), page.hasNext(), page.hasPrevious());
  }
}

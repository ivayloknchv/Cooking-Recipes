package com.fmi.cooking.recipes.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import com.fmi.cooking.recipes.dto.PaginatedResponse;
import com.fmi.cooking.recipes.dto.UserResponse;

@ExtendWith(MockitoExtension.class)
class PaginationUtilTest {

  private final PaginationUtil paginationUtil = new PaginationUtil();
  @Mock
  private Page<UserResponse> pageMock;
  @Mock
  private UserResponse userResponseMock1;
  @Mock
  private UserResponse userResponseMock2;

  @Test
  void testBuildPaginatedResponse() {
    when(pageMock.getContent()).thenReturn(List.of(userResponseMock1, userResponseMock2));
    when(pageMock.getNumber()).thenReturn(0);
    when(pageMock.getTotalPages()).thenReturn(10);
    when(pageMock.getTotalElements()).thenReturn(20L);
    when(pageMock.getSize()).thenReturn(2);
    when(pageMock.hasNext()).thenReturn(true);
    when(pageMock.hasPrevious()).thenReturn(false);

    PaginatedResponse<UserResponse> paginatedResponse = paginationUtil.buildPaginatedResponse(pageMock);

    assertNotNull(paginatedResponse, "Paginated response should not be null.");
    assertNotNull(paginatedResponse.data(), "Page data should not be null.");
    assertEquals(0, paginatedResponse.currentPage(), "Current page should be 0.");
    assertEquals(10, paginatedResponse.totalPages(), "Total pages should be 10.");
    assertEquals(20L, paginatedResponse.totalItems(), "Total items should be 20.");
    assertEquals(2, paginatedResponse.pageSize(), "Page size should be 2.");
    assertTrue(paginatedResponse.hasNext(), "There should be a next page.");
    assertFalse(paginatedResponse.hasPrevious(), "There should not be a previous page.");
  }
}
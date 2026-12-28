package com.fmi.cooking.recipes.util;

import com.fmi.cooking.recipes.dto.PaginatedResponse;
import com.fmi.cooking.recipes.dto.UserResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaginationUtilTest {

    @Mock
    private Page<UserResponse> pageMock;

    @Mock
    private UserResponse userResponseMock1;

    @Mock
    private UserResponse userResponseMock2;

    private final PaginationUtil paginationUtil = new PaginationUtil();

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
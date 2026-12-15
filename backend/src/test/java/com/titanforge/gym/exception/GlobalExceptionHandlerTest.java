package com.titanforge.gym.exception;

import com.titanforge.gym.dto.ApiError;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {
    @Test
    void unexpectedExceptionDetailsAreNotReturnedToClient() {
        var response = new GlobalExceptionHandler().handleGeneral(new IllegalStateException("internal detail"));
        ApiError body = response.getBody();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected error occurred. Please try again later.", body.getMessage());
    }
}

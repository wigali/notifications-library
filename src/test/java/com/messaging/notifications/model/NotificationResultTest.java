package com.messaging.notifications.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("NotificationResult")
class NotificationResultTest {

    @Test
    void successHasStatusSuccessAndIsSuccessTrue() {
        NotificationResult result = NotificationResult.success();
        assertEquals(ResultStatus.SUCCESS, result.getStatus());
        assertTrue(result.isSuccess());
    }

    @Test
    void successWithExternalIdPreservesId() {
        NotificationResult result = NotificationResult.success("ext-123");
        assertTrue(result.isSuccess());
        assertEquals("ext-123", result.getExternalId());
    }

    @Test
    void validationErrorHasStatusAndIsSuccessFalse() {
        NotificationResult result = NotificationResult.validationError("Invalid data");
        assertEquals(ResultStatus.VALIDATION_ERROR, result.getStatus());
        assertFalse(result.isSuccess());
        assertEquals("Invalid data", result.getMessage());
    }

    @Test
    void validationErrorWithListPopulatesValidationErrors() {
        NotificationResult result = NotificationResult.validationError(List.of("Error 1", "Error 2"));
        assertEquals(ResultStatus.VALIDATION_ERROR, result.getStatus());
        assertFalse(result.isSuccess());
        assertEquals(2, result.getValidationErrors().size());
        assertTrue(result.getValidationErrors().contains("Error 1"));
        assertTrue(result.getValidationErrors().contains("Error 2"));
    }

    @Test
    void sendErrorHasStatusAndIsSuccessFalse() {
        NotificationResult result = NotificationResult.sendError("Provider failed", "ERR_500");
        assertEquals(ResultStatus.SEND_ERROR, result.getStatus());
        assertFalse(result.isSuccess());
        assertEquals("Provider failed", result.getMessage());
        assertEquals("ERR_500", result.getErrorCode());
    }
}

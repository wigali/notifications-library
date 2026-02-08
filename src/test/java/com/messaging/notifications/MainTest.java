package com.messaging.notifications;

import com.messaging.notifications.model.NotificationResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Test file required by the challenge: contains a single assertFalse.
 */
class MainTest {

    @Test
    void sendErrorResultIsNotSuccess() {
        NotificationResult result = NotificationResult.sendError("Simulated failure");
        assertFalse(result.isSuccess());
    }
}

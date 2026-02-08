package com.messaging.notifications.api;

import com.messaging.notifications.model.EmailRequest;
import com.messaging.notifications.model.NotificationResult;
import com.messaging.notifications.model.ResultStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration-style tests using the public API (builder + real validators and simulated providers).
 * No real HTTP or external integrations.
 */
@DisplayName("NotificationService (builder + simulated providers)")
class NotificationServiceIntegrationTest {

    @Test
    void sendEmailWithValidRequestReturnsSuccess() {
        NotificationService service = NotificationServiceBuilder.create()
                .emailChannel(EmailChannelConfig.builder().build())
                .build();

        EmailRequest request = EmailRequest.builder("user@example.com", "Test", "Body").build();
        NotificationResult result = service.sendEmail(request);

        assertTrue(result.isSuccess());
        assertEquals(ResultStatus.SUCCESS, result.getStatus());
    }

    @Test
    void sendEmailWithInvalidRequestReturnsValidationError() {
        NotificationService service = NotificationServiceBuilder.create()
                .emailChannel(EmailChannelConfig.builder().build())
                .build();

        EmailRequest request = EmailRequest.builder("invalid-email", "Subj", "Body").build();
        NotificationResult result = service.sendEmail(request);

        assertFalse(result.isSuccess());
        assertEquals(ResultStatus.VALIDATION_ERROR, result.getStatus());
        assertFalse(result.getValidationErrors().isEmpty());
    }

    @Test
    void sendEmailWithSimulatedFailureReturnsSendError() {
        NotificationService service = NotificationServiceBuilder.create()
                .emailChannel(EmailChannelConfig.builder().simulateSendFailure(true).build())
                .build();

        EmailRequest request = EmailRequest.builder("user@example.com", "Subj", "Body").build();
        NotificationResult result = service.sendEmail(request);

        assertFalse(result.isSuccess());
        assertEquals(ResultStatus.SEND_ERROR, result.getStatus());
    }
}

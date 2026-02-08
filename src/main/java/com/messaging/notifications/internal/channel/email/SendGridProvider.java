package com.messaging.notifications.internal.channel.email;

import com.messaging.notifications.api.EmailChannelConfig;
import com.messaging.notifications.model.EmailRequest;
import com.messaging.notifications.model.NotificationResult;

/**
 * Simulated SendGrid-style email provider. Logs the payload and returns success or
 * a controlled send error; no real HTTP calls.
 */
final class SendGridProvider implements EmailProvider {

    private static final String SIMULATED_MESSAGE_ID_PREFIX = "sim-";

    private final EmailChannelConfig config;

    SendGridProvider(EmailChannelConfig config) {
        this.config = config;
    }

    @Override
    public NotificationResult send(EmailRequest request) {
        try {
            if (config != null && config.isSimulateSendFailure()) {
                return NotificationResult.sendError("Simulated provider failure", "SIMULATED_FAILURE");
            }
            String messageId = SIMULATED_MESSAGE_ID_PREFIX + System.currentTimeMillis();
            logSimulatedSend(request, messageId);
            return NotificationResult.success(messageId);
        } catch (Exception e) {
            return NotificationResult.sendError("Unexpected error while sending email", errorCodeFrom(e));
        }
    }

    private static String errorCodeFrom(Exception e) {
        return e.getClass().getSimpleName().replaceAll("\\W", "_").toUpperCase();
    }

    private static void logSimulatedSend(EmailRequest request, String messageId) {
        System.out.printf("[SendGrid simulated] to=%s subject=%s messageId=%s%n",
                request.getTo(), request.getSubject(), messageId);
    }
}

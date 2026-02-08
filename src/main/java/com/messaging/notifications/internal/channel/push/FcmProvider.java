package com.messaging.notifications.internal.channel.push;

import com.messaging.notifications.api.PushChannelConfig;
import com.messaging.notifications.model.NotificationResult;
import com.messaging.notifications.model.PushRequest;

/**
 * Simulated FCM-style push provider. Logs the payload and returns success or
 * a controlled send error; no real HTTP calls.
 */
final class FcmProvider implements PushProvider {

    private static final String SIMULATED_MESSAGE_ID_PREFIX = "projects/_/messages/";

    private final PushChannelConfig config;

    FcmProvider(PushChannelConfig config) {
        this.config = config;
    }

    @Override
    public NotificationResult send(PushRequest request) {
        try {
            if (config != null && config.isSimulateSendFailure()) {
                return NotificationResult.sendError("Simulated provider failure", "SIMULATED_FAILURE");
            }
            String messageId = SIMULATED_MESSAGE_ID_PREFIX + System.currentTimeMillis();
            logSimulatedSend(request, messageId);
            return NotificationResult.success(messageId);
        } catch (Exception e) {
            // Integration boundary with external API; exceptions become sendError.
            return NotificationResult.sendError("Unexpected error while sending push", errorCodeFrom(e));
        }
    }

    private static String errorCodeFrom(Exception e) {
        return e.getClass().getSimpleName().replaceAll("\\W", "_").toUpperCase();
    }

    private static void logSimulatedSend(PushRequest request, String messageId) {
        System.out.printf("[FCM simulated] deviceToken=%s title=%s messageId=%s%n",
                request.getDeviceToken(), request.getTitle(), messageId);
    }
}

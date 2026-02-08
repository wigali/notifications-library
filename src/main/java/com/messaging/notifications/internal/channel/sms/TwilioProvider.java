package com.messaging.notifications.internal.channel.sms;

import com.messaging.notifications.api.SmsChannelConfig;
import com.messaging.notifications.model.NotificationResult;
import com.messaging.notifications.model.SmsRequest;

/**
 * Simulated Twilio-style SMS provider. Logs the payload and returns success or
 * a controlled send error; no real HTTP calls.
 */
final class TwilioProvider implements SmsProvider {

    private static final String SIMULATED_SID_PREFIX = "SM";

    private final SmsChannelConfig config;

    TwilioProvider(SmsChannelConfig config) {
        this.config = config;
    }

    @Override
    public NotificationResult send(SmsRequest request) {
        try {
            if (config != null && config.isSimulateSendFailure()) {
                return NotificationResult.sendError("Simulated provider failure", "SIMULATED_FAILURE");
            }
            String sid = SIMULATED_SID_PREFIX + System.currentTimeMillis();
            logSimulatedSend(request, sid);
            return NotificationResult.success(sid);
        } catch (Exception e) {
            // Integration boundary with external API; exceptions become sendError.
            return NotificationResult.sendError("Unexpected error while sending SMS", errorCodeFrom(e));
        }
    }

    private static String errorCodeFrom(Exception e) {
        return e.getClass().getSimpleName().replaceAll("\\W", "_").toUpperCase();
    }

    private static void logSimulatedSend(SmsRequest request, String sid) {
        System.out.printf("[Twilio simulated] to=%s body=%s sid=%s%n",
                request.getTo(), request.getBody(), sid);
    }
}
